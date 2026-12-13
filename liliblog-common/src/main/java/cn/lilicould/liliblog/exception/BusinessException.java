package cn.lilicould.liliblog.exception;

import java.util.Objects;

/**
 * 业务异常：可预期的业务拒绝。
 *
 * <p>只携带「错误码 + 参数」，不携带成品文案。文案在出口（{@code GlobalExceptionHandler}）
 * 按请求语言解析，因此异常对象与语言无关，可安全地跨线程、进队列、写日志。</p>
 *
 * <p>1-4xxx 为业务异常（warn 日志、不采集堆栈，异常是控制流的一部分）；5xxx 为系统故障
 * （error 日志、采集堆栈、计入告警）。</p>
 *
 * <p>技术细节请放进 {@code cause}，由日志记录；不要拼进用户可见文案。</p>
 *
 * @author lilicould
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final ErrorCode errorCode;

    /** MessageFormat 参数；无参时为 null。 */
    private final Object[] args;

    public BusinessException(ErrorCode errorCode, Object... args) {
        super(Objects.requireNonNull(errorCode, "errorCode").getDefaultMessage(), null, false,
                errorCode.isSystemError());
        this.errorCode = errorCode;
        this.args = args == null || args.length == 0 ? null : args;
    }

    public BusinessException(ErrorCode errorCode, Throwable cause) {
        super(Objects.requireNonNull(errorCode, "errorCode").getDefaultMessage(), cause, false,
                errorCode.isSystemError());
        this.errorCode = errorCode;
        this.args = null;
    }

    public int getCode() {
        return errorCode.getCode();
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public Object[] getArgs() {
        return args;
    }
}
