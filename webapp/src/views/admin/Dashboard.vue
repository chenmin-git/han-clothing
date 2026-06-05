<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <!-- 数据概览卡片 -->
      <el-col :span="6" v-for="(item, index) in statistics" :key="index">
        <el-card class="stat-card" :body-style="{ padding: '20px' }">
          <div class="stat-icon">
            <i :class="item.icon"></i>
          </div>
          <div class="stat-info">
            <div class="stat-title">{{ item.title }}</div>
            <div class="stat-value">{{ item.value }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <!-- 汉服销量排行 -->
      <el-col :span="12">
        <el-card class="chart-card">
          <div slot="header">
            <span>汉服销量排行</span>
          </div>
          <div class="chart-container" ref="salesRankChart"></div>
        </el-card>
      </el-col>
      <!-- 汉服分类占比 -->
      <el-col :span="12">
        <el-card class="chart-card">
          <div slot="header">
            <span>汉服分类占比</span>
          </div>
          <div class="chart-container" ref="categoryPieChart"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import * as echarts from 'echarts';
import axios from '@/utils/axios';

export default {
  name: 'Dashboard',
  data() {
    return {
      statistics: [
        { title: '总销售额', value: '¥0', icon: 'el-icon-money' },
        { title: '订单数量', value: '0', icon: 'el-icon-s-order' },
        { title: '用户数量', value: '0', icon: 'el-icon-user' },
        { title: '商品数量', value: '0', icon: 'el-icon-goods' }
      ],
      charts: {
        salesRank: null,
        categoryPie: null
      }
    };
  },
  mounted() {
    this.initCharts();
    this.fetchDashboardData();
  },
  beforeDestroy() {
    Object.values(this.charts).forEach(chart => {
      chart && chart.dispose();
    });
  },
  methods: {
    async fetchDashboardData() {
      try {
        // 统计数据
        const statsRes = await axios.get('/api/admin/dashboard/statistics');
        if (statsRes && statsRes.data) {
          this.statistics[0].value = `¥${statsRes.data.totalSales || 0}`;
          this.statistics[1].value = statsRes.data.totalOrders || 0;
          this.statistics[2].value = statsRes.data.totalUsers || 0;
          this.statistics[3].value = statsRes.data.totalProducts || 0;
        }
        // 汉服销量排行
        const salesRankRes = await axios.get('/api/admin/dashboard/sales-rank');
        this.updateSalesRankChart(salesRankRes.data || []);
        // 汉服分类占比
        const categoryRes = await axios.get('/api/admin/dashboard/category-distribution');
        this.updateCategoryPieChart(categoryRes.data || []);
      } catch (e) {
        this.$message.error('获取数据失败');
      }
    },
    initCharts() {
      this.charts.salesRank = echarts.init(this.$refs.salesRankChart);
      this.charts.categoryPie = echarts.init(this.$refs.categoryPieChart);
      window.addEventListener('resize', this.handleResize);
    },
    handleResize() {
      Object.values(this.charts).forEach(chart => {
        chart && chart.resize();
      });
    },
    updateSalesRankChart(data) {
      const option = {
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: { type: 'value' },
        yAxis: { type: 'category', data: data.map(item => item.name) },
        series: [
          { name: '销量', type: 'bar', data: data.map(item => item.sales) }
        ]
      };
      this.charts.salesRank.setOption(option);
    },
    updateCategoryPieChart(data) {
      const option = {
        tooltip: { trigger: 'item' },
        legend: { orient: 'vertical', left: 'left' },
        series: [
          {
            name: '分类占比',
            type: 'pie',
            radius: '50%',
            data: data.map(item => ({ name: item.name, value: item.value }))
          }
        ]
      };
      this.charts.categoryPie.setOption(option);
    }
  }
};
</script>

<style lang="scss" scoped>
.dashboard {
  padding: 20px;

  .stat-card {
    display: flex;
    align-items: center;
    margin-bottom: 20px;

    .stat-icon {
      font-size: 48px;
      margin-right: 20px;
      color: #409EFF;
    }

    .stat-info {
      .stat-title {
        font-size: 14px;
        color: #909399;
        margin-bottom: 8px;
      }

      .stat-value {
        font-size: 24px;
        font-weight: bold;
        color: #303133;
      }
    }
  }

  .chart-row {
    margin-bottom: 20px;
  }

  .chart-card {
    .el-card__header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .chart-container {
      height: 300px;
    }
  }
}
</style> 