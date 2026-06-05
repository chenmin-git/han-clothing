<template>
  <div class="login-container">
    <el-card class="login-card">
      <h2>登录</h2>
      <el-form :model="loginForm" :rules="rules" ref="loginForm">
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="用户名"
            prefix-icon="el-icon-user"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="密码"
            prefix-icon="el-icon-lock"
            @keyup.enter.native="handleLogin"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleLogin" class="login-button" :loading="loading">
            登录
          </el-button>
        </el-form-item>
      </el-form>
      <div class="register-link">
        还没有账号？<router-link to="/register">立即注册</router-link>
      </div>
    </el-card>
  </div>
</template>

<script>
import loginBg from '@/assets/images/login-bg.jpeg'

export default {
  name: "Login",
  data() {
    return {
      loginForm: {
        username: "",
        password: "",
      },
      rules: {
        username: [
          { required: true, message: "请输入用户名", trigger: "blur" },
        ],
        password: [{ required: true, message: "请输入密码", trigger: "blur" }],
      },
      loginBg,
      loading: false
    };
  },
  methods: {
    async handleLogin() {
      try {
        this.loading = true;
        const response = await this.$store.dispatch("user/login", this.loginForm);
        
        if (response.code === 200) {
          // 确保用户信息包含角色
          const userInfo = {
            ...response.data.user,
            role: response.data.user.role || 'user'
          };
          
          // 先设置用户信息，再设置登录状态
          this.$store.commit('user/SET_USER_INFO', userInfo);
          this.$store.commit('user/SET_LOGIN_STATUS', true);
          
          this.$message.success("登录成功");
          // 获取重定向地址，如果没有则跳转到首页
          const redirect = this.$route.query.redirect || '/';
          this.$router.push(redirect);
        } else {
          this.$message.error(response.message || "登录失败");
        }
      } catch (error) {
        this.$message.error(error.message || "登录失败");
      } finally {
        this.loading = false;
      }
    },
  },
};
</script>

<style lang="scss" scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: v-bind('`url(${loginBg})`') no-repeat center center;
  background-size: cover;
  position: relative;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: rgba(0, 0, 0, 0.5);
  }

  .login-card {
    position: relative;
    width: 400px;
    padding: 40px;
    background: rgba(255, 255, 255, 0.9);
    border-radius: 8px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
    backdrop-filter: blur(10px);

    h2 {
      text-align: center;
      margin-bottom: 30px;
      color: #333;
      font-size: 24px;
      font-weight: bold;
    }

    .login-button {
      width: 100%;
    }

    .register-link {
      text-align: center;
      margin-top: 20px;
      color: #666;

      a {
        color: #409EFF;
        text-decoration: none;
        margin-left: 5px;

        &:hover {
          text-decoration: underline;
        }
      }
    }
  }
}
</style>
