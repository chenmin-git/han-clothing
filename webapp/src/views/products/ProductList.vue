<template>
  <div class="hanfu-list">
    <h2 class="page-title">汉服列表</h2>

    <!-- 筛选条件 -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="filterForm" class="filter-form">
        <el-form-item label="价格区间">
          <el-input-number
            v-model="filterForm.minPrice"
            :min="0"
            :precision="2"
            placeholder="最低价"
          ></el-input-number>
          <span class="separator">-</span>
          <el-input-number
            v-model="filterForm.maxPrice"
            :min="0"
            :precision="2"
            placeholder="最高价"
          ></el-input-number>
        </el-form-item>
        <el-form-item label="朝代">
          <el-select v-model="filterForm.dynasty" placeholder="请选择">
            <el-option label="全部" value=""></el-option>
            <el-option label="汉朝" value="han"></el-option>
            <el-option label="唐朝" value="tang"></el-option>
            <el-option label="宋朝" value="song"></el-option>
            <el-option label="明朝" value="ming"></el-option>
            <el-option label="清朝" value="qing"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="款式">
          <el-select v-model="filterForm.style" placeholder="请选择">
            <el-option label="全部" value=""></el-option>
            <el-option label="曲裾" value="quju"></el-option>
            <el-option label="襦裙" value="ruqun"></el-option>
            <el-option label="袄裙" value="aoqun"></el-option>
            <el-option label="褙子" value="beizi"></el-option>
            <el-option label="马面裙" value="mamianqun"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="排序方式">
          <el-select v-model="filterForm.sortBy" placeholder="请选择">
            <el-option label="默认排序" value="default"></el-option>
            <el-option label="价格从低到高" value="priceAsc"></el-option>
            <el-option label="价格从高到低" value="priceDesc"></el-option>
            <el-option label="销量优先" value="sales"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 汉服列表 -->
    <el-row :gutter="20" class="product-list">
      <el-col :span="6" v-for="product in products" :key="product.id">
        <el-card class="product-card" shadow="hover">
          <img :src="product.images.split(',')[0]" :alt="product.name" class="product-image" />
          <div class="product-info">
            <h3>{{ product.name }}</h3>
            <p class="product-desc">{{ product.description }}</p>
            <div class="product-meta">
              <span class="dynasty">{{ product.dynasty }}</span>
              <span class="style">{{ product.style }}</span>
            </div>
            <div class="product-price">
              <span class="price">¥{{ product.price.toFixed(2) }}</span>
              <span class="sales">销量：{{ product.sales }}</span>
            </div>
            <div class="product-actions">
              <el-button
                type="primary"
                size="small"
                @click="goToDetail(product.id)"
                >查看详情</el-button
              >
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="currentPage"
        :page-sizes="[12, 24, 36, 48]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
      >
      </el-pagination>
    </div>
  </div>
</template>

<script>
import axios from '@/utils/axios';

export default {
  name: "HanfuList",
  data() {
    return {
      products: [],
      currentPage: 1,
      pageSize: 12,
      total: 0,
      filterForm: {
        minPrice: null,
        maxPrice: null,
        dynasty: "",
        style: "",
        sortBy: "default",
      },
    };
  },
  created() {
    this.fetchProducts();
  },
  methods: {
    async fetchProducts() {
      try {
        const params = {
          page: this.currentPage,
          size: this.pageSize,
          dynasty: this.filterForm.dynasty || undefined,
          style: this.filterForm.style || undefined,
          minPrice: this.filterForm.minPrice || undefined,
          maxPrice: this.filterForm.maxPrice || undefined,
          sortBy: this.filterForm.sortBy === 'default' ? undefined : this.filterForm.sortBy
        };
        
        const response = await axios.get('/api/products/on-sale/list', { params });
        this.products = response.data.records;
        this.total = response.data.total;
      } catch (error) {
        console.error('获取汉服列表失败:', error);
      }
    },
    handleSearch() {
      this.currentPage = 1;
      this.fetchProducts();
    },
    resetFilter() {
      this.filterForm = {
        minPrice: null,
        maxPrice: null,
        dynasty: "",
        style: "",
        sortBy: "default",
      };
      this.handleSearch();
    },
    handleSizeChange(val) {
      this.pageSize = val;
      this.fetchProducts();
    },
    handleCurrentChange(val) {
      this.currentPage = val;
      this.fetchProducts();
    },
    goToDetail(id) {
      this.$router.push(`/products/${id}`);
    },
  },
};
</script>

<style lang="scss" scoped>
.hanfu-list {
  padding: 20px;
}
.page-title {
  color: var(--primary-color);
  font-size: 24px;
  margin-bottom: 20px;
  font-family: "SimSun", serif;
}
.filter-card {
  margin-bottom: 20px;
}
.filter-form {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;

  .separator {
    margin: 0 10px;
    color: #909399;
  }
}
.product-list {
  margin-bottom: 20px;
}
.product-card {
  margin-bottom: 20px;
  transition: transform 0.3s;

  &:hover {
    transform: translateY(-5px);
  }

  .product-image {
    width: 100%;
    height: 200px;
    object-fit: cover;
  }

  .product-info {
    padding: 15px;

    h3 {
      margin: 0 0 10px;
      color: var(--primary-color);
    }

    .product-desc {
      margin: 0 0 15px;
      color: var(--text-color);
      font-size: 14px;
      line-height: 1.5;
    }

    .product-meta {
      display: flex;
      gap: 10px;
      margin-bottom: 15px;

      .dynasty,
      .style {
        padding: 2px 8px;
        background-color: #f5f7fa;
        border-radius: 4px;
        font-size: 12px;
        color: #909399;
      }
    }

    .product-price {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 15px;

      .price {
        color: #f56c6c;
        font-size: 18px;
        font-weight: bold;
      }

      .sales {
        color: #909399;
        font-size: 12px;
      }
    }
  }
}
.pagination-container {
  text-align: center;
}
</style>
