package cn.lilicould.liliblog.config.security.handler;

import cn.lilicould.liliblog.enums.CodeEnum;
import cn.lilicould.liliblog.i18n.ErrorMessageResolver;
import cn.lilicould.liliblog.result.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NullMarked;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
@Slf4j
public class FailureHandler implements AuthenticationFailureHandler {

    private final ObjectMapper objectMapper;
    private final ErrorMessageResolver messages;

    @NullMarked
    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                        HttpServletResponse response,
                                        AuthenticationException exception) throws IOException {

        log.warn("登录失败，信息：{}", exception.getMessage());

        // 返回 JSON 响应
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8);
        response.getWriter().write(objectMapper.writeValueAsString(
                Result.error(CodeEnum.LOGIN_FAILED.getCode(), messages.resolve(CodeEnum.LOGIN_FAILED))));


    }
}
