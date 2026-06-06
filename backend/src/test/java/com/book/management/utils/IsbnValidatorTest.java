package com.book.management.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ISBN校验工具类测试")
class IsbnValidatorTest {

    @ParameterizedTest
    @CsvSource({
            "9787111213826, true",
            "9787115275875, true",
            "9787020049295, true",
            "0201633612, true",
            "0306406152, true",
            "9780306406157, true"
    })
    @DisplayName("校验有效ISBN - 成功场景")
    void testValidIsbn(String isbn, boolean expected) {
        assertEquals(expected, IsbnValidator.isValidIsbn(isbn));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "12345",
            "123456789",
            "12345678901",
            "123456789012",
            "12345678901234",
            "abcdefghij",
            "978711121382X",
            "020163361X"
    })
    @DisplayName("校验无效ISBN - 异常场景")
    void testInvalidIsbn(String isbn) {
        assertFalse(IsbnValidator.isValidIsbn(isbn));
    }

    @ParameterizedTest
    @CsvSource({
            "'978-7-111-21382-6', true",
            "'978 7 111 21382 6', true",
            "'0-201-63361-2', true"
    })
    @DisplayName("校验带分隔符的ISBN - 边界场景")
    void testIsbnWithSeparators(String isbn, boolean expected) {
        assertEquals(expected, IsbnValidator.isValidIsbn(isbn));
    }

    @Test
    @DisplayName("校验ISBN10末尾为X的情况 - 边界场景")
    void testIsbn10WithX() {
        assertTrue(IsbnValidator.isValidIsbn("0201633612"));
        assertTrue(IsbnValidator.isValidIsbn("007462542X"));
        assertTrue(IsbnValidator.isValidIsbn("007462542x"));
    }

    @Test
    @DisplayName("生成随机ISBN13 - 成功场景")
    void testGenerateIsbn13() {
        String generatedIsbn = IsbnValidator.generateIsbn13();
        assertNotNull(generatedIsbn);
        assertEquals(13, generatedIsbn.length());
        assertTrue(generatedIsbn.matches("\\d{13}"));
        assertTrue(IsbnValidator.isValidIsbn(generatedIsbn));
    }

    @Test
    @DisplayName("生成条码 - 成功场景")
    void testGenerateBarcode() {
        String barcode = IsbnValidator.generateBarcode();
        assertNotNull(barcode);
        assertFalse(barcode.isEmpty());
        assertTrue(barcode.matches("\\d+"));
    }

    @Test
    @DisplayName("多次生成ISBN13不重复 - 边界场景")
    void testGenerateIsbn13NotDuplicate() {
        String isbn1 = IsbnValidator.generateIsbn13();
        String isbn2 = IsbnValidator.generateIsbn13();
        assertNotEquals(isbn1, isbn2);
    }

    @Test
    @DisplayName("多次生成条码不重复 - 边界场景")
    void testGenerateBarcodeNotDuplicate() {
        String barcode1 = IsbnValidator.generateBarcode();
        String barcode2 = IsbnValidator.generateBarcode();
        assertNotEquals(barcode1, barcode2);
    }
}
