ALTER TABLE vehicle ADD COLUMN category VARCHAR(30) NOT NULL DEFAULT 'Hatchback' AFTER model;

CREATE INDEX idx_vehicle_category ON vehicle (category);
