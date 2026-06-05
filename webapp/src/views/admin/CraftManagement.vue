<template>
  <div class="craft-management">
    <div class="page-header">
      <h2>汉服制作工艺管理</h2>
      <el-button type="primary" @click="handleAdd">新增工艺</el-button>
    </div>

    <el-card class="table-card">
      <div class="filter-container">
        <el-input
          v-model="searchTitle"
          placeholder="请输入标题"
          style="width: 200px;"
          class="filter-item"
          @keyup.enter.native="handleSearch"
        />
        <el-button class="filter-item" type="primary" icon="el-icon-search" @click="handleSearch">
          搜索
        </el-button>
      </div>

      <el-table
        v-loading="loading"
        :data="craftList"
        border
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column label="封面图" width="120">
          <template slot-scope="scope">
            <el-image
              v-if="scope.row.coverImage"
              :src="scope.row.coverImage"
              style="width: 80px; height: 80px"
              :preview-src-list="[scope.row.coverImage]"
            >
              <div slot="error" class="image-slot">
                <i class="el-icon-picture-outline"></i>
              </div>
            </el-image>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
              {{ scope.row.status === 1 ? '已发布' : '未发布' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="250" fixed="right">
          <template slot-scope="scope">
            <el-button
              size="mini"
              :type="scope.row.status === 1 ? 'warning' : 'success'"
              @click="handleStatusChange(scope.row)"
            >{{ scope.row.status === 1 ? '下架' : '发布' }}</el-button>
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
          :current-page.sync="currentPage"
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
        ref="craftForm"
        :model="craftForm"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="标题" prop="title">
          <el-input v-model="craftForm.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="封面图" prop="coverImage">
          <el-upload
            class="avatar-uploader"
            action="/api/upload/craft"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
            :headers="uploadHeaders"
          >
            <img v-if="craftForm.coverImage" :src="craftForm.coverImage" class="avatar">
            <i v-else class="el-icon-plus avatar-uploader-icon"></i>
          </el-upload>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="craftForm.content"
            type="textarea"
            :rows="10"
            placeholder="请输入内容"
          />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="craftForm.sort" :min="0" :max="999" />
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
  name: 'CraftManagement',
  data() {
    return {
      loading: false,
      searchTitle: '',
      currentPage: 1,
      pageSize: 10,
      dialogVisible: false,
      craftForm: {
        title: '',
        content: '',
        coverImage: '',
        sort: 0
      },
      rules: {
        title: [
          { required: true, message: '请输入标题', trigger: 'blur' },
          { min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur' }
        ],
        content: [
          { required: true, message: '请输入内容', trigger: 'blur' }
        ],
        coverImage: [
          { required: true, message: '请上传封面图', trigger: 'change' }
        ]
      },
      uploadHeaders: {
        satoken: localStorage.getItem('satoken') || ''
      }
    };
  },
  computed: {
    ...mapState('craft', ['craftList', 'total']),
    dialogTitle() {
      return this.craftForm.id ? '编辑工艺' : '新增工艺';
    }
  },
  created() {
    this.fetchData();
  },
  methods: {
    ...mapActions('craft', [
      'fetchCraftList',
      'createCraft',
      'updateCraft',
      'deleteCraft',
      'updateCraftStatus'
    ]),
    async fetchData() {
      this.loading = true;
      try {
        await this.fetchCraftList({
          page: this.currentPage,
          pageSize: this.pageSize,
          title: this.searchTitle
        });
      } catch (error) {
        this.$message.error('获取数据失败');
      }
      this.loading = false;
    },
    handleSearch() {
      this.currentPage = 1;
      this.fetchData();
    },
    handleSizeChange(val) {
      this.pageSize = val;
      this.fetchData();
    },
    handleCurrentChange(val) {
      this.currentPage = val;
      this.fetchData();
    },
    handleAdd() {
      this.craftForm = {
        title: '',
        content: '',
        coverImage: '',
        sort: 0
      };
      this.dialogVisible = true;
    },
    handleEdit(row) {
      this.craftForm = { ...row };
      this.dialogVisible = true;
    },
    async handleDelete(row) {
      try {
        await this.$confirm('确认删除该工艺吗？', '提示', {
          type: 'warning'
        });
        await this.deleteCraft(row.id);
        this.$message.success('删除成功');
        this.fetchData();
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('删除失败');
        }
      }
    },
    async handleStatusChange(row) {
      try {
        const newStatus = row.status === 1 ? 0 : 1;
        await this.updateCraftStatus({
          id: row.id,
          status: newStatus
        });
        this.$message.success('状态更新成功');
        this.fetchData();
      } catch (error) {
        this.$message.error('状态更新失败');
      }
    },
    beforeUpload(file) {
      const isImage = file.type.startsWith('image/');
      const isLt2M = file.size / 1024 / 1024 < 2;

      if (!isImage) {
        this.$message.error('上传文件只能是图片格式!');
        return false;
      }
      if (!isLt2M) {
        this.$message.error('上传图片大小不能超过 2MB!');
        return false;
      }
      return true;
    },
    handleUploadSuccess(res) {
      if (res.code === 200) {
        this.craftForm.coverImage = res.data;
      } else {
        this.$message.error('上传失败');
      }
    },
    async handleSubmit() {
      try {
        await this.$refs.craftForm.validate();
        if (this.craftForm.id) {
          await this.updateCraft(this.craftForm);
        } else {
          await this.createCraft(this.craftForm);
        }
        this.$message.success(this.craftForm.id ? '更新成功' : '创建成功');
        this.dialogVisible = false;
        this.fetchData();
      } catch (error) {
        this.$message.error(error.message || '操作失败');
      }
    }
  }
};
</script>

<style lang="scss" scoped>
.craft-management {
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

  .filter-container {
    margin-bottom: 20px;

    .filter-item {
      margin-right: 10px;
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

  .pagination-container {
    margin-top: 20px;
    text-align: right;
  }
}
</style> 