# Team Project - QuercusPro

## Application Summary

QuercusPro is a desktop application that helps University of Toronto students keep track of their courses, assignments, grades and personal commitments in one place.

The application includes a calendar where students can manage their schedules and a grade tracker where they can keep track of their marks and calculate their course averages. Course and assignment information can be retrieved from Quercus, and students can manually add or change information as needed.

Ideally, QuercusPro could eventually be integrated directly into Quercus, allowing students to manage their schedules, deadlines and grades without having to switch between different applications.

## User Stories

### 1. Anita
- As a student, I want to create, edit and delete calendar events so that I can keep my schedule up to date.
- As a student, I want to categorize events as academic or personal and graded or ungraded so that I can organize all my commitments in one place.

### 2. Ayushman
- As a student, I want to import assignments and their grade weights from course syllabi so that I don't have to enter everything manually.

### 3. Ali
- As a student, I want to mark assignments as completed so that I filter through what I still need to do.
- As a student, I want to filter calendar events by course or category so that I can focus on specific responsibilities.

### 4. Judy
- As a student, I want to see my current course grade and grade breakdown so that I know how I am doing in each course.

### 5. Lucas
- As a student, I want to enter hypothetical grades for upcoming assessments so that I can see what marks I need to achieve my desired average.

## API - Instructure Canvas API

We use the Canvas REST API to retrieve course information, assignment deadlines and available assessment weights from Quercus. This information is stored locally using SQLite.

[Instructure Canvas API Documentation](https://developerdocs.instructure.com/services/canvas)

## MVP

- An interactive monthly calendar
- Create, edit, reschedule and delete calendar events
- Categorize academic and personal events
- Add grades and weights to assessments
- Mark assignments as completed
- Filter and search calendar events
- Import courses and assignments from Quercus
- View current course grades
- Enter hypothetical grades and calculate predicted averages
- Calculate the average needed to achieve a target grade
- Save and load course and calendar information between sessions

## Use Cases

#### Use case 1: Manage Calendar Events - Anita
Add, edit, reschedule, delete and categorize calendar events. Students can also change existing deadlines, grades and assessment weights.

#### Use case 2: Import Academic Deadlines - Ayushman
Import courses, assignment deadlines and available grade weights directly from Quercus and add them to the calendar.

#### Use case 3: Manage Calendar Tasks - Ali
Keep track of completed and upcoming assignments and filter calendar events by course or completion status.

#### Use case 4: Calculate Course Grades - Judy
Calculate and display current course grades based on assessment marks and weights.

#### Use case 5: Calculate Hypothetical Grades - Lucas
Allow students to enter hypothetical grades and see how they affect their predicted final average.

All five use cases are integrated into one application using a shared SQLite database.

## Original GUI Sketches

#### Main dashboard
<img width="857" height="612" alt="image" src="https://github.com/user-attachments/assets/59535862-7329-48d6-8e1e-93b4467f3ba4" />

#### Calendar view
<img width="858" height="616" alt="image" src="https://github.com/user-attachments/assets/4d3c771a-1b12-4abd-bc5b-e45918bfaa05" />

#### Grade Breakdown view
<img width="860" height="607" alt="image" src="https://github.com/user-attachments/assets/f47c696e-ddfc-4a49-9fd1-edca92efd808" />
<img width="1092" height="706" alt="image" src="https://github.com/user-attachments/assets/f9db94a2-630a-444d-96b2-d65e5f641937" />

## Running

Requirements: Java 26 and Maven.

Run `app.Main` in IntelliJ, or use:

```bash
mvn compile exec:java -Dexec.mainClass=app.Main
```

Your data is stored in `~/.quercuspro/quercuspro.db`.

To run in demo mode:

```bash
mvn compile exec:java -Dexec.mainClass=app.Main -Dexec.args="--demo"
```

Demo mode uses a separate database, `~/.quercuspro/demo.db`, filled with sample courses and events. Your own data is left untouched.

Run the tests with `mvn test`.

## Current Functionality

All features share one window and one database, so a change in one tab shows up in the others.

#### Calendar
A monthly calendar of all events. Use `<` / `>` to change month.

#### Creating and Editing Events
"Add Event" creates an event; clicking an event edits or deletes it. Right-click an event to mark it complete; completed events show a ✓. Events can be personal or belong to a course, and course events can carry a weight, total and earned mark.

#### Filtering Events
The calendar toolbar can show only one course (or personal events), hide completed events, and search event names.

#### Import from Quercus
"Import from Quercus" fetches your current courses and assignments with a due date. If the course weights its assignment groups on Quercus, each assignment gets a portion of its group's weight, split by points. Otherwise Quercus doesn't know the weights, so assignments come in ungraded and you can add weights from the syllabus by clicking them. Importing again updates names and dates but keeps your completion status, marks and the weights you entered.

It uses the API token in `QUERCUS_API_KEY` (an environment variable or a line in `.env`); if neither is set, the app asks for one. Create a token in Quercus under Account > Settings > New access token.

API tokens should never be committed to the repository.

#### Grade Breakdown
Each course's running grade and a sortable table of its graded events.

#### Grade Calculator
Pick a course to load its graded events, edit or add hypothetical marks, and press Calculate for the predicted final grade. Enter a target grade to also see the average you need on the remaining, unmarked work.

## Software Design

The application follows Clean Architecture, separating business logic from the user interface and database implementations.

- Entities represent courses, events and grades.
- Use cases contain business logic and boundaries.
- Interface adapters include controllers, presenters and view models.
- Frameworks and drivers include Swing views and SQLite data access implementations.

## Testing

The project uses JUnit for automated testing and GitHub Actions for continuous integration. Tests cover event modification, filtering, grade calculations, API parsing and database operations.

Run the verification build with `mvn verify`.

## Final Presentation

- [Presentation Slides (PDF)](projectpresentation.pdf)