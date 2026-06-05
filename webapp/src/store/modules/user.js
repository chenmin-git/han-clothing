import axios from "@/utils/axios";

const state = {
  userList: [],
  total: 0,
  token: localStorage.getItem("token") || "",
  userInfo: JSON.parse(localStorage.getItem("userInfo") || "null"),
  isLoggedIn: false
};

const mutations = {
  SET_USER_LIST(state, { records, total }) {
    state.userList = records;
    state.total = total;
  },
  SET_TOKEN(state, token) {
    state.token = token;
    if (token) {
      localStorage.setItem("token", token);
    } else {
      localStorage.removeItem("token");
    }
  },
  SET_USER_INFO(state, userInfo) {
    state.userInfo = userInfo;
    if (userInfo) {
      localStorage.setItem("userInfo", JSON.stringify(userInfo));
    } else {
      localStorage.removeItem("userInfo");
    }
  },
  SET_LOGIN_STATUS(state, status) {
    state.isLoggedIn = status;
  }
};

const actions = {
  async fetchUserList({ commit }, params) {
    try {
      const response = await axios.get("/api/admin/users/list", { params });
      if (response.code === 200) {
        commit("SET_USER_LIST", response.data);
        return response;
      }
      return Promise.reject(new Error(response.message));
    } catch (error) {
      throw error;
    }
  },

  async createUser({ dispatch }, userData) {
    try {
      const response = await axios.post("/api/admin/users", userData);
      if (response.code === 200) {
        return response;
      }
      return Promise.reject(new Error(response.message));
    } catch (error) {
      throw error;
    }
  },

  async updateUser({ dispatch }, userData) {
    try {
      const response = await axios.put(
        `/api/admin/users/${userData.id}`,
        userData
      );
      if (response.code === 200) {
        return response;
      }
      return Promise.reject(new Error(response.message));
    } catch (error) {
      throw error;
    }
  },

  async deleteUser({ dispatch }, userId) {
    try {
      const response = await axios.delete(`/api/admin/users/${userId}`);
      if (response.code === 200) {
        return response;
      }
      return Promise.reject(new Error(response.message));
    } catch (error) {
      throw error;
    }
  },

  async resetUserPassword({ dispatch }, userId) {
    try {
      const response = await axios.post(
        `/api/admin/users/${userId}/reset-password`
      );
      if (response.code === 200) {
        return response;
      }
      return Promise.reject(new Error(response.message));
    } catch (error) {
      throw error;
    }
  },

  // 登录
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
        const token = response.data.token;
        
        // 保存 token 到 localStorage
        localStorage.setItem('satoken', token);
        
        // 设置 cookie
        document.cookie = `satoken=${token}; path=/`;
        
        // 保存到 Vuex store
        commit("SET_TOKEN", token);
        commit("SET_USER_INFO", response.data.user);
        commit("SET_LOGIN_STATUS", true);
        
        return response;
      }
      return Promise.reject(new Error(response.message));
    } catch (error) {
      return Promise.reject(error);
    }
  },

  // 注册
  async register({ commit }, registerForm) {
    try {
      const response = await axios.post("/api/auth/register", registerForm, {
        headers: {
          'Content-Type': 'application/json'
        }
      });
      
      if (response.code === 200) {
        return response;
      }
      return Promise.reject(new Error(response.message));
    } catch (error) {
      return Promise.reject(error);
    }
  },

  // 登出
  async logout({ commit }) {
    try {
      // 清除本地存储的认证信息
      localStorage.removeItem("token");
      localStorage.removeItem("satoken");
      localStorage.removeItem("userInfo");
      
      // 清除 cookie
      document.cookie = "satoken=; path=/; expires=Thu, 01 Jan 1970 00:00:00 GMT";
      
      // 清除 Vuex store 中的状态
      commit("SET_TOKEN", "");
      commit("SET_USER_INFO", null);
      commit("SET_LOGIN_STATUS", false);
      
      return true;
    } catch (error) {
      console.error("登出失败:", error);
      return false;
    }
  },

  // 检查登录状态
  async checkLoginStatus({ commit, state }) {
    try {
      // 如果没有token，直接返回未登录状态
      if (!state.token) {
        commit("SET_LOGIN_STATUS", false);
        return false;
      }
      const response = await axios.get("/auth/status");
      
      if (response.code === 200 && response.data) {
        // 确保用户信息包含角色信息
        const userInfo = {
          ...response.data,
          role: response.data.role || 'user' // 设置默认角色
        };
        commit("SET_USER_INFO", userInfo);
        commit("SET_LOGIN_STATUS", true);
        
        // 等待状态更新完成
        await new Promise(resolve => setTimeout(resolve, 0));
        return true;
      } else {
        console.log('登录状态检查失败，清除登录信息');
        // 如果状态检查失败，清除登录信息
        commit("SET_TOKEN", "");
        commit("SET_USER_INFO", null);
        commit("SET_LOGIN_STATUS", false);
        return false;
      }
    } catch (error) {
      console.error("检查登录状态失败:", error);
      // 发生错误时，清除登录信息
      commit("SET_TOKEN", "");
      commit("SET_USER_INFO", null);
      commit("SET_LOGIN_STATUS", false);
      return false;
    }
  },

  // 更新密码
  async updatePassword({ commit }, { oldPassword, newPassword }) {
    try {
      const response = await axios.post("/api/auth/updatePassword", {
        oldPassword,
        newPassword,
      });
      if (response.code === 200) {
        return response;
      }
      return Promise.reject(new Error(response.message));
    } catch (error) {
      throw error;
    }
  }
};

const getters = {
  isAuthenticated: state => state.isLoggedIn,
  currentUser: state => state.userInfo,
  isAdmin: state => state.userInfo && state.userInfo.role === "admin"
};

export default {
  namespaced: true,
  state,
  mutations,
  actions,
  getters
};
