package org.liu.user.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.provider.OAuth2Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author lzs
 * @Date 2022/7/5 9:26
 **/
@RequiredArgsConstructor
@CrossOrigin(value = "*")
@RestController
public class HelloController {

    /**
     * oauth2扩展了PreAuthorize注解
     *
     * @return
     */
    @PreAuthorize("#oauth2.hasAnyScope('test')")//此处定义的scope为test，当前数据库中配置的javaboy这个client的scope是all，所以无法访问此接口
    @GetMapping("/hello")
    public String hello() {
        return "hello";
    }

    @GetMapping("/admin/hello")
    public String admin(@RequestHeader("Authorization") String authorization) {
        System.out.println(authorization);
        OAuth2Authentication authentication = (OAuth2Authentication) SecurityContextHolder.getContext().getAuthentication();
        System.out.println(authentication.getDetails());
        return "admin";
    }
}
