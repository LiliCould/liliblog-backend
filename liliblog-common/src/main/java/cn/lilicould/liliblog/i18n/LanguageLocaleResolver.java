package cn.lilicould.liliblog.i18n;

import org.springframework.lang.Nullable;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.LocaleResolver;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Collections;
import java.util.IllformedLocaleException;
import java.util.List;
import java.util.Locale;

/**
 * 请求语言解析：{@code User-Language} 优先 → {@code Accept-Language} → 默认 zh_CN。
 *
 * <p>{@code User-Language} 是前端在用户手动切换语言后显式携带的请求头；未提供时回退浏览器/客户端
 * 的标准 {@code Accept-Language}。注册为名为 {@code localeResolver} 的 bean 后，
 * Spring MVC 会在派发前据此设置 {@code LocaleContextHolder}。</p>
 *
 * @author lilicould
 */
public class LanguageLocaleResolver implements LocaleResolver {

    /** 用户显式选择的语言，优先级最高。 */
    public static final String USER_LANGUAGE_HEADER = "User-Language";

    /** 标准请求头，作为兜底。 */
    public static final String ACCEPT_LANGUAGE_HEADER = "Accept-Language";

    /** 兜底语言。 */
    public static final Locale DEFAULT_LOCALE = Locale.SIMPLIFIED_CHINESE;

    @Override
    public Locale resolveLocale(HttpServletRequest request) {
        String userLanguage = request.getHeader(USER_LANGUAGE_HEADER);
        if (StringUtils.hasText(userLanguage)) {
            return parse(userLanguage);
        }
        // 无 Accept-Language 时不能直接调用 getLocale()/getLocales()：Servlet 规范规定此时
        // 返回服务器默认语言（服务器 JVM 若是 en_US 会冲掉中文兜底）。
        if (!StringUtils.hasText(request.getHeader(ACCEPT_LANGUAGE_HEADER))) {
            return DEFAULT_LOCALE;
        }
        List<Locale> preferred = Collections.list(request.getLocales());
        return preferred.isEmpty() ? DEFAULT_LOCALE : preferred.get(0);
    }

    @Override
    public void setLocale(HttpServletRequest request, @Nullable HttpServletResponse response,
                          @Nullable Locale locale) {
        // 只读解析，不支持在单个请求内切换语言。
    }

    private static Locale parse(String value) {
        // 容错：客户端可能误传多个语言（"zh-CN,zh;q=0.9"），只取第一个
        String tag = value.split(",")[0].trim().replace('_', '-');
        try {
            Locale locale = Locale.forLanguageTag(tag);
            return locale.getLanguage().isEmpty() ? DEFAULT_LOCALE : locale;
        } catch (IllformedLocaleException e) {
            return DEFAULT_LOCALE;
        }
    }
}
