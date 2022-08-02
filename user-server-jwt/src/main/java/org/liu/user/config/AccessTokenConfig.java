package org.liu.user.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.provider.token.TokenStore;
import org.springframework.security.oauth2.provider.token.store.JwtAccessTokenConverter;
import org.springframework.security.oauth2.provider.token.store.JwtTokenStore;

/**
 * @Author lzs
 * @Date 2022/7/4 16:11
 **/
@Configuration
public class AccessTokenConfig {

    private String SIGNING_KEY = "JustingLiu";

    @Autowired
    private CustomAccessTokenConverter accessTokenConverter;

    @Bean
    TokenStore tokenStore() {
        return new JwtTokenStore(jwtAccessTokenConverter());
    }

    @Bean
    JwtAccessTokenConverter jwtAccessTokenConverter() {
        JwtAccessTokenConverter converter = new JwtAccessTokenConverter();
        converter.setAccessTokenConverter(accessTokenConverter);
        converter.setSigningKey(SIGNING_KEY);

        //这个配置用在授权服务器端还是资源服务器端？
        //这个是授权服务器的配置，会自动配置
//        DefaultUserAuthenticationConverter userAuthenticationConverter = new DefaultUserAuthenticationConverter();
//        userAuthenticationConverter.setUserDetailsService();
//
//        DefaultAccessTokenConverter accessTokenConverter = new DefaultAccessTokenConverter();
//        accessTokenConverter.setUserTokenConverter(userAuthenticationConverter);
//        converter.setAccessTokenConverter(accessTokenConverter);

        return converter;
    }

}
