package cn.lilicould.liliblog.enums;

import cn.lilicould.liliblog.exception.ErrorCode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * CodeEnum错误码枚举测试类
 *
 * @author lilicould
 */
class CodeEnumTest {

    @Test
    void successHasCodeZero() {
        assertEquals(0, CodeEnum.SUCCESS.getCode());
        assertEquals("成功", CodeEnum.SUCCESS.getDefaultMessage());
    }

    @Test
    void allEnumValuesHaveValidCodeAndMessage() {
        for (CodeEnum codeEnum : CodeEnum.values()) {
            assertNotNull(codeEnum.getCode());
            assertNotNull(codeEnum.getDefaultMessage());
            assertEquals(codeEnum, CodeEnum.valueOf(codeEnum.name()));
        }
    }

    @Test
    void commonParamErrorHasCode1000() {
        assertEquals(1000, CodeEnum.COMMON_PARAM_ERROR.getCode());
        assertEquals("参数不正确", CodeEnum.COMMON_PARAM_ERROR.getDefaultMessage());
    }

    @Test
    void systemErrorHasCode5000() {
        assertEquals(5000, CodeEnum.SYSTEM_ERROR.getCode());
        assertEquals("系统异常，请稍后重试", CodeEnum.SYSTEM_ERROR.getDefaultMessage());
    }

    @Test
    void messageKeyIsDerivedFromEnumName() {
        ErrorCode code = CodeEnum.FILE_TOO_LARGE;
        assertEquals("error.FILE_TOO_LARGE", code.getMessageKey());
    }

    @Test
    void systemCodesAreFiveThousandAndAbove() {
        assertTrue(CodeEnum.DB_ERROR.isSystemError());
        assertTrue(CodeEnum.SYSTEM_ERROR.isSystemError());
        assertFalse(CodeEnum.FILE_TOO_LARGE.isSystemError());
        assertFalse(CodeEnum.SUCCESS.isSystemError());
    }
}
