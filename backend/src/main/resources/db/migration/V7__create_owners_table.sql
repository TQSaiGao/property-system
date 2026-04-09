-- Create owners table (业主信息管理)
CREATE TABLE owners (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    email VARCHAR(100),
    building_id BIGINT REFERENCES buildings(id) ON DELETE SET NULL,
    unit_no VARCHAR(20),
    id_card VARCHAR(20),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_owners_building_id ON owners(building_id);
CREATE INDEX idx_owners_phone ON owners(phone);
CREATE INDEX idx_owners_name ON owners(name);

CREATE TRIGGER update_owners_updated_at
    BEFORE UPDATE ON owners
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE owners IS '业主信息表';
COMMENT ON COLUMN owners.name IS '业主姓名';
COMMENT ON COLUMN owners.phone IS '联系电话';
COMMENT ON COLUMN owners.email IS '邮箱';
COMMENT ON COLUMN owners.building_id IS '所属楼栋ID';
COMMENT ON COLUMN owners.unit_no IS '房间号';
COMMENT ON COLUMN owners.id_card IS '身份证号';
