<!-- 个人中心页面 - 头像上传、基本信息修改、密码修改 -->
<template>
  <div class="profile-container">
    <!-- 左侧头像区域 -->
    <el-card class="avatar-card" shadow="never">
      <div class="avatar-section">
        <el-avatar :size="120" :src="avatarUrl" class="profile-avatar">
          <el-icon :size="48"><UserFilled /></el-icon>
        </el-avatar>
        <el-upload
          action="/api/file/upload"
          :headers="uploadHeaders"
          :show-file-list="false"
          :on-success="handleAvatarSuccess"
          :before-upload="beforeAvatarUpload"
          accept="image/*"
        >
          <el-button type="primary" style="margin-top: 16px">
            <el-icon><Upload /></el-icon>更换头像
          </el-button>
        </el-upload>
        <div class="user-name">{{ profileData.nickname || profileData.username || '用户' }}</div>
      </div>
    </el-card>

    <!-- 右侧信息区域 -->
    <el-card class="info-card" shadow="never">
      <el-tabs v-model="activeTab">
        <!-- 基本信息 -->
        <el-tab-pane label="基本信息" name="basic">
          <el-form
            ref="basicFormRef"
            :model="basicForm"
            :rules="basicRules"
            label-width="80px"
            style="max-width: 500px"
          >
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="basicForm.nickname" placeholder="请输入昵称" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="basicForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleUpdateProfile" :loading="basicLoading">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 修改密码 -->
        <el-tab-pane label="修改密码" name="password">
          <el-form
            ref="passwordFormRef"
            :model="passwordForm"
            :rules="passwordRules"
            label-width="100px"
            style="max-width: 500px"
          >
            <el-form-item label="当前密码" prop="oldPassword">
              <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入当前密码" />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="请输入新密码" />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleUpdatePassword" :loading="passwordLoading">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { UserFilled, Upload } from '@element-plus/icons-vue'
import { getProfileInfo, updateProfile, updatePassword, updateAvatar } from '@/api/profile'
import { useUserStore } from '@/store'

const userStore = useUserStore()

// 当前标签页
const activeTab = ref('basic')

// 个人信息数据
const profileData = ref({})

// 头像地址（拼接后端服务前缀）
const avatarUrl = computed(() => {
  const avatar = profileData.value.avatar
  if (!avatar) return ''
  return 'http://localhost:8085' + avatar
})

// 上传请求头
const uploadHeaders = computed(() => ({
  Authorization: userStore.token ? `Bearer ${userStore.token}` : ''
}))

// ==================== 基本信息表单 ====================

const basicFormRef = ref(null)
const basicLoading = ref(false)
const basicForm = reactive({
  nickname: '',
  phone: ''
})

const basicRules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

// ==================== 修改密码表单 ====================

const passwordFormRef = ref(null)
const passwordLoading = ref(false)
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

/** 确认密码校验 */
const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

/** 加载个人信息 */
const loadProfile = async () => {
  try {
    const res = await getProfileInfo()
    if (res.code === 200) {
      profileData.value = res.data || {}
      basicForm.nickname = res.data.nickname || ''
      basicForm.phone = res.data.phone || ''
    }
  } catch (err) {
    console.error('获取个人信息失败:', err)
  }
}

/** 头像上传前校验 */
const beforeAvatarUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过5MB')
    return false
  }
  return true
}

/** 头像上传成功回调 */
const handleAvatarSuccess = async (response) => {
  if (response.code === 200) {
    const avatarPath = response.data
    try {
      const res = await updateAvatar({ avatar: avatarPath })
      if (res.code === 200) {
        ElMessage.success('头像更新成功')
        profileData.value.avatar = avatarPath
        userStore.updateUserInfo({ avatar: avatarPath })
      }
    } catch (err) {
      console.error('更新头像失败:', err)
    }
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

/** 保存基本信息 */
const handleUpdateProfile = async () => {
  if (!basicFormRef.value) return
  await basicFormRef.value.validate()
  basicLoading.value = true
  try {
    const res = await updateProfile({ ...basicForm })
    if (res.code === 200) {
      ElMessage.success('保存成功')
      userStore.updateUserInfo({
        nickname: basicForm.nickname,
        phone: basicForm.phone
      })
      loadProfile()
    }
  } catch (err) {
    console.error('更新个人信息失败:', err)
  } finally {
    basicLoading.value = false
  }
}

/** 修改密码 */
const handleUpdatePassword = async () => {
  if (!passwordFormRef.value) return
  await passwordFormRef.value.validate()
  passwordLoading.value = true
  try {
    const res = await updatePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    if (res.code === 200) {
      ElMessage.success('密码修改成功')
      passwordForm.oldPassword = ''
      passwordForm.newPassword = ''
      passwordForm.confirmPassword = ''
    }
  } catch (err) {
    console.error('修改密码失败:', err)
  } finally {
    passwordLoading.value = false
  }
}

// 页面初始化
onMounted(() => {
  loadProfile()
})
</script>

<style lang="scss" scoped>
.profile-container {
  display: flex;
  gap: 16px;
}

/* 左侧头像卡片 */
.avatar-card {
  width: 300px;
  flex-shrink: 0;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24px 0;
}

.profile-avatar {
  background: #e8f5e9;
  color: #2E7D32;
  box-shadow: 0 2px 12px rgba(46, 125, 50, 0.15);
}

.user-name {
  margin-top: 16px;
  font-size: 18px;
  font-weight: 600;
  color: #1B5E20;
}

/* 右侧信息卡片 */
.info-card {
  flex: 1;

  :deep(.el-tabs__item.is-active) {
    color: #2E7D32;
  }

  :deep(.el-tabs__active-bar) {
    background-color: #2E7D32;
  }
}
</style>
