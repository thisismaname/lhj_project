package com.example.api.model.dto;

import lombok.Data;

/**
 * 登录传输数据
 */
@Data
public class LoginDto {

    /**
     * 用户名（密码登录使用）
     */
    private String username;

    /**
     * 邮箱（验证码登录使用）
     */
    private String email;

    private String password;

    private String code;

    private boolean remember;

}
