package com.example.api.security;

import com.example.api.model.support.ResponseResult;
import com.example.api.utils.JwtTokenUtil;
import com.example.api.utils.ResponseUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 从Request的Authorization Header 获取Jwt
 * 解析Jwt授权发放token
 */
public class JwtAuthorizationFilter extends BasicAuthenticationFilter {

    /**
     * 免认证的公共接口：初始化、初始化状态查询、登录、发送验证码。
     * 对应论文 5.1.3「过滤器负责认证，先放行登录、初始化等公共接口」。
     * <p>
     * 注意：初始化接口必须在此放行，否则会出现「没有账号就登录不了、
     * 登录不了就建不了账号」的死循环。
     */
    private static final String[] PUBLIC_APIS = {
            "/api/admin/init",
            "/api/admin/hasInit",
            "/api/admin/login",
            "/api/admin/sendEmail"
    };

    public JwtAuthorizationFilter(AuthenticationManager authenticationManager) {
        super(authenticationManager);
    }

    private boolean isPublicApi(String uri) {
        for (String api : PUBLIC_APIS) {
            if (api.equals(uri)) return true;
        }
        return false;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        // 公共接口直接放行，不校验令牌
        if (isPublicApi(request.getRequestURI())) {
            super.doFilterInternal(request, response, chain);
            return;
        }

        // 从Request Header取出令牌
        String token = request.getHeader(JwtTokenUtil.TOKEN_HEADER);
        // 无令牌或格式非法：直接返回 401
        if (!JwtTokenUtil.checkToken(token)) {
            ResponseUtil.writeJson(response, new ResponseResult<>(401, "未提供有效令牌"));
            return;
        }
        // 判断令牌是否过期，过期则直接返回未授权结果
        if (JwtTokenUtil.isExpiration(token)) {
            ResponseUtil.writeJson(response, new ResponseResult<>(403, "令牌已过期, 请重新登录"));
            return;
        }
        // 解析token，并且写入安全上下文
        String username = JwtTokenUtil.getUsername(token);
        List<String> tokenRoles = JwtTokenUtil.getTokenRoles(token);
        ArrayList<SimpleGrantedAuthority> roles = new ArrayList<>();
        for (String role : tokenRoles) {
            roles.add(new SimpleGrantedAuthority(role));
        }
        // 向SpringSecurity的Context中加入认证信息
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(username, null, roles));

        super.doFilterInternal(request, response, chain);
    }
}
