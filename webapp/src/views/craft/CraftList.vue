<template>
  <div class="craft-list">
    <div class="craft-header">
      <h2>汉服制作工艺</h2>
      <div class="search-box">
        <el-input
          v-model="searchForm.keyword"
          placeholder="搜索工艺名称"
          clearable
          @clear="handleSearch"
          @keyup.enter.native="handleSearch"
        >
          <el-button slot="append" icon="el-icon-search" @click="handleSearch"></el-button>
        </el-input>
      </div>
    </div>

    <!-- 添加朝代标签页 -->
    <div class="dynasty-tabs">
      <el-tabs v-model="activeDynasty" @tab-click="handleDynastyChange">
        <el-tab-pane label="全部" :name="null"></el-tab-pane>
        <el-tab-pane label="汉朝" name="汉朝"></el-tab-pane>
        <el-tab-pane label="唐朝" name="唐朝"></el-tab-pane>
        <el-tab-pane label="宋朝" name="宋朝"></el-tab-pane>
        <el-tab-pane label="明朝" name="明朝"></el-tab-pane>
        <el-tab-pane label="清朝" name="清朝"></el-tab-pane>
      </el-tabs>
    </div>

    <div class="craft-content">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="craft in craftList" :key="craft.id">
          <el-card class="craft-card" shadow="hover" @click.native="goToDetail(craft.id)">
            <div class="craft-cover">
              <el-image 
                :src="craft.coverImage" 
                fit="cover"
                :preview-src-list="[craft.coverImage]">
                <div slot="error" class="image-slot">
                  <i class="el-icon-picture-outline"></i>
                </div>
              </el-image>
            </div>
            <div class="craft-info">
              <h3 class="craft-title">{{ craft.title }}</h3>
              <p class="craft-description">{{ craft.description }}</p>
              <div class="craft-meta">
                <span class="dynasty">{{ craft.dynasty }}</span>
                <span class="time">
                  <i class="el-icon-time"></i>
                  {{ formatTime(craft.createTime) }}
                </span>
                <span class="views">
                  <i class="el-icon-view"></i>
                  {{ craft.viewCount }}
                </span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          background
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="currentPage"
          :page-sizes="[12, 24, 36, 48]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total">
        </el-pagination>
      </div>
    </div>

    <!-- 详情对话框 -->
    <el-dialog
      :visible.sync="dialogVisible"
      :title="currentCraft.title"
      width="70%"
      class="craft-dialog"
    >
      <div class="craft-detail">
        <el-image
          v-if="currentCraft.coverImage"
          :src="currentCraft.coverImage"
          fit="contain"
          class="detail-image"
        />
        <div class="detail-content" v-html="currentCraft.content"></div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { mapState, mapActions } from 'vuex';
import dayjs from 'dayjs';

export default {
  name: 'CraftList',
  data() {
    return {
      searchForm: {
        keyword: ''
      },
      currentPage: 1,
      pageSize: 12,
      dialogVisible: false,
      currentCraft: {},
      loading: false,
      activeDynasty: null
    };
  },
  computed: {
    ...mapState('craft', ['craftList', 'total'])
  },
  created() {
    this.fetchData();
  },
  methods: {
    ...mapActions('craft', ['fetchCraftList']),
    async fetchData() {
      try {
        this.loading = true;
        const params = {
          page: this.currentPage,
          pageSize: this.pageSize,
          title: this.searchForm.keyword
        };
        // 只有当选择了具体朝代时才添加朝代参数
        if (this.activeDynasty) {
          params.dynasty = this.activeDynasty;
        }
        await this.fetchCraftList(params);
      } catch (error) {
        console.error('获取工艺列表失败:', error);
        let errorMsg = '获取工艺列表失败';
        if (error.response && error.response.data && error.response.data.msg) {
          errorMsg = error.response.data.msg;
        }
        this.$message.error(errorMsg);
      } finally {
        this.loading = false;
      }
    },
    handleSearch() {
      this.currentPage = 1;
      this.fetchData();
    },
    handleDynastyChange(tab) {
      this.currentPage = 1;
      this.activeDynasty = tab.name === '全部' ? null : tab.name;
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
      this.$router.push(`/craft/${id}`);
    },
    formatTime(time) {
      return dayjs(time).format('YYYY-MM-DD');
    },
    viewDetail(craft) {
      this.currentCraft = craft;
      this.dialogVisible = true;
    }
  }
};
</script>

<style lang="scss" scoped>
.craft-list {
  padding: 20px;

  .craft-header {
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

  .dynasty-tabs {
    margin-bottom: 20px;
  }

  .craft-content {
    .craft-card {
      margin-bottom: 20px;
      cursor: pointer;
      transition: transform 0.3s;

      &:hover {
        transform: translateY(-5px);
      }

      .craft-cover {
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

      .craft-info {
        padding: 15px;

        .craft-title {
          margin: 0 0 10px;
          font-size: 18px;
          color: #303133;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }

        .craft-description {
          margin: 0 0 10px;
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

        .craft-meta {
          display: flex;
          justify-content: space-between;
          color: #909399;
          font-size: 13px;

          .dynasty {
            color: #409EFF;
            font-weight: bold;
          }

          .time, .views {
            display: flex;
            align-items: center;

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

.craft-dialog {
  .craft-detail {
    .detail-image {
      width: 100%;
      max-height: 400px;
      margin-bottom: 20px;
    }

    .detail-content {
      line-height: 1.8;
      color: #303133;
    }
  }
}
</style> 