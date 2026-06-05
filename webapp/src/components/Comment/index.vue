<template>
  <div class="comment-container">
    <!-- 评论输入框 -->
    <div class="comment-input" v-if="isAuthenticated">
      <el-input
        type="textarea"
        :rows="2"
        placeholder="写下你的评论..."
        v-model="commentContent"
        maxlength="500"
        show-word-limit
      />
      <div class="comment-actions">
        <el-button type="primary" @click="submitComment" :loading="submitting">
          发表评论
        </el-button>
      </div>
    </div>
    <div v-else class="comment-input-placeholder">
      <el-button type="primary" @click="$emit('show-login')">登录后发表评论</el-button>
    </div>

    <!-- 评论列表 -->
    <div class="comment-list">
      <div class="comment-header">
        <span>全部评论 ({{ commentTotal }})</span>
        <el-select v-model="sortBy" size="small" @change="handleSortChange">
          <el-option label="最新" value="newest" />
          <el-option label="最早" value="oldest" />
        </el-select>
      </div>
      
      <div v-if="!hasComments" class="no-comment">
        暂无评论，快来抢沙发吧！
      </div>
      
      <div v-else class="comment-items">
        <div v-for="comment in mappedComments" :key="comment.id" class="comment-item">
          <div class="comment-user">
            <el-avatar :size="40">
              {{ (comment.userName || 'U').charAt(0) }}
            </el-avatar>
            <div class="user-info">
              <span class="username">{{ comment.userName || '未知用户' }}</span>
              <span class="time">{{ formatTime(comment.createTime) }}</span>
            </div>
          </div>
          <div class="comment-content">{{ comment.content }}</div>
          <div class="comment-footer">
            <el-button 
              type="text" 
              size="small"
              @click="handleLike(comment)"
              :class="{ 'is-liked': comment.isLiked }"
            >
              <i class="el-icon-thumb"></i>
              {{ comment.likeCount || 0 }}
            </el-button>
            <el-button 
              type="text" 
              size="small"
              @click="handleReply(comment)"
            >
              <i class="el-icon-chat-line-square"></i>
              回复
            </el-button>
            <el-button 
              v-if="canDelete(comment)"
              type="text" 
              size="small"
              @click="handleDelete(comment)"
            >
              <i class="el-icon-delete"></i>
              删除
            </el-button>
          </div>
          
          <!-- 回复输入框 -->
          <div v-if="replyTo === comment.id" class="reply-input">
            <el-input
              type="textarea"
              :rows="1"
              v-model="replyContent"
              placeholder="回复评论..."
              maxlength="200"
              show-word-limit
            />
            <div class="reply-actions">
              <el-button size="small" @click="cancelReply">取消</el-button>
              <el-button 
                type="primary" 
                size="small" 
                @click="submitReply(comment)"
                :loading="submitting"
              >
                回复
              </el-button>
            </div>
          </div>

          <!-- 回复列表 -->
          <div v-if="comment.replyCount > 0" class="reply-list">
            <div v-loading="comment.loadingReplies">
              <div v-for="reply in comment.replies" :key="reply.id" class="reply-item">
                <div class="reply-user">
                  <el-avatar :size="30">
                    {{ (reply.user ? (reply.user.nickname || reply.user.username) : 'U').charAt(0) }}
                  </el-avatar>
                  <div class="user-info">
                    <span class="username">{{ reply.user ? (reply.user.nickname || reply.user.username) : '未知用户' }}</span>
                    <span class="time">{{ formatTime(reply.createTime) }}</span>
                  </div>
                </div>
                <div class="reply-content">
                  <template v-if="reply.replyToUser">
                    回复 <span class="reply-to">@{{ reply.replyToUser.nickname || reply.replyToUser.username }}</span>：
                  </template>
                  {{ reply.content }}
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 分页 -->
      <div class="pagination" v-if="commentTotal > pageSize">
        <el-pagination
          background
          layout="prev, pager, next"
          :total="commentTotal"
          :page-size="pageSize"
          :current-page.sync="currentPage"
          @current-change="handlePageChange"
        />
      </div>
    </div>
  </div>
</template>

<script>
import { mapGetters } from 'vuex';
import dayjs from 'dayjs';
import relativeTime from 'dayjs/plugin/relativeTime';
import 'dayjs/locale/zh-cn';

dayjs.extend(relativeTime);
dayjs.locale('zh-cn');

export default {
  name: 'Comment',
  props: {
    targetId: {
      type: [String, Number],
      required: true
    },
    targetType: {
      type: String,
      required: true,
      validator: value => ['craft', 'activity', 'history', 'celebrity', 'topic'].includes(value)
    }
  },
  data() {
    return {
      commentContent: '',
      replyContent: '',
      replyTo: null,
      currentPage: 1,
      pageSize: 10,
      sortBy: 'newest',
      submitting: false
    };
  },
  computed: {
    ...mapGetters('user', ['isAuthenticated', 'userId', 'userRole']),
    ...mapGetters('comment', ['commentList', 'commentTotal']),
    hasComments() {
      return this.commentList && this.commentList.length > 0;
    },
    mappedComments() {
      return (this.commentList || []).map(comment => ({
        ...comment,
        userName: comment.user ? comment.user.nickname : '未知用户',
        replies: comment.replies || [],
        loadingReplies: false
      }));
    }
  },
  created() {
    this.fetchComments();
  },
  methods: {
    formatTime(time) {
      return dayjs(time).fromNow();
    },
    async fetchComments() {
      try {
        await this.$store.dispatch('comment/getComments', {
          targetId: this.targetId,
          targetType: this.targetType,
          page: this.currentPage,
          pageSize: this.pageSize,
          sortBy: this.sortBy
        });
        
        this.$emit('update-count', this.commentTotal);

        if (this.commentList) {
          for (const comment of this.commentList) {
            if (comment.replyCount > 0) {
              await this.loadReplies(comment);
            }
          }
        }
      } catch (error) {
        console.error('获取评论失败:', error);
        this.$message.error('获取评论失败');
      }
    },
    async submitComment() {
      if (!this.commentContent.trim()) {
        this.$message.warning('请输入评论内容');
        return;
      }

      this.submitting = true;
      try {
        await this.$store.dispatch('comment/addComment', {
          targetId: this.targetId,
          targetType: this.targetType,
          content: this.commentContent.trim()
        });
        this.$message.success('评论成功');
        this.commentContent = '';
        await this.fetchComments();
      } catch (error) {
        console.error('提交评论失败:', error);
        this.$message.error('评论失败');
      } finally {
        this.submitting = false;
      }
    },
    async handleLike(comment) {
      if (!this.isAuthenticated) {
        this.$emit('show-login');
        return;
      }
      try {
        await this.$store.dispatch('comment/toggleLike', comment.id);
        await this.fetchComments();
      } catch (error) {
        console.error('点赞失败:', error);
        this.$message.error('点赞失败');
      }
    },
    handleReply(comment) {
      if (!this.isAuthenticated) {
        this.$emit('show-login');
        return;
      }
      this.replyTo = comment.id;
      this.replyContent = '';
    },
    cancelReply() {
      this.replyTo = null;
      this.replyContent = '';
    },
    async submitReply(comment) {
      if (!this.replyContent.trim()) {
        this.$message.warning('请输入回复内容');
        return;
      }

      this.submitting = true;
      try {
        await this.$store.dispatch('comment/addReply', {
          commentId: comment.id,
          content: this.replyContent.trim(),
          replyTo: comment.userId
        });
        this.$message.success('回复成功');
        this.cancelReply();
        await this.fetchComments();
      } catch (error) {
        console.error('提交回复失败:', error);
        this.$message.error('回复失败');
      } finally {
        this.submitting = false;
      }
    },
    async handleDelete(comment) {
      try {
        await this.$confirm('确定要删除这条评论吗？', '提示', {
          type: 'warning'
        });
        await this.$store.dispatch('comment/deleteComment', comment.id);
        this.$message.success('删除成功');
        await this.fetchComments();
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除评论失败:', error);
          this.$message.error('删除失败');
        }
      }
    },
    handlePageChange(page) {
      this.currentPage = page;
      this.fetchComments();
    },
    handleSortChange() {
      this.currentPage = 1;
      this.fetchComments();
    },
    canDelete(comment) {
      return this.isAuthenticated && (
        comment.userId === this.userId || 
        this.userRole === 'admin'
      );
    },
    async loadReplies(comment) {
      if (comment.loadingReplies) return;
      
      const index = this.commentList.findIndex(c => c.id === comment.id);
      if (index === -1) return;

      try {
        comment.loadingReplies = true;
        const response = await this.$store.dispatch('comment/getReplies', {
          commentId: comment.id,
          page: 1,
          pageSize: 10
        });
        
        if (response.code === 200 && response.data) {
          this.$set(this.commentList[index], 'replies', response.data.records || []);
        }
      } catch (error) {
        console.error('获取回复列表失败:', error);
        this.$message.error('获取回复列表失败');
      } finally {
        comment.loadingReplies = false;
      }
    }
  }
};
</script>

<style lang="scss" scoped>
.comment-container {
  padding: 20px 0;

  .comment-input {
    margin-bottom: 20px;
    
    .comment-actions {
      margin-top: 10px;
      text-align: right;
    }
  }

  .comment-input-placeholder {
    text-align: center;
    padding: 20px;
    background: #f8f9fa;
    border-radius: 4px;
    margin-bottom: 20px;
  }

  .comment-list {
    .comment-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;
      padding-bottom: 10px;
      border-bottom: 1px solid #ebeef5;
    }

    .comment-items {
      .comment-item {
        padding: 15px 0;
        border-bottom: 1px solid #ebeef5;

        &:last-child {
          border-bottom: none;
        }

        .comment-user {
          display: flex;
          align-items: center;
          margin-bottom: 10px;

          .user-info {
            margin-left: 10px;

            .username {
              font-weight: 500;
              margin-right: 10px;
            }

            .time {
              color: #909399;
              font-size: 12px;
            }
          }
        }

        .comment-content {
          margin: 10px 0;
          line-height: 1.6;
        }

        .comment-footer {
          display: flex;
          align-items: center;
          gap: 15px;

          .el-button {
            padding: 0;
            border: none;
            background: none;
            
            &.is-liked {
              color: #409EFF;
            }

            &:hover {
              background: none;
            }

            i {
              margin-right: 4px;
            }
          }
        }
      }
    }

    .reply-input {
      margin: 10px 0 10px 40px;
      
      .reply-actions {
        margin-top: 10px;
        text-align: right;
      }
    }

    .reply-list {
      margin-left: 40px;
      margin-top: 10px;
      padding-top: 10px;
      border-top: 1px dashed #ebeef5;

      .reply-item {
        padding: 10px 0;

        .reply-user {
          display: flex;
          align-items: center;
          margin-bottom: 5px;

          .user-info {
            margin-left: 10px;

            .username {
              font-weight: 500;
              margin-right: 10px;
            }

            .time {
              color: #909399;
              font-size: 12px;
            }
          }
        }

        .reply-content {
          margin-left: 40px;
          color: #606266;

          .reply-to {
            color: #409EFF;
            margin-right: 5px;
          }
        }
      }
    }
  }

  .no-comment {
    text-align: center;
    color: #909399;
    padding: 30px 0;
  }

  .pagination {
    margin-top: 20px;
    text-align: center;
  }
}
</style> 