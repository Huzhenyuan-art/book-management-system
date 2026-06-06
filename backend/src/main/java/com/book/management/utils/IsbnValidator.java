package com.book.management.utils;

public class IsbnValidator {

    public static boolean isValidIsbn(String isbn) {
        if (isbn == null || isbn.isEmpty()) {
            return false;
        }
        isbn = isbn.replaceAll("-", "").replaceAll(" ", "");
        if (isbn.length() == 10) {
            return isValidIsbn10(isbn);
        } else if (isbn.length() == 13) {
            return isValidIsbn13(isbn);
        }
        return false;
    }

    private static boolean isValidIsbn10(String isbn) {
        if (!isbn.matches("\\d{9}[\\dXx]")) {
            return false;
        }
        int sum = 0;
        for (int i = 0; i < 9; i++) {
            sum += (isbn.charAt(i) - '0') * (10 - i);
        }
        char checkChar = isbn.charAt(9);
        int checkValue = (checkChar == 'X' || checkChar == 'x') ? 10 : (checkChar - '0');
        sum += checkValue;
        return sum % 11 == 0;
    }

    private static boolean isValidIsbn13(String isbn) {
        if (!isbn.matches("\\d{13}")) {
            return false;
        }
        int sum = 0;
        for (int i = 0; i < 12; i++) {
            int digit = isbn.charAt(i) - '0';
            sum += (i % 2 == 0) ? digit : digit * 3;
        }
        int checkDigit = isbn.charAt(12) - '0';
        return (10 - (sum % 10)) % 10 == checkDigit;
    }

    public static String generateIsbn13() {
        int[] prefixes = {978, 979};
        int prefix = prefixes[(int) (Math.random() * prefixes.length)];
        long base = prefix * 1000000000L + (long) (Math.random() * 1000000000L);
        String baseStr = String.valueOf(base).substring(0, 12);
        int sum = 0;
        for (int i = 0; i < 12; i++) {
            int digit = baseStr.charAt(i) - '0';
            sum += (i % 2 == 0) ? digit : digit * 3;
        }
        int checkDigit = (10 - (sum % 10)) % 10;
        return baseStr + checkDigit;
    }

    public static String generateBarcode() {
        long timestamp = System.currentTimeMillis();
        long random = (long) (Math.random() * 10000);
        return String.format("%d%04d", timestamp, random);
    }
}
