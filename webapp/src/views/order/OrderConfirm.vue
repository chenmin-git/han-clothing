<template>
  <div class="order-confirm">
    <el-card class="order-card">
      <div slot="header">
        <span>确认订单</span>
      </div>

      <!-- 收货地址 -->
      <div class="section">
        <h3>收货地址</h3>
        <div class="address-list">
          <div v-for="address in addresses" :key="address.id" class="address-item">
            <el-radio v-model="selectedAddress" :label="address.id">
              <div class="address-content">
                <div class="address-info">
                  <span class="name">{{ address.receiverName }}</span>
                  <span class="phone">{{ address.receiverPhone }}</span>
                  <el-tag v-if="address.isDefault" size="small" type="primary" effect="plain">默认</el-tag>
                </div>
                <div class="address-detail">
                  {{ address.province }}{{ address.city }}{{ address.district ? address.district : '' }}{{ address.detailAddress }}
                </div>
              </div>
            </el-radio>
          </div>
          <div class="address-item add-address-item">
            <div class="add-address-btn" @click="showAddressDialog = true">
              <i class="el-icon-plus"></i>
              <span>添加新地址</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 汉服信息 -->
      <div class="section">
        <h3>汉服信息</h3>
        <el-table :data="orderItems" style="width: 100%">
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

      <!-- 订单备注 -->
      <div class="section">
        <h3>订单备注</h3>
        <el-input
          type="textarea"
          v-model="remark"
          :rows="3"
          placeholder="请输入订单备注（选填）"
        >
        </el-input>
      </div>

      <!-- 订单金额 -->
      <div class="order-amount">
        <div class="amount-item">
          <span>汉服总额：</span>
          <span class="price">¥{{ totalAmount.toFixed(2) }}</span>
        </div>
        <div class="amount-item">
          <span>运费：</span>
          <span class="price">¥{{ shippingFee.toFixed(2) }}</span>
        </div>
        <div class="amount-item total">
          <span>实付金额：</span>
          <span class="price">¥{{ actualAmount.toFixed(2) }}</span>
        </div>
      </div>

      <!-- 提交订单 -->
      <div class="submit-order">
        <el-button
          type="primary"
          size="large"
          @click="submitOrder"
          :disabled="!selectedAddress"
        >
          提交订单
        </el-button>
      </div>
    </el-card>

    <!-- 添加地址对话框 -->
    <el-dialog
      title="添加收货地址"
      :visible.sync="showAddressDialog"
      width="500px"
      :append-to-body="true"
      :modal-append-to-body="false"
      :close-on-click-modal="false"
    >
      <el-form
        :model="addressForm"
        :rules="rules"
        ref="addressForm"
        label-width="100px"
      >
        <el-form-item label="收货人" prop="receiverName">
          <el-input v-model="addressForm.receiverName"></el-input>
        </el-form-item>
        <el-form-item label="手机号码" prop="receiverPhone">
          <el-input v-model="addressForm.receiverPhone"></el-input>
        </el-form-item>
        <el-form-item label="所在地区" required>
          <el-form-item prop="province" style="margin-bottom: 10px;">
            <el-select
              v-model="addressForm.province"
              placeholder="请选择省份"
              @change="handleProvinceChange"
              style="width: 100%;"
            >
              <el-option
                v-for="item in provinceOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item prop="city" style="margin-bottom: 10px;">
            <el-select
              v-model="addressForm.city"
              placeholder="请选择城市"
              @change="handleCityChange"
              style="width: 100%;"
              :disabled="!addressForm.province"
            >
              <el-option
                v-for="item in cityOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item prop="district">
            <el-select
              v-model="addressForm.district"
              placeholder="请选择区县（选填）"
              @change="handleDistrictChange"
              style="width: 100%;"
              :disabled="!addressForm.city"
            >
              <el-option
                v-for="item in districtOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
        </el-form-item>
        <el-form-item label="详细地址" prop="detailAddress">
          <el-input type="textarea" v-model="addressForm.detailAddress"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="showAddressDialog = false">取 消</el-button>
        <el-button type="primary" @click="saveAddress">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { mapActions, mapGetters } from 'vuex';

export default {
  name: "OrderConfirm",
  data() {
    return {
      selectedAddress: "",
      orderItems: [],
      remark: "",
      showAddressDialog: false,
      addressForm: {
        receiverName: '',
        receiverPhone: '',
        province: '',
        city: '',
        district: '',
        detailAddress: ''
      },
      rules: {
        receiverName: [
          { required: true, message: '请输入收货人姓名', trigger: 'blur' }
        ],
        receiverPhone: [
          { required: true, message: '请输入手机号码', trigger: 'blur' },
          { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
        ],
        province: [
          { required: true, message: '请选择省份', trigger: 'change' }
        ],
        city: [
          { required: true, message: '请选择城市', trigger: 'change' }
        ],
        district: [],
        detailAddress: [
          { required: true, message: '请输入详细地址', trigger: 'blur' }
        ]
      },
      provinceOptions: [],
      cityOptions: [],
      districtOptions: [],
      loading: false
    };
  },
  computed: {
    ...mapGetters('address', ['addressList']),
    ...mapGetters('region', ['regionOptions']),
    addresses() {
      return this.addressList || [];
    },
    totalAmount() {
      return this.orderItems.reduce((total, item) => {
        return total + item.price * item.quantity;
      }, 0);
    },
    shippingFee() {
      return this.totalAmount > 99 ? 0 : 10;
    },
    actualAmount() {
      return this.totalAmount + this.shippingFee;
    },
  },
  created() {
    this.fetchAddresses();
    this.fetchOrderItems();
    this.fetchRegionOptions();
  },
  methods: {
    ...mapActions('order', ['createOrder']),
    ...mapActions('cart', ['clearCart']),
    ...mapActions('address', ['fetchAddresses', 'addAddress']),
    ...mapActions('region', ['getProvinces', 'getCities', 'getDistricts']),
    async fetchOrderItems() {
      try {
        // 从 sessionStorage 获取选中的商品
        const items = JSON.parse(sessionStorage.getItem('checkoutItems') || '[]');
        if (!items.length) {
          this.$message.error('没有选择要结算的商品');
          this.$router.push('/cart');
          return;
        }
        this.orderItems = items;
      } catch (error) {
        console.error('获取订单商品失败:', error);
        this.$message.error('获取订单商品失败');
        this.$router.push('/cart');
      }
    },
    async fetchRegionOptions() {
      try {
        // 获取省份列表
        const provinces = await this.getProvinces();
        this.provinceOptions = provinces.map(province => ({
          value: province.id,
          label: province.name
        }));
      } catch (error) {
        this.$message.error("获取地区数据失败");
      }
    },
    async fetchCities(provinceId) {
      try {
        const cities = await this.getCities(provinceId);
        this.cityOptions = cities.map(city => ({
          value: city.id,
          label: city.name
        }));
        this.selectedCity = '';
        this.selectedDistrict = '';
        this.districtOptions = [];
      } catch (error) {
        this.$message.error("获取城市数据失败");
      }
    },
    async fetchDistricts(cityId) {
      try {
        const districts = await this.getDistricts(cityId);
        this.districtOptions = districts.map(district => ({
          value: district.id,
          label: district.name
        }));
        this.selectedDistrict = '';
      } catch (error) {
        this.$message.error("获取区县数据失败");
      }
    },
    handleProvinceChange(value) {
      console.log('选择的省份ID:', value);
      if (value) {
        this.fetchCities(value);
      } else {
        this.cityOptions = [];
        this.districtOptions = [];
        this.addressForm.city = '';
        this.addressForm.district = '';
      }
    },
    handleCityChange(value) {
      if (value) {
        this.fetchDistricts(value);
      } else {
        this.districtOptions = [];
        this.addressForm.district = '';
      }
    },
    handleDistrictChange(value) {
      // 可以在这里添加区县选择后的处理逻辑
    },
    async saveAddress() {
      try {
        await this.$refs.addressForm.validate();
        const addressData = {
          receiverName: this.addressForm.receiverName,
          receiverPhone: this.addressForm.receiverPhone,
          province: this.getRegionName(this.provinceOptions, this.addressForm.province),
          city: this.getRegionName(this.cityOptions, this.addressForm.city),
          district: this.getRegionName(this.districtOptions, this.addressForm.district),
          detailAddress: this.addressForm.detailAddress,
          isDefault: false
        };
        await this.addAddress(addressData);
        this.showAddressDialog = false;
        this.$message.success("添加地址成功");
        // 重新获取地址列表
        await this.fetchAddresses();
        // 如果是第一个地址，自动选中
        if (this.addresses.length === 1) {
          this.selectedAddress = this.addresses[0].id;
        }
      } catch (error) {
        if (error !== "cancel") {
          this.$message.error("添加地址失败");
        }
      }
    },
    // 根据 value 获取地区名称
    getRegionName(options, value) {
      const option = options.find(item => item.value === value);
      return option ? option.label : '';
    },
    async submitOrder() {
      if (!this.selectedAddress) {
        this.$message.warning('请选择收货地址');
        return;
      }

      try {
        // 创建订单数据
        const orderData = {
          addressId: this.selectedAddress,
          remark: this.remark,
          items: this.orderItems.map(item => ({
            productId: item.productId,
            quantity: item.quantity,
            price: item.price
          })),
          totalAmount: this.totalAmount,
          shippingFee: this.shippingFee,
          actualAmount: this.actualAmount,
          status: 1 // 直接设置为已支付状态
        };

        // 提交订单
        await this.createOrder(orderData);
        
        // 清空购物车
        await this.clearCart();

        // 显示成功消息
        this.$message.success('下单成功');

        // 跳转到订单列表页面
        this.$router.push({
          name: 'Orders'
        });
      } catch (error) {
        console.error('提交订单失败:', error);
        this.$message.error(error.message || '提交订单失败');
      }
    },
  },
};
</script>

<style lang="scss" scoped>
.order-confirm {
  padding: 20px;
}
.section {
  margin-bottom: 30px;

  h3 {
    margin-bottom: 20px;
    font-size: 18px;
    font-weight: 600;
    color: #2c3e50;
  }
}
.address-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}
.address-item {
  height: 140px;
  border-radius: 8px;
  transition: all 0.3s ease;

  .el-radio {
    width: 100%;
    height: 100%;
    margin: 0;
    padding: 0;
  }

  :deep(.el-radio__input) {
    position: absolute;
    top: 20px;
    left: 20px;
  }

  :deep(.el-radio__label) {
    padding: 0;
    width: 100%;
    height: 100%;
  }

  .address-content {
    height: 100%;
    padding: 20px 20px 20px 45px;
    background-color: #f8f9fa;
    border: 1px solid #e9ecef;
    border-radius: 8px;
    display: flex;
    flex-direction: column;
    transition: all 0.3s ease;

    .address-info {
      display: flex;
      align-items: center;
      margin-bottom: 12px;
      padding-bottom: 12px;
      border-bottom: 1px dashed #dee2e6;

      .name {
        font-size: 16px;
        font-weight: 600;
        color: #2c3e50;
        margin-right: 12px;
      }

      .phone {
        font-size: 14px;
        color: #6c757d;
      }

      .el-tag {
        margin-left: auto;
        height: 22px;
        padding: 0 8px;
        font-size: 12px;
      }
    }

    .address-detail {
      flex: 1;
      font-size: 14px;
      line-height: 1.6;
      color: #495057;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      overflow: hidden;
      word-break: break-all;
    }
  }

  &:hover .address-content {
    border-color: var(--primary-color);
    background-color: #fff;
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  }
}
:deep(.el-radio__input.is-checked + .el-radio__label .address-content) {
  border-color: var(--primary-color);
  background-color: #fff;
  box-shadow: 0 0 0 2px rgba(var(--primary-color-rgb), 0.1);
}
.add-address-item {
  height: 140px;

  .add-address-btn {
    height: 100%;
    width: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    border: 2px dashed #dee2e6;
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.3s ease;
    background-color: #fff;

    i {
      font-size: 24px;
      color: #6c757d;
      margin-bottom: 8px;
    }

    span {
      font-size: 14px;
      color: #6c757d;
    }

    &:hover {
      border-color: var(--primary-color);
      background-color: rgba(var(--primary-color-rgb), 0.02);

      i, span {
        color: var(--primary-color);
      }
    }
  }
}

// 修改地址对话框样式
.el-dialog {
  :deep(.el-dialog__body) {
    padding: 20px 30px;
  }

  .el-form {
    .el-form-item {
      margin-bottom: 20px;

      :deep(.el-form-item__label) {
        padding-right: 20px;
      }
    }

    .el-input, .el-select {
      :deep(.el-input__inner) {
        border-radius: 4px;
        
        &:hover {
          border-color: var(--primary-color);
        }
        
        &:focus {
          border-color: var(--primary-color);
          box-shadow: 0 0 0 2px rgba(var(--primary-color-rgb), 0.1);
        }
      }
    }

    .el-textarea {
      :deep(.el-textarea__inner) {
        border-radius: 4px;
        min-height: 80px;
        
        &:hover {
          border-color: var(--primary-color);
        }
        
        &:focus {
          border-color: var(--primary-color);
          box-shadow: 0 0 0 2px rgba(var(--primary-color-rgb), 0.1);
        }
      }
    }
  }

  .dialog-footer {
    text-align: right;
    padding-top: 10px;
    
    .el-button {
      padding: 10px 24px;
      
      &.el-button--primary {
        background-color: var(--primary-color);
        border-color: var(--primary-color);
        
        &:hover {
          opacity: 0.9;
        }
      }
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
.order-amount {
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;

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
.submit-order {
  margin-top: 30px;
  text-align: center;
}
</style>
