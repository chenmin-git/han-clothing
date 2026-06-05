<template>
  <div class="admin-message-list">
    <el-card class="list-card">
      <div class="page-header">
        <h1>留言管理</h1>
      </div>

      <div v-if="loading" class="loading-container">
        <el-skeleton :rows="6" animated />
      </div>

      <el-table
        v-else
        :data="messages"
        style="width: 100%"
        border
      >
        <el-table-column prop="userName" label="用户名" width="120">
          <template slot-scope="scope">
            <div class="user-info">
              <span>{{ scope.row.userName }}</span>
              <el-tooltip :content="scope.row.userEmail" placement="top">
                <i class="el-icon-message"></i>
              </el-tooltip>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column prop="content" label="留言内容">
          <template slot-scope="scope">
            <div class="message-content">
              <p>{{ scope.row.content }}</p>
              <span class="time">{{ formatTime(scope.row.createTime) }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="replyContent" label="回复内容">
          <template slot-scope="scope">
            <div v-if="scope.row.replyContent" class="reply-content">
              <p>{{ scope.row.replyContent }}</p>
              <span class="time">{{ formatTime(scope.row.replyTime) }}</span>
            </div>
            <span v-else>-</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="160" fixed="right">
          <template slot-scope="scope">
            <el-button
              size="mini"
              type="primary"
              @click="handleReply(scope.row)"
            >回复</el-button>
            <el-button
              size="mini"
              type="danger"
              @click="handleDelete(scope.row)"
            >删除</el-button>
          </template>
        </el-table-column>
      </el-table>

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

    <!-- 回复对话框 -->
    <el-dialog
      title="回复留言"
      :visible.sync="replyDialogVisible"
      width="500px"
      :append-to-body="true"
      :lock-scroll="true"
      :close-on-click-modal="false"
      :center="true"
      @close="resetForm"
    >
      <el-form :model="replyForm" :rules="replyRules" ref="replyForm">
        <el-form-item label="回复内容" prop="replyContent">
          <el-input
            type="textarea"
            v-model="replyForm.replyContent"
            :rows="4"
            placeholder="请输入回复内容"
          ></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="replyDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitReply">确 定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { mapState, mapActions } from 'vuex';
import dayjs from 'dayjs';

export default {
  name: 'AdminMessageList',
  data() {
    return {
      currentPage: 1,
      pageSize: 10,
      replyDialogVisible: false,
      currentMessage: null,
      replyForm: {
        replyContent: ''
      },
      replyRules: {
        replyContent: [
          { required: true, message: '请输入回复内容', trigger: 'blur' },
          { min: 2, max: 500, message: '长度在 2 到 500 个字符', trigger: 'blur' }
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
    ...mapActions('message', [
      'fetchMessages',
      'replyMessage',
      'deleteMessage'
    ]),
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
    handleReply(row) {
      this.currentMessage = row;
      this.replyForm.replyContent = row.replyContent || '';
      this.replyDialogVisible = true;
    },
    async submitReply() {
      try {
        await this.$refs.replyForm.validate();
        await this.replyMessage({
          id: this.currentMessage.id,
          replyContent: this.replyForm.replyContent
        });
        this.$message.success('回复成功');
        this.replyDialogVisible = false;
        this.loadMessages();
      } catch (error) {
        if (error === false) return; // 表单验证失败
        this.$message.error('回复失败');
      }
    },
    async handleDelete(row) {
      try {
        await this.$confirm('确认删除该留言?', '提示', {
          type: 'warning'
        });
        await this.deleteMessage(row.id);
        this.$message.success('删除成功');
        this.loadMessages();
      } catch (error) {
        if (error === 'cancel') return;
        this.$message.error('删除失败');
      }
    },
    handlePageChange(page) {
      this.currentPage = page;
      this.loadMessages();
    },
    resetForm() {
      if (this.$refs.replyForm) {
        this.$refs.replyForm.resetFields();
      }
      this.replyForm.replyContent = '';
    }
  }
};
</script>

<style lang="scss" scoped>
.admin-message-list {
  padding: 20px;
  
  .list-card {
    min-height: calc(100vh - 100px);
  }

  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    padding: 20px;
    border-bottom: 1px solid #f0f0f0;

    h1 {
      margin: 0;
      font-size: 24px;
      color: var(--primary-color);
    }
  }

  .loading-container {
    padding: 20px;
  }

  .user-info {
    display: flex;
    align-items: center;
    gap: 8px;

    i {
      color: #909399;
      cursor: pointer;
    }
  }

  .message-content {
    p {
      margin: 0 0 5px;
      line-height: 1.5;
    }

    .time {
      font-size: 12px;
      color: #999;
    }
  }

  .reply-content {
    p {
      margin: 0 0 5px;
      line-height: 1.5;
    }

    .time {
      font-size: 12px;
      color: #999;
    }
  }

  .pagination-container {
    text-align: center;
    margin-top: 20px;
    padding: 20px;
    border-top: 1px solid #f0f0f0;
  }
}

// 对话框全局样式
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