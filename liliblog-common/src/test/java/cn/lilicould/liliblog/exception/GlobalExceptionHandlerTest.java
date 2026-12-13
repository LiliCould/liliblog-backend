package cn.lilicould.liliblog.exception;

import cn.lilicould.liliblog.enums.CodeEnum;
import cn.lilicould.liliblog.i18n.ErrorMessageResolver;
import cn.lilicould.liliblog.result.Result;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.http.HttpMethod;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.sql.SQLException;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * GlobalExceptionHandler全局异常处理测试类
 *
 * @author lilicould
 */
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();
        messageSource.setBasename("i18n/messages");
        messageSource.setDefaultEncoding("UTF-8");
        messageSource.setFallbackToSystemLocale(false);
        messageSource.setUseCodeAsDefaultMessage(false);
        handler = new GlobalExceptionHandler(new ErrorMessageResolver(messageSource));
        LocaleContextHolder.setLocale(Locale.SIMPLIFIED_CHINESE);
    }

    @AfterEach
    void tearDown() {
        LocaleContextHolder.resetLocaleContext();
    }

    @Test
    void handleBusinessException() {
        Result<?> result = handler.handleBusinessException(
                new BusinessException(CodeEnum.ACCOUNT_OR_PASSWORD_ERROR));

        assertEquals(CodeEnum.ACCOUNT_OR_PASSWORD_ERROR.getCode(), result.getCode());
        assertEquals("账号或密码错误", result.getMsg());
        assertNull(result.getData());
    }

    @Test
    void handleBusinessExceptionWithArgs() {
        Result<?> result = handler.handleBusinessException(
                new BusinessException(CodeEnum.PARAM_MISSING, "文章ID"));

        assertEquals(CodeEnum.PARAM_MISSING.getCode(), result.getCode());
        assertEquals("缺少必要参数：文章ID", result.getMsg());
    }

    @Test
    void handleBusinessExceptionInEnglish() {
        LocaleContextHolder.setLocale(Locale.ENGLISH);

        Result<?> result = handler.handleBusinessException(
                new BusinessException(CodeEnum.TOKEN_EXPIRED));

        assertEquals(CodeEnum.TOKEN_EXPIRED.getCode(), result.getCode());
        assertEquals("Your session has expired, please sign in again", result.getMsg());
    }

    @Test
    void systemCodeUsesSafeMessage() {
        Result<?> result = handler.handleBusinessException(
                new BusinessException(CodeEnum.FILE_STORAGE_ERROR, new RuntimeException("oss down")));

        assertEquals(CodeEnum.FILE_STORAGE_ERROR.getCode(), result.getCode());
        assertEquals("文件服务暂时不可用，请稍后重试", result.getMsg());
    }

    @Test
    void handleNoResourceFoundException() {
        NoResourceFoundException e = new NoResourceFoundException(HttpMethod.GET, "/api/none", "");

        Result<?> result = handler.handleNoResourceFoundException(e);

        assertEquals(CodeEnum.RESOURCE_NOT_FOUND.getCode(), result.getCode());
        assertEquals(CodeEnum.RESOURCE_NOT_FOUND.getDefaultMessage(), result.getMsg());
    }

    @Test
    void handleNoSuchMethodError() {
        Result<?> result = handler.handleNoSuchMethodError(new NoSuchMethodError("POST"));

        assertEquals(CodeEnum.REQUEST_METHOD_NOT_SUPPORTED.getCode(), result.getCode());
        assertEquals(CodeEnum.REQUEST_METHOD_NOT_SUPPORTED.getDefaultMessage(), result.getMsg());
    }

    @Test
    void handleHttpMethodNotSupported() {
        Result<?> result = handler.handleMethodNotSupported(new HttpRequestMethodNotSupportedException("PUT"));

        assertEquals(CodeEnum.REQUEST_METHOD_NOT_SUPPORTED.getCode(), result.getCode());
        assertEquals(CodeEnum.REQUEST_METHOD_NOT_SUPPORTED.getDefaultMessage(), result.getMsg());
    }

    @Test
    void handleMethodArgumentNotValidWithMessage() {
        BindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "obj");
        bindingResult.addError(new FieldError("obj", "username", "用户名不能为空"));

        MethodArgumentNotValidException e = new MethodArgumentNotValidException(null, bindingResult);

        Result<?> result = handler.handleBindException(e);

        assertEquals(CodeEnum.COMMON_PARAM_ERROR.getCode(), result.getCode());
        assertEquals("用户名不能为空", result.getMsg());
    }

    @Test
    void handleMethodArgumentNotValidWithoutMessage() {
        BindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "obj");
        bindingResult.addError(new FieldError("obj", "username", null));

        MethodArgumentNotValidException e = new MethodArgumentNotValidException(null, bindingResult);

        Result<?> result = handler.handleBindException(e);

        assertEquals(CodeEnum.COMMON_PARAM_ERROR.getCode(), result.getCode());
        assertEquals(CodeEnum.COMMON_PARAM_ERROR.getDefaultMessage(), result.getMsg());
    }

    @Test
    void handleAuthorizationDenied() {
        AuthorizationDeniedException e = new AuthorizationDeniedException("无权限");

        Result<?> result = handler.handleAuthorizationDenied(e);

        assertEquals(CodeEnum.NO_PERMISSION.getCode(), result.getCode());
        assertEquals(CodeEnum.NO_PERMISSION.getDefaultMessage(), result.getMsg());
    }

    @Test
    void handleUsernameNotFoundDoesNotLeakAccountExistence() {
        Result<?> result = handler.handleUsernameNotFound(new UsernameNotFoundException("nobody"));

        assertEquals(CodeEnum.LOGIN_FAILED.getCode(), result.getCode());
        assertEquals(CodeEnum.LOGIN_FAILED.getDefaultMessage(), result.getMsg());
    }

    @Test
    void handleSqlException() {
        Result<?> result = handler.handleSqlException(new SQLException("sql error"));

        assertEquals(CodeEnum.DB_ERROR.getCode(), result.getCode());
        assertEquals(CodeEnum.DB_ERROR.getDefaultMessage(), result.getMsg());
    }

    @Test
    void handleMaxUploadSize() {
        Result<?> result = handler.handleMaxSizeFileException(new MaxUploadSizeExceededException(40L * 1024 * 1024));

        assertEquals(CodeEnum.FILE_TOO_LARGE.getCode(), result.getCode());
        assertEquals(CodeEnum.FILE_TOO_LARGE.getDefaultMessage(), result.getMsg());
    }

    @Test
    void handleException() {
        Result<?> result = handler.handleException(new Exception("boom"));

        assertEquals(CodeEnum.SYSTEM_ERROR.getCode(), result.getCode());
        assertEquals(CodeEnum.SYSTEM_ERROR.getDefaultMessage(), result.getMsg());
    }
}
