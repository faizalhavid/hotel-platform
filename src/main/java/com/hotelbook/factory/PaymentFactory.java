package com.hotelbook.factory;

public class PaymentFactory {

    public static String createPaymentMethod(String type) {
        switch (type.toLowerCase()) {
            case "credit_card":
                return processWithCreditCard();
            case "bank_transfer":
                return processWithBankTransfer();
            case "ewallet":
                return processWithEWallet();
            default:
                return processWithDefault();
        }
    }

    private static String processWithCreditCard() {
        System.out.println("[PaymentFactory] Processing payment with Credit Card");
        return "credit_card";
    }

    private static String processWithBankTransfer() {
        System.out.println("[PaymentFactory] Processing payment with Bank Transfer");
        return "bank_transfer";
    }

    private static String processWithEWallet() {
        System.out.println("[PaymentFactory] Processing payment with E-Wallet");
        return "ewallet";
    }

    private static String processWithDefault() {
        System.out.println("[PaymentFactory] Processing payment with default method");
        return "credit_card";
    }
}
