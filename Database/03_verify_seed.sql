USE pc_store_management;
GO

PRINT N'Checking PC STORE base seed and customer storefront migration...';
GO

SELECT COUNT(*) AS total_user_tables FROM sys.tables WHERE is_ms_shipped = 0;

SELECT N'categories' AS table_name, COUNT(*) AS total_rows FROM dbo.categories
UNION ALL SELECT N'brands', COUNT(*) FROM dbo.brands
UNION ALL SELECT N'products', COUNT(*) FROM dbo.products
UNION ALL SELECT N'stores', COUNT(*) FROM dbo.stores
UNION ALL SELECT N'employees', COUNT(*) FROM dbo.employees
UNION ALL SELECT N'customers', COUNT(*) FROM dbo.customers
UNION ALL SELECT N'suppliers', COUNT(*) FROM dbo.suppliers
UNION ALL SELECT N'inventory', COUNT(*) FROM dbo.inventory
UNION ALL SELECT N'promotions', COUNT(*) FROM dbo.promotions
UNION ALL SELECT N'purchase_receipts', COUNT(*) FROM dbo.purchase_receipts
UNION ALL SELECT N'purchase_receipt_items', COUNT(*) FROM dbo.purchase_receipt_items
UNION ALL SELECT N'sales_orders', COUNT(*) FROM dbo.sales_orders
UNION ALL SELECT N'sales_order_items', COUNT(*) FROM dbo.sales_order_items
UNION ALL SELECT N'pc_builds', COUNT(*) FROM dbo.pc_builds
UNION ALL SELECT N'pc_build_items', COUNT(*) FROM dbo.pc_build_items
UNION ALL SELECT N'warranty_cards', COUNT(*) FROM dbo.warranty_cards
UNION ALL SELECT N'return_requests', COUNT(*) FROM dbo.return_requests
ORDER BY table_name;
GO

IF OBJECT_ID(N'dbo.customer_accounts', N'U') IS NULL
    THROW 51001, 'Missing dbo.customer_accounts. Run Database/02_customer_storefront_migration.sql.', 1;
IF COL_LENGTH(N'dbo.sales_orders', N'order_channel') IS NULL
    THROW 51002, 'Missing sales_orders.order_channel. Run storefront migration 02.', 1;
IF COL_LENGTH(N'dbo.sales_orders', N'recipient_name') IS NULL
    THROW 51003, 'Missing sales_orders recipient columns. Run storefront migration 02.', 1;
IF COL_LENGTH(N'dbo.sales_orders', N'recipient_phone') IS NULL
    THROW 51004, 'Missing sales_orders.recipient_phone. Run storefront migration 02.', 1;
IF COL_LENGTH(N'dbo.sales_orders', N'shipping_address') IS NULL
    THROW 51005, 'Missing sales_orders.shipping_address. Run storefront migration 02.', 1;

IF NOT EXISTS (
    SELECT 1 FROM sys.columns
    WHERE object_id=OBJECT_ID(N'dbo.sales_orders') AND name=N'employee_id' AND is_nullable=1
)
    THROW 51006, 'sales_orders.employee_id must allow NULL for CUSTOMER channel orders.', 1;

IF NOT EXISTS (
    SELECT 1 FROM sys.columns
    WHERE object_id=OBJECT_ID(N'dbo.pc_builds') AND name=N'employee_id' AND is_nullable=1
)
    THROW 51007, 'pc_builds.employee_id must allow NULL for customer-owned builds.', 1;

IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name=N'CK_sales_orders_channel_actor')
    THROW 51008, 'Missing CK_sales_orders_channel_actor constraint.', 1;
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name=N'CK_sales_orders_storefront_recipient')
    THROW 51009, 'Missing CK_sales_orders_storefront_recipient constraint.', 1;
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name=N'CK_pc_builds_owner')
    THROW 51010, 'Missing CK_pc_builds_owner constraint.', 1;

SELECT N'customer_accounts' AS table_name, COUNT(*) AS total_rows FROM dbo.customer_accounts;
SELECT order_channel, COUNT(*) AS total_orders FROM dbo.sales_orders GROUP BY order_channel;
SELECT
    c.name AS column_name,
    c.is_nullable
FROM sys.columns c
WHERE c.object_id=OBJECT_ID(N'dbo.sales_orders') AND c.name=N'employee_id'
UNION ALL
SELECT c.name, c.is_nullable
FROM sys.columns c
WHERE c.object_id=OBJECT_ID(N'dbo.pc_builds') AND c.name=N'employee_id';
GO

PRINT N'Base seed and customer storefront migration checks passed.';
GO
