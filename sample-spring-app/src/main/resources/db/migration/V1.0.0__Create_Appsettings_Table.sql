CREATE TABLE customsettings (
    name TEXT PRIMARY KEY,
    description TEXT,
    enabled BOOLEAN NOT NULL,
    parameters JSONB NOT NULL
);

CREATE TABLE demo_records (
    id UUID PRIMARY KEY,
    name TEXT NOT NULL
);