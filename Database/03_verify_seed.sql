USE pc_store_management;
GO

SELECT COUNT(*) AS total_tables FROM sys.tables WHERE is_ms_shipped = 0;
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
