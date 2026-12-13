package cn.lilicould.liliblog.i18n;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.StaticMessageSource;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.Locale;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 字段校验文案多语言测试。
 *
 * @author lilicould
 */
class ValidationMessageInterpolatorTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        StaticMessageSource messageSource = new StaticMessageSource();
        messageSource.addMessage("validation.Sample.name.NotBlank", Locale.ENGLISH, "Name is required");
        messageSource.addMessage("validation.Sample.name.Size", Locale.ENGLISH,
                "Name must not exceed {max} characters");

        LocalValidatorFactoryBean factoryBean = new LocalValidatorFactoryBean();
        factoryBean.setMessageInterpolator(new ValidationMessageInterpolator(messageSource));
        factoryBean.afterPropertiesSet();
        validator = factoryBean;
        LocaleContextHolder.setLocale(Locale.ENGLISH);
    }

    @AfterEach
    void tearDown() {
        LocaleContextHolder.resetLocaleContext();
    }

    @Test
    void englishTranslationOverridesAnnotationDefault() {
        Set<ConstraintViolation<Sample>> violations = validator.validate(new Sample(""));

        assertEquals("Name is required", violations.iterator().next().getMessage());
    }

    @Test
    void placeholderIsResolvedByHibernateValidator() {
        Set<ConstraintViolation<Sample>> violations = validator.validate(new Sample("01234567890"));

        assertTrue(violations.stream()
                .anyMatch(v -> "Name must not exceed 10 characters".equals(v.getMessage())));
    }

    @Test
    void missingTranslationFallsBackToAnnotationDefault() {
        LocaleContextHolder.setLocale(Locale.SIMPLIFIED_CHINESE);

        Set<ConstraintViolation<Sample>> violations = validator.validate(new Sample(""));

        assertEquals("名称不能为空", violations.iterator().next().getMessage());
    }

    static class Sample {

        @NotBlank(message = "名称不能为空")
        @Size(max = 10, message = "名称长度不能超过 {max}")
        private final String name;

        Sample(String name) {
            this.name = name;
        }
    }
}
