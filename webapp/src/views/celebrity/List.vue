<template>
  <div class="celebrity-list">
    <el-card class="list-card">
      <div class="page-header">
        <h1>汉服名人录</h1>
        <p class="subtitle">传承汉服文化，弘扬民族精神</p>
      </div>

      <div v-if="loading" class="loading-container">
        <el-skeleton :rows="6" animated />
      </div>
      
      <div v-else-if="celebrities.length > 0" class="celebrity-grid">
        <div
          v-for="item in celebrities"
          :key="item.id"
          class="celebrity-item"
          @click="viewDetail(item.id)"
        >
          <el-card shadow="hover" class="item-card">
            <img v-if="item.image" :src="item.image" :alt="item.name" class="celebrity-image" />
            <div v-else class="celebrity-image placeholder">
              <i class="el-icon-picture-outline"></i>
            </div>
            <div class="celebrity-info">
              <h2>{{ item.name }}</h2>
              <p class="description">{{ truncateText(item.description, 100) }}</p>
              <div class="meta">
                <span class="time">{{ formatDate(item.createTime) }}</span>
              </div>
            </div>
          </el-card>
        </div>
      </div>
      
      <el-empty v-else description="暂无数据" />

      <!-- 分页 -->
      <div class="pagination-container" v-if="celebrities.length > 0">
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
  name: 'CelebrityList',
  data() {
    return {
      currentPage: 1,
      pageSize: 12
    };
  },
  computed: {
    ...mapState('celebrity', ['loading', 'celebrities', 'total'])
  },
  created() {
    this.loadCelebrityList();
  },
  methods: {
    ...mapActions('celebrity', ['fetchCelebrities']),
    async loadCelebrityList() {
      try {
        await this.fetchCelebrities({
          page: this.currentPage,
          pageSize: this.pageSize
        });
      } catch (error) {
        console.error('获取名人列表失败:', error);
        this.$message.error('获取名人列表失败');
      }
    },
    formatDate(date) {
      if (!date) return '';
      return new Date(date).toLocaleDateString();
    },
    truncateText(text, length) {
      if (!text) return '';
      return text.length > length ? text.substring(0, length) + '...' : text;
    },
    viewDetail(id) {
      this.$router.push(`/celebrity/${id}`);
    },
    handlePageChange(page) {
      this.currentPage = page;
      this.loadCelebrityList();
    }
  }
};
</script>

<style lang="scss" scoped>
.celebrity-list {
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

  .celebrity-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
    gap: 20px;
    margin-bottom: 20px;
  }

  .celebrity-item {
    cursor: pointer;
    
    .item-card {
      height: 100%;
      transition: all 0.3s ease;

      &:hover {
        transform: translateY(-5px);
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
      }
    }

    .celebrity-image {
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

    .celebrity-info {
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