import request from '@/utils/axios';

const state = {
  provinces: [],
  cities: [],
  districts: [],
  loading: false,
  error: null
};

const mutations = {
  SET_PROVINCES: (state, provinces) => {
    state.provinces = provinces;
  },
  SET_CITIES: (state, cities) => {
    state.cities = cities;
  },
  SET_DISTRICTS: (state, districts) => {
    state.districts = districts;
  },
  SET_LOADING: (state, loading) => {
    state.loading = loading;
  },
  SET_ERROR: (state, error) => {
    state.error = error;
  }
};

const actions = {
  // 获取省份列表
  async getProvinces({ commit }) {
    commit('SET_LOADING', true);
    commit('SET_ERROR', null);
    try {
      const response = await request({
        url: '/api/regions/provinces',
        method: 'get'
      });
      if (response.code === 200) {
        commit('SET_PROVINCES', response.data);
        return response.data;
      }
      throw new Error(response.message || '获取省份列表失败');
    } catch (error) {
      commit('SET_ERROR', error.message);
      return Promise.reject(error);
    } finally {
      commit('SET_LOADING', false);
    }
  },

  // 获取城市列表
  async getCities({ commit }, provinceId) {
    commit('SET_LOADING', true);
    commit('SET_ERROR', null);
    try {
      const response = await request({
        url: '/api/regions/cities',
        method: 'get',
        params: { provinceId }
      });
      if (response.code === 200) {
        commit('SET_CITIES', response.data);
        return response.data;
      }
      throw new Error(response.message || '获取城市列表失败');
    } catch (error) {
      commit('SET_ERROR', error.message);
      return Promise.reject(error);
    } finally {
      commit('SET_LOADING', false);
    }
  },

  // 获取区县列表
  async getDistricts({ commit }, cityId) {
    commit('SET_LOADING', true);
    commit('SET_ERROR', null);
    try {
      const response = await request({
        url: '/api/regions/districts',
        method: 'get',
        params: { cityId }
      });
      if (response.code === 200) {
        commit('SET_DISTRICTS', response.data);
        return response.data;
      }
      throw new Error(response.message || '获取区县列表失败');
    } catch (error) {
      commit('SET_ERROR', error.message);
      return Promise.reject(error);
    } finally {
      commit('SET_LOADING', false);
    }
  }
};

const getters = {
  provinceList: state => state.provinces,
  cityList: state => state.cities,
  districtList: state => state.districts,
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