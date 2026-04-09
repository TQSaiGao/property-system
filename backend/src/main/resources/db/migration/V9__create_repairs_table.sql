-- Create repairs table (报修服务管理)
CREATE TABLE repairs (
    id BIGSERIAL PRIMARY KEY,
    owner_id BIGINT REFERENCES owners(id) ON DELETE SET NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    priority VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    handler_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    resolved_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT check_repair_status CHECK (status IN ('PENDING', 'IN_PROGRESS', 'RESOLVED', 'CLOSED')),
    CONSTRAINT check_repair_priority CHECK (priority IN ('LOW', 'NORMAL', 'HIGH', 'URGENT'))
);

CREATE INDEX idx_repairs_owner_id ON repairs(owner_id);
CREATE INDEX idx_repairs_status ON repairs(status);
CREATE INDEX idx_repairs_priority ON repairs(priority);
CREATE INDEX idx_repairs_handler_id ON repairs(handler_id);

CREATE TRIGGER update_repairs_updated_at
    BEFORE UPDATE ON repairs
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE repairs IS '报修服务记录表';
COMMENT ON COLUMN repairs.owner_id IS '业主ID';
COMMENT ON COLUMN repairs.title IS '报修标题';
COMMENT ON COLUMN repairs.description IS '报修详情';
COMMENT ON COLUMN repairs.status IS '状态(PENDING/IN_PROGRESS/RESOLVED/CLOSED)';
COMMENT ON COLUMN repairs.priority IS '优先级(LOW/NORMAL/HIGH/URGENT)';
COMMENT ON COLUMN repairs.handler_id IS '处理人ID';
COMMENT ON COLUMN repairs.resolved_at IS '处理完成时间';
