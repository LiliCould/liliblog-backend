package cn.lilicould.liliblog.i18n;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

/**
 * 请求语言解析测试。
 *
 * @author lilicould
 */
class LanguageLocaleResolverTest {

    private final LanguageLocaleResolver resolver = new LanguageLocaleResolver();

    @Test
    void defaultsToSimplifiedChineseWithoutHeaders() {
        MockHttpServletRequest request = new MockHttpServletRequest();

        assertEquals(Locale.SIMPLIFIED_CHINESE, resolver.resolveLocale(request));
    }

    @Test
    void userLanguageWinsOverAcceptLanguage() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(LanguageLocaleResolver.USER_LANGUAGE_HEADER, "zh-CN");
        request.addHeader(LanguageLocaleResolver.ACCEPT_LANGUAGE_HEADER, "en-US,en;q=0.9");

        assertEquals(Locale.SIMPLIFIED_CHINESE, resolver.resolveLocale(request));
    }

    @Test
    void acceptsUnderscoreAndLanguageOnlyTags() {
        MockHttpServletRequest underscore = new MockHttpServletRequest();
        underscore.addHeader(LanguageLocaleResolver.USER_LANGUAGE_HEADER, "en_US");
        assertEquals(Locale.US, resolver.resolveLocale(underscore));

        MockHttpServletRequest languageOnly = new MockHttpServletRequest();
        languageOnly.addHeader(LanguageLocaleResolver.USER_LANGUAGE_HEADER, "en");
        assertEquals(Locale.ENGLISH, resolver.resolveLocale(languageOnly));
    }

    @Test
    void fallsBackToAcceptLanguage() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(LanguageLocaleResolver.ACCEPT_LANGUAGE_HEADER, "en-US,en;q=0.9");

        assertEquals(Locale.US, resolver.resolveLocale(request));
    }

    @Test
    void unknownLanguageFallsBackToDefault() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(LanguageLocaleResolver.USER_LANGUAGE_HEADER, " ");

        assertEquals(Locale.SIMPLIFIED_CHINESE, resolver.resolveLocale(request));
    }

    @Test
    void malformedLanguageHeaderFallsBackToDefault() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(LanguageLocaleResolver.USER_LANGUAGE_HEADER, "not a language!");

        assertEquals(Locale.SIMPLIFIED_CHINESE, resolver.resolveLocale(request));
    }

    @Test
    void languageListUsesFirstEntry() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(LanguageLocaleResolver.USER_LANGUAGE_HEADER, "en-US,zh-CN;q=0.8");

        assertEquals(Locale.US, resolver.resolveLocale(request));
    }

    @Test
    void setLocaleIsNoOp() {
        MockHttpServletRequest request = new MockHttpServletRequest();

        assertDoesNotThrow(() -> resolver.setLocale(request, null, Locale.ENGLISH));
    }
}
