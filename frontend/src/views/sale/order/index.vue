<!-- 销售订单管理页面 - 订单的增删改查与订单明细管理 -->
<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" inline>
        <el-form-item label="订单号">
          <el-input
            v-model="queryParams.orderNo"
            placeholder="请输入订单号"
            clearable
            style="width: 200px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="客户名称">
          <el-input
            v-model="queryParams.customerName"
            placeholder="请输入客户名称"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select
            v-model="queryParams.status"
            placeholder="请选择状态"
            clearable
            style="width: 200px"
          >
            <el-option label="待处理" :value="0" />
            <el-option label="已确认" :value="1" />
            <el-option label="已完成" :value="2" />
            <el-option label="已取消" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="创建时间">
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
        <el-table-column prop="orderNo" label="订单号" align="center" />
        <el-table-column prop="customerName" label="客户名称" align="center" />
        <el-table-column label="总金额" align="center">
          <template #default="{ row }">
            ¥{{ row.totalAmount }}
          </template>
        </el-table-column>
        <el-table-column label="订单状态" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)">
              {{ statusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" align="center">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="240">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button v-if="row.status === 0" type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="row.status === 0 || row.status === 1" type="warning" link @click="handleCancel(row)">取消</el-button>
            <el-button v-if="row.status === 1" type="success" link @click="handleComplete(row)">完成</el-button>
            <el-button v-if="row.status === 0 || row.status === 3" type="danger" link @click="handleDelete(row)">删除</el-button>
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

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑订单' : '新增订单'"
      width="800px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="订单号" prop="orderNo">
              <el-input v-model="form.orderNo" :disabled="!isEdit && !!form.orderNo" placeholder="自动生成" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="客户名称" prop="customerName">
              <el-input v-model="form.customerName" placeholder="请输入客户名称" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="订单状态" prop="status">
              <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
                <el-option label="待处理" :value="0" />
                <el-option label="已确认" :value="1" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="备注" prop="remark">
              <el-input v-model="form.remark" placeholder="请输入备注" />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 订单明细子表 -->
        <el-divider content-position="left">订单明细</el-divider>
        <el-button type="primary" size="small" @click="addOrderItem" style="margin-bottom: 12px">
          <el-icon><Plus /></el-icon>添加商品
        </el-button>
        <el-table :data="form.items" border size="small">
          <el-table-column label="商品" align="center">
            <template #default="{ row, $index }">
              <el-select
                v-model="row.productId"
                placeholder="请选择商品"
                filterable
                style="width: 100%"
                @change="(val) => handleProductChange(val, $index)"
              >
                <el-option
                  v-for="item in productList"
                  :key="item.id"
                  :label="item.name"
                  :value="item.id"
                />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="单价" align="center">
            <template #default="{ row }">
              ¥{{ row.price || 0 }}
            </template>
          </el-table-column>
          <el-table-column label="数量" align="center">
            <template #default="{ row, $index }">
              <el-input-number
                v-model="row.quantity"
                :min="1"
                size="small"
                @change="calcSubtotal($index)"
              />
            </template>
          </el-table-column>
          <el-table-column label="小计" align="center">
            <template #default="{ row }">
              ¥{{ (row.subtotal || 0).toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" align="center">
            <template #default="{ $index }">
              <el-button type="danger" link size="small" @click="removeOrderItem($index)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="order-total">
          合计金额：<span class="total-amount">¥{{ totalAmount.toFixed(2) }}</span>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 查看详情对话框 -->
    <el-dialog
      v-model="viewDialogVisible"
      title="订单详情"
      width="700px"
      destroy-on-close
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单号">{{ viewData.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="客户名称">{{ viewData.customerName }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="statusTagType(viewData.status)">
            {{ statusText(viewData.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="总金额">¥{{ viewData.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatTime(viewData.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ viewData.remark || '无' }}</el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">订单明细</el-divider>
      <el-table :data="viewData.items || []" border size="small">
        <el-table-column prop="productName" label="商品名称" align="center" />
        <el-table-column label="单价" align="center">
          <template #default="{ row }">
            ¥{{ row.price }}
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" align="center" />
        <el-table-column label="小计" align="center">
          <template #default="{ row }">
            ¥{{ row.subtotal }}
          </template>
        </el-table-column>
      </el-table>

      <template #footer>
        <el-button @click="viewDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { getOrderList, getOrderById, saveOrder, deleteOrder, cancelOrder, completeOrder } from '@/api/sale'
import { getAllProducts } from '@/api/product'
import { formatTime } from '@/utils/time'

// 产品列表（下拉选择用）
const productList = ref([])

// 日期范围
const dateRange = ref(null)

// 查询参数
const queryParams = reactive({
  orderNo: '',
  customerName: '',
  status: '',
  startTime: '',
  endTime: '',
  pageNum: 1,
  pageSize: 10
})

// 表格数据
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

// 编辑对话框相关
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)

// 查看详情对话框
const viewDialogVisible = ref(false)
const viewData = ref({})

// 表单数据
const form = reactive({
  id: null,
  orderNo: '',
  customerName: '',
  status: 0,
  remark: '',
  items: []
})

// 表单校验规则
const rules = {
  orderNo: [{ required: true, message: '请输入订单号', trigger: 'blur' }],
  customerName: [{ required: true, message: '请输入客户名称', trigger: 'blur' }],
  status: [{ required: true, message: '请选择订单状态', trigger: 'change' }]
}

/** 生成订单号：SO + 时间戳 */
const generateOrderNo = () => {
  return 'SO' + Date.now()
}

/** 订单状态文本映射 */
const statusText = (status) => {
  const map = { 0: '待处理', 1: '已确认', 2: '已完成', 3: '已取消' }
  return map[status] || '未知'
}

/** 订单状态标签颜色映射 */
const statusTagType = (status) => {
  const map = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }
  return map[status] || 'info'
}

/** 计算订单合计金额 */
const totalAmount = computed(() => {
  return form.items.reduce((sum, item) => sum + (item.subtotal || 0), 0)
})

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

/** 加载订单列表数据 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getOrderList(queryParams)
    if (res.code === 200) {
      tableData.value = res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (err) {
    console.error('获取订单列表失败:', err)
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
  queryParams.orderNo = ''
  queryParams.customerName = ''
  queryParams.status = ''
  queryParams.startTime = ''
  queryParams.endTime = ''
  dateRange.value = null
  queryParams.pageNum = 1
  loadData()
}

/** 重置表单数据 */
const resetForm = () => {
  form.id = null
  form.orderNo = ''
  form.customerName = ''
  form.status = 0
  form.remark = ''
  form.items = []
}

/** 新增订单 */
const handleAdd = () => {
  resetForm()
  form.orderNo = generateOrderNo()
  isEdit.value = false
  dialogVisible.value = true
}

/** 编辑订单 */
const handleEdit = async (row) => {
  resetForm()
  try {
    const res = await getOrderById(row.id)
    if (res.code === 200) {
      const data = res.data
      Object.assign(form, {
        id: data.id,
        orderNo: data.orderNo,
        customerName: data.customerName,
        status: data.status,
        remark: data.remark || '',
        items: (data.items || []).map(item => ({
          productId: item.productId,
          productName: item.productName,
          price: item.price,
          quantity: item.quantity,
          subtotal: item.subtotal || item.price * item.quantity
        }))
      })
      isEdit.value = true
      dialogVisible.value = true
    }
  } catch (err) {
    console.error('获取订单详情失败:', err)
  }
}

/** 查看订单详情 */
const handleView = async (row) => {
  try {
    const res = await getOrderById(row.id)
    if (res.code === 200) {
      viewData.value = res.data || {}
      viewDialogVisible.value = true
    }
  } catch (err) {
    console.error('获取订单详情失败:', err)
  }
}

/** 添加订单明细项 */
const addOrderItem = () => {
  form.items.push({
    productId: '',
    productName: '',
    price: 0,
    quantity: 1,
    subtotal: 0
  })
}

/** 删除订单明细项 */
const removeOrderItem = (index) => {
  form.items.splice(index, 1)
}

/** 选择商品后自动填充价格并计算小计 */
const handleProductChange = (productId, index) => {
  const product = productList.value.find(p => p.id === productId)
  if (product) {
    form.items[index].productName = product.name
    form.items[index].price = product.price
    calcSubtotal(index)
  }
}

/** 计算单行小计 */
const calcSubtotal = (index) => {
  const item = form.items[index]
  item.subtotal = (item.price || 0) * (item.quantity || 0)
}

/** 提交表单 */
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  if (form.items.length === 0) {
    ElMessage.warning('请至少添加一个商品')
    return
  }
  submitLoading.value = true
  try {
    const submitData = {
      ...form,
      totalAmount: totalAmount.value
    }
    const res = await saveOrder(submitData)
    if (res.code === 200) {
      ElMessage.success(isEdit.value ? '编辑成功' : '新增成功')
      dialogVisible.value = false
      loadData()
    }
  } catch (err) {
    console.error('保存订单失败:', err)
  } finally {
    submitLoading.value = false
  }
}

/** 删除订单 */
const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除订单「${row.orderNo}」吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteOrder(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadData()
      }
    } catch (err) {
      console.error('删除订单失败:', err)
    }
  }).catch(() => {})
}

/** 取消订单 */
const handleCancel = (row) => {
  const tip = row.status === 1
    ? `订单「${row.orderNo}」已确认，取消后将恢复库存，确定取消吗？`
    : `确定要取消订单「${row.orderNo}」吗？`
  ElMessageBox.confirm(tip, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '返回',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await cancelOrder(row.id)
      if (res.code === 200) {
        ElMessage.success('订单已取消')
        loadData()
      } else {
        ElMessage.error(res.message || '取消失败')
      }
    } catch (err) {
      console.error('取消订单失败:', err)
    }
  }).catch(() => {})
}

/** 完成订单 */
const handleComplete = (row) => {
  ElMessageBox.confirm(`确定将订单「${row.orderNo}」标记为已完成吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    try {
      const res = await completeOrder(row.id)
      if (res.code === 200) {
        ElMessage.success('订单已完成')
        loadData()
      } else {
        ElMessage.error(res.message || '操作失败')
      }
    } catch (err) {
      console.error('完成订单失败:', err)
    }
  }).catch(() => {})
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

.order-total {
  text-align: right;
  margin-top: 16px;
  font-size: 15px;
  color: #333;
}

.total-amount {
  color: #1B5E20;
  font-size: 18px;
  font-weight: 700;
}
</style>
