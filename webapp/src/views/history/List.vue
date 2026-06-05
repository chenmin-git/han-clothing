<template>
  <div class="history-list">
    <el-card class="list-card">
      <div class="page-header">
        <h1>汉服历史长卷</h1>
        <p class="subtitle">探寻汉服文化的历史足迹</p>
      </div>

      <div v-if="loading" class="loading-container">
        <el-skeleton :rows="6" animated />
      </div>
      
      <div v-else-if="histories.length > 0" class="history-grid">
        <div
          v-for="item in histories"
          :key="item.id"
          class="history-item"
          @click="viewDetail(item.id)"
        >
          <el-card shadow="hover" class="item-card">
            <img v-if="item.image" :src="item.image" :alt="item.title" class="history-image" />
            <div v-else class="history-image placeholder">
              <i class="el-icon-picture-outline"></i>
            </div>
            <div class="history-info">
              <h2>{{ item.title }}</h2>
              <p class="description">{{ truncateText(item.content, 150) }}</p>
              <div class="meta">
                <span class="time">{{ formatDate(item.createTime) }}</span>
              </div>
            </div>
          </el-card>
        </div>
      </div>
      
      <el-empty v-else description="暂无数据" />

      <!-- 分页 -->
      <div class="pagination-container" v-if="histories.length > 0">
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
  </div>
</template>

<script>
import { mapActions, mapState } from 'vuex';

export default {
  name: 'HistoryList',
  data() {
    return {
      currentPage: 1,
      pageSize: 10
    };
  },
  computed: {
    ...mapState('history', ['loading', 'histories', 'total'])
  },
  created() {
    this.loadHistoryList();
  },
  methods: {
    ...mapActions('history', ['fetchHistories']),
    async loadHistoryList() {
      try {
        await this.fetchHistories({
          page: this.currentPage,
          pageSize: this.pageSize
        });
      } catch (error) {
        console.error('获取历史列表失败:', error);
        this.$message.error('获取历史列表失败');
      }
    },
    formatDate(date) {
      if (!date) return '';
      return new Date(date).toLocaleDateString();
    },
    truncateText(text, length) {
      if (!text) return '';
      // 移除 Markdown 标记
      const plainText = text.replace(/[#*`_~\[\]]/g, '');
      return plainText.length > length ? plainText.substring(0, length) + '...' : plainText;
    },
    viewDetail(id) {
      this.$router.push(`/history/${id}`);
    },
    handlePageChange(page) {
      this.currentPage = page;
      this.loadHistoryList();
    }
  }
};
</script>

<style lang="scss" scoped>
.history-list {
  padding: 20px;
  min-height: calc(100vh - 60px);
  
  .list-card {
    max-width: 1200px;
    margin: 0 auto;
  }

  .page-header {
    text-align: center;
    margin-bottom: 30px;

    h1 {
      color: var(--primary-color);
      font-size: 28px;
      margin-bottom: 10px;
      font-family: "SimSun", serif;
    }

    .subtitle {
      color: #666;
      font-size: 16px;
    }
  }

  .loading-container {
    padding: 20px;
  }

  .history-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
    gap: 20px;
    margin-bottom: 20px;
  }

  .history-item {
    cursor: pointer;
    
    .item-card {
      height: 100%;
      transition: all 0.3s ease;

      &:hover {
        transform: translateY(-5px);
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
      }
    }

    .history-image {
      width: 100%;
      height: 200px;
      object-fit: cover;
      border-radius: 4px 4px 0 0;

      &.placeholder {
        background-color: #f5f7fa;
        display: flex;
        align-items: center;
        justify-content: center;

        i {
          font-size: 40px;
          color: #909399;
        }
      }
    }

    .history-info {
      flex: 1;
      padding: 15px;
      display: flex;
      flex-direction: column;

      h2 {
        margin: 0 0 10px;
        font-size: 18px;
        color: var(--primary-color);
        font-family: "SimSun", serif;
      }

      .description {
        flex: 1;
        margin: 0 0 15px;
        font-size: 14px;
        color: #666;
        line-height: 1.6;
        overflow: hidden;
        display: -webkit-box;
        -webkit-line-clamp: 3;
        -webkit-box-orient: vertical;
      }

      .meta {
        font-size: 12px;
        color: #999;

        .time {
          margin-right: 15px;
        }
      }
    }
  }

  .pagination-container {
    text-align: center;
    margin-top: 20px;
    padding: 10px 0;
  }
}
</style> 