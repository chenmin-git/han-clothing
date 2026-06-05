<template>
  <el-container class="admin-wrapper">
    <el-aside width="200px" class="admin-aside">
      <div class="admin-logo">
        <h2>管理后台</h2>
      </div>
      <el-menu :default-active="activeMenu" class="admin-menu" router>
        <el-menu-item index="/admin/users">
          <i class="el-icon-user"></i>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/categories">
          <i class="el-icon-collection"></i>
          <span>汉服分类</span>
        </el-menu-item>
        <el-menu-item index="/admin/history">
          <i class="el-icon-time"></i>
          <span>汉服历史</span>
        </el-menu-item>
        <el-menu-item index="/admin/celebrities">
          <i class="el-icon-star-on"></i>
          <span>汉服名人</span>
        </el-menu-item>
        <el-menu-item index="/admin/products">
          <i class="el-icon-goods"></i>
          <span>汉服管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/orders">
          <i class="el-icon-s-order"></i>
          <span>订单管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="admin-header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/admin' }"
              >首页</el-breadcrumb-item
            >
            <el-breadcrumb-item>{{ currentPage }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown trigger="click" @command="handleCommand">
            <span class="admin-user">
              {{ currentUser.nickname }}
              <i class="el-icon-arrow-down"></i>
            </span>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item command="profile">个人中心</el-dropdown-item>
              <el-dropdown-item command="logout" divided
                >退出登录</el-dropdown-item
              >
            </el-dropdown-menu>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="admin-main">
        <router-view></router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
export default {
  name: "Admin",
  computed: {
    activeMenu() {
      return this.$route.path;
    },
    currentUser() {
      return this.$store.getters.currentUser || {};
    },
    currentPage() {
      const path = this.$route.path;
      const pageMap = {
        "/admin/users": "用户管理",
        "/admin/categories": "汉服分类",
        "/admin/history": "汉服历史",
        "/admin/celebrities": "汉服名人",
        "/admin/products": "汉服管理",
        "/admin/orders": "订单管理",
      };
      return pageMap[path] || "首页";
    },
  },
  methods: {
    handleCommand(command) {
      switch (command) {
        case "profile":
          this.$router.push("/profile");
          break;
        case "logout":
          this.handleLogout();
          break;
      }
    },
    async handleLogout() {
      try {
        await this.$store.dispatch("logout");
        this.$message.success("退出成功");
        this.$router.push("/login");
      } catch (error) {
        this.$message.error("退出失败");
      }
    },
  },
};
</script>

<style lang="scss" scoped>
.admin-wrapper {
  height: 100vh;
}
.admin-aside {
  background-color: #304156;
  color: #fff;
}
.admin-logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #2b2f3a;

  h2 {
    color: #fff;
    margin: 0;
    font-size: 18px;
    font-family: "SimSun", serif;
  }
}
.admin-menu {
  border-right: none;
  background-color: #304156;

  .el-menu-item {
    color: #bfcbd9;

    &:hover,
    &.is-active {
      color: #fff;
      background-color: #263445;
    }

    i {
      margin-right: 10px;
    }
  }
}
.admin-header {
  background-color: #fff;
  border-bottom: 1px solid var(--border-color);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
}
.admin-user {
  cursor: pointer;
  color: var(--text-color);
  display: flex;
  align-items: center;

  &:hover {
    color: var(--primary-color);
  }
}
.admin-main {
  background-color: var(--background-color);
  padding: 20px;
}
</style>
