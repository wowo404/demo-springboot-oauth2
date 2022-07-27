package org.liu.auth.dao;

import org.liu.auth.pojo.Permission;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @Author lzs
 * @Date 2022/7/2 14:33
 **/
public interface PermissionRepository extends JpaRepository<Permission, Long> {
}