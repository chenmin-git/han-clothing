<template>
  <div class="cart">
    <el-card class="cart-card">
      <div slot="header">
        <span>我的购物车</span>
      </div>

      <div v-loading="loading">
        <!-- 购物车为空 -->
        <div v-if="!cartItems.length" class="empty-cart">
          <i class="el-icon-shopping-cart-2"></i>
          <p>购物车还是空的，快去选购吧！</p>
          <el-button type="primary" @click="$router.push('/products')">去购物</el-button>
        </div>

        <!-- 购物车列表 -->
        <template v-else>
          <el-table
            :data="cartItems"
            style="width: 100%"
            @selection-change="handleSelectionChange"
          >
            <el-table-column
              type="selection"
              width="55">
            </el-table-column>
            <el-table-column label="商品信息" min-width="400">
              <template slot-scope="scope">
                <div class="product-info">
                  <img :src="scope.row.image" :alt="scope.row.name" class="product-image">
                  <div class="product-detail">
                    <h4>{{ scope.row.name }}</h4>
                    <p class="category">{{ scope.row.categoryName }}</p>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="单价" width="120">
              <template slot-scope="scope">
                <span class="price">¥{{ scope.row.price.toFixed(2) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="数量" width="200">
              <template slot-scope="scope">
                <el-input-number
                  v-model="scope.row.quantity"
                  :min="1"
                  :max="scope.row.stock"
                  size="small"
                  @change="(value) => handleQuantityChange(scope.row, value)"
                ></el-input-number>
              </template>
            </el-table-column>
            <el-table-column label="小计" width="120">
              <template slot-scope="scope">
                <span class="subtotal">¥{{ (scope.row.price * scope.row.quantity).toFixed(2) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120">
              <template slot-scope="scope">
                <el-button
                  type="text"
                  size="small"
                  @click="handleDelete(scope.row)"
                >删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 底部结算栏 -->
          <div class="cart-footer">
            <div class="left">
              <el-checkbox v-model="selectAll" @change="handleSelectAll">全选</el-checkbox>
              <el-button type="text" @click="handleBatchDelete">删除选中</el-button>
            </div>
            <div class="right">
              <div class="amount-info">
                <span>已选择 {{ selectedItems.length }} 件商品</span>
                <span class="total">合计：<em>¥{{ totalAmount.toFixed(2) }}</em></span>
              </div>
              <el-button
                type="primary"
                size="medium"
                :disabled="!selectedItems.length"
                @click="handleCheckout"
              >
                去结算
              </el-button>
            </div>
          </div>
        </template>
      </div>
    </el-card>
  </div>
</template>

<script>
import { mapState, mapGetters, mapActions } from 'vuex';

export default {
  name: 'Cart',
  data() {
    return {
      selectedItems: [],
      selectAll: false
    };
  },
  computed: {
    ...mapState('cart', ['loading']),
    ...mapGetters('cart', ['cartItems']),
    totalAmount() {
      return this.selectedItems.reduce((total, item) => {
        return total + item.price * item.quantity;
      }, 0);
    }
  },
  created() {
    this.fetchCartItems();
  },
  methods: {
    ...mapActions('cart', [
      'fetchCartItems',
      'updateCartItem',
      'removeFromCart',
      'clearCart'
    ]),
    handleSelectionChange(selection) {
      this.selectedItems = selection;
      this.selectAll = selection.length === this.cartItems.length;
    },
    handleSelectAll(val) {
      this.$refs.table.toggleAllSelection();
    },
    async handleQuantityChange(item, value) {
      try {
        await this.updateCartItem({
          itemId: item.id,
          quantity: value
        });
      } catch (error) {
        this.$message.error('更新数量失败');
      }
    },
    async handleDelete(item) {
      try {
        await this.$confirm('确定要删除该商品吗？', '提示', {
          type: 'warning'
        });
        await this.removeFromCart(item.productId);
        this.$message.success('删除成功');
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('删除失败');
        }
      }
    },
    async handleBatchDelete() {
      if (!this.selectedItems.length) {
        this.$message.warning('请选择要删除的商品');
        return;
      }

      try {
        await this.$confirm('确定要删除选中的商品吗？', '提示', {
          type: 'warning'
        });
        
        for (const item of this.selectedItems) {
          await this.removeFromCart(item.productId);
        }
        
        this.$message.success('删除成功');
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('删除失败');
        }
      }
    },
    handleCheckout() {
      if (!this.selectedItems.length) {
        this.$message.warning('请选择要结算的商品');
        return;
      }

      // 将选中的商品信息存储到 sessionStorage
      sessionStorage.setItem('checkoutItems', JSON.stringify(this.selectedItems));
      
      // 跳转到订单确认页
      this.$router.push('/order/confirm');
    }
  }
};
</script>

<style lang="scss" scoped>
.cart {
  padding: 20px;
  
  .cart-card {
    .empty-cart {
      text-align: center;
      padding: 40px 0;
      
      i {
        font-size: 48px;
        color: #909399;
      }
      
      p {
        margin: 20px 0;
        color: #606266;
      }
    }
    
    .product-info {
      display: flex;
      align-items: center;
      
      .product-image {
        width: 80px;
        height: 80px;
        object-fit: cover;
        margin-right: 15px;
      }
      
      .product-detail {
        h4 {
          margin: 0 0 10px;
          font-size: 14px;
        }
        
        .category {
          margin: 0;
          color: #909399;
          font-size: 12px;
        }
      }
    }
    
    .price {
      color: #f56c6c;
      font-weight: bold;
    }
    
    .subtotal {
      color: #f56c6c;
      font-weight: bold;
    }
    
    .cart-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-top: 20px;
      padding-top: 20px;
      border-top: 1px solid #ebeef5;
      
      .left {
        display: flex;
        align-items: center;
        
        .el-button {
          margin-left: 15px;
        }
      }
      
      .right {
        display: flex;
        align-items: center;
        
        .amount-info {
          margin-right: 20px;
          
          span {
            margin-left: 15px;
            
            &.total {
              em {
                color: #f56c6c;
                font-style: normal;
                font-size: 20px;
                font-weight: bold;
              }
            }
          }
        }
      }
    }
  }
}
</style>
