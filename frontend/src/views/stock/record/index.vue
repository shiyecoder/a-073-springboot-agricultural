<!-- 出入库记录页面 - 农产品出入库操作记录管理 -->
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
        <el-form-item label="操作类型">
          <el-select
            v-model="queryParams.type"
            placeholder="请选择类型"
            clearable
            style="width: 200px"
          >
            <el-option label="入库" :value="1" />
            <el-option label="出库" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作时间">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 260px"
            @change="handleDateChange"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card" shadow="never">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" align="center" />
        <el-table-column prop="productName" label="农产品名称" align="center" />
        <el-table-column label="操作类型" align="center">
          <template #default="{ row }">
            <el-tag :type="row.type === 1 ? 'success' : 'danger'">
              {{ row.type === 1 ? '入库' : '出库' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" align="center" />
        <el-table-column prop="operator" label="操作人" align="center" />
        <el-table-column prop="remark" label="备注" align="center" show-overflow-tooltip />
        <el-table-column label="操作时间" align="center">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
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

    <!-- 新增对话框 -->
    <el-dialog
      v-model="dialogVisible"
      title="新增出入库记录"
      width="500px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="选择农产品" prop="productId">
          <el-select
            v-model="form.productId"
            placeholder="请选择农产品"
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="item in productList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="操作类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio :value="1">入库</el-radio>
            <el-radio :value="2">出库</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input-number v-model="form.quantity" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注信息" />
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
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { getStockRecordList, saveStockRecord, getStockByProductId } from '@/api/stock'
import { getAllProducts } from '@/api/product'
import { formatTime } from '@/utils/time'

// 产品列表（下拉选择用）
const productList = ref([])

// 日期范围
const dateRange = ref(null)

// 查询参数
const queryParams = reactive({
  productName: '',
  type: '',
  startTime: '',
  endTime: '',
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
  productId: '',
  type: 1,
  quantity: 1,
  remark: ''
})

// 表单校验规则
const rules = {
  productId: [{ required: true, message: '请选择农产品', trigger: 'change' }],
  type: [{ required: true, message: '请选择操作类型', trigger: 'change' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }]
}

/** 日期范围变更处理 */
const handleDateChange = (val) => {
  if (val && val.length === 2) {
    queryParams.startTime = val[0]
    queryParams.endTime = val[1]
  } else {
    queryParams.startTime = ''
    queryParams.endTime = ''
  }
}

/** 加载产品下拉数据 */
const loadProducts = async () => {
  try {
    const res = await getAllProducts()
    if (res.code === 200) {
      productList.value = res.data || []
    }
  } catch (err) {
    console.error('获取产品列表失败:', err)
  }
}

/** 加载出入库记录列表 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getStockRecordList(queryParams)
    if (res.code === 200) {
      tableData.value = res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (err) {
    console.error('获取出入库记录失败:', err)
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
  queryParams.type = ''
  queryParams.startTime = ''
  queryParams.endTime = ''
  dateRange.value = null
  queryParams.pageNum = 1
  loadData()
}

/** 新增 */
const handleAdd = () => {
  form.productId = ''
  form.type = 1
  form.quantity = 1
  form.remark = ''
  dialogVisible.value = true
}

/** 提交表单 */
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate()

  if (form.type === 2) {
    try {
      const stockRes = await getStockByProductId(form.productId)
      if (stockRes.code === 200 && stockRes.data) {
        if (stockRes.data.quantity < form.quantity) {
          ElMessage.warning(`库存不足，当前库存为 ${stockRes.data.quantity}${stockRes.data.unit || ''}`)
          return
        }
      } else {
        ElMessage.warning('该商品暂无库存信息')
        return
      }
    } catch (err) {
      console.error('查询库存失败:', err)
    }
  }

  submitLoading.value = true
  try {
    const res = await saveStockRecord({ ...form })
    if (res.code === 200) {
      ElMessage.success('操作成功')
      dialogVisible.value = false
      loadData()
    } else {
      ElMessage.error(res.message || '操作失败')
    }
  } catch (err) {
    console.error('保存出入库记录失败:', err)
  } finally {
    submitLoading.value = false
  }
}

// 页面初始化
onMounted(() => {
  loadProducts()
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
</style>
