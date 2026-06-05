<template>
  <div class="main-layout">
    <el-container>
      <el-header :class="{ scrolled: isScrolled }">
        <div class="header-content">
          <div class="logo">衣礼华夏</div>
          <div class="menu-container">
            <el-menu
              :router="true"
              mode="horizontal"
              text-color="#303133"
              active-text-color="#409EFF"
              :default-active="$route.path"
              class="main-menu"
            >
              <el-menu-item index="/home">
                <i class="el-icon-s-home"></i>
                <span>首页</span>
              </el-menu-item>
              <el-menu-item index="/products">
                <i class="el-icon-goods"></i>
                <span>汉服</span>
              </el-menu-item>
              <el-menu-item index="/history">
                <i class="el-icon-time"></i>
                <span>历史</span>
              </el-menu-item>
              <el-menu-item index="/celebrity">
                <i class="el-icon-user"></i>
                <span>名人</span>
              </el-menu-item>
              <el-menu-item index="/craft/list">
                <i class="el-icon-scissors"></i>
                <span>工艺</span>
              </el-menu-item>
              <el-menu-item index="/activity/list">
                <i class="el-icon-date"></i>
                <span>活动</span>
              </el-menu-item>
              <el-menu-item index="/news">
                <i class="el-icon-news"></i>
                <span>资讯</span>
              </el-menu-item>
              <el-menu-item index="/forum/topics">
                <i class="el-icon-chat-dot-round"></i>
                <span>论坛</span>
              </el-menu-item>
              
              <el-menu-item index="/message">
                <i class="el-icon-chat-line-round"></i>
                <span>留言板</span>
              </el-menu-item>
            </el-menu>
          </div>
          <div class="right-section">
            <div class="admin-link" v-if="isAdmin">
              <router-link to="/admin/user" custom v-slot="{ navigate }">
                <el-button type="text" @click="navigate">管理后台</el-button>
              </router-link>
            </div>
            <div class="user-actions">
              <el-badge :value="cartCount" :hidden="cartCount === 0" class="cart-badge">
                <el-button type="text" @click="$router.push('/cart')" class="cart-icon">
                  <i class="el-icon-shopping-cart-2"></i>
                </el-button>
              </el-badge>
              <template v-if="!isAuthenticated">
                <el-button type="text" @click="$router.push('/login')">登录</el-button>
                <el-button type="text" @click="$router.push('/register')">注册</el-button>
              </template>
              <template v-else>
                <el-dropdown @command="handleCommand" trigger="click">
                  <div class="user-dropdown-link">
                    <el-avatar :size="32" :src="currentUser.avatar || require('@/assets/images/default-avatar.png')" />
                    <span class="username">{{ currentUser.nickname || currentUser.username }}</span>
                    <i class="el-icon-arrow-down el-icon--right"></i>
                  </div>
                  <el-dropdown-menu slot="dropdown" class="user-dropdown-menu">
                    <el-dropdown-item command="profile">
                      <i class="el-icon-user"></i> 个人中心
                    </el-dropdown-item>
                    <el-dropdown-item command="favorites">
                      <i class="el-icon-star-off"></i> 我的收藏
                    </el-dropdown-item>
                    <el-dropdown-item command="orders">
                      <i class="el-icon-s-order"></i> 我的订单
                    </el-dropdown-item>
                    <el-dropdown-item divided command="logout">
                      <i class="el-icon-switch-button"></i> 退出登录
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </el-dropdown>
              </template>
            </div>
          </div>
        </div>
      </el-header>
      <el-main>
        <router-view></router-view>
      </el-main>
      <el-footer>
        <p>&copy; 2024 衣礼华夏. All rights reserved.</p>
      </el-footer>
    </el-container>
  </div>
</template>

<script>
import { mapGetters } from 'vuex';

export default {
  name: "MainLayout",
  data() {
    return {
      isScrolled: false
    }
  },
  computed: {
    ...mapGetters('user', ['isAuthenticated', 'currentUser', 'isAdmin']),
    ...mapGetters('cart', ['cartCount'])
  },
  mounted() {
    window.addEventListener('scroll', this.handleScroll);
  },
  beforeDestroy() {
    window.removeEventListener('scroll', this.handleScroll);
  },
  methods: {
    handleScroll() {
      this.isScrolled = window.scrollY > 20;
    },
    handleCommand(command) {
      switch (command) {
        case 'profile':
          this.$router.push('/profile');
          break;
        case 'favorites':
          this.$router.push('/favorites');
          break;
        case 'orders':
          this.$router.push('/orders');
          break;
        case 'logout':
          this.$store.dispatch('user/logout');
          this.$router.push('/login');
          break;
      }
    },
    handleAdminClick() {
      if (this.isAdmin) {
        this.$router.push('/admin/user');
      } else {
        this.$message.error('您没有权限访问管理页面');
      }
    }
  }
};
</script>

<style lang="scss" scoped>
.main-layout {
  min-height: 100vh;
  background: linear-gradient(135deg, #e8d3c7 0%, #f5e6e6 100%);
  position: relative;
  
  &::before {
    content: '';
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: url("data:image/svg+xml,%3Csvg width='100' height='100' viewBox='0 0 100 100' xmlns='http://www.w3.org/2000/svg'%3E%3Cpath d='M0 0h100v100H0z' fill='%23f5e6e6'/%3E%3Cpath d='M0 0h100v1H0zM0 0v100h1V0zM99 0h1v100h-1zM0 99h100v1H0z' fill='%23e8d3c7' fill-opacity='0.15'/%3E%3Cpath d='M0 0h100v100H0z' fill='url(%23grid)' fill-opacity='0.2'/%3E%3Cdefs%3E%3Cpattern id='grid' width='10' height='10' patternUnits='userSpaceOnUse'%3E%3Cpath d='M10 0H0v10' stroke='%238B4513' stroke-width='0.8' fill='none'/%3E%3C/pattern%3E%3C/defs%3E%3C/svg%3E");
    z-index: 0;
  }

  &::after {
    content: '';
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: url("data:image/svg+xml,%3Csvg width='60' height='60' viewBox='0 0 60 60' xmlns='http://www.w3.org/2000/svg'%3E%3Cg fill='none' fill-rule='evenodd'%3E%3Cg fill='%238B4513' fill-opacity='0.15'%3E%3Cpath d='M36 34v-4l-2-2V0h-4v36l-4-4-2 2v8l6-6 2 2v4l-4 4v2h4v-4l4-4v-2zm0-30V0h-4v4h4zM6 34v-4l-2-2V0H0v36l-4-4-2 2v8l6-6 2 2v4l-4 4v2h4v-4l4-4v-2zm0-4V0H0v4h6z'/%3E%3C/g%3E%3C/g%3E%3C/svg%3E");
    z-index: 0;
    opacity: 0.4;
  }

  .el-container {
    min-height: 100vh;
    position: relative;
    z-index: 1;
  }

  .el-header {
    background: linear-gradient(135deg, #f5e6e6 0%, #e8d3c7 100%);
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    z-index: 1000;
    transition: all 0.3s ease;
    
    &::before {
      content: '';
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background: url("data:image/svg+xml,%3Csvg width='100' height='100' viewBox='0 0 100 100' xmlns='http://www.w3.org/2000/svg'%3E%3Cpath d='M0 0h100v100H0z' fill='%23f5e6e6'/%3E%3Cpath d='M0 0h100v1H0zM0 0v100h1V0zM99 0h1v100h-1zM0 99h100v1H0z' fill='%23e8d3c7' fill-opacity='0.15'/%3E%3Cpath d='M0 0h100v100H0z' fill='url(%23grid)' fill-opacity='0.2'/%3E%3Cdefs%3E%3Cpattern id='grid' width='10' height='10' patternUnits='userSpaceOnUse'%3E%3Cpath d='M10 0H0v10' stroke='%238B4513' stroke-width='0.8' fill='none'/%3E%3C/pattern%3E%3C/defs%3E%3C/svg%3E");
      z-index: 1;
      transition: all 0.3s ease;
    }

    &.scrolled {
      &::before {
        background-color: rgba(255, 255, 255, 0.98);
      }
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
    }

    .header-content {
      max-width: 1400px;
      margin: 0 auto;
      display: flex;
      align-items: center;
      justify-content: space-between;
      height: 100%;
      position: relative;
      z-index: 2;
      padding: 0 20px;

      .logo {
        font-size: 24px;
        font-weight: bold;
        color: #8B4513;
        font-family: "SimSun", serif;
        text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.1);
        position: relative;
        white-space: nowrap;
        flex-shrink: 0;
        width: 120px;
        
        &::after {
          content: '';
          position: absolute;
          bottom: -5px;
          left: 0;
          width: 100%;
          height: 2px;
          background: linear-gradient(to right, transparent, #8B4513, transparent);
        }
      }

      .menu-container {
        flex: 1;
        display: flex;
        justify-content: center;
        margin: 0 20px;
        min-width: 0;

        .el-menu {
          border: none;
          background: transparent;
          display: flex;
          justify-content: space-between;
          width: 100%;
          max-width: 800px;
          
          .el-menu-item {
            font-family: "SimSun", serif;
            font-size: 16px;
            color: #8B4513;
            position: relative;
            height: 60px;
            line-height: 60px;
            padding: 0 12px;
            flex-shrink: 0;
            
            i {
              margin-right: 4px;
              font-size: 18px;
              vertical-align: middle;
            }
            
            span {
              vertical-align: middle;
            }
            
            &::after {
              content: '';
              position: absolute;
              bottom: 0;
              left: 50%;
              width: 0;
              height: 2px;
              background: #8B4513;
              transition: all 0.3s;
              transform: translateX(-50%);
            }
            
            &:hover, &.is-active {
              color: #8B4513;
              background-color: rgba(139, 69, 19, 0.1);
              
              &::after {
                width: 100%;
              }
            }
          }
        }
      }

      .right-section {
        display: flex;
        align-items: center;
        flex-shrink: 0;
        width: 240px;

        .admin-link {
          margin-right: 15px;
          border-right: 1px solid #8B4513;
          padding-right: 15px;
        }

        .user-actions {
          display: flex;
          align-items: center;
          gap: 8px;

          .cart-badge {
            margin-right: 12px;
            .cart-icon {
              font-size: 20px;
              padding: 0;
              color: #8B4513;
              &:hover {
                color: #A0522D;
              }
            }
          }

          .user-dropdown-link {
            display: flex;
            align-items: center;
            cursor: pointer;
            padding: 0 12px;
            height: 40px;
            border-radius: 20px;
            transition: all 0.3s;
            border: 1px solid transparent;
            min-width: 120px;
            
            &:hover {
              background-color: rgba(139, 69, 19, 0.1);
              border-color: #8B4513;
            }

            .el-avatar {
              flex-shrink: 0;
            }

            .username {
              margin: 0 8px;
              color: #8B4513;
              font-size: 14px;
              font-family: "SimSun", serif;
              flex: 1;
              overflow: hidden;
              text-overflow: ellipsis;
              white-space: nowrap;
              min-width: 60px;
            }

            .el-icon-arrow-down {
              color: #8B4513;
              font-size: 12px;
              flex-shrink: 0;
            }
          }

          .el-button + .el-button {
            margin-left: 8px;
          }
        }
      }
    }
  }

  .el-main {
    background-color: transparent;
    min-height: calc(100vh - 120px);
    margin-top: 60px;
    padding: 20px;
    position: relative;
    
    &::before {
      content: '';
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background: url("data:image/svg+xml,%3Csvg width='100' height='100' viewBox='0 0 100 100' xmlns='http://www.w3.org/2000/svg'%3E%3Cpath d='M0 0h100v100H0z' fill='%23fff' fill-opacity='0.9'/%3E%3Cpath d='M0 0h100v100H0z' fill='url(%23pattern)' fill-opacity='0.15'/%3E%3Cdefs%3E%3Cpattern id='pattern' width='20' height='20' patternUnits='userSpaceOnUse'%3E%3Cpath d='M0 0h20v20H0z' fill='none'/%3E%3Cpath d='M0 0h20v1H0zM0 0v20h1V0zM19 0h1v20h-1zM0 19h20v1H0z' stroke='%238B4513' stroke-width='0.5' fill='none'/%3E%3Cpath d='M5 5h10v10H5z' stroke='%238B4513' stroke-width='0.5' fill='none'/%3E%3Cpath d='M10 0v20M0 10h20' stroke='%238B4513' stroke-width='0.5' fill='none'/%3E%3C/pattern%3E%3C/defs%3E%3C/svg%3E");
      z-index: -1;
      border-radius: 8px;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
      border: 1px solid rgba(139, 69, 19, 0.1);
    }

    &::after {
      content: '';
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background: url("data:image/svg+xml,%3Csvg width='60' height='60' viewBox='0 0 60 60' xmlns='http://www.w3.org/2000/svg'%3E%3Cg fill='none' fill-rule='evenodd'%3E%3Cg fill='%238B4513' fill-opacity='0.1'%3E%3Cpath d='M36 34v-4l-2-2V0h-4v36l-4-4-2 2v8l6-6 2 2v4l-4 4v2h4v-4l4-4v-2zm0-30V0h-4v4h4zM6 34v-4l-2-2V0H0v36l-4-4-2 2v8l6-6 2 2v4l-4 4v2h4v-4l4-4v-2zm0-4V0H0v4h6z'/%3E%3C/g%3E%3C/g%3E%3C/svg%3E");
      z-index: -1;
      opacity: 0.3;
      border-radius: 8px;
    }
  }

  .el-footer {
    background: linear-gradient(135deg, #f5e6e6 0%, #e8d3c7 100%);
    text-align: center;
    line-height: 60px;
    color: #8B4513;
    font-family: "SimSun", serif;
    border-top: 1px solid rgba(139, 69, 19, 0.1);
    backdrop-filter: blur(5px);
    position: relative;
    
    &::before {
      content: '';
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background: url("data:image/svg+xml,%3Csvg width='100' height='100' viewBox='0 0 100 100' xmlns='http://www.w3.org/2000/svg'%3E%3Cpath d='M0 0h100v100H0z' fill='%23f5e6e6'/%3E%3Cpath d='M0 0h100v1H0zM0 0v100h1V0zM99 0h1v100h-1zM0 99h100v1H0z' fill='%23e8d3c7' fill-opacity='0.15'/%3E%3Cpath d='M0 0h100v100H0z' fill='url(%23grid)' fill-opacity='0.2'/%3E%3Cdefs%3E%3Cpattern id='grid' width='10' height='10' patternUnits='userSpaceOnUse'%3E%3Cpath d='M10 0H0v10' stroke='%238B4513' stroke-width='0.8' fill='none'/%3E%3C/pattern%3E%3C/defs%3E%3C/svg%3E");
      z-index: 1;
    }
  }
}

@media screen and (max-width: 1200px) {
  .main-layout {
    .header-content {
      .logo {
        font-size: 20px;
        width: 100px;
      }

      .menu-container {
        .el-menu {
          .el-menu-item {
            padding: 0 8px;
            font-size: 14px;

            i {
              font-size: 16px;
              margin-right: 2px;
            }
          }
        }
      }

      .right-section {
        width: 220px;

        .user-actions {
          .user-dropdown-link {
            min-width: 100px;

            .username {
              min-width: 50px;
            }
          }
        }
      }
    }
  }
}

@media screen and (max-width: 992px) {
  .main-layout {
    .header-content {
      .menu-container {
        .el-menu {
          .el-menu-item {
            span {
              display: none;
            }
            i {
              margin-right: 0;
              font-size: 20px;
            }
          }
        }
      }
    }
  }
}

// 全局样式，用于下拉菜单
:deep(.user-dropdown-menu) {
  padding: 5px 0;
  border: 1px solid rgba(139, 69, 19, 0.1);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  
  .el-dropdown-item {
    display: flex;
    align-items: center;
    padding: 8px 20px;
    font-size: 14px;
    color: #8B4513;
    font-family: "SimSun", serif;
    
    i {
      margin-right: 8px;
      font-size: 16px;
    }
    
    &:hover {
      background-color: rgba(139, 69, 19, 0.1);
      color: #A0522D;
    }
  }
}
</style>
