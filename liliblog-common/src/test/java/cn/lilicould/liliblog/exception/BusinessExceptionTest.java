package cn.lilicould.liliblog.exception;

import cn.lilicould.liliblog.enums.CodeEnum;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * BusinessException业务异常测试类
 *
 * @author lilicould
 */
class BusinessExceptionTest {

    @Test
    void constructWithErrorCode() {
        BusinessException e = new BusinessException(CodeEnum.TOKEN_EXPIRED);

        assertEquals(CodeEnum.TOKEN_EXPIRED.getCode(), e.getCode());
        assertEquals(CodeEnum.TOKEN_EXPIRED, e.getErrorCode());
        assertEquals(CodeEnum.TOKEN_EXPIRED.getDefaultMessage(), e.getMessage());
        assertNull(e.getArgs());
        assertNull(e.getCause());
    }

    @Test
    void constructWithArgsKeepsArgumentsForI18n() {
        BusinessException e = new BusinessException(CodeEnum.PARAM_MISSING, "文章ID");

        assertEquals(CodeEnum.PARAM_MISSING.getCode(), e.getCode());
        assertEquals(1, e.getArgs().length);
        assertEquals("文章ID", e.getArgs()[0]);
        assertEquals(CodeEnum.PARAM_MISSING.getDefaultMessage(), e.getMessage());
    }

    @Test
    void constructWithCause() {
        Throwable cause = new RuntimeException("oss down");
        BusinessException e = new BusinessException(CodeEnum.FILE_STORAGE_ERROR, cause);

        assertEquals(CodeEnum.FILE_STORAGE_ERROR.getCode(), e.getCode());
        assertSame(cause, e.getCause());
        assertTrue(e.getErrorCode().isSystemError());
    }

    @Test
    void businessExceptionDoesNotFillStackTrace() {
        BusinessException e = new BusinessException(CodeEnum.ARTICLE_NOT_FOUND);

        assertFalse(e.getErrorCode().isSystemError());
        assertEquals(0, e.getStackTrace().length);
    }

    @Test
    void systemExceptionFillsStackTraceForDiagnosis() {
        BusinessException e = new BusinessException(CodeEnum.FILE_STORAGE_ERROR);

        assertTrue(e.getErrorCode().isSystemError());
        assertTrue(e.getStackTrace().length > 0);
    }
}
