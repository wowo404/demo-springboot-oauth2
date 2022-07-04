package org.liu.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.provider.token.TokenStore;
import org.springframework.security.oauth2.provider.token.store.InMemoryTokenStore;

/**
 * @Author lzs
 * @Date 2022/7/4 16:11
 **/
@Configuration
public class AccessTokenConfig {

    @Bean
    TokenStore tokenStore() {
        return new InMemoryTokenStore();
    }

}
