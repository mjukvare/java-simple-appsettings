CREATE TABLE customsettings (
    name TEXT PRIMARY KEY,
    type TEXT NOT NULL,
    data JSONB NOT NULL
);

CREATE TABLE demo_records (
    id UUID PRIMARY KEY,
    name TEXT NOT NULL
);