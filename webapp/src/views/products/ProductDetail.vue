<template>
  <div class="hanfu-detail">
    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="6" animated />
    </div>
    <template v-else>
      <el-card class="product-card">
        <div class="product-content">
          <!-- 汉服图片 -->
          <div class="product-gallery">
            <el-carousel height="400px" v-if="product.images && product.images.length > 0">
              <el-carousel-item
                v-for="(image, index) in product.images"
                :key="index"
              >
                <img :src="image" :alt="product.name" class="gallery-image" />
              </el-carousel-item>
            </el-carousel>
            <div v-else class="empty-image">
              <el-empty description="暂无图片" />
            </div>
            <div class="thumbnail-list" v-if="product.images && product.images.length > 0">
              <img
                v-for="(image, index) in product.images"
                :key="index"
                :src="image"
                :alt="product.name"
                class="thumbnail"
                @click="currentImage = index"
              />
            </div>
          </div>

          <!-- 汉服信息 -->
          <div class="product-info">
            <h1 class="product-name">{{ product.name }}</h1>
            <div class="product-meta">
              <span class="dynasty">{{ product.dynasty }}</span>
              <span class="style">{{ product.style }}</span>
              <span class="sales">销量：{{ product.sales }}</span>
            </div>
            <div class="product-price">
              <span class="price-label">价格</span>
              <span class="price-value">¥{{ (product.price || 0).toFixed(2) }}</span>
            </div>
            <div class="product-description">
              <h3>汉服描述</h3>
              <p>{{ product.description }}</p>
            </div>
            <div class="product-specs">
              <h3>汉服规格</h3>
              <div class="specs-list">
                <div class="spec-item">
                  <span class="label">材质：</span>
                  <span class="value">{{ product.material }}</span>
                </div>
                <div class="spec-item">
                  <span class="label">适用季节：</span>
                  <span class="value">{{ product.season }}</span>
                </div>
                <div class="spec-item">
                  <span class="label">尺码：</span>
                  <span class="value">{{ product.size }}</span>
                </div>
                <div class="spec-item">
                  <span class="label">颜色：</span>
                  <span class="value">{{ product.color }}</span>
                </div>
              </div>
            </div>
            <div class="product-actions">
              <el-input-number
                v-model="quantity"
                :min="1"
                :max="product.stock"
              ></el-input-number>
              <el-button type="primary" size="large" @click="addToCart"
                >加入购物车</el-button
              >
              <el-button type="danger" size="large" @click="buyNow"
                >立即购买</el-button
              >
            </div>
          </div>
        </div>
      </el-card>

      <!-- 汉服详情 -->
      <el-card class="detail-card">
        <div slot="header">
          <span>汉服详情</span>
        </div>
        <div class="detail-content" v-if="product.detail" v-html="product.detail"></div>
        <div v-else class="empty-detail">
          <el-empty description="详情待补充" />
        </div>
      </el-card>
    </template>
  </div>
</template>

<script>
import { mapState, mapActions } from 'vuex';

export default {
  name: "HanfuDetail",
  data() {
    return {
      quantity: 1,
      currentImage: 0,
    };
  },
  computed: {
    ...mapState('product', ['loading', 'currentProduct']),
    product() {
      return this.currentProduct || {};
    }
  },
  created() {
    this.loadProductDetail();
  },
  methods: {
    ...mapActions('product', ['fetchProductDetail', 'addToCart']),
    async loadProductDetail() {
      try {
        const productId = this.$route.params.id;
        await this.fetchProductDetail(productId);
      } catch (error) {
        console.error('Error in loadProductDetail:', error);
        this.$message.error(error.message || "获取汉服详情失败");
      }
    },
    async addToCart() {
      try {
        await this.$store.dispatch('cart/addToCart', {
          productId: this.product.id,
          quantity: this.quantity
        });
        this.$message.success("添加成功");
      } catch (error) {
        this.$message.error("添加失败");
      }
    },
    buyNow() {
      this.$router.push({
        path: "/order/confirm",
        query: {
          productId: this.product.id,
          quantity: this.quantity,
        },
      });
    }
  },
};
</script>

<style lang="scss" scoped>
.hanfu-detail {
  padding: 20px;
  
  .loading-container {
    max-width: 800px;
    margin: 0 auto;
    padding: 20px;
  }
}
.product-content {
  display: flex;
  gap: 40px;
}
.product-gallery {
  flex: 1;
  text-align: center;

  .gallery-image {
    width: 70%;
    height: 100%;
    object-fit: cover;
  }

  .empty-image {
    height: 400px;
    display: flex;
    align-items: center;
    justify-content: center;
    background-color: #f5f7fa;
  }

  .thumbnail-list {
    display: flex;
    gap: 10px;
    margin-top: 10px;

    .thumbnail {
      width: 80px;
      height: 80px;
      object-fit: cover;
      cursor: pointer;
      border: 2px solid transparent;

      &:hover {
        border-color: var(--primary-color);
      }
    }
  }
}
.product-info {
  flex: 1;

  .product-name {
    font-size: 24px;
    color: var(--primary-color);
    margin-bottom: 15px;
  }

  .product-meta {
    margin-bottom: 20px;

    .dynasty,
    .style {
      padding: 2px 8px;
      background-color: #f5f7fa;
      border-radius: 4px;
      font-size: 12px;
      color: #909399;
      margin-right: 10px;
    }

    .sales {
      color: #909399;
    }
  }

  .product-price {
    margin-bottom: 30px;

    .price-label {
      font-size: 16px;
      color: var(--text-color);
      margin-right: 10px;
    }

    .price-value {
      font-size: 28px;
      color: #f56c6c;
      font-weight: bold;
    }
  }

  .product-description {
    margin-bottom: 30px;

    h3 {
      margin-bottom: 10px;
      color: var(--primary-color);
    }

    p {
      color: var(--text-color);
      line-height: 1.6;
    }
  }

  .product-specs {
    margin-bottom: 30px;

    h3 {
      margin-bottom: 15px;
      color: var(--primary-color);
    }

    .specs-list {
      .spec-item {
        margin-bottom: 10px;

        .label {
          color: #909399;
          margin-right: 10px;
        }

        .value {
          color: var(--text-color);
        }
      }
    }
  }

  .product-actions {
    display: flex;
    gap: 20px;
    align-items: center;
  }
}
.detail-card {
  margin-top: 20px;

  .detail-content {
    padding: 20px;
    line-height: 1.8;

    img {
      max-width: 100%;
      height: auto;
    }
  }

  .empty-detail {
    padding: 40px 0;
    text-align: center;
  }
}
</style>
