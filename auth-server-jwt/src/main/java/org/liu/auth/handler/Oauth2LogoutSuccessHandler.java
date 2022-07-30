package org.liu.auth.handler;

import lombok.RequiredArgsConstructor;
import org.justing.commons.enums.CommonCodeEnum;
import org.justing.commons.model.Response;
import org.justing.commons.util.JacksonUtil;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.common.OAuth2AccessToken;
import org.springframework.security.oauth2.provider.token.TokenStore;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * @Author lzs
 * @Date 2022/7/21 17:23
 **/
@RequiredArgsConstructor
public class Oauth2LogoutSuccessHandler extends HttpStatusReturningLogoutSuccessHandler {

    private final TokenStore tokenStore;

    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (!StringUtils.isEmpty(authHeader)) {
            String tokenValue = authHeader.replace(OAuth2AccessToken.BEARER_TYPE, "").trim();
            OAuth2AccessToken oAuth2AccessToken = tokenStore.readAccessToken(tokenValue);
            if (null == oAuth2AccessToken || StringUtils.isEmpty(oAuth2AccessToken.getValue())) {
                return;
            }
            tokenStore.removeAccessToken(oAuth2AccessToken);
            tokenStore.removeRefreshToken(oAuth2AccessToken.getRefreshToken());
        }
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        Response<Void> resp = Response.ok(CommonCodeEnum.LOGOUT_SUCCESS);
        response.getWriter().write(JacksonUtil.objectToString(resp));
        super.onLogoutSuccess(request, response, authentication);
    }
}
