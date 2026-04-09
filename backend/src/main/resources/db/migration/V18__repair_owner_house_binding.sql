-- Normalize owner-house binding data and enforce one owner per house.

WITH ranked_owner_bindings AS (
    SELECT
        id,
        house_id,
        ROW_NUMBER() OVER (
            PARTITION BY house_id
            ORDER BY updated_at DESC NULLS LAST, created_at DESC NULLS LAST, id DESC
        ) AS rn
    FROM owners
    WHERE house_id IS NOT NULL
)
UPDATE owners o
SET
    house_id = NULL,
    updated_at = NOW()
FROM ranked_owner_bindings r
WHERE o.id = r.id
  AND r.rn > 1;

UPDATE owners o
SET
    building_id = h.building_id,
    updated_at = NOW()
FROM houses h
WHERE o.house_id = h.id
  AND o.building_id IS DISTINCT FROM h.building_id;

UPDATE houses h
SET
    status = CASE
        WHEN EXISTS (
            SELECT 1
            FROM owners o
            WHERE o.house_id = h.id
        ) THEN 'OCCUPIED'
        ELSE 'VACANT'
    END,
    updated_at = NOW()
WHERE h.status IN ('VACANT', 'OCCUPIED');

CREATE UNIQUE INDEX IF NOT EXISTS uq_owners_house_id
    ON owners(house_id)
    WHERE house_id IS NOT NULL;
