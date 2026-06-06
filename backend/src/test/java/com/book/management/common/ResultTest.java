package com.book.management.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Result通用返回类测试")
class ResultTest {

    @Test
    @DisplayName("成功无数据返回 - 成功场景")
    void testSuccessWithoutData() {
        Result<Void> result = Result.success();
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("操作成功", result.getMessage());
        assertNull(result.getData());
    }

    @Test
    @DisplayName("成功带数据返回 - 成功场景")
    void testSuccessWithData() {
        String testData = "test data";
        Result<String> result = Result.success(testData);
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("操作成功", result.getMessage());
        assertEquals(testData, result.getData());
    }

    @Test
    @DisplayName("成功带null数据返回 - 边界场景")
    void testSuccessWithNullData() {
        Result<String> result = Result.success(null);
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("操作成功", result.getMessage());
        assertNull(result.getData());
    }

    @Test
    @DisplayName("错误带消息返回 - 异常场景")
    void testErrorWithMessage() {
        String errorMsg = "操作失败";
        Result<Void> result = Result.error(errorMsg);
        assertNotNull(result);
        assertEquals(500, result.getCode());
        assertEquals(errorMsg, result.getMessage());
        assertNull(result.getData());
    }

    @Test
    @DisplayName("错误带状态码和消息返回 - 异常场景")
    void testErrorWithCodeAndMessage() {
        int errorCode = 400;
        String errorMsg = "参数错误";
        Result<Void> result = Result.error(errorCode, errorMsg);
        assertNotNull(result);
        assertEquals(errorCode, result.getCode());
        assertEquals(errorMsg, result.getMessage());
        assertNull(result.getData());
    }

    @Test
    @DisplayName("错误带null消息返回 - 边界场景")
    void testErrorWithNullMessage() {
        Result<Void> result = Result.error(null);
        assertNotNull(result);
        assertEquals(500, result.getCode());
        assertNull(result.getMessage());
        assertNull(result.getData());
    }

    @Test
    @DisplayName("空消息返回 - 边界场景")
    void testErrorWithEmptyMessage() {
        Result<Void> result = Result.error("");
        assertNotNull(result);
        assertEquals(500, result.getCode());
        assertEquals("", result.getMessage());
        assertNull(result.getData());
    }

    @Test
    @DisplayName("无参构造函数 - 边界场景")
    void testNoArgsConstructor() {
        Result<String> result = new Result<>();
        assertNotNull(result);
        assertNull(result.getCode());
        assertNull(result.getMessage());
        assertNull(result.getData());
    }

    @Test
    @DisplayName("全参构造函数 - 成功场景")
    void testAllArgsConstructor() {
        Integer code = 201;
        String message = "创建成功";
        String data = "created";
        Result<String> result = new Result<>(code, message, data);
        assertNotNull(result);
        assertEquals(code, result.getCode());
        assertEquals(message, result.getMessage());
        assertEquals(data, result.getData());
    }

    @Test
    @DisplayName("Setter方法测试 - 边界场景")
    void testSetters() {
        Result<String> result = new Result<>();
        result.setCode(404);
        result.setMessage("未找到");
        result.setData("not found");
        assertEquals(404, result.getCode());
        assertEquals("未找到", result.getMessage());
        assertEquals("not found", result.getData());
    }
}
