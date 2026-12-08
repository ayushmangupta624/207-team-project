-- using if not exists so that we can run safely on every launch
CREATE TABLE IF NOT EXISTS courses (
    id          TEXT    PRIMARY KEY,
    code        TEXT    NOT NULL,
    name        TEXT    NOT NULL,
    colourHex   TEXT    NOT NULL DEFAULT '#0000FF' -- setting default colour to blue for now
);

-- courseId is NULL for personal events, grade columns are NULL for ungraded events
CREATE TABLE IF NOT EXISTS events (
    id          TEXT    PRIMARY KEY,
    name        TEXT    NOT NULL,
    date        TEXT    NOT NULL,
    completed   INTEGER NOT NULL DEFAULT 0,
    courseId    TEXT    REFERENCES courses(id) ON DELETE CASCADE,
    weight      REAL,
    total       REAL,
    earned      REAL,
    CHECK ((weight IS NULL) = (total IS NULL)),
    CHECK (earned IS NULL OR weight IS NOT NULL),
    CHECK (courseId IS NOT NULL OR weight IS NULL)
);

CREATE INDEX IF NOT EXISTS idx_events_courseId ON events(courseId);
