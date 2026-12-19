USE pc_store_management;
GO

PRINT N'Checking PC STORE base schema and seed...';
GO

DECLARE @table_count INT = (
    SELECT COUNT(*) FROM sys.tables WHERE is_ms_shipped = 0
);
IF @table_count <> 17
    THROW 51001, 'Expected 17 base tables in pc_store_management.', 1;

IF OBJECT_ID(N'dbo.employees', N'U') IS NULL
    THROW 51002, 'Missing dbo.employees.', 1;
IF OBJECT_ID(N'dbo.customers', N'U') IS NULL
    THROW 51003, 'Missing dbo.customers reference table.', 1;
IF OBJECT_ID(N'dbo.sales_orders', N'U') IS NULL
    THROW 51004, 'Missing dbo.sales_orders.', 1;
IF OBJECT_ID(N'dbo.pc_builds', N'U') IS NULL
    THROW 51005, 'Missing dbo.pc_builds.', 1;

IF COL_LENGTH(N'dbo.employees', N'password_hash') IS NULL
    THROW 51006, 'Missing employees.password_hash.', 1;
IF COL_LENGTH(N'dbo.sales_orders', N'customer_id') IS NULL
    THROW 51007, 'Missing sales_orders.customer_id.', 1;

IF EXISTS (
    SELECT 1 FROM sys.columns
    WHERE object_id = OBJECT_ID(N'dbo.sales_orders')
      AND name = N'employee_id'
      AND is_nullable = 1
)
    THROW 51008, 'sales_orders.employee_id must be NOT NULL for employee POS orders.', 1;

IF EXISTS (
    SELECT 1 FROM sys.columns
    WHERE object_id = OBJECT_ID(N'dbo.pc_builds')
      AND name = N'employee_id'
      AND is_nullable = 1
)
    THROW 51009, 'pc_builds.employee_id must be NOT NULL for employee-owned builds.', 1;

IF COL_LENGTH(N'dbo.sales_orders', N'order_channel') IS NOT NULL
    THROW 51010, 'Unexpected storefront column sales_orders.order_channel remains.', 1;
IF OBJECT_ID(N'dbo.customer_accounts', N'U') IS NOT NULL
    THROW 51011, 'Unexpected customer_accounts table remains.', 1;

SELECT @table_count AS total_user_tables;
SELECT N'employees' AS table_name, COUNT(*) AS total_rows FROM dbo.employees
UNION ALL SELECT N'customers', COUNT(*) FROM dbo.customers
UNION ALL SELECT N'products', COUNT(*) FROM dbo.products
UNION ALL SELECT N'sales_orders', COUNT(*) FROM dbo.sales_orders
UNION ALL SELECT N'inventory', COUNT(*) FROM dbo.inventory
ORDER BY table_name;
GO

PRINT N'PC STORE base schema checks passed.';
GO
