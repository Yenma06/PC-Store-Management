-- Customer storefront extension for SQL Server 2019+
-- Run AFTER base schema and seed. Does NOT drop the database.
-- The employee_id nullability changes below run only once; later runs leave
-- already-nullable columns and their check constraints untouched.
USE pc_store_management;
GO

IF OBJECT_ID(N'dbo.customer_accounts', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.customer_accounts (
        customer_account_id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
        customer_id BIGINT NOT NULL UNIQUE,
        username NVARCHAR(60) NOT NULL UNIQUE,
        password_hash NVARCHAR(255) NOT NULL,
        status NVARCHAR(20) NOT NULL CONSTRAINT DF_customer_accounts_status DEFAULT N'ACTIVE',
        created_at DATETIME NOT NULL CONSTRAINT DF_customer_accounts_created DEFAULT CURRENT_TIMESTAMP,
        last_login_at DATETIME NULL,
        CONSTRAINT CK_customer_accounts_status CHECK (status IN (N'ACTIVE', N'LOCKED')),
        CONSTRAINT FK_customer_accounts_customer FOREIGN KEY (customer_id) REFERENCES dbo.customers(customer_id)
    );
END;
GO

IF COL_LENGTH(N'dbo.sales_orders', N'order_channel') IS NULL
    ALTER TABLE dbo.sales_orders ADD order_channel NVARCHAR(20) NOT NULL
        CONSTRAINT DF_sales_orders_order_channel DEFAULT N'STORE';
GO
IF COL_LENGTH(N'dbo.sales_orders', N'recipient_name') IS NULL
    ALTER TABLE dbo.sales_orders ADD recipient_name NVARCHAR(150) NULL;
GO
IF COL_LENGTH(N'dbo.sales_orders', N'recipient_phone') IS NULL
    ALTER TABLE dbo.sales_orders ADD recipient_phone NVARCHAR(30) NULL;
GO
IF COL_LENGTH(N'dbo.sales_orders', N'shipping_address') IS NULL
    ALTER TABLE dbo.sales_orders ADD shipping_address NVARCHAR(500) NULL;
GO
IF COL_LENGTH(N'dbo.sales_orders', N'customer_note') IS NULL
    ALTER TABLE dbo.sales_orders ADD customer_note NVARCHAR(MAX) NULL;
GO

-- A store/POS order requires an employee; a customer order does not.
IF EXISTS (
    SELECT 1 FROM sys.columns
    WHERE object_id=OBJECT_ID(N'dbo.sales_orders') AND name=N'employee_id' AND is_nullable=0
)
BEGIN
    IF OBJECT_ID(N'dbo.fk_order_employee', N'F') IS NOT NULL
        ALTER TABLE dbo.sales_orders DROP CONSTRAINT fk_order_employee;
    ALTER TABLE dbo.sales_orders ALTER COLUMN employee_id BIGINT NULL;
    ALTER TABLE dbo.sales_orders WITH CHECK
        ADD CONSTRAINT fk_order_employee FOREIGN KEY (employee_id) REFERENCES dbo.employees(employee_id);
END;
GO

IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name=N'CK_sales_orders_channel_actor')
BEGIN
    ALTER TABLE dbo.sales_orders WITH CHECK ADD CONSTRAINT CK_sales_orders_channel_actor CHECK (
      (order_channel=N'STORE' AND employee_id IS NOT NULL)
      OR (order_channel=N'CUSTOMER' AND customer_id IS NOT NULL AND employee_id IS NULL)
    );
END;
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name=N'CK_sales_orders_storefront_recipient')
BEGIN
    ALTER TABLE dbo.sales_orders WITH CHECK ADD CONSTRAINT CK_sales_orders_storefront_recipient CHECK (
      order_channel<>N'CUSTOMER' OR (
        recipient_name IS NOT NULL AND LTRIM(RTRIM(recipient_name))<>N''
        AND recipient_phone IS NOT NULL AND LTRIM(RTRIM(recipient_phone))<>N''
        AND shipping_address IS NOT NULL AND LTRIM(RTRIM(shipping_address))<>N''
      )
    );
END;
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name=N'CK_sales_orders_order_channel')
BEGIN
    ALTER TABLE dbo.sales_orders WITH CHECK ADD CONSTRAINT CK_sales_orders_order_channel
      CHECK (order_channel IN (N'STORE',N'CUSTOMER'));
END;
GO

-- A customer may save a PC build without an employee creator.
IF EXISTS (
    SELECT 1 FROM sys.columns
    WHERE object_id=OBJECT_ID(N'dbo.pc_builds') AND name=N'employee_id' AND is_nullable=0
)
BEGIN
    IF OBJECT_ID(N'dbo.fk_build_employee', N'F') IS NOT NULL
        ALTER TABLE dbo.pc_builds DROP CONSTRAINT fk_build_employee;
    ALTER TABLE dbo.pc_builds ALTER COLUMN employee_id BIGINT NULL;
    ALTER TABLE dbo.pc_builds WITH CHECK
        ADD CONSTRAINT fk_build_employee FOREIGN KEY (employee_id) REFERENCES dbo.employees(employee_id);
END;
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name=N'CK_pc_builds_owner')
BEGIN
    ALTER TABLE dbo.pc_builds WITH CHECK ADD CONSTRAINT CK_pc_builds_owner
      CHECK (employee_id IS NOT NULL OR customer_id IS NOT NULL);
END;
GO

PRINT N'Customer storefront migration completed.';
GO