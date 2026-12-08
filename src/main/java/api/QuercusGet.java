package api;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.json.JSONArray;
import org.json.JSONObject;

import entities.Course;
import entities.Event;
import entities.GradeInfo;
import io.github.cdimascio.dotenv.Dotenv;
import use_cases.import_quercus.QuercusGateway;

/**
 * Fetches the user's courses and assignments from the Quercus (Canvas) API.
 */
public class QuercusGet implements QuercusGateway {
    private static final String API = "https://q.utoronto.ca/api/v1/courses";
    private static final String COURSES_URL = API + "?enrollment_state=active&per_page=100";
    // %5B%5D is "[]"; java.net.URI rejects unencoded brackets
    private static final String GROUPS_URL = API + "/%s/assignment_groups?include%%5B%%5D=assignments&per_page=100";
    // Canvas paginates using the Link header, e.g. <https://...&page=2>; rel="next"
    private static final Pattern NEXT_LINK = Pattern.compile("<([^>]+)>;\\s*rel=\"next\"");

    private final HttpClient client;
    private final String token;
    // courses whose final grade uses assignment group weights; filled in by fetchCourses
    private final Set<String> weightedCourseIds = new HashSet<>();

    public QuercusGet(String token) {
        this.client = HttpClient.newHttpClient();
        this.token = token;
    }

    /*
    The API token from the QUERCUS_API_KEY environment variable or a .env file, or null if neither is set.
     */
    public static String tokenFromEnvironment() {
        return Dotenv.configure().ignoreIfMissing().load().get("QUERCUS_API_KEY");
    }

    /*
    Fetch every course the user is currently enrolled in, following pagination.
     */
    @Override
    public List<Course> fetchCourses() throws IOException, InterruptedException {
        List<Course> courses = new ArrayList<>();
        String url = COURSES_URL;
        while (url != null) {
            HttpResponse<String> response = get(url);
            courses.addAll(parseCourses(response.body()));
            weightedCourseIds.addAll(parseWeightedCourseIds(response.body()));
            url = nextPage(response);
        }
        return courses;
    }

    /*
    Turn the JSON array returned by /api/v1/courses into Course entities.
    Courses the user can no longer access (access_restricted_by_date) only have an id,
    so they are skipped.
     */
    public static List<Course> parseCourses(String json) {
        List<Course> courses = new ArrayList<>();
        JSONArray arr = new JSONArray(json);
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.getJSONObject(i);
            if (!obj.has("name") || !obj.has("course_code")) {
                continue;
            }
            courses.add(new Course(
                    String.valueOf(obj.get("id")),
                    obj.getString("course_code"),
                    obj.getString("name"),
                    Course.DEFAULT_COLOUR));
        }
        return courses;
    }

    /*
    Ids of the courses (in a /api/v1/courses response) that weight their assignment groups.
    Other courses report a group_weight of 0, which means "unknown", not "worth nothing".
     */
    public static Set<String> parseWeightedCourseIds(String json) {
        Set<String> ids = new HashSet<>();
        JSONArray arr = new JSONArray(json);
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.getJSONObject(i);
            if (obj.optBoolean("apply_assignment_group_weights", false)) {
                ids.add(String.valueOf(obj.get("id")));
            }
        }
        return ids;
    }

    /*
    Fetch the assignments of one course, grouped by assignment group so we know their weights.
     */
    @Override
    public List<Event> fetchAssignments(String courseId) throws IOException, InterruptedException {
        List<Event> events = new ArrayList<>();
        String url = String.format(GROUPS_URL, courseId);
        while (url != null) {
            HttpResponse<String> response = get(url);
            events.addAll(parseAssignments(courseId, response.body(), weightedCourseIds.contains(courseId)));
            url = nextPage(response);
        }
        return events;
    }

    /*
    Turn the JSON returned by /courses/:id/assignment_groups?include[]=assignments into events.
    Assignments without a due date are skipped. In a course that weights its groups, a group's
    weight is split between its assignments in proportion to their points. Assignments whose
    weight Quercus doesn't know (unweighted course, zero-weight group, or no points) are imported
    ungraded so the student can enter the weight from the syllabus.
     */
    public static List<Event> parseAssignments(String courseId, String json, boolean weightedCourse) {
        List<Event> events = new ArrayList<>();
        JSONArray groups = new JSONArray(json);
        for (int i = 0; i < groups.length(); i++) {
            JSONObject group = groups.getJSONObject(i);
            JSONArray assignments = group.optJSONArray("assignments");
            if (assignments == null) {
                continue;
            }
            double groupWeight = weightedCourse ? group.optDouble("group_weight", 0) : 0;
            double groupPoints = 0;
            for (int j = 0; j < assignments.length(); j++) {
                groupPoints += points(assignments.getJSONObject(j));
            }
            for (int j = 0; j < assignments.length(); j++) {
                JSONObject a = assignments.getJSONObject(j);
                if (a.isNull("due_at")) {
                    continue;
                }
                String date = OffsetDateTime.parse(a.getString("due_at"))
                        .atZoneSameInstant(ZoneId.systemDefault()).toLocalDate().toString();
                double points = points(a);
                GradeInfo grade = groupWeight > 0 && points > 0
                        ? new GradeInfo(groupWeight * points / groupPoints, points, null) : null;
                events.add(new Event("quercus-" + a.get("id"), a.getString("name"), date, false, courseId, grade));
            }
        }
        return events;
    }

    private static double points(JSONObject assignment) {
        double points = assignment.optDouble("points_possible", 0);
        return Double.isNaN(points) || points < 0 ? 0 : points;
    }

    private HttpResponse<String> get(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Quercus returned HTTP " + response.statusCode()
                    + (response.statusCode() == 401 ? " (check your API token)" : ""));
        }
        return response;
    }

    private static String nextPage(HttpResponse<String> response) {
        for (String link : response.headers().allValues("Link")) {
            Matcher m = NEXT_LINK.matcher(link);
            if (m.find()) {
                return m.group(1);
            }
        }
        return null;
    }
}
