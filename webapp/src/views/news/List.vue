<template>
  <div class="news-list">
    <el-card class="news-card">
      <div slot="header">
        <span>汉服资讯</span>
      </div>

      <!-- 分类筛选 -->
      <div class="filter-section">
        <el-radio-group v-model="category" @change="handleCategoryChange">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button label="文化历史">文化历史</el-radio-button>
          <el-radio-button label="穿搭指南">穿搭指南</el-radio-button>
          <el-radio-button label="制作工艺">制作工艺</el-radio-button>
        </el-radio-group>
      </div>

      <!-- 资讯列表 -->
      <div class="news-content">
        <el-row :gutter="20" v-loading="loading">
          <el-col :span="8" v-for="news in newsList" :key="news.id">
            <el-card class="news-item" shadow="hover" @click.native="viewDetail(news)">
              <img v-if="news.coverImage" :src="news.coverImage" class="news-image" />
              <div class="news-info">
                <h3 class="news-title">{{ news.title }}</h3>
                <p class="news-meta">
                  <span>{{ news.author }}</span>
                  <span>{{ news.category }}</span>
                  <span>浏览: {{ news.views }}</span>
                </p>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <!-- 空状态 -->
        <div v-if="!loading && (!newsList || newsList.length === 0)" class="empty-state">
          <i class="el-icon-document"></i>
          <p>暂无资讯</p>
        </div>
      </div>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="currentPage"
          :page-sizes="[9, 18, 36]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
        >
        </el-pagination>
      </div>
    </el-card>
  </div>
</template>

<script>
import { mapState } from 'vuex'

export default {
  name: 'NewsList',
  data() {
    return {
      currentPage: 1,
      pageSize: 12,
      category: ''
    }
  },
  computed: {
    ...mapState('news', ['newsList', 'total', 'loading'])
  },
  created() {
    this.fetchNews()
  },
  methods: {
    async fetchNews() {
      try {
        const params = {
          page: this.currentPage,
          size: this.pageSize,
          category: this.category || undefined
        }
        await this.$store.dispatch('news/getNewsList', params)
      } catch (error) {
        this.$message.error('获取资讯列表失败')
      }
    },
    handleCategoryChange() {
      this.currentPage = 1
      this.fetchNews()
    },
    handleSizeChange(val) {
      this.pageSize = val
      this.fetchNews()
    },
    handleCurrentChange(val) {
      this.currentPage = val
      this.fetchNews()
    },
    viewDetail(news) {
      this.$router.push(`/news/detail/${news.id}`)
    }
  }
}
</script>

<style lang="scss" scoped>
.news-list {
  padding: 20px;

  .filter-section {
    margin-bottom: 20px;
  }

  .news-content {
    min-height: 400px;
  }

  .news-item {
    margin-bottom: 20px;
    cursor: pointer;
    transition: all 0.3s;

    &:hover {
      transform: translateY(-5px);
    }

    .news-image {
      width: 100%;
      height: 200px;
      object-fit: cover;
    }

    .news-info {
      padding: 15px;

      .news-title {
        margin: 0 0 10px;
        font-size: 16px;
        font-weight: bold;
        color: var(--primary-color);
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .news-meta {
        color: #909399;
        font-size: 12px;

        span {
          margin-right: 15px;

          &:last-child {
            margin-right: 0;
          }
        }
      }
    }
  }

  .empty-state {
    text-align: center;
    padding: 40px 0;

    i {
      font-size: 48px;
      color: #909399;
      margin-bottom: 20px;
    }

    p {
      color: #909399;
      margin-bottom: 20px;
    }
  }

  .pagination-container {
    margin-top: 20px;
    text-align: center;
  }
}
</style> 