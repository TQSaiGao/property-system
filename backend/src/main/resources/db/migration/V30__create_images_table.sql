-- Centralized image storage table for uploaded files
CREATE TABLE images (
    id          BIGSERIAL PRIMARY KEY,
    filename    VARCHAR(255) NOT NULL,
    url         TEXT NOT NULL,
    size        BIGINT,
    content_type VARCHAR(100),
    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_images_created_at ON images(created_at);

COMMENT ON TABLE images IS '上传图片记录表';
COMMENT ON COLUMN images.filename IS '存储文件名';
COMMENT ON COLUMN images.url IS '访问 URL';
COMMENT ON COLUMN images.size IS '文件大小（字节）';
COMMENT ON COLUMN images.content_type IS 'MIME 类型';
