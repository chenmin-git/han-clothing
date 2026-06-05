<template>
  <div class="topic-list">
    <el-card>
      <div slot="header" class="header">
        <span>交流论坛</span>
        <el-button type="primary" size="small" @click="handleCreate">
          发布主题
        </el-button>
      </div>

      <div v-loading="loading">
        <div v-if="topics.length === 0" class="empty-tip">
          暂无主题内容
        </div>
        <div v-else class="topic-items">
          <el-card
            v-for="item in topics"
            :key="item.id"
            class="topic-item"
            shadow="hover"
            @click.native="viewDetail(item.id)"
          >
            <div class="item-content">
              <el-image
                v-if="item.coverImage"
                class="cover"
                :src="item.coverImage"
                fit="cover"
              >
                <div slot="error" class="image-slot">
                  <i class="el-icon-picture-outline"></i>
                </div>
              </el-image>
              <div class="info">
                <h3 class="title">{{ item.title }}</h3>
                <p class="description">{{ item.content }}</p>
                <div class="meta">
                  <div class="left">
                    <el-avatar
                      :size="24"
                      :src="item.user.avatar"
                    >{{ item.user.nickname.substr(0, 1) }}</el-avatar>
                    <span class="author">{{ item.user.nickname }}</span>
                    <span class="time">{{ formatTime(item.createTime) }}</span>
                  </div>
                  <div class="right">
                    <span class="count">
                      <i class="el-icon-view"></i>
                      {{ item.viewCount }}
                    </span>
                    <span class="count">
                      <i class="el-icon-chat-dot-round"></i>
                      {{ item.commentCount }}
                    </span>
                  </div>
                </div>
              </div>
            </div>
          </el-card>
        </div>
      </div>

      <div class="pagination" v-if="total > pageSize">
        <el-pagination
          background
          layout="prev, pager, next"
          :total="total"
          :page-size="pageSize"
          :current-page.sync="currentPage"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 创建/编辑主题对话框 -->
    <el-dialog
      title="发布主题"
      :visible.sync="dialogVisible"
      :modal="true"
      :append-to-body="true"
      :lock-scroll="true"
      :close-on-click-modal="false"
      :center="true"
      custom-class="topic-dialog"
      width="600px"
      @close="resetForm"
    >
      <el-form
        ref="form"
        :model="form"
        :rules="rules"
        label-width="80px"
      >
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入主题标题"></el-input>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <div class="content-editor">
            <el-input
              type="textarea"
              v-model="form.content"
              :rows="6"
              placeholder="请输入主题内容"
            ></el-input>
            <div class="editor-toolbar">
              <el-upload
                class="image-uploader"
                action="/api/upload/topic/content"
                :show-file-list="false"
                :on-success="handleContentImageSuccess"
                :on-error="handleUploadError"
                :before-upload="beforeUpload"
                :headers="uploadHeaders"
                accept="image/*"
                name="file"
              >
                <el-button size="small" type="text">
                  <i class="el-icon-picture"></i>
                  插入图片
                </el-button>
              </el-upload>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="封面">
          <el-upload
            class="cover-uploader"
            action="/api/upload/topic/cover"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            :before-upload="beforeUpload"
            :headers="uploadHeaders"
            accept="image/*"
            name="file"
          >
            <div class="upload-area" v-if="!form.coverImage">
              <i class="el-icon-plus"></i>
              <div class="upload-text">点击上传封面</div>
              <div class="upload-tip">建议尺寸：800x400，大小不超过2MB</div>
            </div>
            <div class="preview-wrapper" v-else>
              <el-image
                :src="form.coverImage"
                fit="cover"
                class="preview"
              >
                <div slot="error" class="image-slot">
                  <i class="el-icon-picture-outline"></i>
                </div>
              </el-image>
              <div class="preview-mask" @click.stop>
                <div class="preview-actions">
                  <el-button type="text" size="small" @click.stop="previewCover">
                    <i class="el-icon-zoom-in"></i>
                  </el-button>
                  <el-button type="text" size="small" @click.stop="removeCover">
                    <i class="el-icon-delete"></i>
                  </el-button>
                </div>
              </div>
            </div>
          </el-upload>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitting">
          确 定
        </el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { mapActions, mapGetters } from 'vuex';
import dayjs from 'dayjs';

export default {
  name: 'TopicList',
  data() {
    return {
      loading: false,
      currentPage: 1,
      pageSize: 10,
      dialogVisible: false,
      dialogTitle: '发布主题',
      submitting: false,
      form: {
        id: null,
        title: '',
        content: '',
        coverImage: ''
      },
      rules: {
        title: [
          { required: true, message: '请输入主题标题', trigger: 'blur' },
          { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
        ],
        content: [
          { required: true, message: '请输入主题内容', trigger: 'blur' },
          { min: 10, max: 2000, message: '长度在 10 到 2000 个字符', trigger: 'blur' }
        ]
      }
    };
  },
  computed: {
    ...mapGetters('forum', ['topicList', 'topicTotal']),
    topics() {
      return this.topicList || [];
    },
    total() {
      return this.topicTotal || 0;
    },
    uploadHeaders() {
      const token = localStorage.getItem('satoken');
      return {
        'Authorization': `Bearer ${token || ''}`
      };
    }
  },
  created() {
    this.fetchTopics();
  },
  methods: {
    ...mapActions('forum', ['getTopics', 'createTopic', 'updateTopic']),
    formatTime(time) {
      if (!time) {
        return '未知时间';
      }
      try {
        return dayjs(time).format('YYYY-MM-DD HH:mm');
      } catch (error) {
        console.error('时间格式化错误:', error);
        return '未知时间';
      }
    },
    async fetchTopics() {
      this.loading = true;
      try {
        await this.getTopics({
          page: this.currentPage,
          pageSize: this.pageSize,
          status: 1
        });
      } catch (error) {
        console.error('获取主题列表失败:', error);
        this.$message.error('获取主题列表失败');
      }
      this.loading = false;
    },
    handlePageChange() {
      this.fetchTopics();
    },
    handleCreate() {
      this.dialogTitle = '发布主题';
      this.form = {
        id: null,
        title: '',
        content: '',
        coverImage: ''
      };
      this.dialogVisible = true;
    },
    viewDetail(id) {
      this.$router.push(`/forum/topics/${id}`);
    },
    beforeUpload(file) {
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
    handleUploadSuccess(response) {
      if (response.code === 200) {
        this.form.coverImage = response.data;
        this.$message.success('上传成功');
      } else {
        this.$message.error(response.msg || '上传失败');
      }
    },
    resetForm() {
      if (this.$refs.form) {
        this.$refs.form.resetFields();
      }
      this.form = {
        id: null,
        title: '',
        content: '',
        coverImage: ''
      };
    },
    async submitForm() {
      if (!this.$refs.form) return;
      
      try {
        await this.$refs.form.validate();
        
        this.submitting = true;
        if (this.form.id) {
          await this.updateTopic(this.form);
          this.$message.success('更新成功');
        } else {
          await this.createTopic(this.form);
          this.$message.success('发布成功');
        }
        
        this.dialogVisible = false;
        this.fetchTopics();
      } catch (error) {
        if (error === false) return; // 表单验证失败
        console.error('提交失败:', error);
        this.$message.error(error.message || '操作失败');
      } finally {
        this.submitting = false;
      }
    },
    handleContentImageSuccess(response) {
      if (response.code === 200) {
        // 在光标位置插入图片
        const imageUrl = response.data;
        const imageMarkdown = `\n![图片](${imageUrl})\n`;
        const textarea = this.$refs.form.$el.querySelector('textarea');
        const start = textarea.selectionStart;
        const end = textarea.selectionEnd;
        this.form.content = this.form.content.substring(0, start) + 
                           imageMarkdown + 
                           this.form.content.substring(end);
        this.$message.success('图片上传成功');
      } else {
        this.$message.error(response.msg || '上传失败');
      }
    },
    previewCover() {
      if (this.form.coverImage) {
        const h = this.$createElement;
        this.$image({
          src: this.form.coverImage,
          fit: 'contain'
        });
      }
    },
    removeCover() {
      this.form.coverImage = '';
    },
    handleUploadError(err, file) {
      console.error('上传失败:', err);
      let message = '上传失败';
      if (err.response) {
        const response = JSON.parse(err.response);
        message = response.message || response.msg || '上传失败';
      }
      this.$message.error(message);
    }
  }
};
</script>

<style lang="scss" scoped>
.topic-list {
  padding: 20px;

  .header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    span {
      font-size: 18px;
      font-weight: bold;
    }
  }

  .empty-tip {
    text-align: center;
    color: #909399;
    padding: 40px 0;
  }

  .topic-items {
    .topic-item {
      margin-bottom: 20px;
      cursor: pointer;
      transition: all 0.3s;

      &:hover {
        transform: translateY(-2px);
      }

      .item-content {
        display: flex;
        gap: 20px;

        .cover {
          width: 200px;
          height: 120px;
          border-radius: 4px;
          overflow: hidden;

          .image-slot {
            display: flex;
            justify-content: center;
            align-items: center;
            width: 100%;
            height: 100%;
            background: #f5f7fa;
            color: #909399;
            font-size: 30px;
          }
        }

        .info {
          flex: 1;
          display: flex;
          flex-direction: column;

          .title {
            margin: 0 0 10px;
            font-size: 16px;
            color: #303133;
          }

          .description {
            margin: 0 0 10px;
            font-size: 14px;
            color: #606266;
            display: -webkit-box;
            -webkit-box-orient: vertical;
            -webkit-line-clamp: 2;
            overflow: hidden;
          }

          .meta {
            margin-top: auto;
            display: flex;
            justify-content: space-between;
            align-items: center;

            .left {
              display: flex;
              align-items: center;
              gap: 10px;

              .author {
                font-size: 14px;
                color: #303133;
              }

              .time {
                font-size: 12px;
                color: #909399;
              }
            }

            .right {
              display: flex;
              gap: 15px;

              .count {
                font-size: 12px;
                color: #909399;

                i {
                  margin-right: 4px;
                }
              }
            }
          }
        }
      }
    }
  }

  .pagination {
    margin-top: 20px;
    text-align: center;
  }
}

.cover-uploader {
  .upload-area {
    width: 360px;
    height: 200px;
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;
    background-color: #fafafa;
    transition: border-color 0.3s;

    &:hover {
      border-color: #409EFF;
      
      .upload-text {
        color: #409EFF;
      }
    }

    i {
      font-size: 28px;
      color: #8c939d;
      margin-bottom: 8px;
    }

    .upload-text {
      font-size: 14px;
      color: #606266;
      margin-bottom: 4px;
    }

    .upload-tip {
      font-size: 12px;
      color: #909399;
    }
  }

  .preview-wrapper {
    width: 360px;
    height: 200px;
    position: relative;
    border-radius: 6px;
    overflow: hidden;

    .preview {
      width: 100%;
      height: 100%;
      display: block;
    }

    .preview-mask {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      background: rgba(0, 0, 0, 0.5);
      opacity: 0;
      transition: opacity 0.3s;
      display: flex;
      justify-content: center;
      align-items: center;

      &:hover {
        opacity: 1;
      }

      .preview-actions {
        .el-button {
          color: #fff;
          font-size: 18px;
          margin: 0 10px;
          padding: 0;

          &:hover {
            color: #409EFF;
          }

          i {
            font-size: inherit;
          }
        }
      }
    }
  }
}

.content-editor {
  position: relative;
  
  .editor-toolbar {
    margin-top: 10px;
    padding: 8px;
    background-color: #f5f7fa;
    border-radius: 4px;
    
    .image-uploader {
      display: inline-block;
      
      .el-button {
        padding: 0;
        
        i {
          margin-right: 4px;
        }
      }
    }
  }
}

// 添加对话框全局样式
::v-deep .el-dialog__wrapper {
  position: fixed;
  top: 0;
  right: 0;
  bottom: 0;
  left: 0;
  overflow: auto;
  margin: 0;
  z-index: 2000;
  display: flex;
  align-items: center;
  justify-content: center;
}

::v-deep .el-dialog {
  position: relative;
  margin: 0 auto;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,.1);

  .el-dialog__header {
    padding: 20px;
    border-bottom: 1px solid #f0f0f0;
    
    .el-dialog__title {
      font-size: 18px;
      color: #333;
      line-height: 24px;
    }
  }

  .el-dialog__body {
    padding: 30px 20px;
  }

  .el-dialog__footer {
    padding: 10px 20px 20px;
    border-top: 1px solid #f0f0f0;
    text-align: right;
  }
}

// 修复遮罩层样式
::v-deep .v-modal {
  position: fixed;
  left: 0;
  top: 0;
  width: 100%;
  height: 100%;
  opacity: 0.5;
  background: #000;
  z-index: 1999;
}
</style> 