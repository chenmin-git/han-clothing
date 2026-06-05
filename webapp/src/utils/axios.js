import axios from "axios";
import { Message } from "element-ui";
import store from "@/store";
import router from "@/router";

const apiBaseUrl = process.env.VUE_APP_API_URL || "http://127.0.0.1:8084/api";

// 创建 axios 实例
const instance = axios.create({
  baseURL: apiBaseUrl.replace(/\/api$/, ''), // 移除末尾的 /api
  timeout: 10000,
  headers: {
    "Content-Type": "application/json",
    "Accept": "application/json"
  },
  withCredentials: true
});

// 请求拦截器
instance.interceptors.request.use(
  (config) => {
    // 确保所有请求都带有 /api 前缀，除了静态资源请求
    if (!config.url.startsWith('/api/') && !config.url.startsWith('/upload/')) {
      config.url = '/api' + (config.url.startsWith('/') ? config.url : '/' + config.url);
    }

    // 从 localStorage 获取 token
    const satoken = localStorage.getItem("satoken");
    if (satoken) {
      config.headers["Authorization"] = `Bearer ${satoken}`;
      // 确保每次请求都设置最新的 cookie
      document.cookie = `satoken=${satoken}; path=/`;
    }

    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// 响应拦截器
instance.interceptors.response.use(
  (response) => {
    const res = response.data;
    
    // 处理文件下载等特殊响应
    if (response.config.responseType === 'blob') {
      return response;
    }
    
    if (res.code === 200) {
      return res;
    }
    
    // 处理未登录状态
    if (res.code === 401 || response.status === 401) {
      store.dispatch("user/logout");
      Message.warning("请先登录");
      router.push({
        path: '/login',
        query: { redirect: router.currentRoute.fullPath }
      });
      return Promise.reject(new Error(res.message || "未登录"));
    }
    
    // 处理其他业务错误
    const error = new Error(res.message || "请求失败");
    error.code = res.code;
    error.data = res.data;
    Message.error(error.message);
    return Promise.reject(error);
  },
  (error) => {
    if (error.response) {
      const res = error.response;
      switch (res.status) {
        case 401:
          store.dispatch("user/logout");
          Message.warning("请先登录");
          router.push({
            path: '/login',
            query: { redirect: router.currentRoute.fullPath }
          });
          break;
        case 403:
          Message.error("没有权限访问该资源");
          break;
        case 404:
          Message.error("请求的资源不存在");
          break;
        case 431:
          store.dispatch("user/logout");
          Message.error("认证信息已过期，请重新登录");
          router.push('/login');
          break;
        case 500:
          Message.error((res.data && res.data.message) || "系统内部错误");
          break;
        default:
          Message.error((res.data && res.data.message) || "请求失败");
      }
    } else if (error.request) {
      Message.error("无法连接到服务器，请检查网络连接");
    } else {
      Message.error(error.message || "请求配置错误");
    }
    return Promise.reject(error);
  }
);

export default instance;
