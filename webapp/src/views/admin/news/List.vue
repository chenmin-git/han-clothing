<template>
  <div class="admin-news-list">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="标题">
          <el-input v-model="searchForm.title" placeholder="请输入标题" clearable></el-input>
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="searchForm.category" placeholder="请选择分类" clearable>
            <el-option label="文化历史" value="文化历史"></el-option>
            <el-option label="穿搭指南" value="穿搭指南"></el-option>
            <el-option label="制作工艺" value="制作工艺"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="草稿" :value="0"></el-option>
            <el-option label="已发布" :value="1"></el-option>
            <el-option label="已下架" :value="2"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
          <el-button type="success" @click="handleCreate">新增资讯</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 列表 -->
    <el-card class="list-card">
      <el-table
        v-loading="loading"
        :data="newsList"
        border
        style="width: 100%"
      >
        <el-table-column prop="title" label="标题" min-width="200">
          <template slot-scope="scope">
            <el-link type="primary" @click="handleEdit(scope.row)">{{ scope.row.title }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="author" label="作者" width="120"></el-table-column>
        <el-table-column prop="category" label="分类" width="120"></el-table-column>
        <el-table-column prop="views" label="浏览量" width="100"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
        <el-table-column label="操作" width="230" fixed="right">
          <template slot-scope="scope">
            <el-button
              size="mini"
              @click="handleEdit(scope.row)"
            >编辑</el-button>
            <el-button
              size="mini"
              type="success"
              v-if="scope.row.status === 0 || scope.row.status === 2"
              @click="handlePublish(scope.row)"
            >{{ scope.row.status === 0 ? '发布' : '上架' }}</el-button>
            <el-button
              size="mini"
              type="warning"
              v-if="scope.row.status === 1"
              @click="handleUnpublish(scope.row)"
            >下架</el-button>
            <el-button
              size="mini"
              type="danger"
              @click="handleDelete(scope.row)"
            >删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="currentPage"
          :page-sizes="[10, 20, 50]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
        >
        </el-pagination>
      </div>
    </el-card>

    <!-- 编辑对话框 -->
    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogVisible"
      width="70%"
      @close="resetForm"
    >
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题"></el-input>
        </el-form-item>
        <el-form-item label="作者" prop="author">
          <el-input v-model="form.author" placeholder="请输入作者"></el-input>
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择分类">
            <el-option label="文化历史" value="文化历史"></el-option>
            <el-option label="穿搭指南" value="穿搭指南"></el-option>
            <el-option label="制作工艺" value="制作工艺"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="封面图片" prop="coverImage">
          <el-upload
            class="upload-demo"
            action="/api/upload/news"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            :before-upload="beforeUpload">
            <el-button size="small" type="primary">点击上传</el-button>
            <div slot="tip" class="el-upload__tip">只能上传jpg/png文件，且不超过2MB</div>
          </el-upload>
          <div v-if="form.coverImage" class="image-preview">
            <img :src="form.coverImage" class="preview-image">
            <div class="image-actions">
              <el-button type="text" @click="removeCoverImage">删除图片</el-button>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            type="textarea"
            v-model="form.content"
            :rows="10"
            placeholder="请输入内容（支持Markdown格式）"
          ></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitForm">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { mapState } from 'vuex'

export default {
  name: 'AdminNewsList',
  data() {
    return {
      searchForm: {
        title: '',
        category: '',
        status: '',
      },
      currentPage: 1,
      pageSize: 10,
      dialogVisible: false,
      form: {
        title: '',
        author: '',
        category: '',
        coverImage: '',
        content: '',
      },
      rules: {
        title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
        author: [{ required: true, message: '请输入作者', trigger: 'blur' }],
        category: [{ required: true, message: '请选择分类', trigger: 'change' }],
        content: [{ required: true, message: '请输入内容', trigger: 'blur' }],
      },
      currentId: null,
      uploadHeaders: {
        Authorization: `Bearer ${localStorage.getItem('token')}`,
        'satoken': localStorage.getItem('satoken')
      }
    }
  },
  computed: {
    ...mapState('news', ['newsList', 'total', 'loading']),
    dialogTitle() {
      return this.currentId ? '编辑资讯' : '新增资讯'
    },
  },
  created() {
    this.fetchNews()
  },
  methods: {
    async fetchNews() {
      try {
        const params = {
          page: this.currentPage,
          size: this.pageSize,
          ...this.searchForm,
        }
        await this.$store.dispatch('news/getNewsListAdmin', params)
      } catch (error) {
        this.$message.error('获取资讯列表失败')
      }
    },
    handleSearch() {
      this.currentPage = 1
      this.fetchNews()
    },
    resetSearch() {
      this.searchForm = {
        title: '',
        category: '',
        status: '',
      }
      this.handleSearch()
    },
    handleSizeChange(val) {
      this.pageSize = val
      this.fetchNews()
    },
    handleCurrentChange(val) {
      this.currentPage = val
      this.fetchNews()
    },
    getStatusType(status) {
      const statusMap = {
        0: 'info',    // 草稿
        1: 'success', // 已发布
        2: 'warning'  // 已下架
      }
      return statusMap[status] || 'info'
    },
    getStatusText(status) {
      const statusMap = {
        0: '草稿',
        1: '已发布',
        2: '已下架'
      }
      return statusMap[status] || '未知'
    },
    handleCreate() {
      this.currentId = null
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.currentId = row.id
      this.form = { ...row }
      this.dialogVisible = true
    },
    async handlePublish(row) {
      try {
        await this.$confirm(`确定要${row.status === 0 ? '发布' : '上架'}该资讯吗？`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await this.$store.dispatch('news/updateNewsStatus', {
          id: row.id,
          status: 1
        })
        this.$message.success(row.status === 0 ? '发布成功' : '上架成功')
        this.fetchNews()
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error(row.status === 0 ? '发布失败' : '上架失败')
        }
      }
    },
    async handleUnpublish(row) {
      try {
        await this.$confirm('确定要下架该资讯吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await this.$store.dispatch('news/updateNewsStatus', {
          id: row.id,
          status: 2
        })
        this.$message.success('下架成功')
        this.fetchNews()
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('下架失败')
        }
      }
    },
    async handleDelete(row) {
      try {
        await this.$confirm('确定要删除该资讯吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'danger',
        })
        await this.$store.dispatch('news/deleteNews', row.id)
        this.$message.success('删除成功')
        this.fetchNews()
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('删除失败')
        }
      }
    },
    resetForm() {
      this.form = {
        title: '',
        author: '',
        category: '',
        coverImage: '',
        content: '',
      }
      this.currentId = null
      if (this.$refs.form) {
        this.$refs.form.resetFields()
      }
    },
    async submitForm() {
      try {
        await this.$refs.form.validate()
        if (this.currentId) {
          await this.$store.dispatch('news/updateNews', {
            id: this.currentId,
            news: this.form,
          })
          this.$message.success('更新成功')
        } else {
          await this.$store.dispatch('news/createNews', this.form)
          this.$message.success('创建成功')
        }
        this.dialogVisible = false
        this.fetchNews()
      } catch (error) {
        if (error !== false) {
          this.$message.error(this.currentId ? '更新失败' : '创建失败')
        }
      }
    },
    beforeUpload(file) {
      const isImage = file.type === 'image/jpeg' || file.type === 'image/png'
      const isLt2M = file.size / 1024 / 1024 < 2

      if (!isImage) {
        this.$message.error('上传图片只能是 JPG 或 PNG 格式!')
        return false
      }
      if (!isLt2M) {
        this.$message.error('上传图片大小不能超过 2MB!')
        return false
      }
      return true
    },
    handleUploadSuccess(response) {
      if (response.code === 200) {
        this.form.coverImage = response.data
        this.$message.success('上传成功')
      } else {
        this.$message.error(response.message || '上传失败')
      }
    },
    handleUploadError() {
      this.$message.error('上传失败，请重试')
    },
    removeCoverImage() {
      this.$confirm('确定要删除封面图片吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // 如果需要，这里可以调用后端接口删除文件
        this.form.coverImage = ''
        this.$message.success('删除成功')
      }).catch(() => {})
    },
  },
}
</script>

<style lang="scss" scoped>
.admin-news-list {
  padding: 20px;

  .search-card {
    margin-bottom: 20px;
  }

  .list-card {
    margin-bottom: 20px;
  }

  .pagination-container {
    margin-top: 20px;
    text-align: right;
  }

  .image-preview {
    margin-top: 10px;
    position: relative;
    display: inline-block;

    .preview-image {
      max-width: 200px;
      max-height: 200px;
      border-radius: 4px;
    }

    .image-actions {
      margin-top: 5px;
      text-align: center;
    }
  }

  .el-upload__tip {
    line-height: 1.2;
    padding-top: 5px;
    color: #909399;
  }
}
</style> 