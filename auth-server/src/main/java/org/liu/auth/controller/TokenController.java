package org.liu.auth.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.common.OAuth2AccessToken;
import org.springframework.security.oauth2.provider.token.TokenStore;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 已废弃，使用默认logoutFilter，已添加自定义的LogoutSuccessHandler
 *
 * @Author lzs
 * @Date 2022/7/21 15:30
 **/
@Deprecated
@RequiredArgsConstructor
//@RestController
//@RequestMapping("token")
public class TokenController {

    private final TokenStore tokenStore;

    /**
     * 退出登录
     *
     * @param authHeader
     */
    @DeleteMapping("logout")
    public void logout(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader) {
        if (StringUtils.isEmpty(authHeader)) {
            return;
        }
        String tokenValue = authHeader.replace(OAuth2AccessToken.BEARER_TYPE, "").trim();
        OAuth2AccessToken oAuth2AccessToken = tokenStore.readAccessToken(tokenValue);
        if (null == oAuth2AccessToken || StringUtils.isEmpty(oAuth2AccessToken.getValue())) {
            return;
        }
        tokenStore.removeAccessToken(oAuth2AccessToken);
        tokenStore.removeRefreshToken(oAuth2AccessToken.getRefreshToken());
    }

}
