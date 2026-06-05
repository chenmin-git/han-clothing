<template>
    <div class="admin-forum-list">
      <el-card class="list-card">
        <div class="page-header">
          <h1>论坛管理</h1>
        </div>
  
        <div v-if="loading" class="loading-container">
          <el-skeleton :rows="6" animated />
        </div>
  
        <el-table
          v-else
          :data="topics"
          style="width: 100%"
          border
        >
          <el-table-column prop="id" label="ID" width="80" />
          
          <el-table-column label="封面" width="120">
            <template slot-scope="scope">
              <el-image
                v-if="scope.row.coverImage"
                :src="scope.row.coverImage"
                fit="cover"
                style="width: 80px; height: 50px; border-radius: 4px;"
              >
                <div slot="error" class="image-slot">
                  <i class="el-icon-picture-outline"></i>
                </div>
              </el-image>
              <span v-else>无封面</span>
            </template>
          </el-table-column>
  
          <el-table-column prop="title" label="标题">
            <template slot-scope="scope">
              <el-link type="primary" @click="viewDetail(scope.row.id)">
                {{ scope.row.title }}
              </el-link>
            </template>
          </el-table-column>
  
          <el-table-column label="作者" width="150">
            <template slot-scope="scope">
              <div class="user-info">
                <el-avatar :size="24" :src="scope.row.user.avatar">
                  {{ scope.row.user.nickname.substr(0, 1) }}
                </el-avatar>
                <span>{{ scope.row.user.nickname }}</span>
              </div>
            </template>
          </el-table-column>
  
          <el-table-column prop="viewCount" label="浏览" width="100" align="center" />
          <el-table-column prop="commentCount" label="评论" width="100" align="center" />
  
          <el-table-column prop="createTime" label="发布时间" width="160">
            <template slot-scope="scope">
              {{ formatTime(scope.row.createTime) }}
            </template>
          </el-table-column>
  
          <el-table-column label="操作" width="150" fixed="right">
            <template slot-scope="scope">
              <el-button
                size="mini"
                type="text"
                @click="viewDetail(scope.row.id)"
              >查看</el-button>
              <el-button
                size="mini"
                type="text"
                class="delete-btn"
                @click="handleDelete(scope.row)"
              >删除</el-button>
            </template>
          </el-table-column>
        </el-table>
  
        <div class="pagination-container" v-if="total > 0">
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
  import { mapState, mapActions } from 'vuex';
  import dayjs from 'dayjs';
  
  export default {
    name: 'AdminForumList',
    data() {
      return {
        loading: false,
        currentPage: 1,
        pageSize: 10
      };
    },
    computed: {
      ...mapState('forum', ['topicList', 'topicTotal']),
      topics() {
        return this.topicList || [];
      },
      total() {
        return this.topicTotal || 0;
      }
    },
    created() {
      this.loadTopics();
    },
    methods: {
      ...mapActions('forum', [
        'getTopics',
        'deleteTopic'
      ]),
      formatTime(time) {
        if (!time) return '';
        return dayjs(time).format('YYYY-MM-DD HH:mm');
      },
      async loadTopics() {
        this.loading = true;
        try {
          console.log('Loading topics with params:', {
            page: this.currentPage,
            pageSize: this.pageSize
          });
          
          await this.getTopics({
            page: this.currentPage,
            pageSize: this.pageSize
          });
          
          console.log('Topics loaded:', {
            topics: this.topics,
            total: this.total
          });
        } catch (error) {
          console.error('获取主题列表失败:', error);
          this.$message.error('获取主题列表失败');
        } finally {
          this.loading = false;
        }
      },
      viewDetail(id) {
        this.$router.push(`/forum/topics/${id}`);
      },
      async handleDelete(row) {
        try {
          await this.$confirm('确认删除该主题？删除后将无法恢复', '提示', {
            type: 'warning'
          });
          
          await this.deleteTopic(row.id);
          this.$message.success('删除成功');
          this.loadTopics();
        } catch (error) {
          if (error === 'cancel') return;
          console.error('删除失败:', error);
          this.$message.error('删除失败');
        }
      },
      handlePageChange() {
        this.loadTopics();
      }
    }
  };
  </script>
  
  <style lang="scss" scoped>
  .admin-forum-list {
    padding: 20px;
    
    .list-card {
      min-height: calc(100vh - 100px);
    }
  
    .page-header {
      margin-bottom: 20px;
      padding: 20px;
      border-bottom: 1px solid #f0f0f0;
  
      h1 {
        margin: 0;
        font-size: 24px;
        color: var(--primary-color);
      }
    }
  
    .loading-container {
      padding: 20px;
    }
  
    .user-info {
      display: flex;
      align-items: center;
      gap: 8px;
    }
  
    .image-slot {
      display: flex;
      justify-content: center;
      align-items: center;
      width: 100%;
      height: 100%;
      background: #f5f7fa;
      color: #909399;
      font-size: 20px;
    }
  
    .delete-btn {
      color: #F56C6C;
      
      &:hover {
        color: #f78989;
      }
    }
  
    .pagination-container {
      text-align: center;
      margin-top: 20px;
      padding: 20px;
      border-top: 1px solid #f0f0f0;
    }
  }
  </style>