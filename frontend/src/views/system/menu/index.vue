<template>
  <!-- 菜单管理页面 -->
  <div class="menu-container">
    <el-card shadow="hover">
      <!-- 操作栏 -->
      <div class="search-bar">
        <el-button type="primary" :icon="Plus" @click="handleAdd(null)">新增菜单</el-button>
        <el-button :icon="Sort" @click="toggleExpandAll">{{ isExpandAll ? '全部折叠' : '全部展开' }}</el-button>
      </div>

      <!-- 树形表格（不分页） -->
      <el-table
        v-if="refreshTable"
        :data="tableData"
        row-key="id"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
        :default-expand-all="isExpandAll"
        stripe
        v-loading="loading"
      >
        <el-table-column label="菜单名称" prop="menuName" />
        <el-table-column label="图标">
          <template #default="{ row }">
            <el-icon v-if="row.icon"><component :is="row.icon" /></el-icon>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="路由路径" prop="path" show-overflow-tooltip />
        <el-table-column label="组件路径" prop="component" show-overflow-tooltip />
        <el-table-column label="排序" prop="sortOrder" />
        <el-table-column label="类型">
          <template #default="{ row }">
            <el-tag v-if="row.menuType === 0" size="small">目录</el-tag>
            <el-tag v-else-if="row.menuType === 1" type="success" size="small">菜单</el-tag>
            <el-tag v-else-if="row.menuType === 2" type="info" size="small">按钮</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button type="primary" link :icon="Plus" @click="handleAdd(row)" v-if="row.menuType !== 2">新增</el-button>
            <el-button type="primary" link :icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑菜单' : '新增菜单'"
      width="600px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="90px">
        <el-form-item label="上级菜单" prop="parentId">
          <el-tree-select
            v-model="formData.parentId"
            :data="menuOptions"
            :props="{ label: 'menuName', value: 'id', children: 'children' }"
            check-strictly
            clearable
            placeholder="请选择上级菜单（留空为顶级）"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="菜单类型" prop="menuType">
          <el-radio-group v-model="formData.menuType">
            <el-radio :value="0">目录</el-radio>
            <el-radio :value="1">菜单</el-radio>
            <el-radio :value="2">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="formData.menuName" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item label="路由路径" prop="path" v-if="formData.menuType !== 2">
          <el-input v-model="formData.path" placeholder="请输入路由路径（如 /system/user）" />
        </el-form-item>
        <el-form-item label="组件路径" prop="component" v-if="formData.menuType === 1">
          <el-input v-model="formData.component" placeholder="请输入组件路径（如 system/user/index）" />
        </el-form-item>
        <el-form-item label="图标" prop="icon" v-if="formData.menuType !== 2">
          <el-input v-model="formData.icon" placeholder="请输入图标名称（如 User）" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="formData.sortOrder" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="是否可见" prop="visible">
          <el-radio-group v-model="formData.visible">
            <el-radio :value="1">显示</el-radio>
            <el-radio :value="0">隐藏</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 菜单管理页面
 * 树形表格展示菜单结构，支持增删改
 * 不分页，直接展示全部菜单树
 */
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete, Sort } from '@element-plus/icons-vue'
import { getMenuList, saveMenu, deleteMenu } from '@/api/system'

// ==================== 表格数据 ====================
const loading = ref(false)
const tableData = ref([])
const isExpandAll = ref(false)
const refreshTable = ref(true)

// ==================== 数据加载 ====================
async function loadData() {
  loading.value = true
  try {
    const res = await getMenuList()
    tableData.value = res.data || []
  } catch (e) {
    console.error('获取菜单列表失败：', e)
  } finally {
    loading.value = false
  }
}

/** 切换展开/折叠所有节点 */
async function toggleExpandAll() {
  isExpandAll.value = !isExpandAll.value
  // 通过销毁并重建表格来切换展开状态
  refreshTable.value = false
  await nextTick()
  refreshTable.value = true
}

// ==================== 新增/编辑 ====================
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const formData = reactive({
  id: undefined,
  parentId: undefined,
  menuName: '',
  menuType: 1,
  path: '',
  component: '',
  icon: '',
  sortOrder: 0,
  status: 1,
  visible: 1
})

// 上级菜单下拉选项（含顶级选项）
const menuOptions = ref([])

const formRules = {
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  menuType: [{ required: true, message: '请选择菜单类型', trigger: 'change' }]
}

/** 重置表单 */
function resetForm() {
  formData.id = undefined
  formData.parentId = undefined
  formData.menuName = ''
  formData.menuType = 1
  formData.path = ''
  formData.component = ''
  formData.icon = ''
  formData.sortOrder = 0
  formData.status = 1
  formData.visible = 1
}

/** 构建上级菜单选项（只保留目录和菜单） */
function buildMenuOptions(menus) {
  return menus
    .filter(m => m.menuType !== 2)
    .map(m => ({
      id: m.id,
      menuName: m.menuName,
      children: m.children ? buildMenuOptions(m.children) : []
    }))
}

/** 新增菜单 */
function handleAdd(parentRow) {
  resetForm()
  isEdit.value = false
  menuOptions.value = buildMenuOptions(tableData.value)
  if (parentRow) {
    formData.parentId = parentRow.id
  }
  dialogVisible.value = true
}

/** 编辑菜单 */
function handleEdit(row) {
  resetForm()
  isEdit.value = true
  menuOptions.value = buildMenuOptions(tableData.value)
  Object.assign(formData, {
    id: row.id,
    parentId: row.parentId || undefined,
    menuName: row.menuName,
    menuType: row.menuType,
    path: row.path || '',
    component: row.component || '',
    icon: row.icon || '',
    sortOrder: row.sortOrder || 0,
    status: row.status,
    visible: row.visible ?? 1
  })
  dialogVisible.value = true
}

/** 提交表单 */
async function handleSubmit() {
  try {
    await formRef.value.validate()
    await saveMenu({ ...formData })
    ElMessage.success(isEdit.value ? '编辑成功' : '新增成功')
    dialogVisible.value = false
    loadData()
  } catch (e) {
    if (e !== false) {
      console.error('保存菜单失败：', e)
    }
  }
}

// ==================== 删除 ====================
async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定要删除菜单「${row.menuName}」吗？删除后其子菜单也将被删除。`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteMenu(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('删除菜单失败：', e)
    }
  }
}

// ==================== 初始化 ====================
onMounted(() => {
  loadData()
})
</script>

<style scoped>
/* 菜单管理容器 */
.menu-container {
  padding: 16px;
}
</style>
