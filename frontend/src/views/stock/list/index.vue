<!-- 库存管理页面 - 农产品库存查询与库存量调整 -->
<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" inline>
        <el-form-item label="农产品名称">
          <el-input
            v-model="queryParams.productName"
            placeholder="请输入农产品名称"
            clearable
            style="width: 200px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="分类">
          <el-select
            v-model="queryParams.categoryId"
            placeholder="请选择分类"
            clearable
            style="width: 200px"
          >
            <el-option
              v-for="item in categoryList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card" shadow="never">
      <el-table
        :data="tableData"
        v-loading="loading"
        stripe
        :row-class-name="getRowClassName"
      >
        <el-table-column prop="id" label="ID" align="center" />
        <el-table-column prop="productName" label="农产品名称" align="center" />
        <el-table-column label="农产品图片" align="center">
          <template #default="{ row }">
            <el-image
              v-if="row.productImage"
              :src="'http://localhost:8085' + row.productImage"
              :preview-src-list="['http://localhost:8085' + row.productImage]"
              fit="cover"
              style="width: 60px; height: 60px; border-radius: 4px"
              preview-teleported
            />
            <span v-else style="color: #999">暂无图片</span>
          </template>
        </el-table-column>
        <el-table-column prop="categoryName" label="分类" align="center" />
        <el-table-column label="当前库存量" align="center">
          <template #default="{ row }">
            <span :class="{ 'stock-warning': row.quantity < row.warningThreshold }">
              {{ row.quantity }}{{ row.unit || '' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="warningThreshold" label="预警阈值" align="center" />
        <el-table-column label="最后更新时间" align="center">
          <template #default="{ row }">
            {{ formatTime(row.updateTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      title="编辑库存"
      width="450px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="农产品名称">
          <el-text>{{ form.productName }}</el-text>
        </el-form-item>
        <el-form-item label="库存数量" prop="quantity">
          <el-input-number v-model="form.quantity" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="预警阈值" prop="warningThreshold">
          <el-input-number v-model="form.warningThreshold" :min="0" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getStockList, updateStock } from '@/api/stock'
import { getAllCategories } from '@/api/product'
import { formatTime } from '@/utils/time'

// 分类列表（下拉选择用）
const categoryList = ref([])

// 查询参数
const queryParams = reactive({
  productName: '',
  categoryId: '',
  pageNum: 1,
  pageSize: 10
})

// 表格数据
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

// 对话框相关
const dialogVisible = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)

// 表单数据
const form = reactive({
  id: null,
  productName: '',
  quantity: 0,
  warningThreshold: 0
})

// 表单校验规则
const rules = {
  quantity: [{ required: true, message: '请输入库存数量', trigger: 'blur' }],
  warningThreshold: [{ required: true, message: '请输入预警阈值', trigger: 'blur' }]
}

/** 库存低于预警阈值时高亮行 */
const getRowClassName = ({ row }) => {
  if (row.quantity < row.warningThreshold) {
    return 'warning-row'
  }
  return ''
}

/** 加载分类下拉数据 */
const loadCategories = async () => {
  try {
    const res = await getAllCategories()
    if (res.code === 200) {
      categoryList.value = res.data || []
    }
  } catch (err) {
    console.error('获取分类列表失败:', err)
  }
}

/** 加载库存列表数据 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getStockList(queryParams)
    if (res.code === 200) {
      tableData.value = res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (err) {
    console.error('获取库存列表失败:', err)
  } finally {
    loading.value = false
  }
}

/** 搜索 */
const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

/** 重置搜索条件 */
const handleReset = () => {
  queryParams.productName = ''
  queryParams.categoryId = ''
  queryParams.pageNum = 1
  loadData()
}

/** 编辑库存 */
const handleEdit = (row) => {
  form.id = row.id
  form.productName = row.productName
  form.quantity = row.quantity || 0
  form.warningThreshold = row.warningThreshold || 0
  dialogVisible.value = true
}

/** 提交表单 */
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  submitLoading.value = true
  try {
    const res = await updateStock({
      id: form.id,
      quantity: form.quantity,
      warningThreshold: form.warningThreshold
    })
    if (res.code === 200) {
      ElMessage.success('更新成功')
      dialogVisible.value = false
      loadData()
    }
  } catch (err) {
    console.error('更新库存失败:', err)
  } finally {
    submitLoading.value = false
  }
}

// 页面初始化
onMounted(() => {
  loadCategories()
  loadData()
})
</script>

<style lang="scss" scoped>
.page-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.search-card {
  :deep(.el-card__body) {
    padding-bottom: 2px;
  }
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

/* 库存不足高亮为红色 */
.stock-warning {
  color: #f56c6c;
  font-weight: 700;
}

/* 库存预警行背景色 */
:deep(.warning-row) {
  background-color: #fef0f0 !important;

  &:hover > td {
    background-color: #fde2e2 !important;
  }
}
</style>
