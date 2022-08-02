package org.liu.auth.config;

import org.springframework.security.oauth2.common.DefaultOAuth2AccessToken;
import org.springframework.security.oauth2.common.OAuth2AccessToken;
import org.springframework.security.oauth2.provider.OAuth2Authentication;
import org.springframework.security.oauth2.provider.token.TokenEnhancer;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @Author lzs
 * @Date 2022/7/12 17:12
 **/
@Component
public class CustomAdditionalInformation implements TokenEnhancer {
    @Override
    public OAuth2AccessToken enhance(OAuth2AccessToken accessToken, OAuth2Authentication authentication) {
        //此处一定要手动new HashMap，不能accessToken.getAdditionalInformation()，
        // 因为DefaultOAuth2AccessToken.getAdditionalInformation()方法返回的是Collections.emptyMap(),
        //java.util.Collections.EmptyMap不可以做任何操作
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("author", "liu");
        ((DefaultOAuth2AccessToken) accessToken).setAdditionalInformation(map);
        return accessToken;
    }
}
