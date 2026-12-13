package cn.lilicould.liliblog.i18n;

import cn.lilicould.liliblog.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

/**
 * 按当前请求语言解析错误文案。
 *
 * <p>解析顺序：当前 locale 的 bundle → 基础 bundle → {@link ErrorCode#getDefaultMessage()}（中文）。
 * 未命中译文时回落中文，不会向调用方显示裸 key。</p>
 *
 * @author lilicould
 */
@Component
@RequiredArgsConstructor
public class ErrorMessageResolver {

    private final MessageSource messageSource;

    /**
     * @param errorCode 错误码，为空时返回空串（调用方保证非空）
     * @param args      MessageFormat 参数，为空按无参处理
     */
    public String resolve(ErrorCode errorCode, Object... args) {
        if (errorCode == null) {
            return "";
        }
        Object[] effectiveArgs = args == null || args.length == 0 ? null : args;
        return messageSource.getMessage(
                errorCode.getMessageKey(),
                effectiveArgs,
                errorCode.getDefaultMessage(),
                LocaleContextHolder.getLocale());
    }
}
