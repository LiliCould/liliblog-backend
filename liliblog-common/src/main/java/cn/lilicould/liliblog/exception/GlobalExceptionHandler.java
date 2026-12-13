package cn.lilicould.liliblog.exception;

import cn.lilicould.liliblog.enums.CodeEnum;
import cn.lilicould.liliblog.i18n.ErrorMessageResolver;
import cn.lilicould.liliblog.result.Result;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.Objects;

/**
 * 全局异常处理。
 *
 * <p>文案统一在出口按请求语言解析：业务异常优先用错误码自带的 {@code error.<常量名>}，
 * 参数校验用字段级文案。日志记录「码 + key + 参数」而不是解析后的成品文案，
 * 避免日志内容随请求语言漂移。</p>
 *
 * <p>5xxx 视为系统故障：error 级别、采集堆栈、计入告警；1-4xxx 为可预期业务拒绝，warn 级别。
 * 两种都只回显枚举里写死的安全文案，不回显异常原始 message（可能包含 SQL、文件路径、内部类名）。</p>
 *
 * @author lilicould
 */
@RestControllerAdvice
@Hidden
@Slf4j
public class GlobalExceptionHandler {

    private final ErrorMessageResolver messages;

    public GlobalExceptionHandler(ErrorMessageResolver messages) {
        this.messages = messages;
    }

    /**
     * 业务异常。5xxx 记录堆栈并按系统故障处理；其余为可预期拒绝。
     */
    @ExceptionHandler(BusinessException.class)
    public Result<?> handleBusinessException(BusinessException e) {
        String key = e.getErrorCode().getMessageKey();
        if (e.getErrorCode().isSystemError()) {
            log.error("系统故障: code={}, key={}, args={}",
                    e.getCode(), key, Arrays.toString(e.getArgs()), e);
        } else {
            log.warn("业务异常: code={}, key={}, args={}",
                    e.getCode(), key, Arrays.toString(e.getArgs()));
        }
        return Result.error(e.getCode(), messages.resolve(e.getErrorCode(), e.getArgs()));
    }

    /**
     * 参数校验失败（请求体、查询对象绑定）。取第一条字段文案，字段级文案已自含语义。
     */
    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public Result<?> handleBindException(BindException e) {
        String detail = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .filter(Objects::nonNull)
                .findFirst()
                .orElseGet(() -> messages.resolve(CodeEnum.COMMON_PARAM_ERROR));
        log.warn("参数校验失败: {}", detail);
        return Result.error(CodeEnum.COMMON_PARAM_ERROR.getCode(), detail);
    }

    /**
     * 方法级校验失败（@PathVariable / @RequestParam 上的约束）。
     */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public Result<?> handleMethodValidation(HandlerMethodValidationException e) {
        String detail = e.getAllErrors().stream()
                .map(MessageSourceResolvable::getDefaultMessage)
                .filter(Objects::nonNull)
                .findFirst()
                .orElseGet(() -> messages.resolve(CodeEnum.COMMON_PARAM_ERROR));
        log.warn("参数校验失败: {}", detail);
        return Result.error(CodeEnum.COMMON_PARAM_ERROR.getCode(), detail);
    }

    /**
     * 类级 @Validated 触发的方法参数校验失败。
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public Result<?> handleConstraintViolation(ConstraintViolationException e) {
        String detail = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .filter(Objects::nonNull)
                .findFirst()
                .orElseGet(() -> messages.resolve(CodeEnum.COMMON_PARAM_ERROR));
        log.warn("参数校验失败: {}", detail);
        return Result.error(CodeEnum.COMMON_PARAM_ERROR.getCode(), detail);
    }

    /**
     * 请求体无法解析（畸形 JSON、类型不匹配等）。
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<?> handleUnreadableBody(HttpMessageNotReadableException e) {
        log.warn("请求体无法解析: {}", e.getMessage());
        return failWith(CodeEnum.REQUEST_BODY_INVALID);
    }

    /**
     * 缺少必填的请求参数。
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result<?> handleMissingParam(MissingServletRequestParameterException e) {
        log.warn("缺少必填参数: {}", e.getParameterName());
        return Result.error(CodeEnum.PARAM_MISSING.getCode(),
                messages.resolve(CodeEnum.PARAM_MISSING, e.getParameterName()));
    }

    /**
     * 参数类型转换失败，例如 {@code ?current=abc}。
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public Result<?> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        log.warn("参数类型不匹配: name={}, value={}", e.getName(), e.getValue());
        return Result.error(CodeEnum.PARAM_TYPE_MISMATCH.getCode(),
                messages.resolve(CodeEnum.PARAM_TYPE_MISMATCH, e.getName()));
    }

    /**
     * 无对应资源（路由不存在）。
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public Result<?> handleNoResourceFoundException(NoResourceFoundException e) {
        log.warn("资源不存在 -> {}", e.getMessage());
        return failWith(CodeEnum.RESOURCE_NOT_FOUND);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public Result<?> handleMethodNotSupported(HttpRequestMethodNotSupportedException e) {
        log.warn("请求方法不支持 -> {}", e.getMethod());
        return failWith(CodeEnum.REQUEST_METHOD_NOT_SUPPORTED);
    }

    @ExceptionHandler(NoSuchMethodError.class)
    public Result<?> handleNoSuchMethodError(NoSuchMethodError e) {
        log.warn("请求方法不被支持 -> {}", e.getMessage());
        return failWith(CodeEnum.REQUEST_METHOD_NOT_SUPPORTED);
    }

    /**
     * 权限不足。
     */
    @ExceptionHandler(AuthorizationDeniedException.class)
    public Result<?> handleAuthorizationDenied(AuthorizationDeniedException e) {
        log.warn("用户权限不足 -> {}", e.getMessage());
        return failWith(CodeEnum.NO_PERMISSION);
    }

    /**
     * 用户不存在。登录链路上统一返回“登录失败”，避免泄露账号是否存在。
     */
    @ExceptionHandler(UsernameNotFoundException.class)
    public Result<?> handleUsernameNotFound(UsernameNotFoundException e) {
        log.warn("登录失败，用户不存在 -> {}", e.getMessage());
        return failWith(CodeEnum.LOGIN_FAILED);
    }

    /**
     * 数据库异常：回显码便于工单定位，文案用安全文案，真实原因进日志。
     */
    @ExceptionHandler(SQLException.class)
    public Result<?> handleSqlException(SQLException e) {
        log.error("数据库操作异常 -> {}", e.getMessage(), e);
        return failWith(CodeEnum.DB_ERROR);
    }

    /**
     * 上传文件超过容器限制。
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Result<?> handleMaxSizeFileException(MaxUploadSizeExceededException e) {
        log.warn("上传文件超过限制大小 -> maxUploadSize={}", e.getMaxUploadSize());
        return failWith(CodeEnum.FILE_TOO_LARGE);
    }

    /**
     * 兜底：未预期异常只回显通用文案，真实原因进日志。
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("未预期异常 -> {}", e.getClass().getName(), e);
        return Result.error(CodeEnum.SYSTEM_ERROR.getCode(), messages.resolve(CodeEnum.SYSTEM_ERROR));
    }

    private Result<?> failWith(ErrorCode errorCode) {
        return Result.error(errorCode.getCode(), messages.resolve(errorCode));
    }
}
