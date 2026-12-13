package cn.lilicould.liliblog.exception;

/**
 * 错误码契约。
 *
 * <p>中文文案是唯一真源，写在 {@link #getDefaultMessage()}；i18n 资源文件只承载其它语言的译文，
 * 未命中译文时回落到中文默认文案，永远不会向调用方显示裸 key。</p>
 *
 * <p>错误码分段约定：1xxx 通用参数、2xxx 认证与用户、3xxx 资源与内容、4xxx 游戏、5xxx 系统故障。
 * {@link #isSystemError()} 依赖该约定判断日志级别、告警与文案策略。</p>
 *
 * @author lilicould
 */
public interface ErrorCode {

    /** 业务错误码 */
    Integer getCode();

    /** 默认（中文）文案；i18n 未命中时兜底。不得包含堆栈、SQL、内部类名等实现细节。 */
    String getDefaultMessage();

    /**
     * i18n key，默认 {@code "error." + 枚举常量名}。
     * 用常量名而非数字码：资源文件可读，且码值调整不必改文案。
     */
    default String getMessageKey() {
        return this instanceof Enum<?> e ? "error." + e.name() : "error." + getCode();
    }

    /** 5xxx 视为系统故障：error 日志、采集堆栈、计入告警；其余为可预期业务异常。 */
    default boolean isSystemError() {
        return getCode() != null && getCode() >= 5000;
    }
}
