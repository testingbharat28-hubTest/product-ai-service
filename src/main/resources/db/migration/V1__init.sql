CREATE TABLE IF NOT EXISTS products (
    id BIGSERIAL PRIMARY KEY,-- Shopify product ID
    title TEXT NOT NULL,
    vendor TEXT,
    product_type VARCHAR (255),
    created_at TIMESTAMPTZ DEFAULT NULL,
    updated_at TIMESTAMPTZ DEFAULT NULL
    );
CREATE TABLE IF NOT EXISTS product_variants (
    id BIGSERIAL PRIMARY KEY,
    product_id BIGINT NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    sku VARCHAR (100) NOT NULL,
    title TEXT,
    option_1 VARCHAR (100),
    option_2 VARCHAR (100),
    available BOOLEAN,
    price NUMERIC (12, 2),
    created_at TIMESTAMPTZ DEFAULT NULL
    );
CREATE TABLE IF NOT EXISTS product_images (
    id BIGSERIAL PRIMARY KEY,
    product_id BIGINT NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    src TEXT NOT NULL,
    alt TEXT,
    position BOOLEAN,
    created_at TIMESTAMPTZ DEFAULT NULL
    );
-- helpful indexes
CREATE INDEX idx_products_title ON products (title);
CREATE INDEX idx_variants_product_id ON product_variants (product_id);
CREATE INDEX idx_images_product_id ON product_images (product_id);