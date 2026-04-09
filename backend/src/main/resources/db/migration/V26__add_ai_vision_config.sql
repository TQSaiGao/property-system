-- Vision model config keys for repair image recognition
-- 图像识别配置项
INSERT INTO app_config (key, value, description)
VALUES
    ('ai_vision_enabled', 'true', 'Whether to auto-analyze repair images using AI vision'),
    ('ai_vision_model', 'qwen3-vl-plus', 'Qwen Vision model for repair image recognition')
ON CONFLICT (key) DO NOTHING;
