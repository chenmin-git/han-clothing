<template>
  <div class="my-favorites">
    <el-card>
      <div slot="header" class="header">
        <span>我的收藏</span>
      </div>

      <el-tabs v-model="activeTab" @tab-click="handleTabClick">
        <el-tab-pane label="汉服活动" name="activity">
          <div v-loading="loading">
            <div v-if="favorites.length === 0" class="empty-tip">
              暂无收藏的活动
            </div>
            <div v-else class="favorite-list">
              <el-card
                v-for="item in favorites"
                :key="item.id"
                class="favorite-item"
                shadow="hover"
                @click.native="viewDetail('activity', item.id)"
              >
                <div class="item-content">
                  <el-image
                    class="cover"
                    :src="getImageUrl(item.coverImage || item.image)"
                    fit="cover"
                  >
                    <div slot="error" class="image-slot">
                      <i class="el-icon-picture-outline"></i>
                    </div>
                  </el-image>
                  <div class="info">
                    <h3 class="title">{{ item.title }}</h3>
                    <p class="description">{{ item.description }}</p>
                    <div class="meta">
                      <span class="time">收藏于 {{ formatTime(item.createTime) }}</span>
                      <el-button
                        type="text"
                        class="remove-btn"
                        @click.stop="handleRemove(item)"
                      >
                        取消收藏
                      </el-button>
                    </div>
                  </div>
                </div>
              </el-card>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="汉服工艺" name="craft">
          <div v-loading="loading">
            <div v-if="favorites.length === 0" class="empty-tip">
              暂无收藏的工艺
            </div>
            <div v-else class="favorite-list">
              <el-card
                v-for="item in favorites"
                :key="item.id"
                class="favorite-item"
                shadow="hover"
                @click.native="viewDetail('craft', item.id)"
              >
                <div class="item-content">
                  <el-image
                    class="cover"
                    :src="getImageUrl(item.coverImage || item.image)"
                    fit="cover"
                  >
                    <div slot="error" class="image-slot">
                      <i class="el-icon-picture-outline"></i>
                    </div>
                  </el-image>
                  <div class="info">
                    <h3 class="title">{{ item.title }}</h3>
                    <p class="description">{{ item.description }}</p>
                    <div class="meta">
                      <span class="time">收藏于 {{ formatTime(item.createTime) }}</span>
                      <el-button
                        type="text"
                        class="remove-btn"
                        @click.stop="handleRemove(item)"
                      >
                        取消收藏
                      </el-button>
                    </div>
                  </div>
                </div>
              </el-card>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="汉服历史" name="history">
          <div v-loading="loading">
            <div v-if="favorites.length === 0" class="empty-tip">
              暂无收藏的历史
            </div>
            <div v-else class="favorite-list">
              <el-card
                v-for="item in favorites"
                :key="item.id"
                class="favorite-item"
                shadow="hover"
                @click.native="viewDetail('history', item.id)"
              >
                <div class="item-content">
                  <el-image
                    class="cover"
                    :src="getImageUrl(item.coverImage || item.image)"
                    fit="cover"
                  >
                    <div slot="error" class="image-slot">
                      <i class="el-icon-picture-outline"></i>
                    </div>
                  </el-image>
                  <div class="info">
                    <h3 class="title">{{ item.title }}</h3>
                    <p class="description">{{ item.description }}</p>
                    <div class="meta">
                      <span class="time">收藏于 {{ formatTime(item.createTime) }}</span>
                      <el-button
                        type="text"
                        class="remove-btn"
                        @click.stop="handleRemove(item)"
                      >
                        取消收藏
                      </el-button>
                    </div>
                  </div>
                </div>
              </el-card>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="名人介绍" name="celebrity">
          <div v-loading="loading">
            <div v-if="favorites.length === 0" class="empty-tip">
              暂无收藏的名人介绍
            </div>
            <div v-else class="favorite-list">
              <el-card
                v-for="item in favorites"
                :key="item.id"
                class="favorite-item"
                shadow="hover"
                @click.native="viewDetail('celebrity', item.id)"
              >
                <div class="item-content">
                  <el-image
                    class="cover"
                    :src="getImageUrl(item.coverImage || item.image)"
                    fit="cover"
                  >
                    <div slot="error" class="image-slot">
                      <i class="el-icon-picture-outline"></i>
                    </div>
                  </el-image>
                  <div class="info">
                    <h3 class="title">{{ item.title }}</h3>
                    <p class="description">{{ item.description }}</p>
                    <div class="meta">
                      <span class="time">收藏于 {{ formatTime(item.createTime) }}</span>
                      <el-button
                        type="text"
                        class="remove-btn"
                        @click.stop="handleRemove(item)"
                      >
                        取消收藏
                      </el-button>
                    </div>
                  </div>
                </div>
              </el-card>
            </div>
          </div>
        </el-tab-pane>

        <!-- <el-tab-pane label="论坛主题" name="topic">
          <div v-loading="loading">
            <div v-if="favorites.length === 0" class="empty-tip">
              暂无收藏的论坛主题
            </div>
            <div v-else class="favorite-list">
              <el-card
                v-for="item in favorites"
                :key="item.id"
                class="favorite-item"
                shadow="hover"
                @click.native="viewDetail('forum/topics', item.id)"
              >
                <div class="item-content">
                  <el-image
                    v-if="item.coverImage"
                    class="cover"
                    :src="getImageUrl(item.coverImage || item.image)"
                    fit="cover"
                  >
                    <div slot="error" class="image-slot">
                      <i class="el-icon-picture-outline"></i>
                    </div>
                  </el-image>
                  <div class="info">
                    <h3 class="title">{{ item.title }}</h3>
                    <p class="description">{{ item.description }}</p>
                    <div class="meta">
                      <span class="time">收藏于 {{ formatTime(item.createTime) }}</span>
                      <el-button
                        type="text"
                        class="remove-btn"
                        @click.stop="handleRemove(item)"
                      >
                        取消收藏
                      </el-button>
                    </div>
                  </div>
                </div>
              </el-card>
            </div>
          </div>
        </el-tab-pane> -->
      </el-tabs>

      <div class="pagination" v-if="total > pageSize">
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
import { mapActions } from 'vuex';
import dayjs from 'dayjs';

export default {
  name: 'MyFavorites',
  data() {
    return {
      activeTab: 'activity',
      loading: false,
      favorites: [],
      currentPage: 1,
      pageSize: 10,
      total: 0
    };
  },
  created() {
    this.fetchFavorites();
  },
  methods: {
    ...mapActions({
      getFavoritesAction: 'favorite/getFavorites',
      removeFavoriteAction: 'favorite/removeFavorite'
    }),
    formatTime(time) {
      try {
        console.log(time);
        // 解析 ISO 8601 格式的时间字符串
        const date = dayjs(time);
        if (!date.isValid()) {
          return '未知时间';
        }
        return date.format('YYYY-MM-DD HH:mm');
      } catch (error) {
        console.error('时间格式化错误:', error);
        return '未知时间';
      }
    },
    async fetchFavorites() {
      this.loading = true;
      try {
        const response = await this.getFavoritesAction({
          type: this.activeTab,
          page: this.currentPage,
          pageSize: this.pageSize
        });
        if (response && response.data) {
          this.favorites = response.data.records || [];
          this.total = response.data.total || 0;
        } else {
          this.favorites = [];
          this.total = 0;
        }
      } catch (error) {
        console.error('获取收藏列表失败:', error);
        this.$message.error('获取收藏列表失败');
        this.favorites = [];
        this.total = 0;
      }
      this.loading = false;
    },
    handleTabClick() {
      this.currentPage = 1;
      this.fetchFavorites();
    },
    handlePageChange() {
      this.fetchFavorites();
    },
    async handleRemove(item) {
      try {
        await this.$confirm('确认取消收藏该内容吗？', '提示', {
          type: 'warning'
        });
        await this.removeFavoriteAction({
          targetId: item.id,
          targetType: this.activeTab
        });
        this.$message.success('已取消收藏');
        await this.fetchFavorites();
      } catch (error) {
        if (error !== 'cancel') {
          console.error('取消收藏失败:', error);
          this.$message.error('操作失败');
        }
      }
    },
    viewDetail(type, id) {
      this.$router.push(`/${type}/${id}`);
    },
    getImageUrl(path) {
      if (!path) return '';
      if (path.startsWith('http')) return path;
      return 'http://localhost:8084' + path;
    }
  }
};
</script>

<style lang="scss" scoped>
.my-favorites {
  padding: 20px;

  .header {
    span {
      font-size: 18px;
      font-weight: bold;
    }
  }

  .empty-tip {
    text-align: center;
    color: #909399;
    padding: 40px 0;
  }

  .favorite-list {
    .favorite-item {
      margin-bottom: 20px;
      cursor: pointer;
      transition: all 0.3s;

      &:hover {
        transform: translateY(-2px);
      }

      .item-content {
        display: flex;
        gap: 20px;

        .cover {
          width: 200px;
          height: 120px;
          border-radius: 4px;
          overflow: hidden;

          .image-slot {
            display: flex;
            justify-content: center;
            align-items: center;
            width: 100%;
            height: 100%;
            background: #f5f7fa;
            color: #909399;
            font-size: 30px;
          }
        }

        .info {
          flex: 1;
          display: flex;
          flex-direction: column;

          .title {
            margin: 0 0 10px;
            font-size: 16px;
            color: #303133;
          }

          .description {
            margin: 0 0 10px;
            font-size: 14px;
            color: #606266;
            display: -webkit-box;
            -webkit-box-orient: vertical;
            -webkit-line-clamp: 2;
            overflow: hidden;
          }

          .meta {
            margin-top: auto;
            display: flex;
            justify-content: space-between;
            align-items: center;

            .time {
              font-size: 12px;
              color: #909399;
            }

            .remove-btn {
              padding: 0;
              font-size: 12px;
            }
          }
        }
      }
    }
  }

  .pagination {
    margin-top: 20px;
    text-align: center;
  }
}
</style> 