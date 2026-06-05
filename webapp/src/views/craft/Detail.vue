<template>
  <div class="craft-detail">
    <el-card class="detail-card">
      <div class="article-header">
        <h1 class="title">{{ craft.title }}</h1>
        <div class="meta">
          <span class="time">{{ formatDate(craft.createTime) }}</span>
          <span class="views">阅读：{{ craft.views }}</span>
        </div>
      </div>
      
      <div class="article-content" v-html="craft.content"></div>
      
      <!-- 添加点赞和收藏按钮 -->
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

    <!-- 添加评论组件 -->
    <el-card class="comment-card">
      <div slot="header">
        <span>评论 ({{ commentCount }})</span>
      </div>
      <comment 
        :target-id="craft.id"
        target-type="craft"
        @update-count="updateCommentCount"
      />
    </el-card>
  </div>
</template>

<script>
import { mapActions } from 'vuex';
import Comment from '@/components/Comment/index.vue';
import dayjs from 'dayjs';

export default {
  name: 'CraftDetail',
  components: {
    Comment
  },
  data() {
    return {
      craft: {
        id: null,
        title: '',
        content: '',
        createTime: null,
        views: 0
      },
      isLiked: false,
      isFavorited: false,
      likeCount: 0,
      favoriteCount: 0,
      commentCount: 0
    };
  },
  created() {
    this.fetchData();
  },
  methods: {
    ...mapActions('craft', ['getCraftDetail']),
    ...mapActions('like', ['toggleLike', 'getLikeStatus']),
    ...mapActions('favorite', ['toggleFavorite', 'checkFavoriteStatus']),

    async fetchData() {
      try {
        const id = this.$route.params.id;
        const response = await this.getCraftDetail(id);
        this.craft = response.data;
        console.log('Craft detail:', this.craft);
        // 获取点赞状态
        const likeStatus = await this.getLikeStatus({
          targetId: id,
          targetType: 'craft'
        });
        this.isLiked = likeStatus.isLiked;
        this.likeCount = likeStatus.count;
        console.log('Like status:', likeStatus);
        // 获取收藏状态
        const favoriteStatus = await this.checkFavoriteStatus({
          targetId: id,
          targetType: 'craft'
        });
        console.log('Favorite status:', favoriteStatus);
        this.isFavorited = favoriteStatus.isFavorited;
        this.favoriteCount = favoriteStatus.count;
      } catch (error) {
        this.$message.error('获取数据失败');
      }
    },

    async handleLike() {
      try {
        const response = await this.toggleLike({
          targetId: this.craft.id,
          targetType: 'craft'
        });
        this.isLiked = response.data.isLiked;
        this.likeCount = response.data.count;
      } catch (error) {
        this.$message.error('操作失败');
      }
    },

    async handleFavorite() {
      try {
        const response = await this.toggleFavorite({
          targetId: this.craft.id,
          targetType: 'craft'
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
      return dayjs(date).format('YYYY-MM-DD HH:mm');
    }
  }
};
</script>

<style lang="scss" scoped>
.craft-detail {
  padding: 20px;

  .detail-card {
    margin-bottom: 20px;

    .article-header {
      margin-bottom: 20px;

      .title {
        font-size: 24px;
        color: #303133;
        margin-bottom: 10px;
      }

      .meta {
        color: #909399;
        font-size: 14px;

        .time {
          margin-right: 20px;
        }
      }
    }

    .article-content {
      line-height: 1.8;
      color: #606266;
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
  }

  .comment-card {
    margin-top: 20px;
  }
}
</style> 