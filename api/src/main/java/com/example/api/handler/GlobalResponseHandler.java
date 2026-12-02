package com.example.api.handler;

import com.example.api.annotation.DisableBaseResponse;
import com.example.api.model.support.ResponseResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/**
 * 统一拦截Controller中所有方法的返回值
 * 封装后返回ResponseResult<T>
 */
@ControllerAdvice(value = "com.example.api.controller")
public class GlobalResponseHandler implements ResponseBodyAdvice<Object> {


    @Override
    public boolean supports(MethodParameter methodParameter, Class c) {
        return !methodParameter.hasParameterAnnotation(DisableBaseResponse.class);
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType contentType,
                                  Class<? extends HttpMessageConverter<?>> converterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {

        // 1. 如果已经是统一返回对象，直接返回
        if (body instanceof ResponseResult) {
            return body;
        }
        // 2. 因为 Spring 已经选定 StringHttpMessageConverter，它只能处理 String
        if (body instanceof String) {
            try {
                // 使用 Jackson 或其他 JSON 工具将 ResponseResult 序列化为 JSON 字符串
                ObjectMapper objectMapper = new ObjectMapper();
                return objectMapper.writeValueAsString(new ResponseResult<>(body));
            } catch (Exception e) {
                throw new RuntimeException("String 类型统一返回封装失败", e);
            }
        }
        // 3. 其他对象类型，直接返回 ResponseResult 对象
        // Spring 会使用 MappingJackson2HttpMessageConverter 处理它
        return body == null ? new ResponseResult<>() : new ResponseResult<>(body);
    }

}
