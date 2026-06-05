<template>
  <div class="product-management">
    <div class="page-header">
      <h2>汉服管理</h2>
      <el-button type="primary" @click="handleAdd">新增汉服</el-button>
    </div>

    <el-card class="filter-card">
      <el-form :inline="true" :model="filterForm" class="filter-form">
        <el-form-item label="汉服名称">
          <el-input v-model="filterForm.name" placeholder="请输入汉服名称" clearable />
        </el-form-item>
        <el-form-item label="汉服种类">
          <el-select v-model="filterForm.categoryId" placeholder="请选择种类" clearable>
            <el-option
              v-for="item in categoryList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="汉服状态">
          <el-select v-model="filterForm.status" placeholder="请选择状态" clearable>
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <el-table
        v-loading="loading"
        :data="productList"
        border
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="汉服图片" width="120">
          <template slot-scope="scope">
            <el-image
              :src="scope.row.images"
              :preview-src-list="[scope.row.images]"
              fit="cover"
              style="width: 80px; height: 80px"
            />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="汉服名称" min-width="120" />
        <el-table-column label="汉服种类" width="120">
          <template slot-scope="scope">
            {{ getCategoryName(scope.row.categoryId) }}
          </template>
        </el-table-column>
        <el-table-column prop="price" label="价格" width="100">
          <template slot-scope="scope">
            ¥{{ scope.row.price.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column prop="sales" label="销量" width="80" />
        <el-table-column prop="dynasty" label="朝代" width="100" />
        <el-table-column prop="style" label="款式" width="100" />
        <el-table-column label="状态" width="80">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
              {{ scope.row.status === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="210" fixed="right">
          <template slot-scope="scope">
            <el-button
              size="mini"
              type="primary"
              @click="handleEdit(scope.row)"
            >编辑</el-button>
            <el-button
              size="mini"
              :type="scope.row.status === 0 ? 'warning' : 'success'"
              @click="handleStatusChange(scope.row)"
            >{{ scope.row.status === 1 ? '下架' : '上架' }}</el-button>
            <el-button
              size="mini"
              type="danger"
              @click="handleDelete(scope.row)"
            >删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="pageSize"
          :current-page="currentPage"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogVisible"
      width="70%"
      :close-on-click-modal="false"
    >
      <el-form
        ref="productForm"
        :model="productForm"
        :rules="rules"
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="汉服名称" prop="name">
              <el-input v-model="productForm.name" placeholder="请输入汉服名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="汉服种类" prop="categoryId">
              <el-select v-model="productForm.categoryId" placeholder="请选择种类">
                <el-option
                  v-for="item in categoryList"
                  :key="item.id"
                  :label="item.name"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="汉服价格" prop="price">
              <el-input-number
                v-model="productForm.price"
                :precision="2"
                :step="0.1"
                :min="0"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="汉服库存" prop="stock">
              <el-input-number
                v-model="productForm.stock"
                :min="0"
                :precision="0"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="朝代" prop="dynasty">
              <el-input v-model="productForm.dynasty" placeholder="请输入朝代" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="款式" prop="style">
              <el-input v-model="productForm.style" placeholder="请输入款式" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="材质" prop="material">
              <el-input v-model="productForm.material" placeholder="请输入材质" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="适用季节" prop="season">
              <el-input v-model="productForm.season" placeholder="请输入适用季节" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="尺码" prop="size">
              <el-input v-model="productForm.size" placeholder="请输入尺码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="颜色" prop="color">
              <el-input v-model="productForm.color" placeholder="请输入颜色" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="汉服图片" prop="images">
          <el-upload
            class="avatar-uploader"
            action="/api/upload/product"
            :show-file-list="false"
            :on-success="handleImageSuccess"
            :before-upload="beforeImageUpload"
            :headers="uploadHeaders"
          >
            <img v-if="productForm.images" :src="productForm.images" class="avatar">
            <i v-else class="el-icon-plus avatar-uploader-icon"></i>
          </el-upload>
        </el-form-item>

        <el-form-item label="汉服描述" prop="description">
          <el-input
            v-model="productForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入汉服描述"
          />
        </el-form-item>

        <el-form-item label="汉服详情" prop="detail">
          <el-input
            v-model="productForm.detail"
            type="textarea"
            :rows="4"
            placeholder="请输入汉服详情HTML"
          />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { mapState, mapActions } from 'vuex';

export default {
  name: 'ProductManagement',
  data() {
    return {
      loading: false,
      filterForm: {
        name: '',
        categoryId: '',
        status: ''
      },
      currentPage: 1,
      pageSize: 10,
      dialogVisible: false,
      productForm: {
        name: '',
        categoryId: '',
        price: 0,
        stock: 0,
        sales: 0,
        dynasty: '',
        style: '',
        material: '',
        season: '',
        size: '',
        color: '',
        images: '',
        description: '',
        detail: '',
        status: 0
      },
      rules: {
        name: [
          { required: true, message: '请输入汉服名称', trigger: 'blur' },
          { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
        ],
        categoryId: [
          { required: true, message: '请选择汉服种类', trigger: 'change' }
        ],
        price: [
          { required: true, message: '请输入汉服价格', trigger: 'blur' }
        ],
        stock: [
          { required: true, message: '请输入汉服库存', trigger: 'blur' }
        ],
        images: [
          { required: true, message: '请上传汉服图片', trigger: 'change' }
        ]
      },
      uploadHeaders: {
        satoken: localStorage.getItem('satoken') || ''
      }
    };
  },
  computed: {
    ...mapState('hanfuProduct', ['productList', 'total']),
    ...mapState('category', ['categoryList']),
    dialogTitle() {
      return this.productForm.id ? '编辑汉服' : '新增汉服';
    }
  },
  created() {
    this.fetchData();
  },
  methods: {
    ...mapActions('hanfuProduct', [
      'fetchProductList',
      'createProduct',
      'updateProduct',
      'deleteProduct',
      'updateProductStatus'
    ]),
    ...mapActions('category', ['fetchAllCategories']),

    async fetchData() {
      this.loading = true;
      try {
        // 获取分类列表
        await this.fetchAllCategories();
        // 获取汉服列表
        await this.fetchProductList({
          page: this.currentPage,
          size: this.pageSize,
          ...this.filterForm
        });
      } catch (error) {
        this.$message.error(error.message || '获取数据失败');
      } finally {
        this.loading = false;
      }
    },

    getCategoryName(categoryId) {
      const category = this.categoryList.find(item => item.id === categoryId);
      return category ? category.name : '';
    },

    async handleSearch() {
      this.currentPage = 1;
      this.loading = true;
      try {
        await this.fetchProductList({
          page: this.currentPage,
          size: this.pageSize,
          ...this.filterForm
        });
      } catch (error) {
        this.$message.error(error.message || '查询失败');
      } finally {
        this.loading = false;
      }
    },
    handleReset() {
      this.filterForm = {
        name: '',
        categoryId: '',
        status: ''
      };
      this.handleSearch();
    },
    handleSizeChange(val) {
      this.pageSize = val;
      this.handleSearch();
    },
    handleCurrentChange(val) {
      this.currentPage = val;
      this.handleSearch();
    },
    handleAdd() {
      this.productForm = {
        name: '',
        categoryId: '',
        price: 0,
        stock: 0,
        sales: 0,
        dynasty: '',
        style: '',
        material: '',
        season: '',
        size: '',
        color: '',
        images: '',
        description: '',
        detail: '',
        status: 0
      };
      this.dialogVisible = true;
    },
    handleEdit(row) {
      this.productForm = { ...row };
      this.dialogVisible = true;
    },
    async handleStatusChange(row) {
      try {
        await this.updateProductStatus({
          id: row.id,
          status: row.status === 1 ? 0 : 1
        });
        this.$message.success('状态更新成功');
        this.handleSearch();
      } catch (error) {
        this.$message.error(error.message || '状态更新失败');
      }
    },
    async handleDelete(row) {
      try {
        await this.$confirm('确认删除该汉服吗？', '提示', {
          type: 'warning'
        });
        await this.deleteProduct(row.id);
        this.$message.success('删除成功');
        this.handleSearch();
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error(error.message || '删除失败');
        }
      }
    },
    handleImageSuccess(res) {
      if (res.code === 200) {
        this.productForm.images = res.data;
        this.$message.success('图片上传成功');
      } else {
        this.$message.error(res.message || '图片上传失败');
      }
    },
    beforeImageUpload(file) {
      const isImage = file.type.startsWith('image/');
      const isLt2M = file.size / 1024 / 1024 < 2;

      if (!isImage) {
        this.$message.error('只能上传图片文件!');
        return false;
      }
      if (!isLt2M) {
        this.$message.error('图片大小不能超过 2MB!');
        return false;
      }
      return true;
    },
    async handleSubmit() {
      try {
        await this.$refs.productForm.validate();
        const formData = { ...this.productForm };
        if (formData.id) {
          await this.updateProduct({ id: formData.id, data: formData });
          this.$message.success('修改成功');
        } else {
          await this.createProduct(formData);
          this.$message.success('新增成功');
        }
        this.dialogVisible = false;
        this.handleSearch();
      } catch (error) {
        if (error !== false) {
          this.$message.error(error.message || '操作失败');
        }
      }
    }
  }
};
</script>

<style lang="scss" scoped>
.product-management {
  padding: 20px;

  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;

    h2 {
      margin: 0;
      font-size: 24px;
      color: #303133;
    }
  }

  .filter-card {
    margin-bottom: 20px;

    .filter-form {
      display: flex;
      flex-wrap: wrap;
      gap: 10px;
    }
  }

  .table-card {
    .pagination-container {
      margin-top: 20px;
      text-align: right;
    }
  }

  .avatar-uploader {
    :deep(.el-upload) {
      border: 1px dashed #d9d9d9;
      border-radius: 6px;
      cursor: pointer;
      position: relative;
      overflow: hidden;

      &:hover {
        border-color: #409EFF;
      }
    }
  }

  .avatar-uploader-icon {
    font-size: 28px;
    color: #8c939d;
    width: 178px;
    height: 178px;
    line-height: 178px;
    text-align: center;
  }

  .avatar {
    width: 178px;
    height: 178px;
    display: block;
  }
}
</style>
