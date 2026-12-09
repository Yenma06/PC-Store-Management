package com.pcstore.model;

public record Customer(long customerId, String customerCode, String customerType, String displayName,
                       String phone, String email, String address, String taxCode) { }
