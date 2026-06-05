import axios from '@/utils/axios';

const state = {
  dashboardStatistics: null,
  salesRank: [],
  salesTrend: [],
  categoryDistribution: [],
  userGrowth: []
};

const mutations = {
  SET_DASHBOARD_STATISTICS(state, data) {
    state.dashboardStatistics = data;
  },
  SET_SALES_RANK(state, data) {
    state.salesRank = data;
  },
  SET_SALES_TREND(state, data) {
    state.salesTrend = data;
  },
  SET_CATEGORY_DISTRIBUTION(state, data) {
    state.categoryDistribution = data;
  },
  SET_USER_GROWTH(state, data) {
    state.userGrowth = data;
  }
};

const actions = {
  // 获取看板统计数据
  async fetchDashboardStatistics({ commit }) {
    try {
      const response = await axios.get('/api/admin/dashboard/statistics');
      if (response.code === 200) {
        commit('SET_DASHBOARD_STATISTICS', response.data);
        return response.data;
      }
      return Promise.reject(new Error(response.message));
    } catch (error) {
      throw error;
    }
  },

  // 获取销量排行数据
  async fetchSalesRank({ commit }) {
    try {
      const response = await axios.get('/api/admin/dashboard/sales-rank');
      if (response.code === 200) {
        commit('SET_SALES_RANK', response.data);
        return response.data;
      }
      return Promise.reject(new Error(response.message));
    } catch (error) {
      throw error;
    }
  },

  // 获取销售趋势数据
  async fetchSalesTrend({ commit }, timeRange) {
    try {
      const response = await axios.get('/api/admin/dashboard/sales-trend', {
        params: { timeRange }
      });
      if (response.code === 200) {
        commit('SET_SALES_TREND', response.data);
        return response.data;
      }
      return Promise.reject(new Error(response.message));
    } catch (error) {
      throw error;
    }
  },

  // 获取分类占比数据
  async fetchCategoryDistribution({ commit }) {
    try {
      const response = await axios.get('/api/admin/dashboard/category-distribution');
      if (response.code === 200) {
        commit('SET_CATEGORY_DISTRIBUTION', response.data);
        return response.data;
      }
      return Promise.reject(new Error(response.message));
    } catch (error) {
      throw error;
    }
  },

  // 获取用户增长数据
  async fetchUserGrowth({ commit }) {
    try {
      const response = await axios.get('/api/admin/dashboard/user-growth');
      if (response.code === 200) {
        commit('SET_USER_GROWTH', response.data);
        return response.data;
      }
      return Promise.reject(new Error(response.message));
    } catch (error) {
      throw error;
    }
  }
};

const getters = {
  dashboardStatistics: state => state.dashboardStatistics,
  salesRank: state => state.salesRank,
  salesTrend: state => state.salesTrend,
  categoryDistribution: state => state.categoryDistribution,
  userGrowth: state => state.userGrowth
};

export default {
  namespaced: true,
  state,
  mutations,
  actions,
  getters
}; 