import Vue from "vue";
import Vuex from "vuex";
import axios from "@/utils/axios";
import user from "./modules/user";
import product from "./modules/product";
import cart from "./modules/cart";
import order from "./modules/order";
import history from "./modules/history";
import celebrity from "./modules/celebrity";
import upload from "./modules/upload";
import hanfuProduct from './modules/hanfuProduct';
import category from './modules/category';
import craft from './modules/craft';
import activity from './modules/activity';
import favorite from './modules/favorite';
import forum from './modules/forum';
import comment from './modules/comment';
import message from './modules/message';
import news from './modules/news';
import address from './modules/address';
import region from './modules/region';
import like from './modules/like';

Vue.use(Vuex);

export default new Vuex.Store({
  state: {
    currentUser: JSON.parse(localStorage.getItem('user')) || null,
  },
  mutations: {
    SET_USER(state, user) {
      state.currentUser = user;
      localStorage.setItem('user', JSON.stringify(user));
      if (user && user.token) {
        localStorage.setItem('token', user.token);
      }
    },
    CLEAR_USER(state) {
      state.currentUser = null;
      localStorage.removeItem('user');
      localStorage.removeItem('token');
    },
  },
  actions: {
    async init({ commit }) {
      const user = JSON.parse(localStorage.getItem('user'));
      const token = localStorage.getItem('token');
      
      if (user && token) {
        // 恢复用户状态
        commit("SET_USER", {
          ...user,
          token: token
        });
        return true;
      }
      return false;
    },
    async login({ commit }, { username, password }) {
      try {
        // 使用 URLSearchParams 构建请求参数
        const params = new URLSearchParams();
        params.append('username', username);
        params.append('password', password);
        
        const response = await axios.post("/api/auth/login", params, {
          headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
          }
        });
        
        if (response.code === 200) {
          // 保存完整的用户信息，包括 token
          const userData = {
            ...response.data.user,
            token: response.data.token
          };
          commit("SET_USER", userData);
          return response;
        }
        throw new Error(response.message);
      } catch (error) {
        throw error;
      }
    },
    async register({ commit }, userData) {
      try {
        const response = await axios.post("/api/auth/register", userData);
        if (response.data.code === 200) {
          return response.data;
        }
        throw new Error(response.data.message);
      } catch (error) {
        throw error;
      }
    },
    async logout({ commit }) {
      try {
        await axios.post("/api/auth/logout");
        commit("CLEAR_USER");
      } catch (error) {
        console.error("Logout error:", error);
      }
    },
    async updatePassword({ state }, { oldPassword, newPassword }) {
      try {
        const response = await axios.post("/api/auth/updatePassword", {
          oldPassword,
          newPassword,
        });
        if (response.data.code === 200) {
          return response.data;
        }
        throw new Error(response.data.message);
      } catch (error) {
        throw error;
      }
    },
  },
  getters: {
    isAuthenticated: (state) => !!state.currentUser && !!state.currentUser.token,
    isAdmin: (state) => state.currentUser && state.currentUser.role === "admin",
    currentUser: (state) => state.currentUser,
  },
  modules: {
    user,
    product,
    cart,
    order,
    history,
    celebrity,
    upload,
    hanfuProduct,
    category,
    craft,
    activity,
    favorite,
    forum,
    comment,
    message,
    news,
    address,
    region,
    like
  },
});
