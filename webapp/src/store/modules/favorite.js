var request = require('@/utils/axios').default;

var state = {
  favoriteStatus: {},  // 存储收藏状态，格式: { targetType_targetId: boolean }
  favoriteCounts: {}   // 存储收藏数量，格式: { targetType_targetId: number }
};

var mutations = {
  SET_FAVORITE_STATUS: function(state, payload) {
    var targetType = payload.targetType;
    var targetId = payload.targetId;
    var status = payload.status;
    var count = payload.count;
    state.favoriteStatus[targetType + '_' + targetId] = status;
    state.favoriteCounts[targetType + '_' + targetId] = count;
  }
};

var actions = {
  getFavorites: function(context, payload) {
    return request.get('/api/favorites/' + payload.type, {
      params: {
        page: payload.page,
        pageSize: payload.pageSize
      }
    });
  },

  toggleFavorite: function(context, payload) {
    var commit = context.commit;
    var state = context.state;
    var targetType = payload.targetType;
    var targetId = payload.targetId;
    var key = targetType + '_' + targetId;
    var isFavorited = state.favoriteStatus[key];

    // 验证目标类型是否支持
    const supportedTypes = ['product', 'activity', 'celebrity', 'craft', 'history', 'topic'];
    if (!supportedTypes.includes(targetType)) {
      return Promise.reject(new Error('不支持的目标类型'));
    }

    var method = isFavorited ? 'delete' : 'post';
    var url = '/api/favorites/' + targetType + '/' + targetId;

    return request[method](url)
      .then(function() {
        return request.get('/api/favorites/' + targetType + '/' + targetId);
      })
      .then(function(response) {
        commit('SET_FAVORITE_STATUS', {
          targetType: targetType,
          targetId: targetId,
          status: response.data.isFavorited,
          count: response.data.count
        });
        return response;
      });
  },

  checkFavoriteStatus: function(context, payload) {
    var commit = context.commit;
    var targetType = payload.targetType;
    var targetId = payload.targetId;
    
    // 验证目标类型是否支持
    const supportedTypes = ['product', 'activity', 'celebrity', 'craft', 'history', 'topic'];
    if (!supportedTypes.includes(targetType)) {
      return Promise.reject(new Error('不支持的目标类型'));
    }
    
    return request.get('/api/favorites/' + targetType + '/' + targetId)
      .then(function(response) {
        commit('SET_FAVORITE_STATUS', {
          targetType: targetType,
          targetId: targetId,
          status: response.data.isFavorited,
          count: response.data.count
        });
        return response.data;
      });
  },

  addFavorite: function(context, payload) {
    const targetType = payload.targetType;
    const targetId = payload.targetId;
    return request.post('/api/favorites/' + targetType + '/' + targetId)
      .then(function() {
        return context.dispatch('checkFavoriteStatus', payload);
      });
  },

  removeFavorite: function(context, payload) {
    const targetType = payload.targetType;
    const targetId = payload.targetId;
    return request.delete('/api/favorites/' + targetType + '/' + targetId)
      .then(function() {
        return context.dispatch('checkFavoriteStatus', payload);
      });
  }
};

var getters = {
  getFavoriteStatus: function(state) {
    return function(targetType, targetId) {
      return state.favoriteStatus[targetType + '_' + targetId] || false;
    };
  },
  getFavoriteCount: function(state) {
    return function(targetType, targetId) {
      return state.favoriteCounts[targetType + '_' + targetId] || 0;
    };
  }
};

module.exports = {
  namespaced: true,
  state: state,
  mutations: mutations,
  actions: actions,
  getters: getters
}; 