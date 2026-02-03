CREATE TABLE customsettings (
    name TEXT PRIMARY KEY,
    description TEXT,
    type TEXT NOT NULL,
    parameters JSONB
);

CREATE TABLE demo_records (
    id UUID PRIMARY KEY,
    name TEXT NOT NULL
);