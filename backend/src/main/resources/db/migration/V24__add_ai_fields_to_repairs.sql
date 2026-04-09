-- AI classification fields for repairs
ALTER TABLE repairs
    ADD COLUMN ai_category VARCHAR(50),
    ADD COLUMN ai_priority_hint VARCHAR(20);

COMMENT ON COLUMN repairs.ai_category IS 'AI 自动识别的报修类别';
COMMENT ON COLUMN repairs.ai_priority_hint IS 'AI 建议的优先级（图片识别）';

-- AI repair classify config keys
INSERT INTO app_config (key, value, description)
VALUES
    (
        'ai_repair_classify_enabled',
        'true',
        'Whether to auto-classify repair requests using AI'
    ),
    (
        'ai_repair_classify_prompt',
        '根据以下报修描述，从列表中选择最匹配的一个类别：[水电维修, 门窗维修, 电梯故障, 公共设施, 其他]。只返回类别名称，不要解释。描述：{描述}',
        'Prompt template for AI repair classification, use {描述} as placeholder'
    )
ON CONFLICT (key) DO NOTHING;
