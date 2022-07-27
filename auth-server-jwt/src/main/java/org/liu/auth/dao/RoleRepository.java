package org.liu.auth.dao;

import org.liu.auth.pojo.Role;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @Author lzs
 * @Date 2022/7/2 13:46
 **/
public interface RoleRepository extends JpaRepository<Role, Long> {

}
