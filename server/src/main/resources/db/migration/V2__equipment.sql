CREATE TABLE equipment (
    id UUID PRIMARY KEY,
    inventory_number VARCHAR(64) NOT NULL UNIQUE,
    name VARCHAR(160) NOT NULL,
    category VARCHAR(80) NOT NULL,
    location VARCHAR(160) NOT NULL,
    status VARCHAR(16) NOT NULL CHECK (status IN ('ACTIVE', 'MAINTENANCE', 'RETIRED'))
);

