CREATE TABLE IF NOT EXISTS driver (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    license_number VARCHAR(50) NOT NULL UNIQUE,
    active BOOLEAN NOT NULL
);

CREATE TABLE IF NOT EXISTS orders (
    id UUID PRIMARY KEY,
    origin VARCHAR(100) NOT NULL,
    status VARCHAR(255) NOT NULL,
    destination VARCHAR(100) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT ck_orders_status CHECK (status IN ('CREATED','IN_TRANSIT','DELIVERED','CANCELLED'))
);

CREATE TABLE IF NOT EXISTS order_assignments (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL UNIQUE REFERENCES orders(id),
    driver_id UUID NOT NULL,
    pdf_file_name VARCHAR(255),
    pdf_data BYTEA,
    image_file_name VARCHAR(255),
    image_data BYTEA,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT ck_order_assignment_pdf_pair CHECK ((pdf_file_name IS NULL) = (pdf_data IS NULL)),
    CONSTRAINT ck_order_assignment_image_pair CHECK ((image_file_name IS NULL) = (image_data IS NULL))
);
CREATE INDEX IF NOT EXISTS ix_order_assignments_driver_id ON order_assignments(driver_id);
