package frameworks_and_drivers.data_access.api;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.json.JSONArray;
import org.json.JSONObject;

import frameworks_and_drivers.data_access.Database;
import frameworks_and_drivers.data_access.SqliteCourseDataAccessObject;
import entities.Course;
import io.github.cdimascio.dotenv.Dotenv;

/**
 * Fetches the user's courses from the Quercus (Canvas) API and stores them in the local database,
 * so other parts of the app can read them through SqliteCourseDataAccessObject.
 */
public class QuercusGet {
    private static final String COURSES_URL = "https://q.utoronto.ca/api/v1/courses?per_page=100";
    // Canvas paginates using the Link header, e.g. <https://...&page=2>; rel="next"
    private static final Pattern NEXT_LINK = Pattern.compile("<([^>]+)>;\\s*rel=\"next\"");

    private final HttpClient client;
    private final String token;

    public QuercusGet(String token) {
        this.client = HttpClient.newHttpClient();
        this.token = token;
    }

    public static void main(String[] args) throws Exception {
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        String token = dotenv.get("QUERCUS_API_KEY");
        if (token == null) {
            throw new IllegalStateException("Set the QUERCUS_API_KEY environment variable");
        }

        List<Course> courses = new QuercusGet(token).fetchCourses();

        Database db = Database.atDefaultLocation();
        db.initSchema();
        new SqliteCourseDataAccessObject(db).saveAll(courses);

        System.out.println("Saved " + courses.size() + " course(s) to the database.");
    }

    /*
    Fetch every course the user is enrolled in, following pagination.
     */
    public List<Course> fetchCourses() throws IOException, InterruptedException {
        List<Course> courses = new ArrayList<>();
        String url = COURSES_URL;
        while (url != null) {
            HttpResponse<String> response = get(url);
            courses.addAll(parseCourses(response.body()));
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

    private HttpResponse<String> get(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new RuntimeException("Failed : HTTP error code : " + response.statusCode());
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
