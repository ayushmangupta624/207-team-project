package frameworks_and_drivers.data_access.syllabus;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import use_cases.import_syllabus.CanvasAssignmentApi;
import use_cases.import_syllabus.SyllabusSourceException;

/** HTTP Adapter for the Quercus Canvas assignments and assignment-groups endpoints. */
public final class HttpCanvasAssignmentApi implements CanvasAssignmentApi {
    private static final String BASE = "https://q.utoronto.ca/api/v1/courses/";
    private final HttpClient client;
    private final String token;

    /** Reads credentials from the environment; no secret is stored in source. */
    public HttpCanvasAssignmentApi() { this(System.getenv("QUERCUS_API_KEY")); }

    /** @param token Quercus API token */
    public HttpCanvasAssignmentApi(String token) {
        this.token = token;
        this.client = token == null || token.isBlank() ? null : HttpClient.newHttpClient();
    }

    @Override
    public String fetchAssignments(String courseId) throws SyllabusSourceException {
        if (token == null || token.isBlank()) {
            throw new SyllabusSourceException("Quercus import needs QUERCUS_API_KEY; use the offline sample instead.");
        }
        try {
            final String groups = get(BASE + courseId + "/assignment_groups?include[]=assignments&per_page=100");
            final String assignments = get(BASE + courseId + "/assignments?per_page=100");
            return toSyllabusRows(groups, assignments);
        } catch (IOException | InterruptedException | RuntimeException ex) {
            if (ex instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new SyllabusSourceException("Could not retrieve Quercus assignments. Check network and course access.", ex);
        }
    }

    /** Converts recorded Canvas JSON into parser input; each group weight is split evenly. */
    public static String toSyllabusRows(String groupsJson, String assignmentsJson) {
        final JSONArray groups = new JSONArray(groupsJson);
        final Map<String, Double> assignmentWeights = new HashMap<>();
        for (int i = 0; i < groups.length(); i++) {
            final JSONObject group = groups.getJSONObject(i);
            final JSONArray groupAssignments = group.optJSONArray("assignments");
            if (groupAssignments == null || groupAssignments.isEmpty()) {
                continue;
            }
            final double perAssignment = group.optDouble("group_weight", 0.0) / groupAssignments.length();
            for (int j = 0; j < groupAssignments.length(); j++) {
                assignmentWeights.put(String.valueOf(groupAssignments.getJSONObject(j).optLong("id")), perAssignment);
            }
        }
        final JSONArray assignments = new JSONArray(assignmentsJson);
        final StringBuilder rows = new StringBuilder();
        for (int i = 0; i < assignments.length(); i++) {
            final JSONObject assignment = assignments.getJSONObject(i);
            final String dueAt = assignment.optString("due_at", "");
            if (dueAt.isBlank() || dueAt.equals("null")) {
                continue;
            }
            final String date = OffsetDateTime.parse(dueAt).toLocalDate().toString();
            final String title = assignment.optString("name", "Assignment " + assignment.optLong("id"))
                    .replace(',', ' ');
            final double weight = assignmentWeights.getOrDefault(
                    String.valueOf(assignment.optLong("id")), 0.0);
            rows.append(title).append(", ").append(date).append(", ").append(weight).append("%\n");
        }
        return rows.toString();
    }

    private String get(String url) throws IOException, InterruptedException {
        final HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url))
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/json").GET().build();
        final HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Quercus returned HTTP " + response.statusCode());
        }
        return response.body();
    }
}
