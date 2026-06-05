<template>
  <div class="activity-list">
    <div class="activity-header">
      <h2>汉服活动</h2>
      <div class="search-box">
        <el-input
          v-model="searchForm.keyword"
          placeholder="搜索活动名称"
          clearable
          @clear="handleSearch"
          @keyup.enter.native="handleSearch"
        >
          <el-button slot="append" icon="el-icon-search" @click="handleSearch"></el-button>
        </el-input>
      </div>
    </div>

    <div class="activity-content">
      <el-row :gutter="20">
        <el-col 
          :xs="24" 
          :sm="12" 
          :md="8" 
          :lg="6" 
          v-for="activity in activities" 
          :key="activity.id"
        >
          <el-card class="activity-card" shadow="hover" @click.native="goToDetail(activity.id)">
            <div class="activity-cover">
              <el-image 
                :src="activity.coverImage" 
                fit="cover"
                :preview-src-list="[activity.coverImage]">
                <div slot="error" class="image-slot">
                  <i class="el-icon-picture-outline"></i>
                </div>
              </el-image>
            </div>
            <div class="activity-info">
              <h3 class="activity-title">{{ activity.title }}</h3>
              <p class="activity-time">
                <i class="el-icon-time"></i>
                {{ formatTime(activity.startTime) }} - {{ formatTime(activity.endTime) }}
              </p>
              <p class="activity-location">
                <i class="el-icon-location"></i>
                {{ activity.location }}
              </p>
              <p class="activity-description">{{ activity.description }}</p>
              <div class="activity-meta">
                <span class="status" :class="activity.status === 1 ? 'active' : 'ended'">
                  {{ activity.status === 1 ? '进行中' : '已结束' }}
                </span>
                <span class="participants">
                  <i class="el-icon-user"></i>
                  {{ activity.currentParticipants || 0 }}/{{ activity.maxParticipants || 0 }}
                </span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <div class="pagination-container" v-if="totalCount > 0">
        <el-pagination
          background
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page.sync="currentPage"
          :page-sizes="[12, 24, 36, 48]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="totalCount">
        </el-pagination>
      </div>
    </div>
  </div>
</template>

<script>
import { mapState, mapActions } from 'vuex';
import dayjs from 'dayjs';

export default {
  name: 'ActivityList',
  
  data() {
    return {
      searchForm: {
        keyword: ''
      },
      currentPage: 1,
      pageSize: 12,
      loading: false
    };
  },

  computed: {
    ...mapState('activity', {
      activities: state => state.activities || [],
      totalCount: state => state.total || 0
    })
  },

  created() {
    this.fetchData();
  },

  methods: {
    ...mapActions('activity', ['getActivityList']),
    
    async fetchData() {
      try {
        this.loading = true;
        await this.getActivityList({
          page: this.currentPage,
          pageSize: this.pageSize,
          title: this.searchForm.keyword || undefined
        });
      } catch (error) {
        console.error('获取活动列表失败:', error);
        this.$message.error(error.message || '获取活动列表失败');
      } finally {
        this.loading = false;
      }
    },

    handleSearch() {
      this.currentPage = 1;
      this.fetchData();
    },

    handleSizeChange(val) {
      this.pageSize = val;
      this.fetchData();
    },

    handleCurrentChange(val) {
      this.currentPage = val;
      this.fetchData();
    },

    goToDetail(id) {
      this.$router.push(`/activity/${id}`);
    },

    formatTime(time) {
      return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '';
    }
  }
};
</script>

<style lang="scss" scoped>
.activity-list {
  padding: 20px;

  .activity-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;

    h2 {
      margin: 0;
      font-size: 24px;
      color: #303133;
    }

    .search-box {
      width: 300px;
    }
  }

  .activity-content {
    .activity-card {
      margin-bottom: 20px;
      cursor: pointer;
      transition: transform 0.3s;

      &:hover {
        transform: translateY(-5px);
      }

      .activity-cover {
        height: 200px;
        overflow: hidden;

        .el-image {
          width: 100%;
          height: 100%;
        }

        .image-slot {
          display: flex;
          justify-content: center;
          align-items: center;
          height: 100%;
          background: #f5f7fa;
          color: #909399;
          font-size: 30px;
        }
      }

      .activity-info {
        padding: 15px;

        .activity-title {
          margin: 0 0 10px;
          font-size: 18px;
          color: #303133;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }

        .activity-time,
        .activity-location {
          margin: 5px 0;
          font-size: 14px;
          color: #606266;
          display: flex;
          align-items: center;

          i {
            margin-right: 5px;
          }
        }

        .activity-description {
          margin: 10px 0;
          font-size: 14px;
          color: #606266;
          overflow: hidden;
          text-overflow: ellipsis;
          display: -webkit-box;
          -webkit-line-clamp: 2;
          -webkit-box-orient: vertical;
          line-height: 1.5;
          height: 42px;
        }

        .activity-meta {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-top: 10px;

          .status {
            padding: 2px 8px;
            border-radius: 12px;
            font-size: 12px;

            &.active {
              background-color: #f0f9eb;
              color: #67c23a;
            }

            &.ended {
              background-color: #f4f4f5;
              color: #909399;
            }
          }

          .participants {
            display: flex;
            align-items: center;
            color: #909399;
            font-size: 13px;

            i {
              margin-right: 4px;
            }
          }
        }
      }
    }
  }

  .pagination-container {
    margin-top: 30px;
    display: flex;
    justify-content: center;
  }
}
</style> 