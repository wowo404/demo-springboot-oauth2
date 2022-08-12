package org.liu.thirdparty.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @Author lzs
 * @Date 2022/7/8 15:39
 **/
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/passwordLogin.html").setViewName("passwordLogin");
        registry.addViewController("/passwordLoginCloud.html").setViewName("passwordLoginCloud");
    }
}
