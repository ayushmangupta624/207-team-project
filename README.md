# Team Project - QuercusPro

## Application Summary

QuercusPro is a desktop application that helps University of Toronto students keep track of their courses, assignments, grades and personal commitments in one place.

The application includes a calendar where students can manage their schedules and a grade tracker where they can keep track of their marks and calculate their course averages. Course information can be retrieved from Quercus, and students can manually add or change information as needed.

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

We use the Canvas REST API to retrieve course information from Quercus, including course names, codes and IDs. This information is stored locally using SQLite.

[Instructure Canvas API Documentation](https://developerdocs.instructure.com/services/canvas)

## MVP

- An interactive monthly calendar
- Create, edit, reschedule and delete calendar events
- Categorize academic and personal events
- Add grades and weights to assessments
- Mark assignments as completed
- Filter calendar events by course or category
- View current course grades
- Enter hypothetical grades and calculate predicted averages
- Save and load course and calendar information between sessions

## Use Cases

#### Use case 1: Manage Calendar Events - Anita
Add, edit, reschedule, delete and categorize calendar events. Students can also change existing deadlines, grades and assessment weights.

#### Use case 2: Import Syllabus Deadlines - Ayushman
Extract assignment deadlines and grade weights from course syllabi and add them to the calendar.

#### Use case 3: Manage Calendar Tasks - Ali
Keep track of completed and upcoming assignments and filter calendar events by course or category.

#### Use case 4: Calculate Course Grades - Judy
Calculate and display current course grades based on assessment marks and weights.

#### Use case 5: Calculate Hypothetical Grades - Lucas
Allow students to enter hypothetical grades and see how they affect their predicted final average.

All five use cases are integrated into the main application.

## GUI Sketches

#### Main dashboard
<img width="857" height="612" alt="image" src="https://github.com/user-attachments/assets/59535862-7329-48d6-8e1e-93b4467f3ba4" />

#### Calendar view
<img width="858" height="616" alt="image" src="https://github.com/user-attachments/assets/4d3c771a-1b12-4abd-bc5b-e45918bfaa05" />

#### Grade Breakdown view
<img width="860" height="607" alt="image" src="https://github.com/user-attachments/assets/f47c696e-ddfc-4a49-9fd1-edca92efd808" />
<img width="1092" height="706" alt="image" src="https://github.com/user-attachments/assets/f9db94a2-630a-444d-96b2-d65e5f641937" />

## Current Functionality

- Create, edit, reschedule and delete calendar events.
- Import assignments from Quercus or text/CSV files.
- Review and modify imported deadlines and weights.
- Filter, search and mark calendar events as completed.
- View course grades and assessment breakdowns.
- Calculate hypothetical grades and target averages.
- Save and reload courses and events using SQLite.

## Running the Application

Requirements: Java 26 and Maven.

Build and test:

```bash
mvn clean verify
```

Launch the application:

```bash
mvn exec:java -Dexec.mainClass=app.Main
```

### Demo Mode

Launch with sample data without requiring a Quercus account:

```bash
mvn exec:java -Dexec.mainClass=app.Main -Dexec.args="--demo"
```

Demo mode uses a separate database.

### Quercus API Setup

Generate a personal access token in Quercus account settings
and set the QUERCUS_API_KEY environment variable locally.
Never commit or share access tokens.

Retrieve courses:

```bash
mvn exec:java -Dexec.mainClass=frameworks_and_drivers.data_access.api.QuercusGet
```

Launch the application from the same terminal and select
QUERCUS in the calendar import dialog.

Assignment weights may need manual correction when Quercus
does not provide individual assessment weights. The importer
currently divides assignment-group weights evenly.

## Data Persistence

SQLite stores courses, events, deadlines, weights and marks.
The normal database is located at ~/.quercuspro/quercuspro.db.
Demo data is stored separately under ~/.quercuspro-demo/.

## Architecture

The application follows Clean Architecture using entities,
use-case interactors, input/output boundaries, controllers,
presenters, view models and data access adapters.

## Testing

Final integration verification:
- 69 automated tests passed.
- 0 test failures or errors.
- 0 Checkstyle violations.
- Live Quercus course and assignment retrieval verified.
- SQLite persistence verified after restarting the application.
