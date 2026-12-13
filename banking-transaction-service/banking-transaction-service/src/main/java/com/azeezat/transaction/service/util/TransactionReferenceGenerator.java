package com.azeezat.transaction.service.util;

import java.util.UUID;

public class TransactionReferenceGenerator {

    public static String generate() {
        return "TRX-" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 16)
                .toUpperCase();
    }
}