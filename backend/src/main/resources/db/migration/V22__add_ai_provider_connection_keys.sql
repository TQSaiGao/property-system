-- AI provider connection config in app_config
INSERT INTO app_config (key, value, description)
VALUES
    ('ai_provider_type', 'openai-compatible', 'AI provider protocol type'),
    ('ai_base_url', 'https://dashscope.aliyuncs.com/compatible-mode/v1', 'AI provider base URL'),
    ('ai_api_key', '', 'AI provider API key')
ON CONFLICT (key) DO NOTHING;
