package cn.lilicould.liliblog.i18n;

import jakarta.validation.MessageInterpolator;
import jakarta.validation.Path;
import jakarta.validation.ValidationException;
import org.hibernate.validator.messageinterpolation.HibernateMessageInterpolatorContext;
import org.hibernate.validator.messageinterpolation.ResourceBundleMessageInterpolator;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

import java.util.Locale;

/**
 * 字段校验文案的多语言插值器。
 *
 * <p>对每个约束派生 key {@code validation.<Dto>.<field>.<Constraint>}，经 Spring
 * {@link MessageSource} 解析；命中则用译文，未命中则回落到约束注解上的 {@code message}
 * （中文默认值）。命中的模板仍交回 Hibernate Validator 完成 {@code {max}} / {@code {min}}
 * 等变量替换。</p>
 *
 * <p>locale 显式取 {@link LocaleContextHolder}：HV 的两参重载使用 JVM 默认语言，与请求语言无关。</p>
 *
 * @author lilicould
 */
public class ValidationMessageInterpolator implements MessageInterpolator {

    private static final String KEY_PREFIX = "validation.";

    private final MessageSource messageSource;
    private final ResourceBundleMessageInterpolator delegate = new ResourceBundleMessageInterpolator();

    public ValidationMessageInterpolator(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @Override
    public String interpolate(String template, Context context) {
        return interpolate(template, context, LocaleContextHolder.getLocale());
    }

    @Override
    public String interpolate(String template, Context context, Locale locale) {
        return delegate.interpolate(resolveMessage(template, context, locale), context, locale);
    }

    private String resolveMessage(String template, Context context, Locale locale) {
        String key;
        try {
            HibernateMessageInterpolatorContext hvContext =
                    context.unwrap(HibernateMessageInterpolatorContext.class);
            String field = leafName(hvContext.getPropertyPath());
            if (field == null) {
                return template;
            }
            key = KEY_PREFIX + hvContext.getRootBeanType().getSimpleName() + "." + field + "."
                    + context.getConstraintDescriptor().getAnnotation().annotationType().getSimpleName();
        } catch (ValidationException notSupported) {
            return template;
        }
        // args=null 时不做 MessageFormat，保留 {max} / {min} 交给 HV 替换
        return messageSource.getMessage(key, null, template, locale);
    }

    private static String leafName(Path path) {
        if (path == null) {
            return null;
        }
        String name = null;
        for (Path.Node node : path) {
            String nodeName = node.getName();
            if (nodeName != null && !nodeName.isEmpty() && !nodeName.startsWith("<")) {
                name = nodeName;
            }
        }
        return name;
    }
}
