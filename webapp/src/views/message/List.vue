<template>
  <div class="message-list">
    <el-card class="list-card">
      <div class="page-header">
        <div class="header-left">
          <h1>留言板</h1>
          <p class="subtitle">欢迎留下您的宝贵意见</p>
        </div>
        <div class="header-right">
          <el-button type="primary" icon="el-icon-plus" @click="showAddDialog">
            写留言
          </el-button>
        </div>
      </div>

      <!-- 留言列表 -->
      <div v-if="loading" class="loading-container">
        <el-skeleton :rows="6" animated />
      </div>
      
      <div v-else-if="messages.length > 0" class="message-grid">
        <el-card
          v-for="item in messages"
          :key="item.id"
          class="message-item"
          :class="{ 'with-reply': item.replyContent }"
          shadow="hover"
        >
          <div class="message-content">
            <div class="message-header">
              <span class="user-name">{{ item.userName }}</span>
              <span class="time">{{ formatTime(item.createTime) }}</span>
            </div>
            <p class="content">{{ item.content }}</p>
            <div v-if="item.replyContent" class="reply-content">
              <div class="reply-header">
                <i class="el-icon-s-custom"></i>
                <span>管理员回复</span>
                <span class="time">{{ formatTime(item.replyTime) }}</span>
              </div>
              <p>{{ item.replyContent }}</p>
            </div>
          </div>
        </el-card>
      </div>
      
      <el-empty v-else description="暂无留言" />

      <!-- 分页 -->
      <div class="pagination-container" v-if="total > 0">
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

    <!-- 新增留言对话框 -->
    <el-dialog
      title="写留言"
      :visible.sync="dialogVisible"
      :modal="true"
      :append-to-body="true"
      :lock-scroll="true"
      :close-on-click-modal="false"
      :center="true"
      custom-class="message-dialog"
      width="500px"
      @close="resetForm"
    >
      <el-form :model="messageForm" :rules="rules" ref="messageForm" label-width="80px">
        <el-form-item label="姓名" prop="userName">
          <el-input v-model="messageForm.userName" placeholder="请输入您的姓名"></el-input>
        </el-form-item>
        <el-form-item label="邮箱" prop="userEmail">
          <el-input v-model="messageForm.userEmail" placeholder="请输入您的邮箱"></el-input>
        </el-form-item>
        <el-form-item label="留言内容" prop="content">
          <el-input
            type="textarea"
            v-model="messageForm.content"
            :rows="4"
            placeholder="请输入留言内容"
          ></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitMessage">提 交</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { mapState, mapActions } from 'vuex';
import dayjs from 'dayjs';

export default {
  name: 'MessageList',
  data() {
    return {
      currentPage: 1,
      pageSize: 10,
      dialogVisible: false,
      messageForm: {
        userName: '',
        userEmail: '',
        content: ''
      },
      rules: {
        userName: [
          { required: true, message: '请输入姓名', trigger: 'blur' },
          { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
        ],
        userEmail: [
          { required: true, message: '请输入邮箱', trigger: 'blur' },
          { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
        ],
        content: [
          { required: true, message: '请输入留言内容', trigger: 'blur' },
          { min: 5, max: 500, message: '长度在 5 到 500 个字符', trigger: 'blur' }
        ]
      }
    };
  },
  computed: {
    ...mapState('message', ['loading', 'messages', 'total'])
  },
  created() {
    this.loadMessages();
  },
  methods: {
    ...mapActions('message', ['fetchMessages', 'createMessage']),
    async loadMessages() {
      try {
        await this.fetchMessages({
          page: this.currentPage,
          pageSize: this.pageSize
        });
      } catch (error) {
        this.$message.error('获取留言列表失败');
      }
    },
    formatTime(time) {
      if (!time) return '';
      return dayjs(time).format('YYYY-MM-DD HH:mm:ss');
    },
    showAddDialog() {
      this.dialogVisible = true;
    },
    resetForm() {
      if (this.$refs.messageForm) {
        this.$refs.messageForm.resetFields();
      }
      this.messageForm = {
        userName: '',
        userEmail: '',
        content: ''
      };
    },
    async submitMessage() {
      try {
        await this.$refs.messageForm.validate();
        await this.createMessage(this.messageForm);
        this.$message.success('留言提交成功');
        this.dialogVisible = false;
        this.resetForm();
        this.loadMessages();
      } catch (error) {
        if (error === false) return; // 表单验证失败
        this.$message.error('留言提交失败');
      }
    },
    handlePageChange(page) {
      this.currentPage = page;
      this.loadMessages();
    }
  }
};
</script>

<style lang="scss" scoped>
.message-list {
  padding: 20px;
  min-height: calc(100vh - 60px);
  background-color: #f5f7fa;
  
  .list-card {
    max-width: 1200px;
    margin: 0 auto;
    background-color: #fff;
    border-radius: 8px;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  }

  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 30px;
    padding: 20px;
    border-bottom: 1px solid #f0f0f0;

    .header-left {
      h1 {
        color: var(--primary-color);
        font-size: 28px;
        font-family: "SimSun", serif;
        margin: 0;
      }

      .subtitle {
        color: #666;
        font-size: 16px;
        margin: 5px 0 0;
      }
    }

    .header-right {
      .el-button {
        font-size: 16px;
        padding: 12px 20px;
        border-radius: 4px;
        
        i {
          margin-right: 5px;
        }
      }
    }
  }

  .loading-container {
    padding: 20px;
  }

  .message-grid {
    padding: 20px;
    display: flex;
    flex-direction: column;
    gap: 20px;
  }

  .message-item {
    margin: 0;
    transition: all 0.3s ease;
    border: 1px solid #ebeef5;
    border-radius: 4px;

    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
    }

    .message-content {
      padding: 20px;

      .message-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 10px;

        .user-name {
          font-weight: bold;
          color: var(--primary-color);
        }

        .time {
          color: #999;
          font-size: 12px;
        }
      }

      .content {
        margin: 0;
        line-height: 1.6;
        color: #333;
        font-size: 14px;
      }

      .reply-content {
        margin-top: 15px;
        padding-top: 15px;
        border-top: 1px dashed #ebeef5;

        .reply-header {
          display: flex;
          align-items: center;
          gap: 8px;
          margin-bottom: 8px;
          color: #666;
          font-size: 14px;

          i {
            color: var(--primary-color);
          }

          .time {
            margin-left: auto;
            font-size: 12px;
            color: #999;
          }
        }

        p {
          margin: 0;
          color: #666;
          line-height: 1.6;
          font-size: 14px;
        }
      }
    }
  }

  .pagination-container {
    text-align: center;
    margin-top: 20px;
    padding: 20px;
    border-top: 1px solid #f0f0f0;
  }

  .el-empty {
    padding: 40px 0;
  }
}

// 修改对话框全局样式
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
  width: 500px;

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