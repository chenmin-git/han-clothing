<template>
  <div class="celebrity-detail">
    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="6" animated />
    </div>
    <el-card v-else-if="celebrity" class="detail-card">
      <div class="page-header">
        <el-button icon="el-icon-back" @click="goBack">返回列表</el-button>
      </div>
      <div class="celebrity-header">
        <h1>{{ celebrity.name }}</h1>
        <div class="celebrity-meta">
          <span>发布时间：{{ formatDate(celebrity.createTime) }}</span>
          <span>阅读：{{ celebrity.views }}</span>
        </div>
      </div>
      <div class="celebrity-content">
        <img v-if="celebrity.image" :src="celebrity.image" :alt="celebrity.name" class="celebrity-image" />
        <div class="celebrity-text" v-html="celebrity.description"></div>
      </div>
      <div class="action-bar">
        <el-button 
          type="text" 
          :class="{ 'is-active': isLiked }"
          @click="handleLike"
        >
          <i class="el-icon-thumb"></i>
          <span>{{ likeCount }}</span>
        </el-button>
        
        <el-button 
          type="text" 
          :class="{ 'is-active': isFavorited }"
          @click="handleFavorite"
        >
          <i class="el-icon-star-off"></i>
          <span>{{ favoriteCount }}</span>
        </el-button>
      </div>
    </el-card>
    <el-empty v-else description="暂无数据" />

    <el-card class="comment-card">
      <div slot="header">
        <span>评论 ({{ commentCount }})</span>
      </div>
      <comment 
        v-if="celebrity && celebrity.id"
        :target-id="celebrity.id"
        target-type="celebrity"
        @update-count="updateCommentCount"
      />
    </el-card>
  </div>
</template>

<script>
import { mapActions, mapState } from 'vuex';
import Comment from '@/components/Comment/index.vue';
import dayjs from 'dayjs';

export default {
  name: 'CelebrityDetail',
  components: {
    Comment
  },
  data() {
    return {
      celebrity: null,
      error: null,
      isLiked: false,
      isFavorited: false,
      likeCount: 0,
      favoriteCount: 0,
      commentCount: 0
    };
  },
  computed: {
    ...mapState('celebrity', ['loading'])
  },
  created() {
    this.fetchData();
  },
  methods: {
    ...mapActions('celebrity', ['fetchCelebrityById']),
    ...mapActions('like', ['toggleLike', 'getLikeStatus']),
    ...mapActions('favorite', ['toggleFavorite', 'checkFavoriteStatus']),

    async fetchData() {
      try {
        const id = this.$route.params.id;
        if (!id) {
          throw new Error('名人ID不能为空');
        }
        
        console.log('Fetching celebrity with ID:', id);
        const data = await this.fetchCelebrityById(id);
        
        if (!data) {
          throw new Error('未找到该名人信息');
        }
        
        console.log('Received celebrity data:', data);
        this.celebrity = data;
        this.error = null;
        console.log('Updated celebrity state:', this.celebrity);
        
        // 获取点赞状态
        const likeStatus = await this.getLikeStatus({
          targetId: id,
          targetType: 'celebrity'
        });
        this.isLiked = likeStatus.data.isLiked;
        this.likeCount = likeStatus.data.count;
        
        // 获取收藏状态
        const favoriteStatus = await this.checkFavoriteStatus({
          targetId: id,
          targetType: 'celebrity'
        });
        this.isFavorited = favoriteStatus.isFavorited;
        this.favoriteCount = favoriteStatus.count;
      } catch (error) {
        console.error('获取名人详情失败:', error);
        this.error = error.message || '获取名人详情失败';
        this.$message.error(this.error);
        this.celebrity = null;
      }
    },
    async handleLike() {
      if (!this.celebrity || !this.celebrity.id) return;
      try {
        const response = await this.toggleLike({
          targetId: this.celebrity.id,
          targetType: 'celebrity'
        });
        this.isLiked = response.data.isLiked;
        this.likeCount = response.data.count;
      } catch (error) {
        this.$message.error('操作失败');
      }
    },
    async handleFavorite() {
      if (!this.celebrity || !this.celebrity.id) return;
      try {
        const response = await this.toggleFavorite({
          targetId: this.celebrity.id,
          targetType: 'celebrity'
        });
        this.isFavorited = response.data.isFavorited;
        this.favoriteCount = response.data.count;
      } catch (error) {
        this.$message.error('操作失败');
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
        this.$router.push('/celebrity');
      }
    }
  }
};
</script>

<style lang="scss" scoped>
.celebrity-detail {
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

  .celebrity-header {
    margin-bottom: 20px;
    text-align: center;

    h1 {
      color: var(--primary-color);
      margin-bottom: 10px;
      font-family: "SimSun", serif;
    }

    .celebrity-meta {
      color: #999;
      font-size: 14px;
    }
  }

  .celebrity-content {
    .celebrity-image {
      width: 100%;
      max-height: 400px;
      object-fit: cover;
      margin-bottom: 20px;
      border-radius: 4px;
    }

    .celebrity-text {
      line-height: 1.8;
      color: #333;
      font-size: 16px;
    }
  }

  .action-bar {
    margin-top: 20px;
    padding-top: 20px;
    border-top: 1px solid #EBEEF5;
    display: flex;
    gap: 20px;

    .el-button {
      color: #909399;

      &.is-active {
        color: #409EFF;
      }

      i {
        margin-right: 5px;
      }
    }
  }

  .comment-card {
    margin-top: 20px;
  }
}
</style> 