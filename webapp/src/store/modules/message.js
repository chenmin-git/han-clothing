import axios from '@/utils/axios';

const state = {
  messages: [],
  total: 0,
  loading: false,
  currentMessage: null
};

const mutations = {
  SET_MESSAGES(state, { records, total }) {
    state.messages = records;
    state.total = total;
  },
  SET_LOADING(state, loading) {
    state.loading = loading;
  },
  SET_CURRENT_MESSAGE(state, message) {
    state.currentMessage = message;
  }
};

const actions = {
  async fetchMessages({ commit }, { page = 1, pageSize = 10, status = null } = {}) {
    commit('SET_LOADING', true);
    try {
      const params = { page, pageSize };
      if (status !== null) {
        params.status = status;
      }
      const { data } = await axios.get('/api/messages', { params });
      commit('SET_MESSAGES', data);
    } catch (error) {
      console.error('获取留言列表失败:', error);
      throw error;
    } finally {
      commit('SET_LOADING', false);
    }
  },

  async fetchUserMessages({ commit }, { userEmail, page = 1, pageSize = 10 } = {}) {
    commit('SET_LOADING', true);
    try {
      const { data } = await axios.get('/api/messages/user', {
        params: { userEmail, page, pageSize }
      });
      commit('SET_MESSAGES', data);
    } catch (error) {
      console.error('获取用户留言列表失败:', error);
      throw error;
    } finally {
      commit('SET_LOADING', false);
    }
  },

  async createMessage({ dispatch }, message) {
    try {
      await axios.post('/api/messages', message);
      dispatch('fetchMessages');
    } catch (error) {
      console.error('创建留言失败:', error);
      throw error;
    }
  },

  async updateMessageStatus({ dispatch }, { id, status }) {
    try {
      await axios.put(`/api/messages/${id}/status`, null, { params: { status } });
      dispatch('fetchMessages');
    } catch (error) {
      console.error('更新留言状态失败:', error);
      throw error;
    }
  },

  async replyMessage({ dispatch }, { id, replyContent }) {
    try {
      await axios.put(`/api/messages/${id}/reply`, null, { params: { replyContent } });
      dispatch('fetchMessages');
    } catch (error) {
      console.error('回复留言失败:', error);
      throw error;
    }
  },

  async deleteMessage({ dispatch }, id) {
    try {
      await axios.delete(`/api/messages/${id}`);
      dispatch('fetchMessages');
    } catch (error) {
      console.error('删除留言失败:', error);
      throw error;
    }
  }
};

export default {
  namespaced: true,
  state,
  mutations,
  actions
}; 