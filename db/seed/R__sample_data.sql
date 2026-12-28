-- Dữ liệu mẫu CHỈ cho dev (giá minh hoạ). Chạy lại được nhiều lần.
INSERT INTO brands (name) VALUES ('ASUS'), ('MSI'), ('Gigabyte') ON CONFLICT (name) DO NOTHING;

INSERT INTO gpu_chips (vendor_id, model, architecture)
SELECT v.id, c.model, c.arch
FROM (VALUES ('NVIDIA','RTX 5080','Blackwell'), ('NVIDIA','RTX 5070','Blackwell'),
             ('AMD','RX 9070 XT','RDNA 4')) AS c(vendor, model, arch)
JOIN chip_vendors v ON v.name = c.vendor
ON CONFLICT (vendor_id, model) DO NOTHING;

INSERT INTO products (sku, name, price, chip_id, brand_id, warranty_months)
SELECT p.sku, p.name, p.price, c.id, b.id, 36
FROM (VALUES ('NV-5080','GeForce RTX 5080', 32990000, 'RTX 5080', 'ASUS'),
             ('NV-5070','GeForce RTX 5070', 17490000, 'RTX 5070', 'MSI'),
             ('AMD-9070XT','Radeon RX 9070 XT', 18990000, 'RX 9070 XT', 'Gigabyte')) AS p(sku, name, price, chip, brand)
JOIN gpu_chips c ON c.model = p.chip
JOIN brands b ON b.name = p.brand
ON CONFLICT (sku) DO NOTHING;

INSERT INTO gpu_specs (product_id, vram_gb, memory_type, bus_width_bit, tdp_w, psu_min_w, length_mm, slot_width)
SELECT p.id, s.vram, s.mem, s.bus, s.tdp, s.psu, s.len, s.slot
FROM (VALUES ('NV-5080',16,'GDDR7',256,360,850,304,2.5),
             ('NV-5070',12,'GDDR7',192,250,650,242,2.0),
             ('AMD-9070XT',16,'GDDR6',256,304,750,288,2.5)) AS s(sku, vram, mem, bus, tdp, psu, len, slot)
JOIN products p ON p.sku = s.sku
ON CONFLICT (product_id) DO NOTHING;

-- Tồn đầu kỳ đi kèm sổ kho để câu đối soát khớp
WITH added AS (
  INSERT INTO inventory (product_id, on_hand) SELECT id, 10 FROM products
  ON CONFLICT (product_id) DO NOTHING RETURNING product_id, on_hand)
INSERT INTO stock_movements (product_id, delta, reason) SELECT product_id, on_hand, 'IMPORT' FROM added;
