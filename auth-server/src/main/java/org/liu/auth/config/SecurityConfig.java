package org.liu.auth.config;

import org.liu.auth.handler.Oauth2LogoutSuccessHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.provider.token.TokenStore;

/**
 * @Author lzs
 * @Date 2022/7/4 16:03
 **/
@Configuration
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Autowired
    private TokenStore tokenStore;

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.inMemoryAuthentication()
                .withUser("liu")
                .password(passwordEncoder().encode("123456"))
                .roles("admin")
                .and()
                .withUser("test")
                .password(passwordEncoder().encode("test"))
                .roles("test");
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        Oauth2LogoutSuccessHandler logoutSuccessHandler = new Oauth2LogoutSuccessHandler(tokenStore);
        logoutSuccessHandler.setUseReferer(true);
        http.csrf().disable().formLogin().and().logout().logoutSuccessHandler(logoutSuccessHandler);
    }

    @Bean
    @Override
    protected AuthenticationManager authenticationManager() throws Exception {
        return super.authenticationManager();
    }
}
