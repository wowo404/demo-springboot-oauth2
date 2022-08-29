package org.liu.auth.controller;

import java.security.Principal;

/**
 * WARNING:如果client端security.oauth2.resource.user-info-uri配置是在授权服务器，那么授权服务器必须同时开启为资源服务器，
 * 即加上@EnableResourceServer注解
 *
 * @Author lzs
 * @Date 2022/8/25 13:58
 **/
//@RestController
public class UserController {

    //    @GetMapping("user")
    public Principal getUser(Principal user) {
        return user;
    }

}
