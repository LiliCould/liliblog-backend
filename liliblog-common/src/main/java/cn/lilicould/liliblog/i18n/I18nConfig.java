package cn.lilicould.liliblog.i18n;

import jakarta.annotation.PostConstruct;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.servlet.LocaleResolver;

/**
 * 多语言装配。
 *
 * <p>{@code MessageSource} 交由 Boot 的 {@code spring.messages.*} 自动装配；
 * 这里注册请求语言解析器与接管 Validator，并把无请求上下文（定时任务、启动阶段）
 * 的默认语言固定为中文，避免服务器 JVM 默认语言是 en_US 时误用英文文案。</p>
 *
 * @author lilicould
 */
@Configuration
public class I18nConfig {

    @Bean
    public LocaleResolver localeResolver() {
        return new LanguageLocaleResolver();
    }

    /**
     * 接管 Validator，装配派生 key 的插值器；Boot 的默认 Validator 会因
     * {@code @ConditionalOnMissingBean(Validator.class)} 让位。
     */
    @Bean
    public LocalValidatorFactoryBean validator(MessageSource messageSource) {
        LocalValidatorFactoryBean factoryBean = new LocalValidatorFactoryBean();
        factoryBean.setMessageInterpolator(new ValidationMessageInterpolator(messageSource));
        return factoryBean;
    }

    @PostConstruct
    void initializeDefaultLocale() {
        LocaleContextHolder.setDefaultLocale(LanguageLocaleResolver.DEFAULT_LOCALE);
    }
}
