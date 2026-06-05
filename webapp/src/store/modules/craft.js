import request from '@/utils/axios';

const state = {
  craftList: [],
  total: 0,
  currentCraft: null
};

const mutations = {
  SET_CRAFT_LIST(state, { records, total }) {
    state.craftList = records;
    state.total = total;
  },
  SET_CURRENT_CRAFT(state, craft) {
    state.currentCraft = craft;
  },
  UPDATE_CRAFT(state, updatedCraft) {
    const index = state.craftList.findIndex(craft => craft.id === updatedCraft.id);
    if (index !== -1) {
      state.craftList.splice(index, 1, updatedCraft);
    }
  },
  ADD_CRAFT(state, craft) {
    state.craftList.unshift(craft);
    state.total++;
  },
  DELETE_CRAFT(state, craftId) {
    const index = state.craftList.findIndex(craft => craft.id === craftId);
    if (index !== -1) {
      state.craftList.splice(index, 1);
      state.total--;
    }
  }
};

const actions = {
  // 获取工艺列表
  async fetchCraftList({ commit }, { page, pageSize, title, dynasty }) {
    try {
      const { data } = await request.get('/craft/page', {
        params: {
          page,
          pageSize,
          title,
          dynasty
        }
      });
      commit('SET_CRAFT_LIST', data);
      return data;
    } catch (error) {
      throw error;
    }
  },

  // 获取工艺详情
  async getCraftDetail({ commit }, id) {
    try {
      const { data } = await request.get(`/craft/${id}`);
      commit('SET_CURRENT_CRAFT', data);
      return data;
    } catch (error) {
      throw error;
    }
  },

  // 创建工艺
  async createCraft(_, craftData) {
    try {
      const { data } = await request.post('/craft', craftData);
      return data;
    } catch (error) {
      throw error;
    }
  },

  // 更新工艺
  async updateCraft(_, craftData) {
    try {
      const { data } = await request.put('/craft', craftData);
      return data;
    } catch (error) {
      throw error;
    }
  },

  // 删除工艺
  async deleteCraft(_, id) {
    try {
      const { data } = await request.delete(`/craft/${id}`);
      return data;
    } catch (error) {
      throw error;
    }
  },

  // 更新工艺状态
  async updateCraftStatus(_, { id, status }) {
    try {
      const { data } = await request.put('/craft/status', null, {
        params: { id, status }
      });
      return data;
    } catch (error) {
      throw error;
    }
  }
};

const getters = {
  craftList: state => state.craftList,
  total: state => state.total,
  currentCraft: state => state.currentCraft
};

export default {
  namespaced: true,
  state,
  mutations,
  actions,
  getters
}; 