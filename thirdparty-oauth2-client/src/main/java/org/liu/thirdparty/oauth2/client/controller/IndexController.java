package org.liu.thirdparty.oauth2.client.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2RestTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;

/**
 * @Author lzs
 * @Date 2022/8/25 14:45
 **/
@RequiredArgsConstructor
@RestController
public class IndexController {

    private final OAuth2RestTemplate restTemplate;

    @GetMapping("getAdminHello")
    public String getAdminHello() {
        String resp = restTemplate.getForObject("http://localhost:8081/admin/hello", String.class);
        return resp;
    }

    @GetMapping({"/", "/hello"})
    public String hello() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName() + Arrays.toString(authentication.getAuthorities().toArray());
    }

}
