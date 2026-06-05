import axios from "@/utils/axios";

const state = {
  products: [],
  currentProduct: null,
  relatedProducts: [],
  total: 0,
  loading: false,
};

const mutations = {
  SET_PRODUCTS(state, { records, total }) {
    state.products = records;
    state.total = total;
  },
  SET_CURRENT_PRODUCT(state, product) {
    state.currentProduct = product;
  },
  SET_RELATED_PRODUCTS(state, products) {
    state.relatedProducts = products;
  },
  SET_LOADING(state, loading) {
    state.loading = loading;
  },
};

const actions = {
  // 获取汉服列表
  async fetchProducts({ commit }, params) {
    commit("SET_LOADING", true);
    try {
      const response = await axios.get("/api/products", { params });
      commit("SET_PRODUCTS", response.data);
      return response.data;
    } catch (error) {
      throw error;
    } finally {
      commit("SET_LOADING", false);
    }
  },

  // 获取汉服详情
  async fetchProductDetail({ commit }, productId) {
    commit("SET_LOADING", true);
    try {
      console.log('Fetching product detail for ID:', productId);
      const response = await axios.get(`/api/products/${productId}`);
      console.log('API Response:', response.data);
      
      // 检查响应格式
      const product = response.data.code === 200 ? response.data.data : response.data;
      console.log('Product data:', product);
      
      // 确保所有必需字段都有默认值
      const formattedProduct = {
        id: product.id,
        name: product.name || '',
        dynasty: product.dynasty || '',
        style: product.style || '',
        sales: product.sales || 0,
        price: product.price || 0,
        description: product.description || '',
        material: product.material || '',
        season: product.season || '',
        size: product.size || '',
        color: product.color || '',
        stock: product.stock || 0,
        detail: product.detail || '',
        images: product.images ? [product.images] : [], // 将单个图片路径转换为数组
        status: product.status || 0,
        createTime: product.createTime || '',
        updateTime: product.updateTime || ''
      };
      console.log('Formatted product:', formattedProduct);
      
      commit("SET_CURRENT_PRODUCT", formattedProduct);
      return formattedProduct;
    } catch (error) {
      console.error('Error fetching product detail:', error);
      if (error.response) {
        console.error('Error response:', error.response.data);
        throw new Error(error.response.data.message || '获取汉服详情失败');
      }
      throw error;
    } finally {
      commit("SET_LOADING", false);
    }
  },

  // 获取相关汉服推荐
  async fetchRelatedProducts({ commit }, params) {
    try {
      const response = await axios.get("/api/products/related", { params });
      commit("SET_RELATED_PRODUCTS", response.data);
      return response.data;
    } catch (error) {
      throw error;
    }
  },

  // 添加汉服到购物车
  async addToCart({ commit }, { productId, quantity }) {
    try {
      const response = await axios.post("/api/cart", {
        productId,
        quantity,
      });
      return response.data;
    } catch (error) {
      throw error;
    }
  },

  // 管理员：创建汉服
  async createProduct({ commit }, productData) {
    try {
      const response = await axios.post("/api/admin/products", productData);
      return response.data;
    } catch (error) {
      throw error;
    }
  },

  // 管理员：更新汉服
  async updateProduct({ commit }, { productId, productData }) {
    try {
      const response = await axios.put(
        `/api/admin/products/${productId}`,
        productData
      );
      return response.data;
    } catch (error) {
      throw error;
    }
  },

  // 管理员：删除汉服
  async deleteProduct({ commit }, productId) {
    try {
      const response = await axios.delete(`/api/admin/products/${productId}`);
      return response.data;
    } catch (error) {
      throw error;
    }
  },
};

const getters = {
  products: (state) => state.products,
  currentProduct: (state) => state.currentProduct,
  relatedProducts: (state) => state.relatedProducts,
  total: (state) => state.total,
  loading: (state) => state.loading,
};

export default {
  namespaced: true,
  state,
  mutations,
  actions,
  getters,
};
