import axios from '@/utils/axios';

export default {
  namespaced: true,
  state: {
    loading: false,
    error: null
  },
  mutations: {
    SET_LOADING(state, loading) {
      state.loading = loading;
    },
    SET_ERROR(state, error) {
      state.error = error;
    }
  },
  actions: {
    async uploadProductImage({ commit }, file) {
      try {
        commit('SET_LOADING', true);
        const formData = new FormData();
        formData.append('file', file);
        const response = await axios.post('/api/upload/product', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        });
        return response.data;
      } catch (error) {
        console.error('上传汉服图片失败:', error);
        commit('SET_ERROR', error.message);
        throw error;
      } finally {
        commit('SET_LOADING', false);
      }
    },
    async uploadHistoryImage({ commit }, file) {
      try {
        commit('SET_LOADING', true);
        const formData = new FormData();
        formData.append('file', file);
        const response = await axios.post('/api/upload/history', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        });
        return response.data;
      } catch (error) {
        console.error('上传历史图片失败:', error);
        commit('SET_ERROR', error.message);
        throw error;
      } finally {
        commit('SET_LOADING', false);
      }
    },
    async uploadCelebrityImage({ commit }, file) {
      try {
        commit('SET_LOADING', true);
        const formData = new FormData();
        formData.append('file', file);
        const response = await axios.post('/api/upload/celebrity', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        });
        return response.data;
      } catch (error) {
        console.error('上传名人图片失败:', error);
        commit('SET_ERROR', error.message);
        throw error;
      } finally {
        commit('SET_LOADING', false);
      }
    },
    async deleteFile({ commit }, filePath) {
      try {
        commit('SET_LOADING', true);
        const response = await axios.delete('/api/upload', {
          params: { filePath }
        });
        return response.data;
      } catch (error) {
        console.error('删除文件失败:', error);
        commit('SET_ERROR', error.message);
        throw error;
      } finally {
        commit('SET_LOADING', false);
      }
    }
  },
  getters: {
    isLoading: state => state.loading,
    getError: state => state.error
  }
}; 