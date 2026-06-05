<template>
  <div class="activity-management">
    <el-card class="box-card">
      <div slot="header" class="clearfix">
        <span>汉服活动管理</span>
        <el-button
          style="float: right; padding: 3px 0"
          type="text"
          @click="handleAdd"
        >
          新增活动
        </el-button>
      </div>

      <el-table
        v-loading="loading"
        :data="activities"
        style="width: 100%"
      >
        <el-table-column
          prop="title"
          label="活动标题"
          min-width="200"
        />
        <el-table-column
          prop="location"
          label="活动地点"
          min-width="150"
        />
        <el-table-column
          label="活动时间"
          min-width="200"
        >
          <template slot-scope="scope">
            {{ formatTime(scope.row.startTime) }} - {{ formatTime(scope.row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column
          prop="currentParticipants"
          label="当前参与人数"
          width="120"
        >
          <template slot-scope="scope">
            {{ scope.row.currentParticipants }}/{{ scope.row.maxParticipants }}
          </template>
        </el-table-column>
        <el-table-column
          label="状态"
          width="100"
        >
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column
          label="操作"
          width="200"
          fixed="right"
        >
          <template slot-scope="scope">
            <el-button
              size="mini"
              @click="handleEdit(scope.row)"
            >
              编辑
            </el-button>
            <el-button
              size="mini"
              type="danger"
              @click="handleDelete(scope.row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          background
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="currentPage"
          :page-sizes="[10, 20, 30, 50]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
        >
        </el-pagination>
      </div>
    </el-card>

    <!-- 活动表单对话框 -->
    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogVisible"
      width="60%"
      @close="handleDialogClose"
    >
      <el-form
        ref="form"
        :model="form"
        :rules="rules"
        label-width="120px"
      >
        <el-form-item label="活动标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入活动标题"></el-input>
        </el-form-item>
        <el-form-item label="活动地点" prop="location">
          <el-input v-model="form.location" placeholder="请输入活动地点"></el-input>
        </el-form-item>
        <el-form-item label="主办方" prop="organizer">
          <el-input v-model="form.organizer" placeholder="请输入主办方"></el-input>
        </el-form-item>
        <el-form-item label="联系方式" prop="contact">
          <el-input v-model="form.contact" placeholder="请输入联系方式"></el-input>
        </el-form-item>
        <el-form-item label="活动时间" prop="timeRange">
          <el-date-picker
            v-model="form.timeRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            value-format="yyyy-MM-dd HH:mm:ss"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="最大参与人数" prop="maxParticipants">
          <el-input-number
            v-model="form.maxParticipants"
            :min="1"
            :max="1000"
          ></el-input-number>
        </el-form-item>
        <el-form-item label="活动封面" prop="coverImage">
          <el-upload
            class="avatar-uploader"
            action="/api/upload/activity"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
          >
            <img v-if="form.coverImage" :src="form.coverImage" class="avatar">
            <i v-else class="el-icon-plus avatar-uploader-icon"></i>
          </el-upload>
        </el-form-item>
        <el-form-item label="活动描述" prop="description">
          <el-input
            type="textarea"
            v-model="form.description"
            :rows="4"
            placeholder="请输入活动描述"
          ></el-input>
        </el-form-item>
        <el-form-item label="活动状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择活动状态">
            <el-option label="未开始" :value="0"></el-option>
            <el-option label="进行中" :value="1"></el-option>
            <el-option label="已结束" :value="2"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { mapActions, mapGetters } from 'vuex';
import { formatTime } from '@/utils/date';

export default {
  name: 'ActivityManagement',
  data() {
    return {
      loading: false,
      currentPage: 1,
      pageSize: 10,
      dialogVisible: false,
      dialogTitle: '',
      searchForm: {
        title: '',
        status: null
      },
      form: {
        id: null,
        title: '',
        location: '',
        organizer: '',
        contact: '',
        timeRange: [],
        maxParticipants: 100,
        coverImage: '',
        description: '',
        status: 0
      },
      rules: {
        title: [
          { required: true, message: '请输入活动标题', trigger: 'blur' },
          { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
        ],
        location: [
          { required: true, message: '请输入活动地点', trigger: 'blur' }
        ],
        organizer: [
          { required: true, message: '请输入主办方', trigger: 'blur' }
        ],
        contact: [
          { required: true, message: '请输入联系方式', trigger: 'blur' }
        ],
        timeRange: [
          { required: true, message: '请选择活动时间', trigger: 'change' }
        ],
        maxParticipants: [
          { required: true, message: '请输入最大参与人数', trigger: 'blur' }
        ],
        description: [
          { required: true, message: '请输入活动描述', trigger: 'blur' }
        ],
        status: [
          { required: true, message: '请选择活动状态', trigger: 'change' }
        ]
      }
    };
  },
  computed: {
    ...mapGetters('activity', ['activityList', 'activityTotal']),
    activities() {
      return this.activityList;
    },
    total() {
      return this.activityTotal;
    }
  },
  created() {
    this.fetchData();
  },
  methods: {
    ...mapActions('activity', ['getActivityList', 'createActivity', 'updateActivity', 'deleteActivity']),
    formatTime,
    formatDateTime(time) {
      if (!time) return '';
      // 处理 ISO 格式的时间字符串
      if (time.includes('T')) {
        return time.replace('T', ' ').split('.')[0];
      }
      return time;
    },
    getStatusType(status) {
      const types = {
        0: 'info',
        1: 'success',
        2: 'warning'
      };
      return types[status] || 'info';
    },
    getStatusText(status) {
      const texts = {
        0: '未开始',
        1: '进行中',
        2: '已结束'
      };
      return texts[status] || '未知';
    },
    async fetchData() {
      try {
        this.loading = true;
        await this.getActivityList({
          page: this.currentPage,
          pageSize: this.pageSize,
          title: this.searchForm.title,
          status: this.searchForm.status
        });
      } catch (error) {
        console.error('Failed to fetch activities:', error);
        this.$message.error('获取活动列表失败');
      } finally {
        this.loading = false;
      }
    },
    handleSizeChange(val) {
      this.pageSize = val;
      this.fetchData();
    },
    handleCurrentChange(val) {
      this.currentPage = val;
      this.fetchData();
    },
    handleAdd() {
      this.dialogTitle = '新增活动';
      this.form = {
        id: null,
        title: '',
        location: '',
        organizer: '',
        contact: '',
        timeRange: [],
        maxParticipants: 100,
        coverImage: '',
        description: '',
        status: 0
      };
      this.dialogVisible = true;
    },
    handleEdit(row) {
      this.dialogTitle = '编辑活动';
      this.form = {
        ...row,
        timeRange: [
          this.formatDateTime(row.startTime),
          this.formatDateTime(row.endTime)
        ]
      };
      this.dialogVisible = true;
    },
    async handleDelete(row) {
      try {
        await this.$confirm('确认删除该活动吗？', '提示', {
          type: 'warning'
        });
        await this.deleteActivity(row.id);
        this.$message.success('删除成功');
        this.fetchData();
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('删除失败');
        }
      }
    },
    handleDialogClose() {
      this.$refs.form.resetFields();
    },
    async handleSubmit() {
      this.$refs.form.validate(async (valid) => {
        if (valid) {
          try {
            const formData = {
              ...this.form,
              startTime: this.form.timeRange[0],
              endTime: this.form.timeRange[1]
            };
            delete formData.timeRange;

            if (this.form.id) {
              await this.updateActivity(formData);
              this.$message.success('修改成功');
            } else {
              await this.createActivity(formData);
              this.$message.success('新增成功');
            }
            this.dialogVisible = false;
            this.fetchData();
          } catch (error) {
            this.$message.error(error.message || '操作失败');
          }
        }
      });
    },
    beforeUpload(file) {
      const isImage = file.type.startsWith('image/');
      const isLt2M = file.size / 1024 / 1024 < 2;

      if (!isImage) {
        this.$message.error('上传文件只能是图片格式!');
        return false;
      }
      if (!isLt2M) {
        this.$message.error('上传图片大小不能超过 2MB!');
        return false;
      }
      return true;
    },
    handleUploadSuccess(res) {
      if (res.code === 200) {
        this.form.coverImage = res.data;
        this.$message.success('上传成功');
      } else {
        this.$message.error('上传失败');
      }
    },
    async handleStatusChange(row) {
      try {
        await this.updateActivityStatus({
          id: row.id,
          status: row.status
        });
        this.$message.success('状态更新成功');
        this.fetchData();
      } catch (error) {
        this.$message.error('状态更新失败');
        row.status = !row.status;
      }
    }
  }
};
</script>

<style lang="scss" scoped>
.activity-management {
  padding: 20px;

  .pagination-container {
    margin-top: 20px;
    text-align: center;
  }

  .avatar-uploader {
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    width: 178px;
    height: 178px;

    &:hover {
      border-color: #409EFF;
    }

    .avatar-uploader-icon {
      font-size: 28px;
      color: #8c939d;
      width: 178px;
      height: 178px;
      line-height: 178px;
      text-align: center;
    }

    .avatar {
      width: 178px;
      height: 178px;
      display: block;
    }
  }
}
</style> 