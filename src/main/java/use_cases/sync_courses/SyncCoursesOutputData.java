package use_cases.sync_courses;

import java.util.List;

/**
 * Result of syncing courses.
 *
 * @param courseCodes the codes of the courses now stored, in order
 * @param source      where they came from (e.g. "Quercus")
 */
public record SyncCoursesOutputData(List<String> courseCodes, String source) {
}
