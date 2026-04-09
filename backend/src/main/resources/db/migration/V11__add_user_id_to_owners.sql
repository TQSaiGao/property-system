-- Add user_id to owners table for owner-user binding (业主绑定用户账号)
ALTER TABLE owners
    ADD COLUMN user_id BIGINT REFERENCES users(id) ON DELETE SET NULL;

CREATE INDEX idx_owners_user_id ON owners(user_id);

COMMENT ON COLUMN owners.user_id IS '关联用户ID';
