package cn.lilicould.liliblog.i18n;

import cn.lilicould.liliblog.query.ArticleSearchQuery;
import cn.lilicould.liliblog.request.ArticleCreateRequest;
import cn.lilicould.liliblog.request.CategoryCreateRequest;
import cn.lilicould.liliblog.request.CategoryUpdateRequest;
import cn.lilicould.liliblog.request.CommentCreateRequest;
import cn.lilicould.liliblog.request.EmailLoginRequest;
import cn.lilicould.liliblog.request.GameScoreSubmitRequest;
import cn.lilicould.liliblog.request.MessageCreateRequest;
import cn.lilicould.liliblog.request.PwdLoginRequest;
import cn.lilicould.liliblog.request.RegisterRequest;
import cn.lilicould.liliblog.request.TagCreateRequest;
import cn.lilicould.liliblog.request.TagUpdateRequest;
import cn.lilicould.liliblog.request.UploadAbandonRequest;
import cn.lilicould.liliblog.request.UploadConfirmRequest;
import cn.lilicould.liliblog.request.UploadTokenRequest;
import cn.lilicould.liliblog.request.UserCreateRequest;
import cn.lilicould.liliblog.request.UserUpdateRequest;
import jakarta.validation.Constraint;
import org.junit.jupiter.api.Test;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 字段校验译文完整性守卫：每个约束都必须有英文译文，且占位符与中文默认文案一致。
 *
 * @author lilicould
 */
class ValidationBundleGuardTest {

    private static final Pattern PLACEHOLDER = Pattern.compile("\\{(\\d+)}");

    private static final List<Class<?>> DTO_TYPES = List.of(
            ArticleCreateRequest.class,
            ArticleSearchQuery.class,
            CategoryCreateRequest.class,
            CategoryUpdateRequest.class,
            CommentCreateRequest.class,
            EmailLoginRequest.class,
            GameScoreSubmitRequest.class,
            MessageCreateRequest.class,
            PwdLoginRequest.class,
            RegisterRequest.class,
            TagCreateRequest.class,
            TagUpdateRequest.class,
            UploadAbandonRequest.class,
            UploadConfirmRequest.class,
            UploadTokenRequest.class,
            UserCreateRequest.class,
            UserUpdateRequest.class
    );

    @Test
    void everyConstraintHasEnglishTranslation() throws Exception {
        ResourceBundle bundle = ResourceBundle.getBundle("i18n.messages", Locale.ENGLISH);
        Set<String> derivedKeys = new LinkedHashSet<>();

        for (Class<?> dto : DTO_TYPES) {
            for (Field field : dto.getDeclaredFields()) {
                for (Annotation annotation : field.getAnnotations()) {
                    if (!annotation.annotationType().isAnnotationPresent(Constraint.class)) {
                        continue;
                    }
                    String key = "validation." + dto.getSimpleName() + "." + field.getName() + "."
                            + annotation.annotationType().getSimpleName();
                    derivedKeys.add(key);

                    String chinese = (String) annotation.annotationType().getMethod("message").invoke(annotation);
                    assertFalse(chinese.startsWith("{jakarta.validation"),
                            "约束缺少中文默认文案: " + key);
                    assertTrue(bundle.containsKey(key), "缺少英文译文: " + key);
                    assertEquals(placeholders(chinese), placeholders(bundle.getString(key)),
                            "占位符与中文默认文案不一致: " + key);
                }
            }
        }

        for (String key : bundle.keySet()) {
            if (key.startsWith("validation.")) {
                assertTrue(derivedKeys.contains(key), "译文 key 没有对应约束: " + key);
            }
        }
    }

    private static Set<Integer> placeholders(String text) {
        Set<Integer> indexes = new TreeSet<>();
        Matcher matcher = PLACEHOLDER.matcher(text);
        while (matcher.find()) {
            indexes.add(Integer.parseInt(matcher.group(1)));
        }
        return indexes;
    }
}
