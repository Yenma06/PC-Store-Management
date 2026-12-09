-- PC Store Management | SQL Server 2019+ (T-SQL)
-- Schema chuyển từ bản MySQL sang cú pháp Microsoft SQL Server.
-- CANH BAO: Script se XOA database pc_store_management neu da ton tai.
-- Chi chay tren database thu nghiem hoac sau khi da sao luu du lieu.

USE master;
GO

IF DB_ID(N'pc_store_management') IS NOT NULL
BEGIN
    ALTER DATABASE pc_store_management SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE pc_store_management;
END;
GO

CREATE DATABASE pc_store_management;
GO
USE pc_store_management;
GO

CREATE TABLE stores (
  store_id BIGINT IDENTITY(1,1) PRIMARY KEY,
  store_code NVARCHAR(20) NOT NULL UNIQUE,
  store_name NVARCHAR(120) NOT NULL,
  address NVARCHAR(255),
  phone NVARCHAR(30),
  is_active BIT NOT NULL DEFAULT (1)
)
GO

CREATE TABLE employees (
  employee_id BIGINT IDENTITY(1,1) PRIMARY KEY,
  employee_code NVARCHAR(20) NOT NULL UNIQUE,
  full_name NVARCHAR(150) NOT NULL,
  username NVARCHAR(60) NOT NULL UNIQUE,
  password_hash NVARCHAR(255) NULL,
  email NVARCHAR(150),
  phone NVARCHAR(30),
  [role] NVARCHAR(20) NOT NULL DEFAULT N'SALES' CHECK ([role] IN (N'ADMIN',N'SALES',N'WAREHOUSE',N'AFTERSALES')),
  store_id BIGINT NULL,
  status NVARCHAR(20) NOT NULL DEFAULT N'ACTIVE' CHECK (status IN (N'ACTIVE',N'LOCKED')),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_employee_store FOREIGN KEY (store_id) REFERENCES stores(store_id)
)
GO

CREATE TABLE customers (
  customer_id BIGINT IDENTITY(1,1) PRIMARY KEY,
  customer_code NVARCHAR(20) NOT NULL UNIQUE,
  customer_type NVARCHAR(20) NOT NULL DEFAULT N'INDIVIDUAL' CHECK (customer_type IN (N'INDIVIDUAL',N'BUSINESS')),
  display_name NVARCHAR(180) NOT NULL,
  phone NVARCHAR(30),
  email NVARCHAR(150),
  address NVARCHAR(255),
  tax_code NVARCHAR(40),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
)
GO

CREATE TABLE categories (
  category_id BIGINT IDENTITY(1,1) PRIMARY KEY,
  category_name NVARCHAR(80) NOT NULL UNIQUE,
  is_active BIT NOT NULL DEFAULT (1)
)
GO

CREATE TABLE brands (
  brand_id BIGINT IDENTITY(1,1) PRIMARY KEY,
  brand_name NVARCHAR(100) NOT NULL UNIQUE,
  is_active BIT NOT NULL DEFAULT (1)
)
GO

CREATE TABLE products (
  product_id BIGINT IDENTITY(1,1) PRIMARY KEY,
  sku NVARCHAR(50) NOT NULL UNIQUE,
  product_name NVARCHAR(220) NOT NULL,
  category_id BIGINT NOT NULL,
  brand_id BIGINT NOT NULL,
  unit_name NVARCHAR(30) NOT NULL DEFAULT N'Chiếc',
  cost_price DECIMAL(15,0) NOT NULL DEFAULT 0,
  sale_price DECIMAL(15,0) NOT NULL,
  warranty_months INT NOT NULL DEFAULT 12,
  image_path NVARCHAR(500),
  description NVARCHAR(MAX),
  technical_specs NVARCHAR(MAX),
  status NVARCHAR(20) NOT NULL DEFAULT N'SELLING' CHECK (status IN (N'SELLING',N'STOPPED')),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES categories(category_id),
  CONSTRAINT fk_product_brand FOREIGN KEY (brand_id) REFERENCES brands(brand_id),
  CONSTRAINT chk_product_prices CHECK (cost_price >= 0 AND sale_price >= cost_price),
  CONSTRAINT chk_product_warranty CHECK (warranty_months >= 0)
)
GO

CREATE TABLE inventory (
  inventory_id BIGINT IDENTITY(1,1) PRIMARY KEY,
  store_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  quantity INT NOT NULL DEFAULT 0,
  warning_threshold INT NOT NULL DEFAULT 0,
  updated_at DATETIME NOT NULL DEFAULT (SYSDATETIME()),
  CONSTRAINT uq_inventory_store_product UNIQUE (store_id, product_id),
  CONSTRAINT fk_inventory_store FOREIGN KEY (store_id) REFERENCES stores(store_id),
  CONSTRAINT fk_inventory_product FOREIGN KEY (product_id) REFERENCES products(product_id),
  CONSTRAINT chk_inventory_quantity CHECK (quantity >= 0 AND warning_threshold >= 0)
)
GO

CREATE TABLE suppliers (
  supplier_id BIGINT IDENTITY(1,1) PRIMARY KEY,
  supplier_code NVARCHAR(20) NOT NULL UNIQUE,
  supplier_name NVARCHAR(180) NOT NULL,
  phone NVARCHAR(30),
  email NVARCHAR(150),
  address NVARCHAR(255),
  status NVARCHAR(20) NOT NULL DEFAULT N'ACTIVE' CHECK (status IN (N'ACTIVE',N'INACTIVE'))
)
GO

CREATE TABLE purchase_receipts (
  receipt_id BIGINT IDENTITY(1,1) PRIMARY KEY,
  receipt_code NVARCHAR(30) NOT NULL UNIQUE,
  supplier_id BIGINT NOT NULL,
  store_id BIGINT NOT NULL,
  employee_id BIGINT NOT NULL,
  receipt_date DATE NOT NULL,
  status NVARCHAR(20) NOT NULL DEFAULT N'DRAFT' CHECK (status IN (N'DRAFT',N'CONFIRMED',N'CANCELLED')),
  note NVARCHAR(MAX),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_receipt_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id),
  CONSTRAINT fk_receipt_store FOREIGN KEY (store_id) REFERENCES stores(store_id),
  CONSTRAINT fk_receipt_employee FOREIGN KEY (employee_id) REFERENCES employees(employee_id)
)
GO

CREATE TABLE purchase_receipt_items (
  receipt_item_id BIGINT IDENTITY(1,1) PRIMARY KEY,
  receipt_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  quantity INT NOT NULL,
  unit_cost DECIMAL(15,0) NOT NULL,
  CONSTRAINT fk_pr_item_receipt FOREIGN KEY (receipt_id) REFERENCES purchase_receipts(receipt_id),
  CONSTRAINT fk_pr_item_product FOREIGN KEY (product_id) REFERENCES products(product_id),
  CONSTRAINT chk_pr_item CHECK (quantity > 0 AND unit_cost >= 0)
)
GO

CREATE TABLE promotions (
  promotion_id BIGINT IDENTITY(1,1) PRIMARY KEY,
  promotion_code NVARCHAR(40) NULL,
  promotion_name NVARCHAR(180) NOT NULL,
  discount_type NVARCHAR(20) NOT NULL CHECK (discount_type IN (N'PERCENT',N'FIXED')),
  discount_value DECIMAL(15,2) NOT NULL,
  minimum_order_value DECIMAL(15,0) NOT NULL DEFAULT 0,
  maximum_discount DECIMAL(15,0) NULL,
  start_at DATETIME NOT NULL,
  end_at DATETIME NOT NULL,
  note NVARCHAR(MAX),
  status NVARCHAR(20) NOT NULL DEFAULT N'ACTIVE' CHECK (status IN (N'ACTIVE',N'INACTIVE')),
  CONSTRAINT chk_promotion_value CHECK (discount_value > 0),
  CONSTRAINT chk_promotion_dates CHECK (end_at >= start_at),
  CONSTRAINT chk_promotion_limits CHECK (
    minimum_order_value >= 0
    AND (maximum_discount IS NULL OR maximum_discount >= 0)
    AND (discount_type <> 'PERCENT' OR discount_value <= 100)
  )
)
GO

CREATE TABLE sales_orders (
  order_id BIGINT IDENTITY(1,1) PRIMARY KEY,
  order_code NVARCHAR(30) NOT NULL UNIQUE,
  customer_id BIGINT NULL,
  employee_id BIGINT NOT NULL,
  store_id BIGINT NOT NULL,
  order_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  subtotal DECIMAL(15,0) NOT NULL DEFAULT 0,
  discount_amount DECIMAL(15,0) NOT NULL DEFAULT 0,
  total_amount DECIMAL(15,0) NOT NULL DEFAULT 0,
  payment_method NVARCHAR(20) NULL CHECK (payment_method IS NULL OR payment_method IN (N'CASH',N'TRANSFER')),
  payment_status NVARCHAR(20) NOT NULL DEFAULT N'UNPAID' CHECK (payment_status IN (N'UNPAID',N'PAID',N'REFUNDED')),
  order_status NVARCHAR(20) NOT NULL DEFAULT N'PENDING' CHECK (order_status IN (N'PENDING',N'DELIVERING',N'COMPLETED',N'CANCELLED')),
  promotion_id BIGINT NULL,
  CONSTRAINT fk_order_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
  CONSTRAINT fk_order_employee FOREIGN KEY (employee_id) REFERENCES employees(employee_id),
  CONSTRAINT fk_order_store FOREIGN KEY (store_id) REFERENCES stores(store_id),
  CONSTRAINT fk_order_promotion FOREIGN KEY (promotion_id) REFERENCES promotions(promotion_id),
  CONSTRAINT chk_sales_order_amounts CHECK (
    subtotal >= 0
    AND discount_amount >= 0
    AND total_amount >= 0
    AND discount_amount <= subtotal
  )
)
GO

CREATE TABLE sales_order_items (
  order_item_id BIGINT IDENTITY(1,1) PRIMARY KEY,
  order_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  quantity INT NOT NULL,
  unit_price DECIMAL(15,0) NOT NULL,
  line_total DECIMAL(15,0) NOT NULL,
  CONSTRAINT fk_order_item_order FOREIGN KEY (order_id) REFERENCES sales_orders(order_id),
  CONSTRAINT fk_order_item_product FOREIGN KEY (product_id) REFERENCES products(product_id),
  CONSTRAINT chk_order_item CHECK (
    quantity > 0
    AND unit_price >= 0
    AND line_total >= 0
    AND line_total = quantity * unit_price
  )
)
GO

CREATE TABLE pc_builds (
  build_id BIGINT IDENTITY(1,1) PRIMARY KEY,
  build_name NVARCHAR(150) NOT NULL,
  customer_id BIGINT NULL,
  employee_id BIGINT NOT NULL,
  use_case NVARCHAR(20) NOT NULL CHECK (use_case IN (N'GAMING',N'OFFICE',N'GRAPHICS',N'AI')),
  budget DECIMAL(15,0) NULL,
  total_amount DECIMAL(15,0) NOT NULL DEFAULT 0,
  compatibility_note NVARCHAR(MAX),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_build_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
  CONSTRAINT fk_build_employee FOREIGN KEY (employee_id) REFERENCES employees(employee_id),
  CONSTRAINT chk_pc_build_amounts CHECK (
    total_amount >= 0
    AND (budget IS NULL OR budget >= 0)
  )
)
GO

CREATE TABLE pc_build_items (
  build_item_id BIGINT IDENTITY(1,1) PRIMARY KEY,
  build_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  component_type NVARCHAR(20) NOT NULL CHECK (component_type IN (N'CPU',N'MAINBOARD',N'RAM',N'SSD',N'VGA',N'PSU',N'CASE',N'MONITOR',N'OTHER')),
  quantity INT NOT NULL DEFAULT 1,
  CONSTRAINT fk_build_item_build FOREIGN KEY (build_id) REFERENCES pc_builds(build_id),
  CONSTRAINT fk_build_item_product FOREIGN KEY (product_id) REFERENCES products(product_id),
  CONSTRAINT chk_build_item_quantity CHECK (quantity > 0)
)
GO

CREATE TABLE warranty_cards (
  warranty_id BIGINT IDENTITY(1,1) PRIMARY KEY,
  warranty_code NVARCHAR(30) NOT NULL UNIQUE,
  order_item_id BIGINT NOT NULL,
  serial_number NVARCHAR(100),
  start_date DATE NOT NULL,
  end_date DATE NOT NULL,
  status NVARCHAR(20) NOT NULL DEFAULT N'ACTIVE' CHECK (status IN (N'ACTIVE',N'REPAIRING',N'EXPIRED',N'CLOSED')),
  note NVARCHAR(MAX),
  CONSTRAINT fk_warranty_order_item FOREIGN KEY (order_item_id) REFERENCES sales_order_items(order_item_id),
  CONSTRAINT chk_warranty_dates CHECK (end_date >= start_date)
)
GO

CREATE TABLE return_requests (
  return_id BIGINT IDENTITY(1,1) PRIMARY KEY,
  return_code NVARCHAR(30) NOT NULL UNIQUE,
  order_id BIGINT NOT NULL,
  customer_id BIGINT NULL,
  request_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  reason NVARCHAR(MAX) NOT NULL,
  status NVARCHAR(20) NOT NULL DEFAULT N'PENDING' CHECK (status IN (N'PENDING',N'RECEIVED',N'APPROVED',N'REJECTED',N'COMPLETED')),
  note NVARCHAR(MAX),
  CONSTRAINT fk_return_order FOREIGN KEY (order_id) REFERENCES sales_orders(order_id),
  CONSTRAINT fk_return_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
)
GO

CREATE UNIQUE INDEX UX_promotions_promotion_code
ON promotions(promotion_code)
WHERE promotion_code IS NOT NULL;
GO

-- SQL Server khong co ON UPDATE CURRENT_TIMESTAMP nhu MySQL.
-- Trigger nay cap nhat updated_at moi khi inventory duoc UPDATE.
CREATE OR ALTER TRIGGER TR_inventory_updated_at
ON inventory
AFTER UPDATE
AS
BEGIN
    SET NOCOUNT ON;
    IF TRIGGER_NESTLEVEL() > 1 RETURN;

    UPDATE inv
    SET updated_at = SYSDATETIME()
    FROM inventory AS inv
    INNER JOIN inserted AS i ON i.inventory_id = inv.inventory_id;
END;
GO

-- Kiểm tra nhanh sau khi chạy script:
-- SELECT name FROM sys.tables ORDER BY name;
-- SELECT COUNT(*) AS total_tables FROM sys.tables;
