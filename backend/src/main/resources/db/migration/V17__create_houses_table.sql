-- Create houses table (房屋/单元信息)
CREATE TABLE houses (
    id          BIGSERIAL PRIMARY KEY,
    building_id BIGINT NOT NULL REFERENCES buildings(id) ON DELETE CASCADE,
    floor_no    SMALLINT NOT NULL,
    house_no    VARCHAR(20) NOT NULL,
    area        NUMERIC(8,2),
    status      VARCHAR(20) NOT NULL DEFAULT 'VACANT',
    created_at  TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (building_id, floor_no, house_no)
);

CREATE INDEX idx_houses_building_id ON houses(building_id);
CREATE INDEX idx_houses_status ON houses(status);

CREATE TRIGGER update_houses_updated_at
    BEFORE UPDATE ON houses
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE houses IS '房屋信息表';
COMMENT ON COLUMN houses.building_id IS '所属楼栋ID';
COMMENT ON COLUMN houses.floor_no IS '楼层号';
COMMENT ON COLUMN houses.house_no IS '房屋编号';
COMMENT ON COLUMN houses.area IS '建筑面积（㎡）';
COMMENT ON COLUMN houses.status IS '房屋状态：VACANT/OCCUPIED/RESERVED';

-- Add house_id FK to owners
ALTER TABLE owners ADD COLUMN house_id BIGINT REFERENCES houses(id) ON DELETE SET NULL;

COMMENT ON COLUMN owners.house_id IS '关联房屋ID';

CREATE INDEX idx_owners_house_id ON owners(house_id);
