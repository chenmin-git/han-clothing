<template>
  <div class="history-detail">
    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="6" animated />
    </div>
    <el-card v-else-if="history" class="detail-card">
      <div class="page-header">
        <el-button icon="el-icon-back" @click="goBack">返回列表</el-button>
      </div>
      <div class="history-header">
        <h1>{{ history.title }}</h1>
        <div class="history-meta">
          <span>发布时间：{{ formatDate(history.createTime) }}</span>
          <span>阅读：{{ history.views }}</span>
        </div>
      </div>
      <div class="history-content">
        <img v-if="history.image" :src="history.image" :alt="history.title" class="history-image" />
        <div class="history-text">
          <vue-markdown :source="history.content"></vue-markdown>
        </div>
      </div>
      <div class="action-bar">
        <el-button 
          type="text" 
          :class="{ 'is-active': isLiked }"
          @click="handleLike"
        >
          <i class="el-icon-thumb"></i>
          <span>{{ likeCount || 0 }}</span>
        </el-button>
        
        <el-button 
          type="text" 
          :class="{ 'is-active': isFavorited }"
          @click="handleFavorite"
        >
          <i class="el-icon-star-off"></i>
          <span>{{ favoriteCount || 0 }}</span>
        </el-button>
      </div>
    </el-card>
    <el-empty v-else description="暂无数据" />

    <el-card class="comment-card">
      <div slot="header">
        <span>评论 ({{ commentCount }})</span>
      </div>
      <comment 
        v-if="history && history.id"
        :target-id="history.id"
        target-type="history"
        @update-count="updateCommentCount"
        @show-login="handleShowLogin"
      />
    </el-card>
  </div>
</template>

<script>
import { mapActions, mapState } from 'vuex';
import VueMarkdown from 'vue-markdown';
import Comment from '@/components/Comment/index.vue';
import dayjs from 'dayjs';

export default {
  name: 'HistoryDetail',
  components: {
    VueMarkdown,
    Comment
  },
  data() {
    return {
      history: null,
      isLiked: false,
      isFavorited: false,
      likeCount: 0,
      favoriteCount: 0,
      commentCount: 0
    };
  },
  computed: {
    ...mapState('history', ['loading'])
  },
  created() {
    this.fetchHistoryDetail();
  },
  methods: {
    ...mapActions('history', ['fetchHistoryById', 'getHistoryDetail']),
    ...mapActions('like', ['toggleLike', 'getLikeStatus']),
    ...mapActions('favorite', ['toggleFavorite', 'checkFavoriteStatus']),
    async fetchHistoryDetail() {
      try {
        const id = this.$route.params.id;
        console.log('Fetching history with ID:', id);
        const data = await this.fetchHistoryById(id);
        console.log('Received history data:', data);
        this.history = data;
        console.log('Updated history state:', this.history);
        
        try {
          // 获取点赞状态
          const { data: likeData } = await this.getLikeStatus({
            targetId: id,
            targetType: 'history'
          });
          if (likeData) {
            this.isLiked = likeData.isLiked;
            this.likeCount = likeData.count;
          }
        } catch (error) {
          console.error('获取点赞状态失败:', error);
        }
        
        try {
          // 获取收藏状态
          const response = await this.checkFavoriteStatus({
            targetId: id,
            targetType: 'history'
          });
          if (response) {
            const { count, isFavorited } = response;
            this.isFavorited = isFavorited;
            this.favoriteCount = count;
          }
        } catch (error) {
          console.error('获取收藏状态失败:', error);
        }
      } catch (error) {
        console.error('获取历史详情失败:', error);
        this.$message.error('获取历史详情失败');
      }
    },
    async handleLike() {
      if (!this.history || !this.history.id) return;
      try {
        const { data } = await this.toggleLike({
          targetId: this.history.id,
          targetType: 'history'
        });
        if (data) {
          this.isLiked = data.isLiked;
          this.likeCount = data.count;
        }
      } catch (error) {
        console.error('点赞失败:', error);
        this.$message.error('点赞失败');
      }
    },
    async handleFavorite() {
      if (!this.history || !this.history.id) return;
      try {
        const response = await this.toggleFavorite({
          targetId: this.history.id,
          targetType: 'history'
        });
        
        if (response.data) {
          const { count, isFavorited } = response.data;
          this.isFavorited = isFavorited;
          this.favoriteCount = count;
        }
      } catch (error) {
        console.error('收藏失败:', error);
        this.$message.error('收藏失败');
      }
    },
    updateCommentCount(count) {
      this.commentCount = count;
    },
    formatDate(date) {
      if (!date) return '';
      return dayjs(date).format('YYYY-MM-DD HH:mm');
    },
    goBack() {
      if (window.history.length > 1) {
        this.$router.back();
      } else {
        this.$router.push('/history');
      }
    },
    handleShowLogin() {
      this.$emit('show-login');
    }
  }
};
</script>

<style lang="scss" scoped>
.history-detail {
  padding: 20px;
  
  .loading-container {
    max-width: 800px;
    margin: 0 auto;
    padding: 20px;
  }
  
  .detail-card {
    max-width: 800px;
    margin: 0 auto;
  }

  .page-header {
    margin-bottom: 20px;
  }

  .history-header {
    margin-bottom: 20px;
    text-align: center;

    h1 {
      color: var(--primary-color);
      margin-bottom: 10px;
      font-family: "SimSun", serif;
    }

    .history-meta {
      color: #999;
      font-size: 14px;
    }
  }

  .history-content {
    .history-image {
      width: 100%;
      max-height: 400px;
      object-fit: cover;
      margin-bottom: 20px;
      border-radius: 4px;
    }

    .history-text {
      line-height: 1.8;
      color: #333;
      font-size: 16px;

      :deep(h1) {
        font-size: 2em;
        margin: 1em 0;
        color: var(--primary-color);
      }

      :deep(h2) {
        font-size: 1.5em;
        margin: 0.8em 0;
        color: var(--primary-color);
      }

      :deep(h3) {
        font-size: 1.2em;
        margin: 0.6em 0;
        color: var(--primary-color);
      }

      :deep(p) {
        margin: 1em 0;
      }

      :deep(ul), :deep(ol) {
        margin: 1em 0;
        padding-left: 2em;
      }

      :deep(li) {
        margin: 0.5em 0;
      }

      :deep(blockquote) {
        border-left: 4px solid var(--primary-color);
        margin: 1em 0;
        padding: 0.5em 1em;
        background-color: rgba(0, 0, 0, 0.02);
      }

      :deep(code) {
        background-color: #f5f5f5;
        padding: 0.2em 0.4em;
        border-radius: 3px;
        font-family: monospace;
      }

      :deep(pre) {
        background-color: #f5f5f5;
        padding: 1em;
        border-radius: 4px;
        overflow-x: auto;
      }

      :deep(img) {
        max-width: 100%;
        height: auto;
        margin: 1em 0;
        border-radius: 4px;
      }

      :deep(table) {
        width: 100%;
        border-collapse: collapse;
        margin: 1em 0;
      }

      :deep(th), :deep(td) {
        border: 1px solid #ddd;
        padding: 0.5em;
        text-align: left;
      }

      :deep(th) {
        background-color: #f5f5f5;
      }
    }
  }

  .action-bar {
    margin: 20px 0;
    display: flex;
    gap: 20px;
    
    .el-button {
      border: none;
      background: none;
      padding: 0;
      height: auto;
      
      &:hover {
        background: none;
      }
      
      &.is-active {
        color: #409EFF;
      }
      
      i {
        margin-right: 4px;
        font-size: 16px;
      }
      
      span {
        font-size: 14px;
      }
    }
  }

  .comment-card {
    margin-top: 20px;
  }
}
</style> 