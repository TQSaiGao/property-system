-- Replace image_url column with image_id FK to images table
ALTER TABLE repairs
    DROP COLUMN IF EXISTS image_url,
    ADD COLUMN image_id BIGINT REFERENCES images(id) ON DELETE SET NULL;

CREATE INDEX idx_repairs_image_id ON repairs(image_id);

COMMENT ON COLUMN repairs.image_id IS '关联图片ID';
