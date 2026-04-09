-- Replace owner_id with user_id in repairs table.
-- Repairs are now directly linked to the submitting user account.
ALTER TABLE repairs
    DROP COLUMN IF EXISTS owner_id;
