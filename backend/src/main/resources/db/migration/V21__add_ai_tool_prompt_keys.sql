-- AI tool prompt keys in app_config
INSERT INTO app_config (key, value, description)
VALUES
    ('ai_tool_get_owner_fees_desc', '根据业主手机号查询费用记录', 'Tool description: get_owner_fees'),
    ('ai_tool_submit_repair_desc', '创建新的报修工单', 'Tool description: submit_repair'),
    ('ai_tool_get_announcements_desc', '获取最新公告，支持关键字检索', 'Tool description: get_announcements')
ON CONFLICT (key) DO NOTHING;
