import axios from '@/utils/axios'

const state = {
  newsList: [],
  currentNews: null,
  total: 0,
  loading: false,
}

const mutations = {
  SET_NEWS_LIST: (state, { records, total }) => {
    state.newsList = records
    state.total = total
  },
  SET_CURRENT_NEWS: (state, news) => {
    state.currentNews = news
  },
  SET_LOADING: (state, loading) => {
    state.loading = loading
  },
}

const actions = {
  // 获取资讯列表（前台）
  async getNewsList({ commit }, params) {
    try {
      commit('SET_LOADING', true)
      const response = await axios.get('/api/news', { params })
      if (response.code === 200) {
        const { records, total } = response.data
        commit('SET_NEWS_LIST', { records: records || [], total: total || 0 })
        return response.data
      }
      return Promise.reject(new Error(response.message))
    } catch (error) {
      commit('SET_NEWS_LIST', { records: [], total: 0 })
      throw error
    } finally {
      commit('SET_LOADING', false)
    }
  },

  // 获取资讯列表（管理后台）
  async getNewsListAdmin({ commit }, params) {
    try {
      commit('SET_LOADING', true)
      const response = await axios.get('/api/news/admin/list', { params })
      if (response.code === 200) {
        commit('SET_NEWS_LIST', response.data)
        return response.data
      }
      return Promise.reject(new Error(response.message))
    } catch (error) {
      throw error
    } finally {
      commit('SET_LOADING', false)
    }
  },

  // 获取资讯详情
  async getNewsDetail({ commit }, id) {
    try {
      const response = await axios.get(`/api/news/${id}`)
      if (response.code === 200) {
        commit('SET_CURRENT_NEWS', response.data)
        return response.data
      }
      return Promise.reject(new Error(response.message))
    } catch (error) {
      throw error
    }
  },

  // 创建资讯
  async createNews({ dispatch }, news) {
    try {
      const response = await axios.post('/api/news/admin', news)
      if (response.code === 200) {
        return response.data
      }
      return Promise.reject(new Error(response.message))
    } catch (error) {
      throw error
    }
  },

  // 更新资讯
  async updateNews({ dispatch }, { id, news }) {
    try {
      const response = await axios.put(`/api/news/admin/${id}`, news)
      if (response.code === 200) {
        return response.data
      }
      return Promise.reject(new Error(response.message))
    } catch (error) {
      throw error
    }
  },

  // 删除资讯
  async deleteNews({ dispatch }, id) {
    try {
      const response = await axios.delete(`/api/news/admin/${id}`)
      if (response.code === 200) {
        return response.data
      }
      return Promise.reject(new Error(response.message))
    } catch (error) {
      throw error
    }
  },

  // 更新资讯状态
  async updateNewsStatus({ dispatch }, { id, status }) {
    try {
      const response = await axios.put(`/api/news/admin/${id}/status`, null, {
        params: { status },
      })
      if (response.code === 200) {
        return response.data
      }
      return Promise.reject(new Error(response.message))
    } catch (error) {
      throw error
    }
  },
}

export default {
  namespaced: true,
  state,
  mutations,
  actions,
} 