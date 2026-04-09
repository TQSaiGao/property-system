-- Create fees table (收费管理)
CREATE TABLE fees (
    id BIGSERIAL PRIMARY KEY,
    owner_id BIGINT REFERENCES owners(id) ON DELETE SET NULL,
    fee_type VARCHAR(50) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'UNPAID',
    due_date DATE,
    paid_at TIMESTAMP,
    description TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT check_fee_status CHECK (status IN ('UNPAID', 'PAID', 'OVERDUE', 'CANCELLED'))
);

CREATE INDEX idx_fees_owner_id ON fees(owner_id);
CREATE INDEX idx_fees_status ON fees(status);
CREATE INDEX idx_fees_due_date ON fees(due_date);
CREATE INDEX idx_fees_fee_type ON fees(fee_type);

CREATE TRIGGER update_fees_updated_at
    BEFORE UPDATE ON fees
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE fees IS '收费记录表';
COMMENT ON COLUMN fees.owner_id IS '业主ID';
COMMENT ON COLUMN fees.fee_type IS '收费类型(物业费/停车费/水费/电费/其他)';
COMMENT ON COLUMN fees.amount IS '收费金额';
COMMENT ON COLUMN fees.status IS '状态(UNPAID/PAID/OVERDUE/CANCELLED)';
COMMENT ON COLUMN fees.due_date IS '截止日期';
COMMENT ON COLUMN fees.paid_at IS '缴费时间';
COMMENT ON COLUMN fees.description IS '备注';
