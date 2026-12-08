# QuercusPro presentation notes (15 minutes)

## Before the presentation

1. In IntelliJ, run `app.Main` with program argument `--demo`.
2. Confirm the window shows the four seeded events (three CSC207 events and one personal event).
3. Keep `src/main/resources/sample-syllabus.txt` available through the app’s Sample import source. It includes three assessments and an intentionally skipped line.
4. The demo database is separate from normal user data at `~/.quercuspro-demo/quercuspro-demo.db`. Closing and reopening with `--demo` preserves imported and edited events.
5. Quercus import needs `QUERCUS_API_KEY` and network. Use Sample for a predictable offline demo.

The presenter names and story ownership below are provisional Git-history inferences. Confirm team member names, pronunciation, ownership, and speaking order before delivery. All five names found in the repository/team materials have a speaking turn.

## Slide-by-slide run of show

| Time | Speaker | Slide and key message |
|---|---|---|
| 0:00–1:00 | Anita Navid (confirm) | **QuercusPro:** the student problem, who it helps, and the promise of one calendar plus a grade workspace. |
| 1:00–2:00 | Judy F. (confirm) | **Scope and stories:** walk through the six user stories and clarify that the campus map was intentionally left out. |
| 2:00–3:00 | Ali Mallick (confirm) | **Import story:** show the sample source, preview, select rows, confirm, and explain that imported weights become event data. |
| 3:00–4:00 | Ayushman Gupta (confirm) | **Completion and persistence:** mark an event complete, then explain SQLite save/load and the restart check. |
| 4:00–5:00 | Judy F. (confirm) | **Categories and filters:** show academic/personal events, category filter, course visibility checkboxes, and search selection. |
| 5:00–6:00 | Lucas Ye (confirm) | **Grade breakdown:** choose CSC207 and point to completed marks and remaining assessment weights. |
| 6:00–7:00 | Lucas Ye (confirm) | **Target grade:** enter a hypothetical mark/target and show the predicted result and average needed on remaining weight. |
| 7:00–8:30 | Anita Navid (confirm) | **Architecture:** explain the view → adapter → use case → entity direction and where SQLite/API adapters sit. |
| 8:30–10:00 | Ali Mallick (confirm) | **Design:** explain Strategy, Factory, Adapter, Observer, and the prefix-tree extension point. |
| 10:00–11:30 | Ayushman Gupta (confirm) | **API and persistence:** describe the two Canvas endpoints, token environment variable, local SQLite file, and offline sample. |
| 11:30–13:00 | Judy F. (confirm) | **Quality:** tests, Checkstyle, CI on pull requests, and pull request #9 as a concrete review-history example. |
| 13:00–15:00 | All, led by Anita (confirm) | **Wrap and questions:** state the PDF/API pagination limitations, restate the value, and invite questions. |

This schedule totals 15 minutes and gives every listed member a speaking turn. Keep transitions to one sentence and use the saved demo state rather than entering long forms live.

## Demo script in user-story order

### 1. Import syllabus tasks and weights — Ali (provisional)

1. In Calendar, click **Import** and choose the bundled **Sample** source.
2. Select CSC207H1 and inspect the preview: Reading response 1 (10%), Design assignment (20%), and Final project (30%). Point out the intentionally skipped sample line.
3. Leave the valid rows selected and confirm. Show the imported rows in the calendar/table. Explain that duplicate course/name/date rows are skipped if the sample is imported again.

### 2. Mark an assignment complete — Ayushman (provisional)

1. Select **Read prefix tree notes** in the event table and click **Mark complete**.
2. Point out the changed completion category/state. The button becomes unavailable for an already-completed event.
3. Close and reopen with `--demo` (or reserve restart until the end); show the completion persisted.

### 3. Categorize events — Ali (provisional)

1. Point out the CSC207 academic events and the **Study break** personal event.
2. Edit a safe demo row to show the course, category, completion, and optional grade fields. Save and observe the shared calendar/table state.

### 4. Filter by course/category and search — Judy (provisional)

1. Toggle the CSC207 course checkbox, then restore it. Select a category and show the table/calendar update together.
2. Type `csc2` in Search. Select a ranked suggestion and show the selected event in both views. Clear the query to restore the full list.
3. Explain that incomplete events rank above completed events, then earlier due dates break ties.

### 5. See the running grade and breakdown — Lucas (provisional)

1. Open **Grades** and select CSC207H1.
2. Point out the saved Quiz 1 mark (8/10, 20% weight) and remaining assessment weights. Explain that the grade table loads persisted assessments from the same event records.

### 6. Try hypothetical marks for a target — Lucas (provisional)

1. In the calculator, enter a hypothetical earned mark for a remaining assessment and a target percentage.
2. Click **Calculate**. Explain the current average, predicted result, marked weight, and needed average on remaining work.
3. Show the validation response for an invalid numeric target only if time allows; restore the saved seed data by restarting only if the demo was changed in a way that matters.

## Q&A practice

1. **Why this app?** It combines deadline organization and grade planning in a local desktop workflow for students already using Quercus.
2. **What is saved?** Course records and event name/date/completion/course plus optional grade weight, total, and earned value.
3. **Where is it saved?** SQLite at `~/.quercuspro/quercuspro.db`, or the separate demo path when started with `--demo`.
4. **How is data loaded?** Startup initializes the schema, DAOs load course/event rows, and the presenter populates the views; search rebuilds its indexes from those rows.
5. **What does the Quercus API do?** It fetches assignment groups (including assignments) and course assignments to get due dates, points, and group weights.
6. **Where is the API token?** `QUERCUS_API_KEY` in the process environment. No credential is checked in.
7. **Does the demo need Internet?** No. Use the bundled sample syllabus. Live Quercus import requires a token and connectivity.
8. **What import files are supported?** Plain text and CSV-style rows. PDF extraction is not implemented.
9. **What happens to a malformed syllabus line?** The parser skips lines it cannot interpret and reports skipped content; valid rows can be reviewed before confirmation.
10. **How do you prevent duplicate imported rows?** The importer checks course, name, and due date before adding an event.
11. **Why use a prefix tree instead of scanning a list?** Locating the prefix follows its token path, approximately O(m) in prefix length m; a list scan compares against stored strings. Returning ranked results also traverses matches and sorts them (currently O(r log r) for r matches), so the full autocomplete call is not just O(m).
12. **Why a compressed tree?** It merges chains of one-child internal nodes, storing fewer intermediate nodes while preserving the same autocomplete contract.
13. **How are suggestions ranked?** Incomplete events have weight 2, completed events weight 1; date and title provide deterministic tie breaks.
14. **How do you avoid deleting similar search results?** Each event ID is appended to its indexed path, and the current implementation rebuilds all search trees from the data source after mutations.
15. **What Clean Architecture dependency rule is enforced?** Entities/use cases do not import UI, adapters, JDBC, or HTTP. Outer data-access classes implement inner interfaces.
16. **Which patterns are visible?** Strategy (prefix trees and import sources), Factory (tree/source selection), Adapter (Canvas and SQLite), and Observer (view-model listeners).
17. **What is an example of DIP?** `SearchEventsInteractor` depends on `SearchEventsDataAccessInterface` and `Autocompleter`, not the SQLite DAO or a concrete tree.
18. **How would you add another import source?** Implement `SyllabusSource` and register it in `SyllabusSourceFactory`; the parser and import interactor remain the same.
19. **What protects the grade calculator?** Tests cover no input, partial weights, invalid numeric values, non-finite targets, and weighted results; the interactor rejects total assessment weights above 100%.
20. **How is quality checked?** `mvn verify` runs the JUnit suite and Checkstyle. GitHub Actions runs the same command for pushes and pull requests.
21. **Why no campus map?** No campus-map feature is implemented in the current application, so it is excluded from the product scope and README claims.
22. **What is the main API limitation?** The Canvas client currently reads at most the first 100 assignments and 100 assignment groups per endpoint; pagination is future work.
23. **Is the prefix-tree code copied from CSC148?** It is a Java rewrite/adaptation of the author’s own A2 design semantics; no handout text or CSC148 data files are included. Confirm course reuse policy with a CSC207 TA and keep the repository private if CSC148 policy requires it.
24. **What would you improve next?** Add API pagination, PDF text extraction, and a real campus map only after the current flows remain stable.

## Handoff checklist

- Confirm every member’s name, story ownership, speaking part, and pronunciation; Git author history is not a substitute for team agreement.
- Capture the screenshots listed in [`docs/screenshots/README.md`](screenshots/README.md).
- Run `mvn clean verify` from the final presentation branch.
- Verify the presenter has Java 26, a working display, and the `--demo` launch argument. Keep a token out of slides and recordings.
- Confirm with a CSC207 TA that adapting your own CSC148 A2 prefix-tree design is permitted; if CSC148 policy limits public posting, keep the repository private.
