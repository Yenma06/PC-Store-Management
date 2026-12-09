package com.pcstore.service;

/** M4 owns purchase receipt validation and confirmation. Implement creation/confirmation with one SQL transaction. */
public class PurchaseReceiptService {
    // Use dbo.purchase_receipts, dbo.purchase_receipt_items and dbo.inventory.
    // On confirmation, update receipt status and inventory quantities atomically.
}
