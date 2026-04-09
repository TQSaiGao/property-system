-- Create vehicles table (车辆管理)
CREATE TABLE vehicles (
    id          BIGSERIAL PRIMARY KEY,
    owner_id    BIGINT NOT NULL REFERENCES owners(id) ON DELETE CASCADE,
    plate_no    VARCHAR(20) NOT NULL UNIQUE,
    brand       VARCHAR(50),
    color       VARCHAR(20),
    parking_no  VARCHAR(20),
    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_vehicles_owner_id ON vehicles(owner_id);
CREATE INDEX idx_vehicles_plate_no ON vehicles(plate_no);

CREATE TRIGGER update_vehicles_updated_at
    BEFORE UPDATE ON vehicles
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE vehicles IS '车辆信息表';
COMMENT ON COLUMN vehicles.owner_id IS '所属业主ID';
COMMENT ON COLUMN vehicles.plate_no IS '车牌号';
COMMENT ON COLUMN vehicles.brand IS '品牌';
COMMENT ON COLUMN vehicles.color IS '颜色';
COMMENT ON COLUMN vehicles.parking_no IS '停车位编号';
