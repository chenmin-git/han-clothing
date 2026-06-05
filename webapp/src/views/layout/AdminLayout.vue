<template>
  <div class="admin-layout">
    <el-container>
      <el-aside width="200px">
        <div class="admin-header">
          <h2>管理系统</h2>
        </div>
        <el-menu
          :router="true"
          :default-active="$route.path"
          background-color="#545c64"
          text-color="#fff"
          active-text-color="#ffd04b"
        >
          <el-menu-item index="/admin">
            <i class="el-icon-data-analysis"></i>
            <span>看板</span>
          </el-menu-item>
          <el-menu-item index="/admin/user">
            <i class="el-icon-user"></i>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/craft">
            <i class="el-icon-scissors"></i>
            <span>汉服制作工艺管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/activity">
            <i class="el-icon-date"></i>
            <span>汉服活动管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/products">
            <i class="el-icon-goods"></i>
            <span>汉服管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/category">
            <i class="el-icon-menu"></i>
            <span>汉服目录管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/news">
            <i class="el-icon-news"></i>
            <span>资讯管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/message">
            <i class="el-icon-chat-line-square"></i>
            <span>留言板管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/forum">
            <i class="el-icon-s-comment"></i>
            <span>论坛管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/orders">
            <i class="el-icon-s-order"></i>
            <span>订单管理</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-container>
        <el-header style="height: 60px; line-height: 60px; background-color: #fff; border-bottom: 1px solid #e6e6e6;">
          <div class="header-content">
            <div class="breadcrumb">
              <el-breadcrumb separator="/">
                <el-breadcrumb-item :to="{ path: '/admin' }">首页</el-breadcrumb-item>
                <el-breadcrumb-item>{{ getPageTitle }}</el-breadcrumb-item>
              </el-breadcrumb>
            </div>
            
            <div class="header-right">
              <el-button type="primary" size="small" @click="goToFrontend" class="back-btn">
                <i class="el-icon-s-home"></i>
                返回前台
              </el-button>
              
              <el-dropdown trigger="click" @command="handleCommand">
                <span class="user-dropdown-link">
                  {{ currentUser.nickname || currentUser.username }}
                  <i class="el-icon-arrow-down el-icon--right"></i>
                </span>
                <el-dropdown-menu slot="dropdown">
                  <el-dropdown-item command="profile">
                    <i class="el-icon-user"></i> 个人资料
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout">
                    <i class="el-icon-switch-button"></i> 退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </el-dropdown>
            </div>
          </div>
        </el-header>
        <el-main>
          <router-view></router-view>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
import { mapGetters } from 'vuex';

export default {
  name: "AdminLayout",
  computed: {
    ...mapGetters('user', ['currentUser']),
    getPageTitle() {
      return this.$route.meta.title || '管理系统';
    }
  },
  methods: {
    goToFrontend() {
      this.$router.push('/');
    },
    handleCommand(command) {
      switch (command) {
        case 'profile':
          this.$router.push('/profile');
          break;
        case 'logout':
          this.$store.dispatch('user/logout');
          this.$router.push('/login');
          break;
      }
    }
  }
};
</script>

<style lang="scss" scoped>
.admin-layout {
  height: 100vh;
  .el-container {
    height: 100%;
  }
  .el-aside {
    background-color: #545c64;
    .admin-header {
      height: 60px;
      padding: 0 20px;
      display: flex;
      justify-content: space-between;
      align-items: center;
      background-color: #4a525a;
      border-bottom: 1px solid #3a4149;
      
      h2 {
        margin: 0;
        color: #fff;
        font-size: 18px;
        font-weight: 500;
      }
    }

    .el-menu {
      border-right: none;
      
      .el-menu-item {
        &:hover {
          background-color: #4a525a !important;
        }
        
        &.is-active {
          background-color: #4a525a !important;
        }
      }
    }
  }

  .el-header {
    padding: 0 20px;
    box-shadow: 0 1px 4px rgba(0,21,41,.08);
    z-index: 10;

    .header-content {
      display: flex;
      justify-content: space-between;
      align-items: center;
      height: 100%;

      .header-right {
        display: flex;
        align-items: center;
        gap: 20px;

        .back-btn {
          padding: 8px 15px;
          font-size: 13px;
          border-radius: 4px;
          
          i {
            margin-right: 4px;
          }

          &:hover {
            opacity: 0.9;
          }
        }

        .user-dropdown-link {
          cursor: pointer;
          color: #303133;
          display: flex;
          align-items: center;
          
          &:hover {
            color: #409EFF;
          }
        }
      }
    }
  }

  .el-main {
    background-color: #f0f2f5;
    padding: 20px;
    overflow-y: auto;
  }
}

:deep(.el-dropdown-menu) {
  .el-dropdown-item {
    display: flex;
    align-items: center;
    padding: 8px 20px;
    
    i {
      margin-right: 8px;
    }
  }
}
</style>
