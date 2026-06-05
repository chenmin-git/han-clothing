import request from '@/utils/axios';

export default {
  namespaced: true,
  
  state: {
    categoryList: [],
    total: 0,
    currentCategory: null
  },

  mutations: {
    SET_CATEGORY_LIST: function(state, payload) {
      if (Array.isArray(payload)) {
        state.categoryList = payload;
        state.total = payload.length;
      } else if (payload.records) {
        state.categoryList = payload.records;
        state.total = payload.total;
      }
    },
    SET_CURRENT_CATEGORY: function(state, category) {
      state.currentCategory = category;
    }
  },

  actions: {
    fetchCategoryList: function(context, params) {
      return request.get('/api/category/page', {
        params: {
          pageNum: params.page || 1,
          pageSize: params.size || 10
        }
      }).then(function(response) {
        if (response.data && response.data.records) {
          context.commit('SET_CATEGORY_LIST', response.data);
          return response.data;
        } else {
          console.error('Invalid response format:', response.data);
          return Promise.reject(new Error('Invalid response format'));
        }
      }).catch(function(error) {
        console.error('Failed to fetch category list:', error);
        return Promise.reject(error);
      });
    },

    getCategoryDetail: function(context, id) {
      return request.get('/api/category/' + id).then(function(response) {
        context.commit('SET_CURRENT_CATEGORY', response.data);
        return response.data;
      });
    },

    createCategory: function(context, categoryData) {
      return request.post('/api/category', categoryData).then(function(response) {
        return response.data;
      });
    },

    updateCategory: function(context, payload) {
      return request.put('/api/category/' + payload.id, payload.data).then(function(response) {
        return response.data;
      });
    },

    deleteCategory: function(context, id) {
      return request.delete('/api/category/' + id).then(function(response) {
        return response.data;
      });
    },

    fetchAllCategories: async function({ commit }) {
      const res = await request.get('/api/category/list');
      if (Array.isArray(res.data)) {
        commit('SET_CATEGORY_LIST', res.data);
      } else if (res.data && res.data.records) {
        commit('SET_CATEGORY_LIST', res.data);
      }
      return res.data;
    }
  },

  getters: {
    categoryList: function(state) {
      return state.categoryList;
    },
    total: function(state) {
      return state.total;
    },
    currentCategory: function(state) {
      return state.currentCategory;
    }
  }
}; 