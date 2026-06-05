import axios from '@/utils/axios';

export default {
  namespaced: true,
  state: {
    histories: [],
    loading: false,
    error: null
  },
  mutations: {
    SET_HISTORIES(state, histories) {
      state.histories = histories;
    },
    SET_LOADING(state, loading) {
      state.loading = loading;
    },
    SET_ERROR(state, error) {
      state.error = error;
    }
  },
  actions: {
    async fetchHistories({ commit }) {
      try {
        commit('SET_LOADING', true);
        const response = await axios.get('/api/history/list', {
          params: {
            current: 1,
            size: 10
          }
        });
        const records = (response.data && response.data.records) || 
                       (response.data && response.data.data && response.data.data.records) || 
                       [];
        commit('SET_HISTORIES', records);
        return response.data;
      } catch (error) {
        console.error('获取汉服历史失败:', error);
        commit('SET_ERROR', error.message);
        commit('SET_HISTORIES', []);
        throw error;
      } finally {
        commit('SET_LOADING', false);
      }
    },
    async fetchHistoryById({ commit }, id) {
      try {
        commit('SET_LOADING', true);
        const response = await axios.get(`/api/history/${id}`);
        
        // 直接返回数据，因为后端直接返回了数据对象
        return response.data;
      } catch (error) {
        console.error('获取历史详情失败:', error);
        commit('SET_ERROR', error.message);
        throw error;
      } finally {
        commit('SET_LOADING', false);
      }
    }
  },
  getters: {
    getHistories: state => state.histories,
    isLoading: state => state.loading,
    getError: state => state.error
  }
}; 