CREATE TABLE IF NOT EXISTS profile (
    id INTEGER PRIMARY KEY CHECK (id = 1),
    name TEXT NOT NULL,
    age INTEGER NOT NULL CHECK (age BETWEEN 6 AND 99),
    ui_language TEXT NOT NULL,
    native_language TEXT NOT NULL,
    target_language TEXT NOT NULL,
    created_at TEXT NOT NULL,
    CHECK (native_language <> target_language)
);

CREATE TABLE IF NOT EXISTS directions (
    code TEXT PRIMARY KEY,
    sort_order INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS words (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    direction_code TEXT NOT NULL REFERENCES directions(code),
    level INTEGER NOT NULL CHECK (level BETWEEN 1 AND 3),
    en TEXT NOT NULL,
    uk TEXT NOT NULL,
    fr TEXT NOT NULL,
    es TEXT NOT NULL,
    de TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS featured_directions (
    direction_code TEXT PRIMARY KEY REFERENCES directions(code)
);

CREATE TABLE IF NOT EXISTS direction_state (
    language TEXT NOT NULL,
    direction_code TEXT NOT NULL REFERENCES directions(code),
    unlocked_level INTEGER NOT NULL DEFAULT 1,
    PRIMARY KEY (language, direction_code)
);

CREATE TABLE IF NOT EXISTS word_progress (
    word_id INTEGER NOT NULL REFERENCES words(id),
    language TEXT NOT NULL,
    box INTEGER NOT NULL CHECK (box BETWEEN 0 AND 3),
    correct_count INTEGER NOT NULL DEFAULT 0,
    wrong_count INTEGER NOT NULL DEFAULT 0,
    last_reviewed_at TEXT,
    PRIMARY KEY (word_id, language)
);

CREATE TABLE IF NOT EXISTS sessions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    language TEXT NOT NULL,
    direction_code TEXT NOT NULL REFERENCES directions(code),
    mode TEXT NOT NULL,
    started_at TEXT NOT NULL,
    finished_at TEXT,
    correct INTEGER,
    total INTEGER
);

CREATE TABLE IF NOT EXISTS answers (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    session_id INTEGER NOT NULL REFERENCES sessions(id),
    word_id INTEGER NOT NULL REFERENCES words(id),
    exercise_type TEXT NOT NULL,
    correct INTEGER NOT NULL,
    answered_at TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS user_trophies (
    trophy_code TEXT PRIMARY KEY,
    earned_at TEXT NOT NULL
);
