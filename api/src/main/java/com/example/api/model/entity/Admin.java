package com.example.api.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import java.util.Date;

/**
 * 管理员（系统用户）
 */
@Data
@Entity
@NoArgsConstructor
public class Admin {

    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "org.hibernate.id.UUIDGenerator")
    private String id;

    /**
     * 用户名，登录账号
     */
    private String username;

    /**
     * 姓名
     */
    private String name;

    /**
     * 联系方式
     */
    private String phone;

    private String email;

    /**
     * 口令哈希（BCrypt）。
     * 只允许反序列化写入，不会被序列化返回，避免哈希随接口外泄。
     */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    /**
     * 角色，多个用分号分隔，例如 ROLE_SUPER_ADMIN;ROLE_ADMIN
     */
    private String roles;

    private Date createAt;

}
