-- Add user_id to repairs table to track submitting user directly,
-- independent of whether they have an owner record.
ALTER TABLE repairs
    ADD COLUMN user_id BIGINT REFERENCES users(id) ON DELETE SET NULL;

CREATE INDEX idx_repairs_user_id ON repairs(user_id);

COMMENT ON COLUMN repairs.user_id IS '提交报修的用户ID（直接关联用户账号）';
