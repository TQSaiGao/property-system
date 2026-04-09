-- Create buildings table (小区楼栋管理)
CREATE TABLE buildings (
    id BIGSERIAL PRIMARY KEY,
    community_name VARCHAR(100) NOT NULL,
    building_no VARCHAR(20) NOT NULL,
    floors INT NOT NULL DEFAULT 1,
    units_per_floor INT NOT NULL DEFAULT 1,
    description TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX idx_buildings_community_no ON buildings(community_name, building_no);
CREATE INDEX idx_buildings_community_name ON buildings(community_name);

CREATE TRIGGER update_buildings_updated_at
    BEFORE UPDATE ON buildings
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE buildings IS '小区楼栋信息表';
COMMENT ON COLUMN buildings.community_name IS '小区名称';
COMMENT ON COLUMN buildings.building_no IS '楼栋号';
COMMENT ON COLUMN buildings.floors IS '楼层数';
COMMENT ON COLUMN buildings.units_per_floor IS '每层户数';
COMMENT ON COLUMN buildings.description IS '备注描述';
