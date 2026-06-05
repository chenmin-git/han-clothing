import request from '@/utils/axios';

const state = {
  orders: [],
  currentOrder: null,
  loading: false,
  error: null,
  total: 0,
  page: 1,
  size: 10
};

const mutations = {
  SET_ORDERS: (state, data) => {
    state.orders = data.records;
    state.total = data.total;
    state.size = data.size;
    state.page = data.current;
  },
  SET_CURRENT_ORDER: (state, order) => {
    state.currentOrder = order;
  },
  SET_LOADING: (state, loading) => {
    state.loading = loading;
  },
  SET_ERROR: (state, error) => {
    state.error = error;
  }
};

const actions = {
  // 创建订单
  createOrder({ commit }, orderData) {
    commit('SET_LOADING', true);
    commit('SET_ERROR', null);
    return request({
      url: '/api/orders/create',
      method: 'post',
      data: orderData
    })
      .then(response => {
        if (response.code === 200) {
          commit('SET_CURRENT_ORDER', response.data);
          return response.data;
        }
        throw new Error(response.message || '创建订单失败');
      })
      .catch(error => {
        commit('SET_ERROR', error.message);
        return Promise.reject(error);
      })
      .finally(() => {
        commit('SET_LOADING', false);
      });
  },

  // 获取订单列表
  getOrders({ commit }, { page = 1, size = 10, status } = {}) {
    commit('SET_LOADING', true);
    commit('SET_ERROR', null);
    return request({
      url: '/api/orders',
      method: 'get',
      params: { page, size, status }
    })
      .then(response => {
        if (response.code === 200) {
          commit('SET_ORDERS', response.data);
          return response.data;
        }
        throw new Error(response.message || '获取订单列表失败');
      })
      .catch(error => {
        commit('SET_ERROR', error.message);
        return Promise.reject(error);
      })
      .finally(() => {
        commit('SET_LOADING', false);
      });
  },

  // 获取订单详情
  getOrderDetail({ commit }, orderId) {
    commit('SET_LOADING', true);
    commit('SET_ERROR', null);
    return request({
      url: `/api/orders/${orderId}`,
      method: 'get'
    })
      .then(response => {
        if (response.code === 200) {
          commit('SET_CURRENT_ORDER', response.data);
          return response.data;
        }
        throw new Error(response.message || '获取订单详情失败');
      })
      .catch(error => {
        commit('SET_ERROR', error.message);
        return Promise.reject(error);
      })
      .finally(() => {
        commit('SET_LOADING', false);
      });
  },

  // 取消订单
  cancelOrder({ commit, dispatch }, orderId) {
    commit('SET_LOADING', true);
    commit('SET_ERROR', null);
    return request({
      url: `/api/orders/${orderId}/cancel`,
      method: 'post'
    })
      .then(response => {
        if (response.code === 200) {
          // 刷新订单列表
          dispatch('getOrders');
          return response.data;
        }
        throw new Error(response.message || '取消订单失败');
      })
      .catch(error => {
        commit('SET_ERROR', error.message);
        return Promise.reject(error);
      })
      .finally(() => {
        commit('SET_LOADING', false);
      });
  },

  // 确认收货
  confirmOrder({ commit, dispatch }, orderId) {
    commit('SET_LOADING', true);
    commit('SET_ERROR', null);
    return request({
      url: `/api/orders/${orderId}/confirm`,
      method: 'post'
    })
      .then(response => {
        if (response.code === 200) {
          // 刷新订单列表
          dispatch('getOrders');
          return response.data;
        }
        throw new Error(response.message || '确认收货失败');
      })
      .catch(error => {
        commit('SET_ERROR', error.message);
        return Promise.reject(error);
      })
      .finally(() => {
        commit('SET_LOADING', false);
      });
  },

  // 支付订单
  async payOrder({ commit }, { orderId, paymentMethod }) {
    try {
      const response = await request({
        url: `/api/orders/${orderId}/pay`,
        method: 'post',
        data: { paymentMethod }
      });
      commit("UPDATE_ORDER_STATUS", { orderId, status: "PAID" });
      return response.data;
    } catch (error) {
      throw error;
    }
  },

  // 删除订单
  async deleteOrder({ commit }, orderId) {
    try {
      const response = await request.delete(`/api/orders/${orderId}`);
      return response.data;
    } catch (error) {
      throw error;
    }
  },

  // 管理员：更新订单状态
  async updateOrderStatus({ commit }, { orderId, status }) {
    try {
      const response = await request.put(`/api/admin/orders/${orderId}/status`, {
        status,
      });
      commit("UPDATE_ORDER_STATUS", { orderId, status });
      return response.data;
    } catch (error) {
      throw error;
    }
  },

  async shipOrder({ dispatch }, { orderId, expressCompany, expressNo }) {
    try {
      const response = await request.put(`/api/admin/orders/${orderId}/ship`, {
        expressCompany,
        expressNo
      });
      if (response.code === 200) {
        return response.data;
      }
      return Promise.reject(new Error(response.message));
    } catch (error) {
      throw error;
    }
  },

  // 管理员获取订单列表
  async getOrderList({ commit }, params) {
    commit('SET_LOADING', true);
    commit('SET_ERROR', null);
    try {
      const response = await request({
        url: '/api/orders/admin/list',
        method: 'get',
        params
      });
      if (response.code === 200) {
        commit('SET_ORDERS', response.data);
        return {
          list: response.data.records,
          total: response.data.total
        };
      }
      throw new Error(response.message || '获取订单列表失败');
    } catch (error) {
      commit('SET_ERROR', error.message);
      throw error;
    } finally {
      commit('SET_LOADING', false);
    }
  },
};

const getters = {
  orderList: state => state.orders,
  currentOrder: state => state.currentOrder,
  loading: state => state.loading,
  error: state => state.error,
  total: state => state.total
};

export default {
  namespaced: true,
  state,
  mutations,
  actions,
  getters
};
