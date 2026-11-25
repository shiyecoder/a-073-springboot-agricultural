<!-- 图片上传组件 - 通用可复用的图片上传与预览 -->
<template>
  <div class="image-upload" :style="uploadStyle">
    <el-upload
      class="image-uploader"
      action="/api/file/upload"
      :headers="uploadHeaders"
      :show-file-list="false"
      :on-success="handleSuccess"
      :on-error="handleError"
      :before-upload="beforeUpload"
      accept="image/*"
    >
      <!-- 已上传图片预览 -->
      <img
        v-if="modelValue"
        :src="modelValue"
        class="uploaded-image"
        :style="imageStyle"
      />
      <!-- 空状态占位区域 -->
      <div v-else class="upload-placeholder" :style="placeholderStyle">
        <el-icon :size="28" class="upload-icon">
          <Plus />
        </el-icon>
        <span class="upload-text">上传图片</span>
      </div>

      <!-- 上传中的加载遮罩 -->
      <div v-if="loading" class="upload-loading" :style="placeholderStyle">
        <el-icon :size="24" class="loading-icon">
          <Loading />
        </el-icon>
      </div>
    </el-upload>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Loading } from '@element-plus/icons-vue'
import { useUserStore } from '@/store'

/**
 * 组件属性定义
 * @prop modelValue - 图片路径（支持 v-model 双向绑定）
 * @prop width - 上传区域宽度，默认 120px
 * @prop height - 上传区域高度，默认 120px
 */
const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  },
  width: {
    type: [String, Number],
    default: 120
  },
  height: {
    type: [String, Number],
    default: 120
  }
})

const emit = defineEmits(['update:modelValue'])

const userStore = useUserStore()
const loading = ref(false)

// 请求头 - 携带JWT令牌用于身份认证
const uploadHeaders = computed(() => ({
  Authorization: userStore.token ? `Bearer ${userStore.token}` : ''
}))

// 将数值转换为带单位的CSS尺寸值
const formatSize = (val) => {
  if (typeof val === 'number') return val + 'px'
  return val
}

// 上传区域的容器样式
const uploadStyle = computed(() => ({
  width: formatSize(props.width),
  height: formatSize(props.height)
}))

// 图片预览的样式
const imageStyle = computed(() => ({
  width: formatSize(props.width),
  height: formatSize(props.height),
  objectFit: 'cover'
}))

// 占位区域的样式
const placeholderStyle = computed(() => ({
  width: formatSize(props.width),
  height: formatSize(props.height)
}))

/**
 * 上传前校验
 * 限制文件类型和大小（最大5MB）
 */
const beforeUpload = (file) => {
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
  loading.value = true
  return true
}

/**
 * 上传成功回调
 * 将后端返回的文件访问路径通过 v-model 传递给父组件
 */
const handleSuccess = (response) => {
  loading.value = false
  if (response.code === 200) {
    emit('update:modelValue', response.data)
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

/**
 * 上传失败回调
 */
const handleError = () => {
  loading.value = false
  ElMessage.error('上传失败，请稍后重试')
}
</script>

<style lang="scss" scoped>
.image-upload {
  display: inline-block;
}

/* 上传组件容器 */
.image-uploader {
  :deep(.el-upload) {
    border: 1px dashed #d9d9d9;
    border-radius: 8px;
    cursor: pointer;
    overflow: hidden;
    transition: border-color 0.2s;
    position: relative;

    &:hover {
      border-color: #4CAF50;
    }
  }
}

/* 已上传图片 */
.uploaded-image {
  display: block;
  border-radius: 8px;
}

/* 空状态占位 */
.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  background: #fafafa;
  border-radius: 8px;
  transition: background-color 0.2s;

  &:hover {
    background: #f0f9f0;
  }
}

.upload-icon {
  color: #bbb;
}

.upload-text {
  font-size: 12px;
  color: #999;
}

/* 上传中加载遮罩 */
.upload-loading {
  position: absolute;
  top: 0;
  left: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 8px;
}

.loading-icon {
  color: #4CAF50;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}
</style>
