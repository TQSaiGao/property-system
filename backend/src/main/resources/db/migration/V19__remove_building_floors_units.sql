-- Remove pre-defined floor count and units-per-floor from buildings table.
-- These stats are now computed directly from the houses child table.
ALTER TABLE buildings
    DROP COLUMN floors,
    DROP COLUMN units_per_floor;
