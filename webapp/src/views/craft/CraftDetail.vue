<template>
  <div class="craft-detail">
    <div class="craft-container">
      <div class="page-header">
        <el-button icon="el-icon-back" @click="goBack">返回列表</el-button>
      </div>

      <el-card class="craft-card" v-loading="loading">
        <div class="craft-header">
          <h1 class="craft-title">{{ craft.title }}</h1>
          <div class="craft-meta">
            <span class="time">
              <i class="el-icon-time"></i>
              {{ formatTime(craft.createTime) }}
            </span>
            <!-- <span class="views">
              <i class="el-icon-view"></i>
              {{ craft.viewCount || 0 }} 浏览
            </span> -->
          </div>
        </div>

        <div class="craft-cover" v-if="craft.coverImage">
          <el-image 
            :src="craft.coverImage" 
            fit="cover"
            :preview-src-list="[craft.coverImage]">
            <div slot="error" class="image-slot">
              <i class="el-icon-picture-outline"></i>
            </div>
          </el-image>
        </div>

        <div class="craft-content" v-html="craft.content"></div>

        <div class="craft-actions">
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

        <div class="craft-comments">
          <h3>评论 ({{ commentCount }})</h3>
          <comment 
            v-if="craft.id"
            :target-id="Number(craft.id)"
            target-type="craft"
            @update-count="updateCommentCount"
          />
        </div>

        <div class="craft-footer">
          <el-button type="text" icon="el-icon-back" @click="goBack">返回列表</el-button>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script>
import { mapState, mapActions } from 'vuex';
import dayjs from 'dayjs';
import Comment from '@/components/Comment/index.vue';

export default {
  name: 'CraftDetail',
  components: {
    Comment
  },
  
  data() {
    return {
      loading: false,
      isLiked: false,
      isFavorited: false,
      likeCount: 0,
      favoriteCount: 0,
      commentCount: 0
    };
  },

  computed: {
    ...mapState('craft', ['currentCraft']),
    craft() {
      return this.currentCraft || {};
    }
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
        this.loading = true;
        const craftId = this.$route.params.id;
        await this.getCraftDetail(craftId);
        
        try {
          // 获取点赞状态
          const { data: likeData } = await this.getLikeStatus({
            targetId: craftId,
            targetType: 'craft'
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
          const favoriteData  = await this.checkFavoriteStatus({
            targetId: craftId,
            targetType: 'craft'
          });
          if (favoriteData) {
            this.isFavorited = favoriteData.isFavorited;
            this.favoriteCount = favoriteData.count;
          }
        } catch (error) {
          console.error('获取收藏状态失败:', error);
        }
      } catch (error) {
        console.error('获取工艺详情失败:', error);
        let errorMsg = '获取工艺详情失败';
        if (error.response && error.response.data && error.response.data.msg) {
          errorMsg = error.response.data.msg;
        }
        this.$message.error(errorMsg);
      } finally {
        this.loading = false;
      }
    },

    async handleLike() {
      try {
        const { data } = await this.toggleLike({
          targetId: this.craft.id,
          targetType: 'craft'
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
      try {
        const { data } = await this.toggleFavorite({
          targetId: this.craft.id,
          targetType: 'craft'
        });
        if (data) {
          this.isFavorited = data.isFavorited;
          this.favoriteCount = data.count;
        }
      } catch (error) {
        console.error('收藏失败:', error);
        this.$message.error('收藏失败');
      }
    },

    updateCommentCount(count) {
      this.commentCount = count;
    },

    formatTime(time) {
      return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '';
    },

    goBack() {
      if (window.history.length > 1) {
        this.$router.back();
      } else {
        this.$router.push('/craft/list');
      }
    }
  }
};
</script>

<style lang="scss" scoped>
.craft-detail {
  padding: 20px;

  .craft-container {
    max-width: 1000px;
    margin: 0 auto;

    .page-header {
      margin-bottom: 20px;
    }

    .craft-card {
      .craft-header {
        text-align: center;
        margin-bottom: 20px;

        .craft-title {
          margin: 0 0 15px;
          font-size: 28px;
          color: #303133;
        }

        .craft-meta {
          color: #909399;
          font-size: 14px;

          .time, .views {
            margin: 0 10px;
            display: inline-flex;
            align-items: center;

            i {
              margin-right: 4px;
            }
          }
        }
      }

      .craft-cover {
        margin-bottom: 20px;
        border-radius: 4px;
        overflow: hidden;

        .el-image {
          width: 100%;
          max-height: 400px;
        }

        .image-slot {
          display: flex;
          justify-content: center;
          align-items: center;
          height: 400px;
          background: #f5f7fa;
          color: #909399;
          font-size: 30px;
        }
      }

      .craft-content {
        line-height: 1.8;
        color: #303133;
        font-size: 16px;

        ::v-deep img {
          max-width: 100%;
          height: auto;
          margin: 10px 0;
        }

        ::v-deep p {
          margin: 1em 0;
        }
      }

      .craft-actions {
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

      .craft-comments {
        margin-top: 30px;
        padding-top: 20px;
        border-top: 1px solid #EBEEF5;

        h3 {
          margin-bottom: 20px;
          font-size: 18px;
          color: #303133;
        }
      }

      .craft-footer {
        margin-top: 30px;
        text-align: center;
        border-top: 1px solid #ebeef5;
        padding-top: 20px;
      }
    }
  }
}
</style> 