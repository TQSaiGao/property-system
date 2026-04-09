-- Add rating fields to repairs table (报修服务评价)
ALTER TABLE repairs
    ADD COLUMN rating SMALLINT CHECK (rating BETWEEN 1 AND 5),
    ADD COLUMN rating_comment TEXT,
    ADD COLUMN rated_at TIMESTAMP;

COMMENT ON COLUMN repairs.rating IS '服务评分(1-5)';
COMMENT ON COLUMN repairs.rating_comment IS '评价留言';
COMMENT ON COLUMN repairs.rated_at IS '评价时间';
