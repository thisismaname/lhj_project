package com.example.api.service.impl;

import com.example.api.model.dto.LoginDto;
import com.example.api.model.entity.Admin;
import com.example.api.repository.AdminRepository;
import com.example.api.service.AdminService;
import com.example.api.service.EmailService;
import com.example.api.utils.JwtTokenUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@Service
public class AdminServiceImpl implements AdminService {

    /**
     * BCrypt 哈希串以 $2a$ / $2b$ / $2y$ 开头，用于判断口令是否已加密，
     * 避免编辑已有用户时对哈希值二次加密。
     */
    private static final String BCRYPT_PREFIX = "$2";

    @Resource
    private AdminRepository adminRepository;

    @Resource
    private EmailService emailService;

    @Resource
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public Admin save(Admin admin) throws Exception {
        Admin old = admin.getId() == null ? null : adminRepository.findById(admin.getId()).orElse(null);

        // 用户名：新建时必填；编辑时未传则沿用原值
        String username = admin.getUsername() == null ? "" : admin.getUsername().trim();
        if (username.isEmpty()) {
            if (old == null) throw new Exception("用户名不能为空");
            username = old.getUsername();
        }
        admin.setUsername(username);

        // 用户名是登录账号，不允许重复（编辑时允许沿用自己原有的用户名）
        Admin exist = adminRepository.findAdminByUsername(username);
        if (exist != null && !exist.getId().equals(admin.getId())) {
            throw new Exception("用户名已存在");
        }

        // 口令：为空表示本次不修改，沿用库中原有哈希；非空则校验长度后加密
        String pwd = admin.getPassword();
        if (pwd == null || pwd.isEmpty()) {
            if (old == null) throw new Exception("密码不能为空");
            admin.setPassword(old.getPassword());
        } else {
            if (pwd.length() < 5) throw new Exception("密码至少5位");
            // 已是哈希（编辑场景回传）则跳过，避免二次加密
            if (!pwd.startsWith(BCRYPT_PREFIX)) {
                admin.setPassword(passwordEncoder.encode(pwd));
            }
        }

        // 邮箱用于找回密码，可为空；填了才校验长度
        if (admin.getEmail() != null && !admin.getEmail().trim().isEmpty() && admin.getEmail().trim().length() < 8) {
            throw new Exception("邮箱格式不正确");
        }

        // 编辑场景下，请求体里没有的字段沿用原值，避免被覆盖成 null
        if (old != null) {
            if (admin.getName() == null) admin.setName(old.getName());
            if (admin.getPhone() == null) admin.setPhone(old.getPhone());
            if (admin.getEmail() == null) admin.setEmail(old.getEmail());
            if (admin.getRoles() == null) admin.setRoles(old.getRoles());
            admin.setCreateAt(old.getCreateAt());
        } else {
            admin.setCreateAt(new Date());
        }

        return adminRepository.save(admin);
    }

    @Override
    public Admin findById(String id) {
        return adminRepository.findById(id).orElse(null);
    }

    @Override
    public void sendEmail(String email) throws Exception {
        Admin admin = adminRepository.findAdminByEmail(email);
        if (admin == null) throw new Exception("不存在的邮箱账户");
        emailService.sendVerificationCode(email);
    }

    @Override
    public Admin loginByPassword(LoginDto dto) throws Exception {
        String username = dto.getUsername() == null ? "" : dto.getUsername().trim();
        if (username.isEmpty()) throw new Exception("用户名不能为空");

        // 先按用户名取出记录，再用 BCrypt 比对哈希，库中不存在明文比对
        Admin one = adminRepository.findAdminByUsername(username);
        if (one == null || !passwordEncoder.matches(dto.getPassword(), one.getPassword())) {
            throw new Exception("用户名或密码错误");
        }
        return one;
    }

    @Override
    public Admin loginByEmail(LoginDto dto) throws Exception {
        boolean status = emailService.checkVerificationCode(dto.getEmail(), dto.getCode());
        if (!status) throw new Exception("验证码错误");
        return adminRepository.findAdminByEmail(dto.getEmail());
    }

    @Override
    public List<Admin> findAll() {
        return adminRepository.findAll();
    }

    @Override
    public String createToken(Admin admin, long exp) {
        String rolesString = admin.getRoles();
        String[] roles = rolesString != null ? rolesString.split(";") : null;
        // 令牌主体用用户名，与 5.1.3 所述「解析出用户名与角色写入安全上下文」一致
        String subject = admin.getUsername() != null ? admin.getUsername() : admin.getEmail();
        return JwtTokenUtil.createToken(subject, roles, exp);
    }

    @Override
    public void delete(String id) {
        adminRepository.deleteById(id);
    }

}
