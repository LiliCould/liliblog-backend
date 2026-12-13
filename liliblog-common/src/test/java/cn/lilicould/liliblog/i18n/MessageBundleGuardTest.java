package cn.lilicould.liliblog.i18n;

import cn.lilicould.liliblog.enums.CodeEnum;
import org.junit.jupiter.api.Test;

import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 翻译资源完整性守卫：防止漏译、占位符不一致、key 拼写错误。
 *
 * @author lilicould
 */
class MessageBundleGuardTest {

    private static final Pattern PLACEHOLDER = Pattern.compile("\\{(\\d+)}");

    @Test
    void everyErrorCodeHasEnglishTranslation() {
        ResourceBundle bundle = ResourceBundle.getBundle("i18n.messages", Locale.ENGLISH);

        for (CodeEnum code : CodeEnum.values()) {
            if (code == CodeEnum.SUCCESS) {
                continue;
            }
            String key = code.getMessageKey();
            assertTrue(bundle.containsKey(key), "缺少英文译文: " + key);
            assertEquals(placeholders(code.getDefaultMessage()), placeholders(bundle.getString(key)),
                    "占位符与中文默认文案不一致: " + key);
        }
    }

    @Test
    void bundleHasNoStaleKeys() {
        ResourceBundle bundle = ResourceBundle.getBundle("i18n.messages", Locale.ENGLISH);

        for (String key : bundle.keySet()) {
            // 字段校验 key 由 ValidationBundleGuardTest 在 service 模块守卫
            if (key.startsWith("validation.")) {
                continue;
            }
            assertTrue(key.startsWith("error."), "译文 key 前缀不合法: " + key);
            String enumName = key.substring("error.".length());
            assertDoesNotThrow(() -> CodeEnum.valueOf(enumName), "译文 key 没有对应枚举: " + key);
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
