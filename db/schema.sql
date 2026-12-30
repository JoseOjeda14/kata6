CREATE TABLE IF NOT EXISTS people (
    id INTEGER NOT NULL UNIQUE,
    name TEXT,
    birthday INTEGER,
    PRIMARY KEY (id)
);

INSERT INTO people (id, name, birthday) VALUES
    (1, 'Jose', 1735689600),
    (2, 'Miguel', 1735776000)
ON CONFLICT(id) DO UPDATE SET
    name = excluded.name,
    birthday = excluded.birthday;
