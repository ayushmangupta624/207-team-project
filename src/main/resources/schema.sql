-- using if not exists so that we can run safely on every launch
CREATE TABLE IF NOT EXISTS courses (
    id          TEXT    PRIMARY KEY,
    code        TEXT    NOT NULL,
    name        TEXT    NOT NULL,
    colourHex   TEXT    NOT NULL DEFAULT '#0000FF' -- setting default colour to blue for now
);
