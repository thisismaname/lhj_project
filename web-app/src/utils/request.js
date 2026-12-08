import axios from "axios"
import {message} from 'ant-design-vue'
import router from '../router/index'

// 创建统一请求实例：集中配置接口前缀与超时时间
const service = axios.create({
    // 生产构建走 Nginx 同源反向代理（/api）；本地开发直连后端 8081
    baseURL: process.env.NODE_ENV === 'production'
        ? '/api'
        : 'http://localhost:8081/api',
    timeout: 50000,
});

// 请求拦截器：请求发出前从本地取出令牌并注入请求头
service.interceptors.request.use(
    (config) => {
        // 动态从 localStorage 获取 token
        const token = localStorage.getItem("token");
        if (token) {
            // 标准格式：Bearer <token>
            // 注意：确保 key 是 'Authorization' (大小写敏感，通常首字母大写)
            config.headers['Authorization'] = `${token}`;
        }
        return config;
    },
    (error) => {
        return Promise.reject(error);
    }
);

// 响应拦截器：统一解包后端返回结构，集中处理业务失败与异常
service.interceptors.response.use(
    response => {
        const res = response.data;
        //判断response状态
        if (!res.status) message.error('请求错误: ' + res.msg)
        if (res.code === 401) {
            // 令牌缺失或已过期：清理本地登录态并回到登录页
            localStorage.removeItem('token')
            localStorage.removeItem('user')
            if (router.currentRoute.path !== '/login') {
                router.push('/login').catch(() => {
                })
            }
        } else if (res.code === 403) {
            router.push('/403').catch(() => {
            })
        }
        return res
    },

    error => {
        message.error(error)
        router.push('/500').catch(() => {
        })
        return Promise.reject(error)
    }
);

export default service