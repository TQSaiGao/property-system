-- Add image_url storage and AI vision processing status tracking to repairs
ALTER TABLE repairs
    ADD COLUMN image_url TEXT,
    ADD COLUMN ai_vision_status VARCHAR(20);

COMMENT ON COLUMN repairs.image_url IS '报修图片 URL';
COMMENT ON COLUMN repairs.ai_vision_status IS 'AI 视觉识别状态(PENDING/DONE/FAILED/SKIPPED)';
