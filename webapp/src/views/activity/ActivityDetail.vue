<template>
  <div class="activity-detail-page">
    <div class="activity-detail-container">
      <el-card class="detail-card">
        <div class="header">
          <div class="header-left">
            <el-button icon="el-icon-back" @click="goBack">返回列表</el-button>
            <h1>{{ activity.title }}</h1>
          </div>
          <div class="actions">
            <favorite
              :target-id="activity.id"
              target-type="activity"
              @change="handleFavoriteChange"
            />
            <el-button
              type="primary"
              :disabled="!canJoin"
              @click="handleJoin"
              :loading="joining"
            >
              {{ getJoinButtonText }}
            </el-button>
          </div>
        </div>

        <div class="cover" v-if="activity.coverImage">
          <el-image :src="activity.coverImage" fit="contain">
            <div slot="error" class="image-slot">
              <i class="el-icon-picture-outline"></i>
            </div>
          </el-image>
        </div>

        <div class="info">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="活动时间">
              {{ formatTime(activity.startTime) }} - {{ formatTime(activity.endTime) }}
            </el-descriptions-item>
            <el-descriptions-item label="活动地点">
              {{ activity.location }}
            </el-descriptions-item>
            <el-descriptions-item label="主办方">
              {{ activity.organizer }}
            </el-descriptions-item>
            <el-descriptions-item label="联系方式">
              {{ activity.contact }}
            </el-descriptions-item>
            <el-descriptions-item label="参与人数">
              {{ activity.currentParticipants }}/{{ activity.maxParticipants }}
            </el-descriptions-item>
            <el-descriptions-item label="活动状态">
              <el-tag :type="getStatusType">{{ getStatusText }}</el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="content" v-html="activity.description"></div>
      </el-card>
    </div>
  </div>
</template>

<script>
import { mapActions, mapGetters, mapState } from 'vuex';
import dayjs from 'dayjs';
import Favorite from '@/components/Favorite/index.vue';

export default {
  name: 'ActivityDetail',
  components: {
    Comment,
    Favorite
  },
  data() {
    return {
      joining: false
    };
  },
  computed: {
    ...mapState('activity', ['currentActivity']),
    activity() {
      return this.currentActivity || {
        id: this.$route.params.id,
        title: '',
        description: '',
        coverImage: '',
        startTime: null,
        endTime: null,
        location: '',
        organizer: '',
        contact: '',
        currentParticipants: 0,
        maxParticipants: 0,
        status: 0
      };
    },
    getStatusType() {
      const types = {
        0: 'info',
        1: 'success',
        2: 'warning'
      };
      return types[this.activity.status] || 'info';
    },
    getStatusText() {
      const texts = {
        0: '未开始',
        1: '进行中',
        2: '已结束'
      };
      return texts[this.activity.status] || '未知';
    },
    canJoin() {
      return this.activity.status === 1 && 
             this.activity.currentParticipants < this.activity.maxParticipants;
    },
    getJoinButtonText() {
      if (this.activity.status === 2) return '活动已结束';
      if (this.activity.status === 0) return '活动未开始';
      if (this.activity.currentParticipants >= this.activity.maxParticipants) return '名额已满';
      return '立即报名';
    }
  },
  created() {
    this.fetchData();
  },
  methods: {
    ...mapActions('activity', ['getActivityDetail', 'joinActivity']),
    goBack() {
      this.$router.push('/activity/list');
    },
    formatTime(time) {
      return dayjs(time).format('YYYY-MM-DD HH:mm');
    },
    async fetchData() {
      try {
        const id = this.$route.params.id;
        await this.getActivityDetail(id);
      } catch (error) {
        this.$message.error('获取数据失败');
      }
    },
    handleFavoriteChange(isFavorited) {
      console.log('收藏状态改变:', isFavorited);
    },
    async handleJoin() {
      if (!this.canJoin) return;

      this.joining = true;
      try {
        await this.joinActivity(this.activity.id);
        this.$message.success('报名成功');
        this.fetchData(); // 刷新数据
      } catch (error) {
        this.$message.error(error.message || '报名失败');
      }
      this.joining = false;
    }
  }
};
</script>

<style lang="scss" scoped>
.activity-detail-page {
  width: 100%;
  padding: 20px;
  box-sizing: border-box;
}

.activity-detail-container {
  max-width: 1200px;
  margin: 0 auto;

  .detail-card {
    background: #fff;
    margin-bottom: 20px;

    .header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;

      .header-left {
        display: flex;
        align-items: center;
        gap: 15px;

        h1 {
          margin: 0;
          font-size: 24px;
          color: #303133;
        }
      }

      .actions {
        display: flex;
        gap: 10px;
      }
    }

    .cover {
      margin-bottom: 20px;
      text-align: center;

      .el-image {
        max-width: 30%;
        max-height: 500px;
        object-fit: contain;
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

    .info {
      margin-bottom: 20px;
    }

    .content {
      margin-top: 20px;
      line-height: 1.8;
      color: #303133;
    }
  }

  .comment-card {
    margin-bottom: 20px;
  }
}
</style> 