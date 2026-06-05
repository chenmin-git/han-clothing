<template>
  <div class="favorite-container">
    <el-button
      :type="isFavorited ? 'danger' : 'primary'"
      :icon="isFavorited ? 'el-icon-star-on' : 'el-icon-star-off'"
      size="small"
      @click="handleFavorite"
      :loading="loading"
    >
      {{ isFavorited ? '已收藏' : '收藏' }}
      <span v-if="showCount" class="favorite-count">({{ count }})</span>
    </el-button>
  </div>
</template>

<script>
import { mapGetters, mapActions } from 'vuex';

export default {
  name: 'Favorite',
  props: {
    targetId: {
      type: [String, Number],
      required: true
    },
    targetType: {
      type: String,
      required: true,
      validator: value => ['craft', 'activity'].includes(value)
    },
    showCount: {
      type: Boolean,
      default: true
    }
  },
  data() {
    return {
      loading: false,
      isFavorited: false,
      count: 0
    };
  },
  computed: {
    ...mapGetters(['isLoggedIn'])
  },
  created() {
    this.checkStatus();
  },
  methods: {
    ...mapActions('favorite', ['addFavorite', 'removeFavorite', 'checkFavoriteStatus']),
    
    async checkStatus() {
      try {
        const payload = {
          targetId: this.targetId,
          targetType: this.targetType
        };
        const { isFavorited, count } = await this.checkFavoriteStatus(payload);
        this.isFavorited = isFavorited;
        this.count = count;
      } catch (error) {
        console.error('检查收藏状态失败:', error);
      }
    },
    
    async handleFavorite() {
      this.loading = true;
      try {
        const payload = {
          targetId: this.targetId,
          targetType: this.targetType
        };
        
        if (this.isFavorited) {
          await this.removeFavorite(payload);
          this.count--;
        } else {
          await this.addFavorite(payload);
          this.count++;
        }
        
        this.isFavorited = !this.isFavorited;
        this.$message.success(this.isFavorited ? '收藏成功' : '已取消收藏');
        this.$emit('change', this.isFavorited);
      } catch (error) {
        this.$message.error(error.message || '操作失败');
      }
      this.loading = false;
    }
  }
};
</script>

<style lang="scss" scoped>
.favorite-container {
  display: inline-block;

  .favorite-count {
    margin-left: 3px;
    font-size: 12px;
  }
}
</style> 