<template>
  <div class="category-management">
    <div class="page-header">
      <h2>汉服种类管理</h2>
      <el-button type="primary" @click="handleAdd">新增种类</el-button>
    </div>

    <el-card class="table-card">
      <el-table
        v-loading="loading"
        :data="categoryList"
        border
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="种类名称" min-width="200" />
        <el-table-column prop="code" label="种类编码" width="120" />
        <el-table-column prop="description" label="描述" min-width="300" />
        <el-table-column label="操作" width="200" fixed="right">
          <template slot-scope="scope">
            <el-button
              size="mini"
              type="primary"
              @click="handleEdit(scope.row)"
            >编辑</el-button>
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
      width="50%"
      :close-on-click-modal="false"
    >
      <el-form
        ref="categoryForm"
        :model="categoryForm"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="种类名称" prop="name">
          <el-input v-model="categoryForm.name" placeholder="请输入种类名称" />
        </el-form-item>
        <el-form-item label="种类编码" prop="code">
          <el-input v-model="categoryForm.code" placeholder="请输入种类编码" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="categoryForm.description"
            type="textarea"
            :rows="4"
            placeholder="请输入种类描述"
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
  name: 'CategoryManagement',
  data() {
    return {
      loading: false,
      currentPage: 1,
      pageSize: 10,
      dialogVisible: false,
      dialogTitle: '',
      categoryForm: {
        name: '',
        code: '',
        description: ''
      },
      rules: {
        name: [
          { required: true, message: '请输入种类名称', trigger: 'blur' },
          { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
        ],
        code: [
          { required: true, message: '请输入种类编码', trigger: 'blur' },
          { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
        ]
      }
    };
  },
  computed: {
    ...mapState('category', ['categoryList', 'total']),
    dialogTitle() {
      return this.categoryForm.id ? '编辑种类' : '新增种类';
    }
  },
  created() {
    this.fetchCategoryList({
      page: this.currentPage,
      size: this.pageSize
    });
  },
  methods: {
    ...mapActions('category', [
      'fetchCategoryList',
      'createCategory',
      'updateCategory',
      'deleteCategory'
    ]),
    async handleSearch() {
      this.currentPage = 1;
      await this.fetchCategoryList({
        page: this.currentPage,
        size: this.pageSize
      });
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
      Object.assign(this.categoryForm, { id: undefined, name: '', code: '', description: '' });
      this.dialogVisible = true;
    },
    handleEdit(row) {
      Object.assign(this.categoryForm, row);
      this.dialogVisible = true;
    },
    async handleDelete(row) {
      try {
        await this.$confirm('确认删除该种类吗？', '提示', {
          type: 'warning'
        });
        await this.deleteCategory(row.id);
        this.$message.success('删除成功');
        this.handleSearch();
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error(error.message || '删除失败');
        }
      }
    },
    async handleSubmit() {
      try {
        await this.$refs.categoryForm.validate();
        if (this.categoryForm.id) {
          await this.updateCategory({
            id: this.categoryForm.id,
            data: this.categoryForm
          });
        } else {
          await this.createCategory(this.categoryForm);
        }
        this.$message.success(this.categoryForm.id ? '更新成功' : '创建成功');
        this.dialogVisible = false;
        this.handleSearch();
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error(error.message || '操作失败');
        }
      }
    }
  }
};
</script>

<style lang="scss" scoped>
.category-management {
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

  .table-card {
    .pagination-container {
      margin-top: 20px;
      text-align: right;
    }
  }
}
</style> 