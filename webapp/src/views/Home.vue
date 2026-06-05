<template>
  <div class="home-container">
    <!-- 轮播图部分 -->
    <el-carousel height="400px" class="banner">
      <el-carousel-item v-for="(item, index) in banners" :key="index">
        <img :src="item.image" :alt="item.title" class="banner-image" />
        <div class="banner-content">
          <h2>{{ item.title }}</h2>
          <p>{{ item.description }}</p>
        </div>
      </el-carousel-item>
    </el-carousel>

    <!-- 汉服历史部分 -->
    <div class="section history-section">
      <h2 class="section-title">汉服历史</h2>
      <el-row :gutter="20">
        <el-col :span="6" v-for="history in histories" :key="history.id">
          <el-card class="history-card" shadow="hover">
            <img :src="history.image" class="history-image" />
            <div class="history-info">
              <h3>{{ history.title }}</h3>
              <p>{{ history.content }}</p>
              <el-button type="text" @click="goToHistory(history.id)"
                >了解更多</el-button
              >
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 汉服名人部分 -->
    <div class="section celebrities-section">
      <h2 class="section-title">汉服名人</h2>
      <el-row :gutter="20">
        <el-col :span="6" v-for="celebrity in celebrities" :key="celebrity.id">
          <el-card class="celebrity-card" shadow="hover">
            <img :src="celebrity.image" class="celebrity-image" />
            <div class="celebrity-info">
              <h3>{{ celebrity.name }}</h3>
              <p>{{ celebrity.description }}</p>
              <el-button type="text" @click="goToCelebrity(celebrity.id)"
                >了解更多</el-button
              >
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script>
export default {
  name: "Home",
  data() {
    return {
      banners: [
        {
          image: require("@/assets/images/banner1.jpg"),
          title: "传承汉服文化",
          description: "弘扬中华传统服饰之美",
        },
        {
          image: require("@/assets/images/banner2.jpg"),
          title: "汉服之美",
          description: "感受华夏文明的优雅与端庄",
        },
        {
          image: require("@/assets/images/banner3.jpg"),
          title: "文化传承",
          description: "让汉服文化在现代绽放光彩",
        },
      ],
      categories: [],
      histories: [],
      celebrities: [],
    };
  },
  created() {
    this.fetchData();
  },
  methods: {
    async fetchData() {
      try {
        // 获取汉服历史
        await this.$store.dispatch("history/fetchHistories");
        this.histories = this.$store.getters["history/getHistories"].slice(0, 4);

        // 获取汉服名人
        await this.$store.dispatch("celebrity/fetchCelebrities", {
          page: 1,
          pageSize: 4
        });
        this.celebrities = this.$store.getters["celebrity/getCelebrities"];
      } catch (error) {
        console.error("获取数据失败:", error);
        this.$message.error("获取数据失败");
      }
    },
    goToHistory(id) {
      this.$router.push(`/history/${id}`);
    },
    goToCelebrity(id) {
      this.$router.push(`/celebrity/${id}`);
    },
  },
};
</script>

<style lang="scss" scoped>
.home-container {
  .banner {
    margin-bottom: 40px;

    .banner-image {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }

    .banner-content {
      position: absolute;
      bottom: 0;
      left: 0;
      right: 0;
      padding: 20px;
      background: linear-gradient(transparent, rgba(0, 0, 0, 0.7));
      color: #fff;

      h2 {
        margin: 0 0 10px;
        font-size: 28px;
        font-family: "SimSun", serif;
      }

      p {
        margin: 0;
        font-size: 16px;
      }
    }
  }
}
.section {
  margin-bottom: 40px;

  .section-title {
    color: var(--primary-color);
    font-size: 24px;
    margin-bottom: 20px;
    font-family: "SimSun", serif;
    text-align: center;
  }
}
.category-card {
  cursor: pointer;
  transition: transform 0.3s;

  &:hover {
    transform: translateY(-5px);
  }

  .category-image {
    width: 100%;
    height: 200px;
    object-fit: cover;
  }

  .category-info {
    padding: 15px;
    text-align: center;

    h3 {
      margin: 0 0 10px;
      color: var(--primary-color);
    }

    p {
      margin: 0;
      color: var(--text-color);
      font-size: 14px;
    }
  }
}
.history-card {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 500px;

  .history-image {
    width: 100%;
    height: 300px;
    object-fit: cover;
    border-radius: 4px 4px 0 0;
  }

  .history-info {
    flex: 1;
    display: flex;
    flex-direction: column;
    padding: 20px;

    h3 {
      margin: 0 0 10px;
      color: var(--primary-color);
      font-size: 18px;
      font-family: "SimSun", serif;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    p {
      flex: 1;
      margin: 0 0 15px;
      color: var(--text-color);
      font-size: 14px;
      line-height: 1.6;
      overflow: hidden;
      display: -webkit-box;
      -webkit-line-clamp: 3;
      -webkit-box-orient: vertical;
    }

    .el-button {
      align-self: flex-start;
      margin-top: auto;
    }
  }
}
.history-section {
  margin: 40px 0;
  
  .el-row {
    margin: -10px;
    
    .el-col {
      padding: 10px;
      height: 100%;
      
      &:hover {
        .history-card {
          transform: translateY(-5px);
          box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
        }
      }
    }
  }
}
.celebrity-card {
  .celebrity-image {
    width: 100%;
    height: 200px;
    object-fit: cover;
  }

  .celebrity-info {
    padding: 15px;
    text-align: center;

    h3 {
      margin: 0 0 5px;
      color: var(--primary-color);
    }

    p {
      margin: 0 0 15px;
      color: var(--text-color);
      font-size: 14px;
    }
  }
}
</style>
