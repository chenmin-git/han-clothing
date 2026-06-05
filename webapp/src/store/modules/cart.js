var request = require('@/utils/axios').default;

var state = {
  items: [],
  loading: false,
  error: null
};

var mutations = {
  SET_ITEMS: function(state, items) {
    state.items = items;
  },
  SET_LOADING: function(state, loading) {
    state.loading = loading;
  },
  SET_ERROR: function(state, error) {
    state.error = error;
  }
};

var getters = {
  cartItems: function(state) {
    return state.items;
  },
  cartCount: function(state) {
    return state.items.length;
  },
  cartTotal: function(state) {
    return state.items.reduce(function(total, item) {
      return total + item.price * item.quantity;
    }, 0);
  },
  isLoading: function(state) {
    return state.loading;
  },
  getError: function(state) {
    return state.error;
  }
};

var actions = {
  fetchCartItems: function(context) {
    context.commit('SET_LOADING', true);
    context.commit('SET_ERROR', null);
    return request.get('/api/cart/list')
      .then(function(response) {
        context.commit('SET_ITEMS', response.data || []);
        return response.data;
      })
      .catch(function(error) {
        context.commit('SET_ERROR', error.message);
        console.error('获取购物车失败:', error);
        return Promise.reject(error);
      })
      .finally(function() {
        context.commit('SET_LOADING', false);
      });
  },

  addToCart: function(context, payload) {
    context.commit('SET_LOADING', true);
    context.commit('SET_ERROR', null);
    var params = new URLSearchParams();
    params.append('productId', payload.productId);
    params.append('quantity', payload.quantity);
    
    return request.post('/api/cart/add', params, {
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded'
      }
    })
      .then(function() {
        return context.dispatch('fetchCartItems');
      })
      .catch(function(error) {
        context.commit('SET_ERROR', error.message);
        console.error('添加购物车失败:', error);
        return Promise.reject(error);
      })
      .finally(function() {
        context.commit('SET_LOADING', false);
      });
  },

  updateCartItem: function(context, payload) {
    context.commit('SET_LOADING', true);
    context.commit('SET_ERROR', null);
    var params = new URLSearchParams();
    params.append('productId', payload.itemId);
    params.append('quantity', payload.quantity);

    return request.put('/api/cart/update', params, {
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded'
      }
    })
      .then(function() {
        return context.dispatch('fetchCartItems');
      })
      .catch(function(error) {
        context.commit('SET_ERROR', error.message);
        console.error('更新购物车失败:', error);
        return Promise.reject(error);
      })
      .finally(function() {
        context.commit('SET_LOADING', false);
      });
  },

  removeFromCart: function(context, itemId) {
    context.commit('SET_LOADING', true);
    context.commit('SET_ERROR', null);
    var params = new URLSearchParams();
    params.append('productId', itemId);

    return request.delete('/api/cart/remove', {
      params: params
    })
      .then(function() {
        return context.dispatch('fetchCartItems');
      })
      .catch(function(error) {
        context.commit('SET_ERROR', error.message);
        console.error('删除购物车失败:', error);
        return Promise.reject(error);
      })
      .finally(function() {
        context.commit('SET_LOADING', false);
      });
  },

  clearCart: function(context) {
    context.commit('SET_LOADING', true);
    context.commit('SET_ERROR', null);
    return request.delete('/api/cart/clear')
      .then(function() {
        context.commit('SET_ITEMS', []);
      })
      .catch(function(error) {
        context.commit('SET_ERROR', error.message);
        console.error('清空购物车失败:', error);
        return Promise.reject(error);
      })
      .finally(function() {
        context.commit('SET_LOADING', false);
      });
  }
};

module.exports = {
  namespaced: true,
  state: state,
  mutations: mutations,
  getters: getters,
  actions: actions
}; 