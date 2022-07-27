package org.liu.auth.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.liu.auth.dao.UserRepository;
import org.liu.auth.pojo.Permission;
import org.liu.auth.pojo.Role;
import org.liu.auth.pojo.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Author lzs
 * @Date 2022/3/25 14:41
 **/
@Slf4j
@RequiredArgsConstructor
@Transactional(rollbackFor = {Exception.class})
@Service
public class UserService {

    private final UserRepository userRepository;

    /**
     * 此方法会被CustomUserDetailsManager.loadUserByUsername调用，而CustomUserDetailsManager是没有加入事务管理的，
     * 但需要用到role和permission，
     * 所以在此方法中要先把role和permission都加载出来（循环获取一遍），如果没有这样做，会报no session错误
     *
     * @param username
     * @return
     */
    public User findByUsername(String username) {
        User user = userRepository.findByUsername(username);
        if (null != user) {
            for (Role role : user.getRoles()) {
                for (Permission permission : role.getPermissions()) {
                }
            }
        }
        return user;
    }

}
