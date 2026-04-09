-- AI runtime configuration keys stored in app_config
INSERT INTO app_config (key, value, description)
VALUES
    ('ai_default_provider', 'qwen', 'Default provider for AI chat'),
    ('ai_default_model', 'qwen-plus-latest', 'Default model for AI chat'),
    ('ai_default_temperature', '0.2', 'Default temperature for AI chat'),
    (
        'ai_system_prompt',
        '你是物业管理系统的 AI 助手，请使用中文回答。你可以回答物业缴费、报修、公告相关问题。优先调用工具获取真实数据，不要编造不存在的信息。今天日期是 {{today}}。',
        'System prompt for AI chat'
    ),
    (
        'ai_quick_tips',
        '["这个月物业费怎么交？","报修提交后多久会处理？","帮我总结最近公告重点"]',
        'User-side quick message tips for AI chat'
    )
ON CONFLICT (key) DO NOTHING;
