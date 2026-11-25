<template>
  <!-- 角色管理页面 -->
  <div class="role-container">
    <el-card shadow="hover">
      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="queryParams.roleName"
          placeholder="请输入角色名称"
          clearable
          @keyup.enter="handleSearch"
        />
        <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
        <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增</el-button>
      </div>

      <!-- 数据表格 -->
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column label="ID" prop="id" />
        <el-table-column label="角色名称" prop="roleName" />
        <el-table-column label="角色标识" prop="roleKey" />
        <el-table-column label="描述" prop="description" show-overflow-tooltip />
        <el-table-column label="创建时间">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button type="primary" link :icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button type="success" link :icon="Setting" @click="handleAssignMenus(row)">分配菜单</el-button>
            <el-button type="danger" link :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑角色' : '新增角色'"
      width="520px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="80px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="formData.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色标识" prop="roleKey">
          <el-input v-model="formData.roleKey" placeholder="请输入角色标识（如 admin）" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入角色描述"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit">确 定</el-button>
      </template>
    </el-dialog>

    <!-- 分配菜单对话框 -->
    <el-dialog
      v-model="menuDialogVisible"
      title="分配菜单权限"
      width="480px"
      destroy-on-close
    >
      <el-tree
        ref="menuTreeRef"
        :data="menuTreeData"
        show-checkbox
        node-key="id"
        :default-checked-keys="checkedMenuIds"
        :props="{ label: 'menuName', children: 'children' }"
      />
      <template #footer>
        <el-button @click="menuDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmitMenus">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 角色管理页面
 * 支持角色的增删改查、分配菜单权限
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete, Setting } from '@element-plus/icons-vue'
import {
  getRoleList,
  saveRole,
  deleteRole,
  assignMenus,
  getRoleMenuIds,
  getMenuList
} from '@/api/system'
import { formatTime } from '@/utils/time'

// ==================== 查询参数 ====================
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  roleName: ''
})
const total = ref(0)
const loading = ref(false)
const tableData = ref([])

// ==================== 数据加载 ====================
async function loadData() {
  loading.value = true
  try {
    const res = await getRoleList(queryParams)
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error('获取角色列表失败：', e)
  } finally {
    loading.value = false
  }
}

/** 搜索 */
function handleSearch() {
  queryParams.pageNum = 1
  loadData()
}

/** 重置搜索条件 */
function handleReset() {
  queryParams.roleName = ''
  queryParams.pageNum = 1
  loadData()
}

// ==================== 新增/编辑 ====================
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const formData = reactive({
  id: undefined,
  roleName: '',
  roleKey: '',
  description: ''
})

const formRules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleKey: [{ required: true, message: '请输入角色标识', trigger: 'blur' }]
}

/** 重置表单 */
function resetForm() {
  formData.id = undefined
  formData.roleName = ''
  formData.roleKey = ''
  formData.description = ''
}

/** 新增角色 */
function handleAdd() {
  resetForm()
  isEdit.value = false
  dialogVisible.value = true
}

/** 编辑角色 */
function handleEdit(row) {
  resetForm()
  isEdit.value = true
  Object.assign(formData, {
    id: row.id,
    roleName: row.roleName,
    roleKey: row.roleKey,
    description: row.description
  })
  dialogVisible.value = true
}

/** 提交表单 */
async function handleSubmit() {
  try {
    await formRef.value.validate()
    await saveRole({ ...formData })
    ElMessage.success(isEdit.value ? '编辑成功' : '新增成功')
    dialogVisible.value = false
    loadData()
  } catch (e) {
    if (e !== false) {
      console.error('保存角色失败：', e)
    }
  }
}

// ==================== 删除 ====================
async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定要删除角色「${row.roleName}」吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteRole(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('删除角色失败：', e)
    }
  }
}

// ==================== 分配菜单权限 ====================
const menuDialogVisible = ref(false)
const menuTreeRef = ref(null)
const menuTreeData = ref([])
const checkedMenuIds = ref([])
const currentRoleId = ref(null)

/**
 * 过滤菜单树，排除 id=5 的菜单（菜单管理）
 * 递归过滤子菜单
 */
function filterMenuTree(menus) {
  return menus
    .filter(menu => menu.id !== 5)
    .map(menu => ({
      ...menu,
      children: menu.children ? filterMenuTree(menu.children) : []
    }))
}

/**
 * 获取所有叶子节点ID
 * el-tree 的 setCheckedKeys 只应设置叶子节点，否则父节点会自动全选子节点
 */
function getLeafNodeIds(tree, checkedIds) {
  const leafIds = []
  function traverse(nodes) {
    nodes.forEach(node => {
      if (!node.children || node.children.length === 0) {
        if (checkedIds.includes(node.id)) {
          leafIds.push(node.id)
        }
      } else {
        traverse(node.children)
      }
    })
  }
  traverse(tree)
  return leafIds
}

/** 打开分配菜单对话框 */
async function handleAssignMenus(row) {
  currentRoleId.value = row.id
  try {
    // 并行加载菜单树和已分配菜单
    const [menuRes, menuIdRes] = await Promise.all([
      getMenuList(),
      getRoleMenuIds(row.id)
    ])
    const allMenus = menuRes.data || []
    const assignedIds = menuIdRes.data || []
    // 过滤掉菜单管理（id=5）
    menuTreeData.value = filterMenuTree(allMenus)
    // 只勾选叶子节点，防止父节点误全选
    checkedMenuIds.value = getLeafNodeIds(menuTreeData.value, assignedIds)
    menuDialogVisible.value = true
  } catch (e) {
    console.error('加载菜单数据失败：', e)
  }
}

/** 提交菜单权限分配 */
async function handleSubmitMenus() {
  try {
    const tree = menuTreeRef.value
    // 获取选中和半选中的节点ID（半选中表示父节点部分子节点被选中）
    const checkedKeys = tree.getCheckedKeys()
    const halfCheckedKeys = tree.getHalfCheckedKeys()
    const menuIds = [...checkedKeys, ...halfCheckedKeys]
    await assignMenus({ roleId: currentRoleId.value, menuIds })
    ElMessage.success('菜单权限分配成功')
    menuDialogVisible.value = false
  } catch (e) {
    console.error('分配菜单权限失败：', e)
  }
}

// ==================== 初始化 ====================
onMounted(() => {
  loadData()
})
</script>

<style scoped>
/* 角色管理容器 */
.role-container {
  padding: 16px;
}
</style>
