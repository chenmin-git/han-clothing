import request from '@/utils/axios';

const state = {
  addresses: [],
  loading: false,
  error: null
};

const mutations = {
  SET_ADDRESSES: (state, addresses) => {
    state.addresses = addresses;
  },
  SET_LOADING: (state, loading) => {
    state.loading = loading;
  },
  SET_ERROR: (state, error) => {
    state.error = error;
  }
};

const actions = {
  // 获取地址列表
  fetchAddresses({ commit }) {
    commit('SET_LOADING', true);
    commit('SET_ERROR', null);
    return request({
      url: '/api/addresses',
      method: 'get'
    })
      .then(response => {
        if (response.code === 200) {
          commit('SET_ADDRESSES', response.data);
          return response.data;
        }
        throw new Error(response.message || '获取地址列表失败');
      })
      .catch(error => {
        commit('SET_ERROR', error.message);
        return Promise.reject(error);
      })
      .finally(() => {
        commit('SET_LOADING', false);
      });
  },

  // 添加新地址
  addAddress({ commit, dispatch }, addressData) {
    commit('SET_LOADING', true);
    commit('SET_ERROR', null);
    return request({
      url: '/api/addresses',
      method: 'post',
      data: addressData
    })
      .then(response => {
        if (response.code === 200) {
          // 重新获取地址列表
          dispatch('fetchAddresses');
          return response.data;
        }
        throw new Error(response.message || '添加地址失败');
      })
      .catch(error => {
        commit('SET_ERROR', error.message);
        return Promise.reject(error);
      })
      .finally(() => {
        commit('SET_LOADING', false);
      });
  },

  // 删除地址
  deleteAddress({ commit, dispatch }, addressId) {
    commit('SET_LOADING', true);
    commit('SET_ERROR', null);
    return request({
      url: `/api/addresses/${addressId}`,
      method: 'delete'
    })
      .then(response => {
        if (response.code === 200) {
          // 重新获取地址列表
          dispatch('fetchAddresses');
          return response.data;
        }
        throw new Error(response.message || '删除地址失败');
      })
      .catch(error => {
        commit('SET_ERROR', error.message);
        return Promise.reject(error);
      })
      .finally(() => {
        commit('SET_LOADING', false);
      });
  }
};

const getters = {
  addressList: state => state.addresses,
  loading: state => state.loading,
  error: state => state.error
};

export default {
  namespaced: true,
  state,
  mutations,
  actions,
  getters
}; 