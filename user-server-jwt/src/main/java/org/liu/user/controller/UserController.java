package org.liu.user.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

/**
 * @Author lzs
 * @Date 2022/8/25 13:58
 **/
@RestController
public class UserController {

    @GetMapping("user")
    public Principal getUser(Principal user){
        return user;
    }

}
