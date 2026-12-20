CREATE TABLE IF NOT EXISTS vehicles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    condition VARCHAR(8) NOT NULL CHECK (condition IN ('NEW', 'USED')),
    brand VARCHAR(100) NOT NULL,
    name VARCHAR(120) NOT NULL,
    price NUMERIC(12, 2) NOT NULL,
    rating NUMERIC(3, 1),
    body_type VARCHAR(60),
    mileage NUMERIC(8, 2),
    engine INTEGER,
    transmission VARCHAR(100),
    fuel_type VARCHAR(80),
    seating_capacity INTEGER,
    travel VARCHAR(40),
    city VARCHAR(100),
    emi VARCHAR(40),
    summary TEXT,
    cover_link TEXT,
    good TEXT[] NOT NULL DEFAULT '{}',
    bad TEXT[] NOT NULL DEFAULT '{}',
    images TEXT[] NOT NULL DEFAULT '{}',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (condition, name)
);

CREATE INDEX IF NOT EXISTS idx_vehicles_condition ON vehicles(condition);
CREATE INDEX IF NOT EXISTS idx_vehicles_brand ON vehicles(lower(brand));
