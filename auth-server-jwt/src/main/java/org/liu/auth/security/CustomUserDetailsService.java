package org.liu.auth.security;

import lombok.RequiredArgsConstructor;
import org.liu.auth.pojo.Permission;
import org.liu.auth.pojo.Role;
import org.liu.auth.pojo.User;
import org.liu.auth.service.UserService;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Author lzs
 * @Date 2022/3/25 14:10
 **/
@Component
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserService userService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userService.findByUsername(username);
        if (null == user) {
            throw new UsernameNotFoundException("根据用户名【" + username + "】无法找到用户");
        }
        List<Role> roles = user.getRoles();
        Set<String> authorities = new HashSet<>();
        roles.forEach(role -> authorities.addAll(role.getPermissions().stream().map(Permission::getTag).collect(Collectors.toList())));
        //此处用spring security自带扩展的User类，如果有自定义的属性可以继承User类或者实现UserDetails接口
        return org.springframework.security.core.userdetails.User.builder()
                .username(username).password(user.getPassword())
                .accountLocked(user.getStatus() == 1)
                .disabled(user.getStatus() == 1)
                .accountExpired(user.getExpiredTime().compareTo(new Date()) <= 0)
                .credentialsExpired(false)
                .roles(roles.stream().map(Role::getName).toArray(String[]::new))
                .authorities(AuthorityUtils.createAuthorityList(authorities.toArray(new String[0])))
                .build();
    }
}
