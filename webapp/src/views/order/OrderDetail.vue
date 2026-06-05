<template>
  <div class="order-detail">
    <el-card class="order-card">
      <div slot="header">
        <span>订单详情</span>
        <el-button
          style="float: right; padding: 3px 0"
          type="text"
          @click="$router.push('/order/list')"
        >
          返回订单列表
        </el-button>
      </div>

      <!-- 订单状态 -->
      <div class="order-status">
        <div class="status-info">
          <span class="status">{{ orderStatusText }}</span>
          <p class="status-desc">{{ orderStatusDesc }}</p>
        </div>
        <div class="status-actions" v-if="showStatusActions">
          <el-button @click="handleCancel" v-if="order.status === 'unpaid'"
            >取消订单</el-button
          >
          <el-button
            type="primary"
            @click="handleConfirm"
            v-if="order.status === 'shipped'"
            >确认收货</el-button
          >
          <el-button
            @click="handleDelete"
            v-if="['completed', 'cancelled'].includes(order.status)"
            >删除订单</el-button
          >
        </div>
      </div>

      <!-- 收货信息 -->
      <div class="section">
        <h3>收货信息</h3>
        <div class="address-info">
          <div class="info-item">
            <span class="label">收货人：</span>
            <span class="value">{{ order.address.name }}</span>
          </div>
          <div class="info-item">
            <span class="label">联系电话：</span>
            <span class="value">{{ order.address.phone }}</span>
          </div>
          <div class="info-item">
            <span class="label">收货地址：</span>
            <span class="value"
              >{{ order.address.province }}{{ order.address.city
              }}{{ order.address.district }}{{ order.address.detail }}</span
            >
          </div>
        </div>
      </div>

      <!-- 汉服信息 -->
      <div class="section">
        <h3>汉服信息</h3>
        <el-table :data="order.items" style="width: 100%">
          <el-table-column label="汉服信息" min-width="400">
            <template slot-scope="scope">
              <div class="product-info">
                <img
                  :src="scope.row.image"
                  :alt="scope.row.name"
                  class="product-image"
                />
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
          <el-table-column label="数量" width="120">
            <template slot-scope="scope">
              <span>{{ scope.row.quantity }}</span>
            </template>
          </el-table-column>
          <el-table-column label="小计" width="120">
            <template slot-scope="scope">
              <span class="subtotal"
                >¥{{ (scope.row.price * scope.row.quantity).toFixed(2) }}</span
              >
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 订单信息 -->
      <div class="section">
        <h3>订单信息</h3>
        <div class="order-info">
          <div class="info-item">
            <span class="label">订单编号：</span>
            <span class="value">{{ order.orderNo }}</span>
          </div>
          <div class="info-item">
            <span class="label">创建时间：</span>
            <span class="value">{{ order.createTime }}</span>
          </div>
          <div class="info-item" v-if="order.payTime">
            <span class="label">支付时间：</span>
            <span class="value">{{ order.payTime }}</span>
          </div>
          <div class="info-item" v-if="order.shipTime">
            <span class="label">发货时间：</span>
            <span class="value">{{ order.shipTime }}</span>
          </div>
          <div class="info-item" v-if="order.completeTime">
            <span class="label">完成时间：</span>
            <span class="value">{{ order.completeTime }}</span>
          </div>
          <div class="info-item" v-if="order.cancelTime">
            <span class="label">取消时间：</span>
            <span class="value">{{ order.cancelTime }}</span>
          </div>
        </div>
      </div>

      <!-- 订单金额 -->
      <div class="section">
        <h3>订单金额</h3>
        <div class="order-amount">
          <div class="amount-item">
            <span>汉服总额：</span>
            <span class="price">¥{{ order.totalAmount.toFixed(2) }}</span>
          </div>
          <div class="amount-item">
            <span>运费：</span>
            <span class="price">¥{{ order.shippingFee.toFixed(2) }}</span>
          </div>
          <div class="amount-item total">
            <span>实付金额：</span>
            <span class="price">¥{{ order.actualAmount.toFixed(2) }}</span>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script>
export default {
  name: "OrderDetail",
  data() {
    return {
      order: {},
    };
  },
  computed: {
    orderStatusText() {
      const statusMap = {
        unpaid: "待发货",
        paid: "已付款",
        shipped: "已发货",
        completed: "已完成",
        cancelled: "已取消",
      };
      return statusMap[this.order.status] || "";
    },
    orderStatusDesc() {
      const descMap = {
        unpaid: "商家正在处理您的订单",
        paid: "商家正在处理您的订单",
        shipped: "汉服已发出，请注意查收",
        completed: "感谢您的购买，欢迎再次光临",
        cancelled: "订单已取消",
      };
      return descMap[this.order.status] || "";
    },
    showStatusActions() {
      return ["unpaid", "shipped", "completed", "cancelled"].includes(
        this.order.status
      );
    },
  },
  created() {
    this.fetchOrderDetail();
  },
  methods: {
    async fetchOrderDetail() {
      try {
        const orderId = this.$route.params.orderId;
        const response = await this.$store.dispatch(
          "fetchOrderDetail",
          orderId
        );
        this.order = response.data;
      } catch (error) {
        this.$message.error("获取订单详情失败");
      }
    },
    async handlePay() {
      // 移除支付方法
    },
    async handleCancel() {
      try {
        await this.$confirm("确定要取消该订单吗？", "提示", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning",
        });
        await this.$store.dispatch("cancelOrder", this.order.id);
        this.$message.success("取消订单成功");
        this.fetchOrderDetail();
      } catch (error) {
        if (error !== "cancel") {
          this.$message.error("取消订单失败");
        }
      }
    },
    async handleConfirm() {
      try {
        await this.$confirm("确认已收到汉服？", "提示", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning",
        });
        await this.$store.dispatch("confirmOrder", this.order.id);
        this.$message.success("确认收货成功");
        this.fetchOrderDetail();
      } catch (error) {
        if (error !== "cancel") {
          this.$message.error("确认收货失败");
        }
      }
    },
    async handleDelete() {
      try {
        await this.$confirm("确定要删除该订单吗？", "提示", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning",
        });
        await this.$store.dispatch("deleteOrder", this.order.id);
        this.$message.success("删除订单成功");
        this.$router.push("/order/list");
      } catch (error) {
        if (error !== "cancel") {
          this.$message.error("删除订单失败");
        }
      }
    },
  },
};
</script>

<style lang="scss" scoped>
.order-detail {
  padding: 20px;
}
.order-status {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 4px;

  .status-info {
    .status {
      font-size: 24px;
      color: var(--primary-color);
      font-weight: bold;
      margin-bottom: 10px;
      display: block;
    }

    .status-desc {
      color: #909399;
      margin: 0;
    }
  }
}
.section {
  margin-bottom: 30px;

  h3 {
    margin-bottom: 20px;
    color: var(--primary-color);
  }
}
.address-info {
  .info-item {
    margin-bottom: 10px;

    &:last-child {
      margin-bottom: 0;
    }

    .label {
      color: #909399;
      margin-right: 10px;
    }

    .value {
      color: var(--text-color);
    }
  }
}
.product-info {
  display: flex;
  align-items: center;
  gap: 15px;

  .product-image {
    width: 80px;
    height: 80px;
    object-fit: cover;
  }

  .product-detail {
    h4 {
      margin: 0 0 5px;
      color: var(--primary-color);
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
.order-info {
  .info-item {
    margin-bottom: 10px;

    &:last-child {
      margin-bottom: 0;
    }

    .label {
      color: #909399;
      margin-right: 10px;
    }

    .value {
      color: var(--text-color);
    }
  }
}
.order-amount {
  .amount-item {
    display: flex;
    justify-content: flex-end;
    margin-bottom: 10px;

    &.total {
      font-size: 18px;
      margin-top: 10px;
      padding-top: 10px;
      border-top: 1px solid #ebeef5;
    }
  }
}
</style>
