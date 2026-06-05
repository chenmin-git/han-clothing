import request from '@/utils/axios';

const state = {
  comments: [],
  total: 0,
  current: 1,
  size: 10,
  pages: 0
};

const mutations = {
  SET_COMMENTS: (state, data) => {
    // 确保 data 存在且包含必要的字段
    if (data) {
      state.comments = data.records || [];
      state.total = data.total || 0;
      state.size = data.size || 10;
      state.current = data.current || 1;
      state.pages = data.pages || 0;
    } else {
      // 如果没有数据，重置状态
      state.comments = [];
      state.total = 0;
      state.size = 10;
      state.current = 1;
      state.pages = 0;
    }
  },
  ADD_COMMENT: (state, comment) => {
    state.comments.unshift(comment);
    state.total += 1;
  },
  REMOVE_COMMENT: (state, commentId) => {
    const index = state.comments.findIndex(c => c.id === commentId);
    if (index !== -1) {
      state.comments.splice(index, 1);
      state.total -= 1;
    }
  },
  UPDATE_COMMENT: (state, comment) => {
    const index = state.comments.findIndex(c => c.id === comment.id);
    if (index !== -1) {
      state.comments.splice(index, 1, comment);
    }
  }
};

const actions = {
  // 获取评论列表
  getComments({ commit }, { targetId, targetType, page = 1, pageSize = 10, sortBy = 'newest' }) {
    return request({
      url: '/api/comments',
      method: 'get',
      params: {
        targetId,
        targetType,
        page,
        pageSize,
        sortBy
      }
    }).then(response => {
      if (response.code === 200 && response.data) {
        commit('SET_COMMENTS', response.data);
      }
      return response;
    });
  },

  // 添加评论
  addComment({ commit }, { targetId, targetType, content }) {
    return request({
      url: '/api/comments',
      method: 'post',
      params: {
        targetId,
        targetType,
        content
      }
    }).then(response => {
      if (response.code === 200 && response.data) {
        commit('ADD_COMMENT', response.data);
      }
      return response;
    });
  },

  // 添加回复
  addReply({ commit }, { commentId, content, replyTo }) {
    return request({
      url: `/api/comments/${commentId}/replies`,
      method: 'post',
      params: {
        content,
        replyTo
      }
    }).then(response => {
      if (response.code === 200 && response.data) {
        commit('UPDATE_COMMENT', response.data);
      }
      return response;
    });
  },

  // 获取评论的回复列表
  async getReplies({ commit }, { commentId, page, pageSize }) {
    try {
      const response = await request({
        url: `/api/comments/${commentId}/replies`,
        method: 'get',
        params: {
          page,
          pageSize
        }
      });
      return response;
    } catch (error) {
      throw error;
    }
  },

  // 删除评论
  deleteComment({ commit }, commentId) {
    return request({
      url: `/api/comments/${commentId}`,
      method: 'delete'
    }).then(response => {
      if (response.code === 200) {
        commit('REMOVE_COMMENT', commentId);
      }
      return response;
    });
  },

  // 点赞/取消点赞
  toggleLike({ commit }, commentId) {
    return request({
      url: `/api/comments/${commentId}/like`,
      method: 'post'
    }).then(response => {
      if (response.code === 200 && response.data) {
        commit('UPDATE_COMMENT', response.data);
      }
      return response;
    });
  },

  // 获取评论数量
  getCommentCount({ commit }, { targetId, targetType }) {
    return request({
      url: '/api/comments/count',
      method: 'get',
      params: {
        targetId,
        targetType
      }
    });
  }
};

const getters = {
  commentList: state => state.comments,
  commentTotal: state => state.total,
  commentCurrent: state => state.current,
  commentSize: state => state.size,
  commentPages: state => state.pages
};

export default {
  namespaced: true,
  state,
  mutations,
  actions,
  getters
}; 