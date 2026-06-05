<template>
  <div class="topic-detail">
    <el-card v-loading="loading">
      <div class="back" @click="$router.back()">
        <i class="el-icon-arrow-left"></i>
        返回列表
      </div>

      <template v-if="topic">
        <div class="topic-header">
          <h1 class="title">{{ topic.title }}</h1>
          <div class="meta">
            <div class="left">
              <el-avatar
                :size="32"
                :src="topic.user ? topic.user.avatar : ''"
              >{{ topic.user ? topic.user.nickname.substr(0, 1) : 'U' }}</el-avatar>
              <span class="author">{{ topic.user ? topic.user.nickname : '未知用户' }}</span>
              <span class="time">{{ formatTime(topic.createTime) }}</span>
            </div>
            <div class="right">
              <span class="count">
                <i class="el-icon-view"></i>
                {{ topic.viewCount || 0 }}
              </span>
              <span class="count">
                <i class="el-icon-chat-dot-round"></i>
                {{ topic.commentCount || 0 }}
              </span>
            </div>
          </div>
        </div>

        <div class="topic-content">
          <el-image
            v-if="topic.coverImage"
            :src="topic.coverImage"
            fit="cover"
            class="cover"
          >
            <div slot="error" class="image-slot">
              <i class="el-icon-picture-outline"></i>
            </div>
          </el-image>
          <div class="content markdown-body" v-html="renderedContent"></div>
        </div>

        <div class="comments">
          <h2 class="section-title">评论 ({{ topic.commentCount || 0 }})</h2>
          
          <!-- 评论输入框 -->
          <div class="comment-input">
            <el-input
              type="textarea"
              v-model="commentContent"
              :rows="3"
              placeholder="写下你的评论..."
              :maxlength="500"
              show-word-limit
            ></el-input>
            <div class="actions">
              <el-button
                type="primary"
                size="small"
                @click="submitComment"
                :loading="submitting"
                :disabled="!commentContent.trim()"
              >
                发表评论
              </el-button>
            </div>
          </div>

          <!-- 评论列表 -->
          <div v-if="!hasComments" class="empty-tip">
            暂无评论，快来抢沙发吧！
          </div>
          <div v-else class="comment-list">
            <div
              v-for="comment in comments"
              :key="comment.id"
              class="comment-item"
            >
              <div class="comment-header">
                <div class="left">
                  <el-avatar
                    :size="32"
                    :src="comment.user ? comment.user.avatar : ''"
                  >{{ comment.user ? comment.user.nickname.substr(0, 1) : 'U' }}</el-avatar>
                  <span class="author">{{ comment.user ? comment.user.nickname : '未知用户' }}</span>
                  <span class="time">{{ formatTime(comment.createTime) }}</span>
                </div>
                <div class="right">
                  <el-button
                    v-if="comment.userId === currentUserId"
                    type="text"
                    size="mini"
                    @click="handleDeleteComment(comment.id)"
                  >
                    删除
                  </el-button>
                  <el-button
                    type="text"
                    size="mini"
                    @click="replyTo(comment)"
                  >
                    回复
                  </el-button>
                  <el-button
                    type="text"
                    size="mini"
                    @click="handleLike(comment.id)"
                  >
                    <i :class="comment.isLiked ? 'el-icon-star-on' : 'el-icon-star-off'"></i>
                    {{ comment.likeCount || 0 }}
                  </el-button>
                </div>
              </div>
              <p class="comment-content">{{ comment.content }}</p>

              <!-- 回复列表 -->
              <div v-if="comment.replyCount > 0" class="replies">
                <div
                  v-for="reply in comment.replies || []"
                  :key="reply.id"
                  class="reply-item"
                >
                  <div class="reply-header">
                    <div class="left">
                      <el-avatar
                        :size="24"
                        :src="reply.user ? reply.user.avatar : ''"
                      >{{ reply.user ? reply.user.nickname.substr(0, 1) : 'U' }}</el-avatar>
                      <span class="author">{{ reply.user ? reply.user.nickname : '未知用户' }}</span>
                      <span v-if="reply.replyToUser" class="reply-to">
                        回复
                        <span class="reply-to-user">{{ reply.replyToUser.nickname }}</span>
                      </span>
                      <span class="time">{{ formatTime(reply.createTime) }}</span>
                    </div>
                    <div class="right">
                      <el-button
                        v-if="reply.userId === currentUserId"
                        type="text"
                        size="mini"
                        @click="handleDeleteComment(reply.id)"
                      >
                        删除
                      </el-button>
                      <el-button
                        type="text"
                        size="mini"
                        @click="replyTo(comment, reply.user.id)"
                      >
                        回复
                      </el-button>
                      <el-button
                        type="text"
                        size="mini"
                        @click="handleLike(reply.id)"
                      >
                        <i :class="reply.isLiked ? 'el-icon-star-on' : 'el-icon-star-off'"></i>
                        {{ reply.likeCount || 0 }}
                      </el-button>
                    </div>
                  </div>
                  <p class="reply-content">{{ reply.content }}</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </template>
    </el-card>

    <!-- 回复对话框 -->
    <el-dialog
      title="回复评论"
      :visible.sync="replyDialogVisible"
      width="500px"
      @close="resetReplyForm"
      custom-class="reply-dialog"
    >
      <el-input
        type="textarea"
        v-model="replyContent"
        :rows="3"
        placeholder="写下你的回复..."
        :maxlength="500"
        show-word-limit
      ></el-input>
      <div slot="footer">
        <el-button @click="replyDialogVisible = false">取 消</el-button>
        <el-button
          type="primary"
          @click="submitReply"
          :loading="submitting"
          :disabled="!replyContent.trim()"
        >
          确 定
        </el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { mapActions, mapGetters } from 'vuex';
import dayjs from 'dayjs';
import MarkdownIt from 'markdown-it';
import DOMPurify from 'dompurify';

export default {
  name: 'TopicDetail',
  data() {
    return {
      loading: false,
      submitting: false,
      commentContent: '',
      replyDialogVisible: false,
      replyContent: '',
      currentReplyTo: null,
      replyToUserId: null,
      md: new MarkdownIt({
        html: true,
        breaks: true,
        linkify: true
      })
    };
  },
  computed: {
    ...mapGetters('forum', ['currentTopic']),
    ...mapGetters('user', ['userInfo']),
    ...mapGetters('comment', [
      'commentList',
      'commentTotal',
      'commentCurrent',
      'commentSize',
      'commentPages'
    ]),
    topic() {
      return this.currentTopic;
    },
    comments() {
      return this.commentList || [];
    },
    currentUserId() {
      return this.userInfo ? this.userInfo.id : null;
    },
    hasComments() {
      return this.comments && this.comments.length > 0;
    },
    renderedContent() {
      if (!this.topic || !this.topic.content) return '';
      const rawHtml = this.md.render(this.topic.content);
      return DOMPurify.sanitize(rawHtml);
    }
  },
  created() {
    if (!this.$route.params.id) {
      this.$message.error('主题ID不能为空');
      this.$router.push('/forum/topics');
      return;
    }
    this.fetchData();
  },
  methods: {
    ...mapActions('forum', [
      'getTopicDetail'
    ]),
    ...mapActions({
      fetchComments: 'comment/getComments',
      createComment: 'comment/addComment',
      createReply: 'comment/addReply',
      removeComment: 'comment/deleteComment',
      likeComment: 'comment/toggleLike'
    }),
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
    async fetchData() {
      if (!this.$route.params.id) {
        this.$message.error('主题ID不能为空');
        this.$router.push('/forum/topics');
        return;
      }

      this.loading = true;
      try {
        const topicId = parseInt(this.$route.params.id);
        if (isNaN(topicId)) {
          throw new Error('无效的主题ID');
        }

        // 先获取主题详情
        await this.getTopicDetail(topicId);
        
        // 确保主题存在后再获取评论
        if (this.topic) {
          console.log('Fetching comments for topic:', topicId);
          const result = await this.fetchComments({
            targetId: topicId,
            targetType: 'topic',
            page: 1,
            pageSize: 10,
            sortBy: 'newest'
          });
          console.log('Fetched comments:', result);
          
          // 加载每个评论的回复
          if (this.comments && this.comments.length > 0) {
            for (const comment of this.comments) {
              if (comment.replyCount > 0) {
                try {
                  const replyResult = await this.$store.dispatch('comment/getReplies', {
                    commentId: comment.id,
                    page: 1,
                    pageSize: 10
                  });
                  if (replyResult.code === 200 && replyResult.data) {
                    comment.replies = replyResult.data.records || [];
                  }
                } catch (error) {
                  console.error('获取评论回复失败:', error);
                }
              }
            }
          }
        } else {
          throw new Error('主题不存在');
        }
      } catch (error) {
        console.error('获取主题详情失败:', error);
        this.$message.error(error.message || '获取主题详情失败');
        this.$router.push('/forum/topics');
      } finally {
        this.loading = false;
      }
    },
    async submitComment() {
      if (!this.commentContent.trim()) {
        this.$message.warning('评论内容不能为空');
        return;
      }

      if (!this.topic || !this.topic.id) {
        this.$message.error('主题不存在');
        return;
      }

      this.submitting = true;
      try {
        console.log('Submitting comment:', {
          targetId: this.topic.id,
          targetType: 'topic',
          content: this.commentContent.trim()
        });
        
        await this.createComment({
          targetId: this.topic.id,
          targetType: 'topic',
          content: this.commentContent.trim()
        });
        
        this.$message.success('评论成功');
        this.commentContent = '';
        
        // 重新获取评论列表
        await this.fetchComments({
          targetId: this.topic.id,
          targetType: 'topic',
          page: 1,
          pageSize: 10,
          sortBy: 'newest'
        });
        
        // 重新获取主题信息以更新评论数
        await this.getTopicDetail(this.topic.id);
      } catch (error) {
        console.error('评论失败:', error);
        this.$message.error(error.message || '评论失败');
      } finally {
        this.submitting = false;
      }
    },
    replyTo(comment, replyToUserId = null) {
      this.currentReplyTo = comment;
      this.replyToUserId = replyToUserId;
      this.replyDialogVisible = true;
    },
    resetReplyForm() {
      this.replyContent = '';
      this.currentReplyTo = null;
      this.replyToUserId = null;
    },
    async submitReply() {
      if (!this.replyContent.trim()) {
        this.$message.warning('回复内容不能为空');
        return;
      }

      if (!this.currentReplyTo || !this.currentReplyTo.id) {
        this.$message.error('回复目标不存在');
        return;
      }

      this.submitting = true;
      try {
        await this.createReply({
          commentId: this.currentReplyTo.id,
          content: this.replyContent.trim(),
          replyTo: this.replyToUserId || this.currentReplyTo.userId
        });
        
        this.$message.success('回复成功');
        this.replyDialogVisible = false;
        this.resetReplyForm();
        
        // 重新获取评论列表和回复
        await this.fetchData();
      } catch (error) {
        console.error('回复失败:', error);
        this.$message.error(error.message || '回复失败');
      } finally {
        this.submitting = false;
      }
    },
    async handleDeleteComment(commentId) {
      if (!commentId) {
        this.$message.error('评论ID不能为空');
        return;
      }

      try {
        await this.$confirm('确定要删除这条评论吗？', '提示', {
          type: 'warning'
        });
        
        await this.removeComment(commentId);
        this.$message.success('删除成功');
        // 重新获取评论列表
        await this.fetchComments({
          targetId: this.topic.id,
          targetType: 'topic',
          page: 1,
          pageSize: 10,
          sortBy: 'newest'
        });
        // 重新获取主题信息以更新评论数
        await this.getTopicDetail(this.topic.id);
      } catch (error) {
        if (error === 'cancel') return;
        console.error('删除失败:', error);
        this.$message.error(error.message || '删除失败');
      }
    },
    async handleLike(commentId) {
      try {
        await this.likeComment(commentId);
        // 重新获取评论列表以更新点赞状态
        await this.fetchComments({
          targetId: this.topic.id,
          targetType: 'topic',
          page: 1,
          pageSize: 10,
          sortBy: 'newest'
        });
      } catch (error) {
        console.error('点赞失败:', error);
        this.$message.error(error.message || '点赞失败');
      }
    }
  }
};
</script>

<style lang="scss" scoped>
.topic-detail {
  padding: 20px;

  .back {
    margin-bottom: 20px;
    cursor: pointer;
    color: #409EFF;
    display: inline-flex;
    align-items: center;
    gap: 5px;

    &:hover {
      color: #66b1ff;
    }
  }

  .topic-header {
    margin-bottom: 30px;

    .title {
      margin: 0 0 20px;
      font-size: 24px;
      color: #303133;
    }

    .meta {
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

  .topic-content {
    margin-bottom: 40px;

    .cover {
      width: 100%;
      max-height: 400px;
      margin-bottom: 20px;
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

    .content {
      margin: 0;
      font-size: 16px;
      line-height: 1.8;
      color: #303133;

      &.markdown-body {
        ::v-deep {
          img {
            max-width: 100%;
            height: auto;
            display: block;
            margin: 1em 0;
          }
          
          p {
            margin: 1em 0;
          }

          a {
            color: #409EFF;
            text-decoration: none;
            
            &:hover {
              text-decoration: underline;
            }
          }
        }
      }
    }
  }

  .comments {
    .section-title {
      margin: 0 0 20px;
      font-size: 18px;
      color: #303133;
    }

    .comment-input {
      margin-bottom: 30px;

      .actions {
        margin-top: 10px;
        text-align: right;
      }
    }

    .empty-tip {
      text-align: center;
      color: #909399;
      padding: 40px 0;
    }

    .comment-list {
      .comment-item {
        margin-bottom: 30px;
        padding-bottom: 30px;
        border-bottom: 1px solid #EBEEF5;

        &:last-child {
          margin-bottom: 0;
          padding-bottom: 0;
          border-bottom: none;
        }

        .comment-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 10px;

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
        }

        .comment-content {
          margin: 0 0 15px;
          font-size: 14px;
          line-height: 1.6;
          color: #303133;
          white-space: pre-wrap;
        }

        .replies {
          margin-left: 42px;
          padding: 15px;
          background: #F5F7FA;
          border-radius: 4px;

          .reply-item {
            margin-bottom: 15px;

            &:last-child {
              margin-bottom: 0;
            }

            .reply-header {
              display: flex;
              justify-content: space-between;
              align-items: center;
              margin-bottom: 8px;

              .left {
                display: flex;
                align-items: center;
                gap: 8px;

                .author {
                  font-size: 13px;
                  color: #303133;
                }

                .time {
                  font-size: 12px;
                  color: #909399;
                }
              }
            }

            .reply-content {
              margin: 0;
              font-size: 13px;
              line-height: 1.6;
              color: #303133;
              white-space: pre-wrap;
            }
          }
        }
      }
    }
  }
}

.reply-to {
  font-size: 12px;
  color: #909399;
  margin: 0 4px;
  
  .reply-to-user {
    color: #409EFF;
  }
}

.reply-dialog {
  :deep(.el-dialog) {
    margin-top: 15vh !important;
  }
}

:deep(.el-dialog__wrapper) {
  z-index: 3000 !important;
}

:deep(.v-modal) {
  z-index: 2999 !important;
}
</style> 