CREATE TABLE inventory (
                           sku        VARCHAR(50) PRIMARY KEY,
                           available  INTEGER     NOT NULL,
                           reserved   INTEGER     NOT NULL DEFAULT 0,
                           updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
                           CONSTRAINT ck_inventory_available_non_negative CHECK (available >= 0),
                           CONSTRAINT ck_inventory_reserved_non_negative  CHECK (reserved >= 0)
);

-- Starting stock (one row per catalog SKU)
INSERT INTO inventory (sku, available) VALUES
                                           ('RF-BED-001', 50),
                                           ('RF-BED-002', 30),
                                           ('RF-BTH-001', 100),
                                           ('RF-HOM-001', 20);