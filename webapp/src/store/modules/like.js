import request from '@/utils/axios';

const state = {
  likeStatus: {},  // 存储点赞状态，格式: { targetType_targetId: boolean }
  likeCounts: {}   // 存储点赞数量，格式: { targetType_targetId: number }
};

const mutations = {
  SET_LIKE_STATUS(state, payload) {
    const { targetType, targetId, status, count } = payload;
    const key = `${targetType}_${targetId}`;
    state.likeStatus[key] = status;
    state.likeCounts[key] = count;
  }
};

const actions = {
  // 获取点赞状态
  getLikeStatus({ commit }, { targetId, targetType }) {
    return request.get(`/api/likes/${targetType}/${targetId}`)
      .then(response => {
        if (response.code === 200) {
          commit('SET_LIKE_STATUS', {
            targetType,
            targetId,
            status: response.data.isLiked,
            count: response.data.count
          });
        }
        return response;
      });
  },

  // 切换点赞状态
  toggleLike({ commit }, { targetId, targetType }) {
    return request.post(`/api/likes/${targetType}/${targetId}`)
      .then(response => {
        if (response.code === 200) {
          commit('SET_LIKE_STATUS', {
            targetType,
            targetId,
            status: response.data.isLiked,
            count: response.data.count
          });
        }
        return response;
      });
  }
};

const getters = {
  getLikeStatus: state => (targetType, targetId) => {
    return state.likeStatus[`${targetType}_${targetId}`] || false;
  },
  getLikeCount: state => (targetType, targetId) => {
    return state.likeCounts[`${targetType}_${targetId}`] || 0;
  }
};

export default {
  namespaced: true,
  state,
  mutations,
  actions,
  getters
}; 