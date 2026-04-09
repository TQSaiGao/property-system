-- Create announcements table (公告通知管理)
CREATE TABLE announcements (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    type VARCHAR(20) NOT NULL DEFAULT 'NOTICE',
    published_at TIMESTAMP,
    expires_at TIMESTAMP,
    author_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT check_announcement_type CHECK (type IN ('NOTICE', 'URGENT', 'EVENT'))
);

CREATE INDEX idx_announcements_type ON announcements(type);
CREATE INDEX idx_announcements_published_at ON announcements(published_at);
CREATE INDEX idx_announcements_author_id ON announcements(author_id);

CREATE TRIGGER update_announcements_updated_at
    BEFORE UPDATE ON announcements
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE announcements IS '公告通知表';
COMMENT ON COLUMN announcements.title IS '公告标题';
COMMENT ON COLUMN announcements.content IS '公告内容';
COMMENT ON COLUMN announcements.type IS '类型(NOTICE/URGENT/EVENT)';
COMMENT ON COLUMN announcements.published_at IS '发布时间';
COMMENT ON COLUMN announcements.expires_at IS '过期时间';
COMMENT ON COLUMN announcements.author_id IS '发布人ID';
