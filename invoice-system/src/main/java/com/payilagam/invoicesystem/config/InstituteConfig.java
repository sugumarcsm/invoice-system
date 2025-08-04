package com.payilagam.invoicesystem.config;

/**
 * This class stores all the static configuration related to the institute.
 * Useful for PDF generation and reusable in other modules.
 */
public class InstituteConfig {

    // Institute Name
    public static final String INSTITUTE_NAME = "Payilagam Institute";

    // Institute Address Line
    public static final String ADDRESS_LINE = "No: 7, 1st Main Rd, BHEL Shakthi Nagar, Vijaya Nagar, Velachery, Chennai, Tamil Nadu 600042";

    // Contact Phone Number
    public static final String PHONE = "+91 936027 6265";

    // Email Address
    public static final String EMAIL = "rsugu2004@gmail.com";

    // Path to the logo image file (ensure this file exists in src/main/resources/)
    public static final String LOGO_PATH = "src/main/resources/signature/payilagam.png";

    // GST Rate (e.g., 18% => 0.18)
    public static final double GST_RATE = 0.18;

    // GST Number
    public static final String GST_NUMBER = "33ABCDE1234F1Z5";

    // PAN Number
    public static final String PAN = "ABCDE1234F";
    
 // Path to the signature image file (make sure it's in src/main/resources/)
    public static final String SIGNATURE_PATH = "signature/muthuramalingam.png";





    // Prevent instantiation
    private InstituteConfig() {
        // No instances allowed
    }
}