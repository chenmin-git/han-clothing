<template>
  <div class="profile-container">
    <el-card class="profile-card">
      <div class="profile-header">
        <h2 class="page-title">个人中心</h2>
        <el-button type="primary" @click="handleEdit">编辑资料</el-button>
      </div>

      <el-form
        ref="profileForm"
        :model="profileForm"
        :rules="rules"
        label-width="100px"
        class="profile-form"
      >
        <el-form-item label="用户名">
          <el-input v-model="profileForm.username" disabled></el-input>
        </el-form-item>
        <el-form-item label="昵称">
          <el-input
            v-model="profileForm.nickname"
            :disabled="!isEditing"
          ></el-input>
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input
            v-model="profileForm.email"
            :disabled="!isEditing"
          ></el-input>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input
            v-model="profileForm.phone"
            :disabled="!isEditing"
          ></el-input>
        </el-form-item>
        <el-form-item label="角色">
          <el-tag :type="profileForm.role === 'admin' ? 'danger' : 'success'">
            {{ profileForm.role === "admin" ? "管理员" : "普通用户" }}
          </el-tag>
        </el-form-item>
        <el-form-item label="注册时间">
          <span>{{ profileForm.createTime }}</span>
        </el-form-item>
        <el-form-item v-if="isEditing">
          <el-button type="primary" @click="handleSubmit" :loading="submitting"
            >保存</el-button
          >
          <el-button @click="cancelEdit">取消</el-button>
        </el-form-item>
      </el-form>

      <div class="password-section">
        <h3 class="section-title">修改密码</h3>
        <el-form
          ref="passwordForm"
          :model="passwordForm"
          :rules="passwordRules"
          label-width="100px"
        >
          <el-form-item label="原密码" prop="oldPassword">
            <el-input
              v-model="passwordForm.oldPassword"
              type="password"
            ></el-input>
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input
              v-model="passwordForm.newPassword"
              type="password"
            ></el-input>
          </el-form-item>
          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input
              v-model="passwordForm.confirmPassword"
              type="password"
            ></el-input>
          </el-form-item>
          <el-form-item>
            <el-button
              type="primary"
              @click="handleChangePassword"
              :loading="changingPassword"
              >修改密码</el-button
            >
          </el-form-item>
        </el-form>
      </div>
    </el-card>
  </div>
</template>

<script>
import { mapGetters } from 'vuex';

export default {
  name: "Profile",
  data() {
    const validatePass2 = (rule, value, callback) => {
      if (value !== this.passwordForm.newPassword) {
        callback(new Error("两次输入密码不一致!"));
      } else {
        callback();
      }
    };
    return {
      isEditing: false,
      submitting: false,
      changingPassword: false,
      profileForm: {
        username: "",
        nickname: "",
        email: "",
        phone: "",
        role: "",
        createTime: ""
      },
      passwordForm: {
        oldPassword: "",
        newPassword: "",
        confirmPassword: ""
      },
      rules: {
        nickname: [
          { required: true, message: "请输入昵称", trigger: "blur" },
          { min: 2, max: 20, message: "长度在 2 到 20 个字符", trigger: "blur" }
        ],
        email: [
          { required: true, message: "请输入邮箱地址", trigger: "blur" },
          { type: "email", message: "请输入正确的邮箱地址", trigger: "blur" }
        ],
        phone: [
          { required: true, message: "请输入手机号", trigger: "blur" },
          { pattern: /^1[3-9]\d{9}$/, message: "请输入正确的手机号", trigger: "blur" }
        ]
      },
      passwordRules: {
        oldPassword: [
          { required: true, message: "请输入原密码", trigger: "blur" }
        ],
        newPassword: [
          { required: true, message: "请输入新密码", trigger: "blur" },
          { min: 6, message: "密码长度不能小于6位", trigger: "blur" }
        ],
        confirmPassword: [
          { required: true, message: "请再次输入新密码", trigger: "blur" },
          { validator: validatePass2, trigger: "blur" }
        ]
      }
    };
  },
  computed: {
    ...mapGetters('user', ['currentUser'])
  },
  created() {
    this.initProfileData();
  },
  methods: {
    initProfileData() {
      if (this.currentUser) {
        this.profileForm = {
          username: this.currentUser.username || "",
          nickname: this.currentUser.nickname || "",
          email: this.currentUser.email || "",
          phone: this.currentUser.phone || "",
          role: this.currentUser.role || "",
          createTime: this.currentUser.createTime || ""
        };
      }
    },
    handleEdit() {
      this.isEditing = true;
    },
    cancelEdit() {
      this.isEditing = false;
      this.initProfileData();
    },
    async handleSubmit() {
      try {
        await this.$refs.profileForm.validate();
        this.submitting = true;
        await this.$store.dispatch("user/updateProfile", this.profileForm);
        this.$message.success("更新成功");
        this.isEditing = false;
      } catch (error) {
        this.$message.error(error.message || "更新失败");
      } finally {
        this.submitting = false;
      }
    },
    async handleChangePassword() {
      try {
        await this.$refs.passwordForm.validate();
        this.changingPassword = true;
        await this.$store.dispatch("user/updatePassword", {
          oldPassword: this.passwordForm.oldPassword,
          newPassword: this.passwordForm.newPassword
        });
        this.$message.success("密码修改成功，请重新登录");
        this.$router.push("/login");
      } catch (error) {
        this.$message.error(error.message || "密码修改失败");
      } finally {
        this.changingPassword = false;
      }
    }
  }
};
</script>

<style lang="scss" scoped>
.profile-container {
  padding: 20px;
}
.profile-card {
  max-width: 800px;
  margin: 0 auto;
}
.profile-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}
.profile-form {
  max-width: 500px;
  margin: 0 auto;
}
.password-section {
  margin-top: 40px;
  padding-top: 20px;
  border-top: 1px solid var(--border-color);
}
.section-title {
  color: var(--primary-color);
  font-size: 18px;
  margin-bottom: 20px;
  font-family: "SimSun", serif;
}
</style>
