var axios = require('@/utils/axios').default;

var state = {
  activities: [],
  total: 0,
  currentActivity: null
};

var mutations = {
  SET_ACTIVITIES: function(state, data) {
    if (data && data.records) {
      state.activities = data.records;
      state.total = data.total;
    } else {
      console.error('Invalid data format:', data);
      state.activities = [];
      state.total = 0;
    }
  },
  SET_CURRENT_ACTIVITY: function(state, activity) {
    state.currentActivity = activity;
  },
  UPDATE_ACTIVITY: function(state, updatedActivity) {
    var index = state.activities.findIndex(function(activity) {
      return activity.id === updatedActivity.id;
    });
    if (index !== -1) {
      state.activities.splice(index, 1, updatedActivity);
    }
  },
  ADD_ACTIVITY: function(state, activity) {
    state.activities.unshift(activity);
    state.total++;
  },
  DELETE_ACTIVITY: function(state, activityId) {
    var index = state.activities.findIndex(function(activity) {
      return activity.id === activityId;
    });
    if (index !== -1) {
      state.activities.splice(index, 1);
      state.total--;
    }
  }
};

var actions = {
  // 获取活动列表
  getActivityList: function(context, params) {
    return axios.get('/api/activity/page', {
      params: {
        pageNum: params.page || 1,
        pageSize: params.pageSize || 10,
        title: params.title || undefined,
        status: params.status || undefined
      }
    }).then(function(response) {
      console.log('Activity list response:', response);
      if (response.data) {
        context.commit('SET_ACTIVITIES', response.data);
        return response.data;
      } else {
        throw new Error('Invalid response format');
      }
    }).catch(function(error) {
      console.error('Failed to fetch activity list:', error);
      context.commit('SET_ACTIVITIES', { records: [], total: 0 });
      throw error;
    });
  },

  // 获取活动详情
  getActivityDetail: function(context, id) {
    return axios.get('/api/activity/' + id).then(function(response) {
      if (response.data) {
        context.commit('SET_CURRENT_ACTIVITY', response.data);
        return response.data;
      }
      throw new Error('Invalid response format');
    });
  },

  // 创建活动
  createActivity: function(context, activityData) {
    return axios.post('/api/activity', activityData).then(function(response) {
      return response.data;
    });
  },

  // 更新活动
  updateActivity: function(context, activityData) {
    return axios.put('/api/activity', activityData).then(function(response) {
      return response.data;
    });
  },

  // 删除活动
  deleteActivity: function(context, id) {
    return axios.delete('/api/activity/' + id).then(function(response) {
      return response.data;
    });
  },

  // 更新活动状态
  updateActivityStatus: function(context, payload) {
    return axios.put('/api/activity/status', {
      id: payload.id,
      status: payload.status
    }).then(function(response) {
      return response.data;
    });
  }
};

var getters = {
  activityList: function(state) {
    return state.activities || [];
  },
  activityTotal: function(state) {
    return state.total || 0;
  },
  currentActivity: function(state) {
    return state.currentActivity;
  }
};

module.exports = {
  namespaced: true,
  state: state,
  mutations: mutations,
  actions: actions,
  getters: getters
}; 