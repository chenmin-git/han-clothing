<template>
  <div class="order-management">
    <div class="page-header">
      <h2>订单管理</h2>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="订单号">
          <el-input v-model="searchForm.orderNo" placeholder="请输入订单号" clearable></el-input>
        </el-form-item>
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable></el-input>
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="待付款" value="PENDING_PAYMENT"></el-option>
            <el-option label="待发货" value="PENDING_SHIPMENT"></el-option>
            <el-option label="已发货" value="SHIPPED"></el-option>
            <el-option label="已完成" value="COMPLETED"></el-option>
            <el-option label="已取消" value="CANCELLED"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="下单时间">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="yyyy-MM-dd"
          ></el-date-picker>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 订单列表 -->
    <el-table
      :data="orderList"
      border
      style="width: 100%"
      v-loading="loading"
    >
      <el-table-column
        prop="orderNo"
        label="订单号"
        width="180"
      ></el-table-column>
      <el-table-column
        prop="username"
        label="用户名"
        width="120"
      ></el-table-column>
      <el-table-column
        prop="totalAmount"
        label="订单金额"
        width="120"
      >
        <template slot-scope="scope">
          ¥{{ scope.row.totalAmount.toFixed(2) }}
        </template>
      </el-table-column>
      <el-table-column
        prop="status"
        label="订单状态"
        width="120"
      >
        <template slot-scope="scope">
          <el-tag :type="getStatusType(scope.row.status)">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column
        prop="paymentMethod"
        label="支付方式"
        width="120"
      >
        <template slot-scope="scope">
          {{ getPaymentMethodText(scope.row.paymentMethod) }}
        </template>
      </el-table-column>
      <el-table-column
        prop="createTime"
        label="下单时间"
        width="180"
      ></el-table-column>
      <el-table-column
        prop="payTime"
        label="支付时间"
        width="180"
      ></el-table-column>
      <el-table-column
        label="操作"
        width="200"
        fixed="right"
      >
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="primary"
            @click="handleDetail(scope.row)"
          >详情</el-button>
          <el-button
            size="mini"
            type="success"
            v-if="scope.row.status === 'PENDING_SHIPMENT'"
            @click="handleShip(scope.row)"
          >发货</el-button>
          <el-button
            size="mini"
            type="danger"
            v-if="scope.row.status === 'PENDING_PAYMENT'"
            @click="handleCancel(scope.row)"
          >取消</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="currentPage"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
      >
      </el-pagination>
    </div>

    <!-- 订单详情对话框 -->
    <el-dialog
      title="订单详情"
      :visible.sync="detailDialogVisible"
      width="70%"
    >
      <div v-if="currentOrder" class="order-detail">
        <div class="detail-section">
          <h3>基本信息</h3>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
            <el-descriptions-item label="下单时间">{{ currentOrder.createTime }}</el-descriptions-item>
            <el-descriptions-item label="订单状态">
              <el-tag :type="getStatusType(currentOrder.status)">
                {{ getStatusText(currentOrder.status) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="支付方式">
              {{ getPaymentMethodText(currentOrder.paymentMethod) }}
            </el-descriptions-item>
            <el-descriptions-item label="订单金额">¥{{ currentOrder.totalAmount.toFixed(2) }}</el-descriptions-item>
            <el-descriptions-item label="支付时间">{{ currentOrder.payTime || '-' }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="detail-section">
          <h3>收货信息</h3>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="收货人">{{ currentOrder.receiverName }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ currentOrder.receiverPhone }}</el-descriptions-item>
            <el-descriptions-item label="收货地址" :span="2">{{ currentOrder.receiverAddress }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="detail-section">
          <h3>汉服信息</h3>
          <el-table
            :data="currentOrder.items"
            border
            style="width: 100%"
          >
            <el-table-column
              prop="productName"
              label="汉服名称"
              min-width="200"
            >
              <template slot-scope="scope">
                <div class="product-info">
                  <el-image
                    :src="scope.row.productImage"
                    :preview-src-list="[scope.row.productImage]"
                    fit="cover"
                    class="product-image"
                  >
                    <div slot="error" class="image-slot">
                      <i class="el-icon-picture-outline"></i>
                    </div>
                  </el-image>
                  <span>{{ scope.row.productName }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column
              prop="price"
              label="单价"
              width="120"
            >
              <template slot-scope="scope">
                ¥{{ scope.row.price.toFixed(2) }}
              </template>
            </el-table-column>
            <el-table-column
              prop="quantity"
              label="数量"
              width="100"
            ></el-table-column>
            <el-table-column
              label="小计"
              width="120"
            >
              <template slot-scope="scope">
                ¥{{ (scope.row.price * scope.row.quantity).toFixed(2) }}
              </template>
            </el-table-column>
          </el-table>
        </div>

        <div v-if="currentOrder.status === 'SHIPPED'" class="detail-section">
          <h3>物流信息</h3>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="物流公司">{{ currentOrder.expressCompany }}</el-descriptions-item>
            <el-descriptions-item label="物流单号">{{ currentOrder.expressNo }}</el-descriptions-item>
            <el-descriptions-item label="发货时间">{{ currentOrder.shipTime }}</el-descriptions-item>
          </el-descriptions>
        </div>
      </div>
    </el-dialog>

    <!-- 发货对话框 -->
    <el-dialog
      title="订单发货"
      :visible.sync="shipDialogVisible"
      width="500px"
    >
      <el-form
        :model="shipForm"
        :rules="shipRules"
        ref="shipForm"
        label-width="100px"
      >
        <el-form-item label="物流公司" prop="expressCompany">
          <el-select v-model="shipForm.expressCompany" placeholder="请选择物流公司">
            <el-option label="顺丰快递" value="SF"></el-option>
            <el-option label="中通快递" value="ZTO"></el-option>
            <el-option label="圆通快递" value="YTO"></el-option>
            <el-option label="韵达快递" value="YD"></el-option>
            <el-option label="申通快递" value="STO"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="物流单号" prop="expressNo">
          <el-input v-model="shipForm.expressNo" placeholder="请输入物流单号"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="shipDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitShipForm">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { mapActions } from 'vuex';

export default {
  name: 'OrderManagement',
  data() {
    return {
      loading: false,
      searchForm: {
        orderNo: '',
        username: '',
        status: '',
        dateRange: []
      },
      orderList: [],
      currentPage: 1,
      pageSize: 10,
      total: 0,
      detailDialogVisible: false,
      currentOrder: null,
      shipDialogVisible: false,
      shipForm: {
        orderId: null,
        expressCompany: '',
        expressNo: ''
      },
      shipRules: {
        expressCompany: [
          { required: true, message: '请选择物流公司', trigger: 'change' }
        ],
        expressNo: [
          { required: true, message: '请输入物流单号', trigger: 'blur' },
          { min: 5, max: 20, message: '长度在 5 到 20 个字符', trigger: 'blur' }
        ]
      },
      statusOptions: [
        { value: 0, label: '待付款' },
        { value: 1, label: '待发货' },
        { value: 2, label: '已发货' },
        { value: 3, label: '已完成' },
        { value: 4, label: '已取消' }
      ]
    };
  },
  created() {
    this.fetchData();
  },
  methods: {
    ...mapActions('order', [
      'getOrderList',
      'getOrderDetail',
      'shipOrder',
      'cancelOrder'
    ]),
    async fetchData() {
      try {
        this.loading = true;
        const params = {
          page: this.currentPage,
          pageSize: this.pageSize,
          ...this.searchForm,
          startDate: this.searchForm.dateRange && this.searchForm.dateRange[0],
          endDate: this.searchForm.dateRange && this.searchForm.dateRange[1]
        };
        delete params.dateRange;
        const { list, total } = await this.getOrderList(params);
        this.orderList = list;
        this.total = total;
      } catch (error) {
        this.$message.error('获取订单列表失败');
      } finally {
        this.loading = false;
      }
    },
    handleSearch() {
      this.currentPage = 1;
      this.fetchData();
    },
    resetSearch() {
      this.searchForm = {
        orderNo: '',
        username: '',
        status: '',
        dateRange: []
      };
      this.handleSearch();
    },
    handleSizeChange(val) {
      this.pageSize = val;
      this.fetchData();
    },
    handleCurrentChange(val) {
      this.currentPage = val;
      this.fetchData();
    },
    async handleDetail(row) {
      try {
        const detail = await this.getOrderDetail(row.id);
        this.currentOrder = detail;
        this.detailDialogVisible = true;
      } catch (error) {
        this.$message.error('获取订单详情失败');
      }
    },
    handleShip(row) {
      this.shipForm = {
        orderId: row.id,
        expressCompany: '',
        expressNo: ''
      };
      this.shipDialogVisible = true;
    },
    async handleCancel(row) {
      try {
        await this.$confirm('确认取消该订单吗？', '提示', {
          type: 'warning'
        });
        await this.cancelOrder(row.id);
        this.$message.success('订单取消成功');
        this.fetchData();
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('订单取消失败');
        }
      }
    },
    async submitShipForm() {
      try {
        await this.$refs.shipForm.validate();
        await this.shipOrder(this.shipForm);
        this.$message.success('发货成功');
        this.shipDialogVisible = false;
        this.fetchData();
      } catch (error) {
        if (error !== false) {
          this.$message.error('发货失败');
        }
      }
    },
    getStatusType(status) {
      const typeMap = {
        0: 'warning',   // 待付款
        1: 'primary',   // 待发货
        2: 'success',   // 已发货
        3: 'info',      // 已完成
        4: 'danger'     // 已取消
      };
      return typeMap[status] || '';
    },
    getStatusText(status) {
      const option = this.statusOptions.find(opt => opt.value === status);
      return option ? option.label : '未知状态';
    },
    getPaymentMethodText(method) {
      const methodMap = {
        'ALIPAY': '支付宝',
        'WECHAT': '微信支付',
        'BANK_CARD': '银行卡'
      };
      return methodMap[method] || method;
    }
  }
};
</script>

<style lang="scss" scoped>
.order-management {
  .page-header {
    margin-bottom: 20px;
    display: flex;
    justify-content: space-between;
    align-items: center;

    h2 {
      margin: 0;
      font-size: 20px;
      font-weight: 500;
    }
  }

  .search-bar {
    margin-bottom: 20px;
  padding: 20px;
    background-color: #fff;
    border-radius: 4px;
  }

  .pagination-container {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }

  .order-detail {
    .detail-section {
      margin-bottom: 20px;

      h3 {
        margin: 0 0 15px;
        font-size: 16px;
        font-weight: 500;
      }
    }

    .product-info {
      display: flex;
      align-items: center;
      
      .product-image {
        width: 50px;
        height: 50px;
        margin-right: 10px;
        border-radius: 4px;
        
        .image-slot {
          display: flex;
          justify-content: center;
          align-items: center;
          width: 100%;
          height: 100%;
          background: #f5f7fa;
          color: #909399;
          font-size: 20px;
        }
      }
    }
  }
}
</style>
