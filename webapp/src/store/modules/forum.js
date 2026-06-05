import request from '@/utils/axios';

const state = {
  topicList: [],
  topicTotal: 0,
  currentTopic: null,
  comments: [],
  topicComments: []
};

const getters = {
  topicList: state => state.topicList,
  topicTotal: state => state.topicTotal,
  currentTopic: state => state.currentTopic,
  topicComments: state => state.topicComments
};

const mutations = {
  SET_TOPICS(state, { topics, total }) {
    state.topicList = topics;
    state.topicTotal = total;
  },
  SET_CURRENT_TOPIC(state, topic) {
    state.currentTopic = topic;
  },
  SET_COMMENTS(state, comments) {
    state.comments = comments;
  },
  SET_TOPIC_COMMENTS(state, { list, total }) {
    state.topicComments = list;
    state.topicTotal = total;
  }
};

const actions = {
  // 获取主题列表
  async getTopics({ commit }, { page, pageSize, status }) {
    try {
      const response = await request.get('/api/forum/topics/page', {
        params: { page, pageSize, status }
      });
      if (response.code === 200 && response.data) {
        commit('SET_TOPICS', {
          topics: response.data.records,
          total: response.data.total
        });
      }
      return response;
    } catch (error) {
      console.error('获取主题列表失败:', error);
      throw error;
    }
  },

  // 获取主题详情
  async getTopicDetail({ commit }, id) {
    try {
      const response = await request.get(`/forum/topics/${id}`);
      commit('SET_CURRENT_TOPIC', response.data);
    } catch (error) {
      console.error('获取主题详情失败:', error);
      throw error;
    }
  },

  // 创建主题
  async createTopic(_, topic) {
    try {
      await request.post('/forum/topics', topic);
    } catch (error) {
      console.error('创建主题失败:', error);
      throw error;
    }
  },

  // 更新主题
  async updateTopic(_, { id, ...topic }) {
    try {
      await request.put(`/forum/topics/${id}`, topic);
    } catch (error) {
      console.error('更新主题失败:', error);
      throw error;
    }
  },

  // 删除主题
  async deleteTopic(_, id) {
    try {
      await request.delete(`/forum/topics/${id}`);
    } catch (error) {
      console.error('删除主题失败:', error);
      throw error;
    }
  },

  // 获取评论列表
  async getComments({ commit }, { topicId, status }) {
    try {
      const response = await request.get(`/forum/topics/${topicId}/comments`, {
        params: { status }
      });
      commit('SET_COMMENTS', response.data);
    } catch (error) {
      console.error('获取评论列表失败:', error);
      throw error;
    }
  },

  // 创建评论
  async createComment(_, { topicId, parentId, content }) {
    try {
      await request.post(`/forum/topics/${topicId}/comments`, {
        parentId,
        content
      });
    } catch (error) {
      console.error('创建评论失败:', error);
      throw error;
    }
  },

  // 删除评论
  async deleteComment(_, commentId) {
    try {
      await request.delete(`/forum/comments/${commentId}`);
    } catch (error) {
      console.error('删除评论失败:', error);
      throw error;
    }
  },

  // 获取主题评论列表
  async getTopicComments({ commit }, { topicId, page = 1, pageSize = 10, sortBy = 'newest' }) {
    try {
      const response = await request.get('/forum/comments', {
        params: {
          targetId: topicId,
          targetType: 'topic',
          page,
          pageSize,
          sortBy
        }
      });
      commit('SET_TOPIC_COMMENTS', response.data);
      return response;
    } catch (error) {
      console.error('获取主题评论列表失败:', error);
      throw error;
    }
  }
};

export default {
  namespaced: true,
  state,
  getters,
  mutations,
  actions
}; 