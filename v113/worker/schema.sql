CREATE TABLE IF NOT EXISTS rolls (
 id TEXT PRIMARY KEY NOT NULL, session TEXT NOT NULL,
 seq INTEGER NOT NULL CHECK(seq>0),
 source TEXT NOT NULL CHECK(source IN ('manual','screen_observation','synthetic')),
 d1 INTEGER NOT NULL CHECK(d1 BETWEEN 1 AND 6),
 d2 INTEGER NOT NULL CHECK(d2 BETWEEN 1 AND 6),
 total INTEGER GENERATED ALWAYS AS (d1+d2) STORED,
 multiplier INTEGER CHECK(multiplier IN (1,2,3,5,10,20,50,100,200,500,1000)),
 confidence REAL CHECK(confidence BETWEEN 0 AND 1),
 observed_at TEXT NOT NULL, payload TEXT NOT NULL
);
CREATE INDEX IF NOT EXISTS rolls_session_seq ON rolls(session,seq);
