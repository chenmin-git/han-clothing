import axios from '@/utils/axios';

export default {
  namespaced: true,
  state: {
    celebrities: [],
    loading: false,
    error: null,
    total: 0
  },
  mutations: {
    SET_CELEBRITIES(state, celebrities) {
      state.celebrities = celebrities;
    },
    SET_LOADING(state, loading) {
      state.loading = loading;
    },
    SET_ERROR(state, error) {
      state.error = error;
    },
    SET_TOTAL(state, total) {
      state.total = total;
    }
  },
  actions: {
    async fetchCelebrities({ commit }, { page = 1, pageSize = 10 } = {}) {
      try {
        commit('SET_LOADING', true);
        const response = await axios.get('/api/celebrity/list', {
          params: {
            current: page,
            size: pageSize
          }
        });
        
        
        if (response && response.code === 200) {
          const data = response.data;
          if (!data) {
            throw new Error('返回数据格式错误');
          }
          const { records, total } = data;
          if (!records) {
            throw new Error('返回数据格式错误');
          }
          
          commit('SET_CELEBRITIES', records);
          commit('SET_TOTAL', total || records.length);
        } else {
          throw new Error((response.data && response.data.message) || '获取名人列表失败');
        }
      } catch (error) {
        commit('SET_ERROR', error.message);
        commit('SET_CELEBRITIES', []);
        commit('SET_TOTAL', 0);
        throw error;
      } finally {
        commit('SET_LOADING', false);
      }
    },
    async fetchCelebrityById({ commit }, id) {
      try {
        if (!id) {
          throw new Error('名人ID不能为空');
        }
        
        commit('SET_LOADING', true);
        const response = await axios.get(`/api/celebrity/${id}`);
        console.log('API Response:', response);
        
        if (response && response.code === 200) {
          const data = response.data;
          if (!data) {
            throw new Error('返回数据格式错误');
          }
          return data;
        } else {
          throw new Error((response.data && response.data.message) || '获取名人详情失败');
        }
      } catch (error) {
        console.error('获取名人详情失败:', error);
        commit('SET_ERROR', (error && error.message) || '获取名人详情失败');
        throw error;
      } finally {
        commit('SET_LOADING', false);
      }
    }
  },
  getters: {
    getCelebrities: state => state.celebrities,
    isLoading: state => state.loading,
    getError: state => state.error,
    getTotal: state => state.total
  }
}; 