package org.liu.auth.dao;

import org.liu.auth.pojo.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

/**
 * spring data jpa完整教程：https://zhuanlan.zhihu.com/p/110024146
 *
 * @Author lzs
 * @Date 2022/3/25 14:37
 **/
public interface UserRepository extends JpaRepository<User, Long> {
    User findByUsername(String username);

    @Modifying
    @Query("update user set status = ?2 where username = ?1")
    void updateStatusByUsername(String username, Integer status);

    void deleteByUsername(String username);
}
