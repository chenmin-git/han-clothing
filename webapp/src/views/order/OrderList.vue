<template>
  <div class="order-list">
    <el-card class="order-card">
      <div slot="header">
        <span>我的订单</span>
      </div>

      <!-- 订单状态筛选 -->
      <div class="filter-section">
        <el-radio-group v-model="status" @change="handleStatusChange">
          <el-radio-button 
            v-for="option in statusOptions" 
            :key="option.value" 
            :label="option.value"
          >
            {{ option.label }}
          </el-radio-button>
        </el-radio-group>
      </div>

      <!-- 订单列表 -->
      <div class="order-content">
        <div v-if="orders.length > 0">
          <div v-for="order in orders" :key="order.id" class="order-item">
            <div class="order-header">
              <div class="order-info">
                <span class="order-no">订单号：{{ order.orderNo }}</span>
                <span class="order-time">{{ order.createTime }}</span>
              </div>
              <div class="order-status">
                <span :class="['status', `status-${order.status}`]">
                  {{ orderStatusText[order.status] }}
                </span>
              </div>
            </div>

            <div class="order-products">
              <div
                v-for="item in order.items"
                :key="item.id"
                class="product-item"
              >
                <img :src="item.productImage" :alt="item.productName" class="product-image" />
                <div class="product-info">
                  <h4>{{ item.productName }}</h4>
                  <div class="product-price">
                    <span class="price">¥{{ item.price.toFixed(2) }}</span>
                    <span class="quantity">x{{ item.quantity }}</span>
                    <span class="subtotal">¥{{ item.subtotal.toFixed(2) }}</span>
                  </div>
                </div>
              </div>
            </div>

            <div class="order-footer">
              <div class="order-amount">
                <span>共{{ totalQuantity(order) }}件汉服</span>
                <span class="total-price">
                  实付金额：<span class="price"
                    >¥{{ order.actualAmount.toFixed(2) }}</span
                  >
                </span>
              </div>
              <div class="order-actions">
                <el-button
                  size="small"
                  @click="handleCancel(order)"
                  v-if="order.status === 0"
                >
                  取消订单
                </el-button>
                <el-button
                  type="primary"
                  size="small"
                  @click="handleConfirm(order)"
                  v-if="order.status === 2"
                >
                  确认收货
                </el-button>
                <el-button
                  size="small"
                  @click="handleDelete(order)"
                  v-if="[3, 4].includes(order.status)"
                >
                  删除订单
                </el-button>
                <el-button type="text" size="small" @click="viewDetail(order)">
                  查看详情
                </el-button>
              </div>
            </div>
          </div>
        </div>

        <!-- 空状态 -->
        <div v-else class="empty-state">
          <i class="el-icon-document"></i>
          <p>暂无订单</p>
          <el-button type="primary" @click="$router.push('/')"
            >去购物</el-button
          >
        </div>
      </div>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="currentPage"
          :page-sizes="[5, 10, 20, 50]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
        >
        </el-pagination>
      </div>
    </el-card>
  </div>
</template>

<script>
export default {
  name: "OrderList",
  data() {
    return {
      orders: [],
      total: 0,
      currentPage: 1,
      pageSize: 10,
      status: null,
      statusOptions: [
        { label: "全部", value: null },
        { label: "待付款", value: 0 },
        { label: "已付款", value: 1 },
        { label: "已发货", value: 2 },
        { label: "已完成", value: 3 },
        { label: "已取消", value: 4 }
      ],
      orderStatusText: {
        0: "待付款",
        1: "已付款",
        2: "已发货",
        3: "已完成",
        4: "已取消"
      }
    };
  },
  created() {
    this.fetchOrders();
  },
  methods: {
    async fetchOrders() {
      try {
        const params = {
          page: this.currentPage,
          size: this.pageSize,
          status: this.status,
        };
        await this.$store.dispatch("order/getOrders", params);
        // 从 store 中获取数据
        const orderState = this.$store.state.order;
        this.orders = orderState.orders;
        this.total = orderState.total;
        this.currentPage = orderState.page;
        this.pageSize = orderState.size;
      } catch (error) {
        this.$message.error("获取订单列表失败");
      }
    },
    handleStatusChange() {
      this.currentPage = 1;
      this.fetchOrders();
    },
    handleSizeChange(val) {
      this.pageSize = val;
      this.fetchOrders();
    },
    handleCurrentChange(val) {
      this.currentPage = val;
      this.fetchOrders();
    },
    totalQuantity(order) {
      return order.items.reduce((total, item) => total + item.quantity, 0);
    },
    handlePay(order) {
      // 移除支付方法
    },
    async handleCancel(order) {
      try {
        await this.$confirm("确定要取消该订单吗？", "提示", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning",
        });
        await this.$store.dispatch("order/cancelOrder", order.id);
        this.$message.success("取消订单成功");
        this.fetchOrders();
      } catch (error) {
        if (error !== "cancel") {
          this.$message.error("取消订单失败");
        }
      }
    },
    async handleConfirm(order) {
      try {
        await this.$confirm("确认已收到汉服？", "提示", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning",
        });
        await this.$store.dispatch("order/confirmOrder", order.id);
        this.$message.success("确认收货成功");
        this.fetchOrders();
      } catch (error) {
        if (error !== "cancel") {
          this.$message.error("确认收货失败");
        }
      }
    },
    async handleDelete(order) {
      try {
        await this.$confirm("确定要删除该订单吗？", "提示", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning",
        });
        await this.$store.dispatch("order/deleteOrder", order.id);
        this.$message.success("删除订单成功");
        this.fetchOrders();
      } catch (error) {
        if (error !== "cancel") {
          this.$message.error("删除订单失败");
        }
      }
    },
    viewDetail(order) {
      this.$router.push(`/order/detail/${order.id}`);
    },
  },
};
</script>

<style lang="scss" scoped>
.order-list {
  padding: 20px;
}
.filter-section {
  margin-bottom: 20px;
}
.order-content {
  min-height: 400px;
}
.order-item {
  margin-bottom: 20px;
  border: 1px solid #ebeef5;
  border-radius: 4px;

  .order-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 15px;
    background-color: #f5f7fa;
    border-bottom: 1px solid #ebeef5;

    .order-info {
      .order-no {
        margin-right: 20px;
        color: var(--text-color);
      }

      .order-time {
        color: #909399;
      }
    }

    .order-status {
      .status {
        font-weight: bold;

        &.status-0 {
          color: #e6a23c;
        }

        &.status-1 {
          color: #409eff;
        }

        &.status-2 {
          color: #67c23a;
        }

        &.status-3 {
          color: #909399;
        }

        &.status-4 {
          color: #f56c6c;
        }
      }
    }
  }

  .order-products {
    padding: 15px;

    .product-item {
      display: flex;
      margin-bottom: 15px;

      &:last-child {
        margin-bottom: 0;
      }

      .product-image {
        width: 80px;
        height: 80px;
        object-fit: cover;
        margin-right: 15px;
      }

      .product-info {
        flex: 1;

        h4 {
          margin: 0 0 5px;
          color: var(--primary-color);
        }

        .product-price {
          display: flex;
          align-items: center;

          .price {
            color: #f56c6c;
            font-weight: bold;
            margin-right: 10px;
          }

          .quantity {
            color: #909399;
            margin-right: 10px;
          }

          .subtotal {
            color: #f56c6c;
            font-weight: bold;
          }
        }
      }
    }
  }

  .order-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 15px;
    background-color: #f5f7fa;
    border-top: 1px solid #ebeef5;

    .order-amount {
      .total-price {
        margin-left: 20px;

        .price {
          color: #f56c6c;
          font-weight: bold;
          font-size: 18px;
        }
      }
    }

    .order-actions {
      .el-button {
        margin-left: 10px;
      }
    }
  }
}
.empty-state {
  text-align: center;
  padding: 40px 0;

  i {
    font-size: 48px;
    color: #909399;
    margin-bottom: 20px;
  }

  p {
    color: #909399;
    margin-bottom: 20px;
  }
}
.pagination-container {
  margin-top: 20px;
  text-align: center;
}
</style>
