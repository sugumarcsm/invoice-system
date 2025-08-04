package com.payilagam.invoicesystem.model;

/**
 * Enum representing the status of an Invoice.
 */
public enum InvoiceStatus {
    
	PENDING,
    PAID,             // The invoice is fully paid
    UNPAID,           // The invoice has not been paid
    PARTIALLY_PAID,   // The invoice is partially paid
    CANCELLED,        // The invoice has been cancelled
    REFUNDED          // The invoice has been refunded
;
}

