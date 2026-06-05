import axios from "@/utils/axios";

const state = {
  productList: [],
  total: 0,
  currentProduct: null
};

const mutations = {
  SET_PRODUCT_LIST(state, { records, total }) {
    state.productList = records;
    state.total = total;
  },
  SET_CURRENT_PRODUCT(state, product) {
    state.currentProduct = product;
  }
};

const actions = {
  async fetchProductList({ commit }, params) {
    try {
      const response = await axios.get("/api/products", { params });
      if (response.code === 200) {
        commit("SET_PRODUCT_LIST", response.data);
        return response;
      }
      return Promise.reject(new Error(response.message));
    } catch (error) {
      throw error;
    }
  },

  async fetchProductDetail({ commit }, id) {
    try {
      const response = await axios.get(`/api/products/${id}`);
      if (response.code === 200) {
        commit("SET_CURRENT_PRODUCT", response.data);
        return response;
      }
      return Promise.reject(new Error(response.message));
    } catch (error) {
      throw error;
    }
  },

  async createProduct({ dispatch }, productData) {
    try {
      const response = await axios.post("/api/products", productData);
      if (response.code === 200) {
        return response;
      }
      return Promise.reject(new Error(response.message));
    } catch (error) {
      throw error;
    }
  },

  async updateProduct({ dispatch }, { id, data }) {
    try {
      const response = await axios.put(`/api/products/${id}`, data);
      if (response.code === 200) {
        return response;
      }
      return Promise.reject(new Error(response.message));
    } catch (error) {
      throw error;
    }
  },

  async deleteProduct({ dispatch }, id) {
    try {
      const response = await axios.delete(`/api/products/${id}`);
      if (response.code === 200) {
        return response;
      }
      return Promise.reject(new Error(response.message));
    } catch (error) {
      throw error;
    }
  },

  async updateProductStatus({ dispatch }, { id, status }) {
    try {
      const response = await axios.put(`/api/products/${id}/status`, null, {
        params: { status }
      });
      if (response.code === 200) {
        return response;
      }
      return Promise.reject(new Error(response.message));
    } catch (error) {
      throw error;
    }
  },

  async updateProductStock({ dispatch }, { id, quantity }) {
    try {
      const response = await axios.put(`/api/products/${id}/stock`, null, {
        params: { quantity }
      });
      if (response.code === 200) {
        return response;
      }
      return Promise.reject(new Error(response.message));
    } catch (error) {
      throw error;
    }
  }
};

const getters = {
  productList: state => state.productList,
  total: state => state.total,
  currentProduct: state => state.currentProduct
};

export default {
  namespaced: true,
  state,
  mutations,
  actions,
  getters
}; 