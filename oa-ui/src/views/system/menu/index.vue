<template>
  <div class="app-container">
    <el-card>
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="菜单名称">
          <el-input v-model="queryParams.menuName" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable>
            <el-option label="正常" :value="0" />
            <el-option label="停用" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="getList">搜索</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <el-row :gutter="10" style="margin-bottom: 15px">
        <el-col :span="1.5">
          <el-button type="primary" icon="Plus" @click="handleAdd">新增</el-button>
        </el-col>
      </el-row>

      <el-table v-loading="loading" :data="menuList" row-key="id" border :tree-props="{ children: 'children' }">
        <el-table-column label="菜单名称" prop="menuName" min-width="150" />
        <el-table-column label="图标" width="80" align="center">
          <template #default="{ row }">
            <el-icon v-if="row.icon"><component :is="row.icon" /></el-icon>
          </template>
        </el-table-column>
        <el-table-column label="排序" prop="orderNum" width="80" />
        <el-table-column label="权限标识" prop="perms" min-width="150" />
        <el-table-column label="类型" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.menuType === 0">目录</el-tag>
            <el-tag v-else-if="row.menuType === 1" type="success">菜单</el-tag>
            <el-tag v-else type="info">按钮</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'danger'">{{ row.status === 0 ? '正常' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center">
          <template #default="{ row }">
            <el-button link type="primary" icon="Plus" @click="handleAdd(row)" v-if="row.menuType !== 2">新增</el-button>
            <el-button link type="primary" icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="上级菜单">
          <el-tree-select v-model="form.parentId" :data="menuOptions" :props="{ label: 'menuName', value: 'id', children: 'children' }" check-strictly clearable placeholder="选择上级菜单" />
        </el-form-item>
        <el-form-item label="菜单类型" prop="menuType">
          <el-radio-group v-model="form.menuType">
            <el-radio :value="0">目录</el-radio>
            <el-radio :value="1">菜单</el-radio>
            <el-radio :value="2">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="form.menuName" />
        </el-form-item>
        <el-form-item label="路由地址" v-if="form.menuType !== 2">
          <el-input v-model="form.path" />
        </el-form-item>
        <el-form-item label="组件路径" v-if="form.menuType === 1">
          <el-input v-model="form.component" />
        </el-form-item>
        <el-form-item label="权限标识" v-if="form.menuType === 2 || form.menuType === 1">
          <el-input v-model="form.perms" />
        </el-form-item>
        <el-form-item label="图标" v-if="form.menuType !== 2">
          <el-input v-model="form.icon" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.orderNum" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="0">正常</el-radio>
            <el-radio :value="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listMenu, addMenu, updateMenu, deleteMenu } from '@/api/system'

const loading = ref(false)
const menuList = ref([])
const menuOptions = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)

const queryParams = reactive({ menuName: undefined, status: undefined })
const form = reactive({ id: undefined, parentId: 0, menuType: 1, menuName: '', path: '', component: '', perms: '', icon: '', orderNum: 0, visible: 0, status: 0 })
const rules = { menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }] }

onMounted(() => getList())

async function getList() {
  loading.value = true
  try {
    const res = await listMenu(queryParams)
    menuList.value = buildTree(res.data)
    menuOptions.value = [{ id: 0, menuName: '主目录', children: menuList.value }]
  } finally {
    loading.value = false
  }
}

function buildTree(data) {
  const map = {}
  const roots = []
  data.forEach(item => { map[item.id] = { ...item, children: [] } })
  data.forEach(item => {
    if (map[item.parentId]) {
      map[item.parentId].children.push(map[item.id])
    } else {
      roots.push(map[item.id])
    }
  })
  return roots
}

function resetQuery() { queryParams.menuName = undefined; queryParams.status = undefined; getList() }

function handleAdd(row) {
  resetForm()
  if (row && row.id) form.parentId = row.id
  dialogTitle.value = '新增菜单'
  dialogVisible.value = true
}

function handleEdit(row) {
  resetForm()
  Object.assign(form, row)
  dialogTitle.value = '编辑菜单'
  dialogVisible.value = true
}

function resetForm() { Object.assign(form, { id: undefined, parentId: 0, menuType: 1, menuName: '', path: '', component: '', perms: '', icon: '', orderNum: 0, visible: 0, status: 0 }) }

async function submitForm() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (form.id) {
    await updateMenu(form)
    ElMessage.success('修改成功')
  } else {
    await addMenu(form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  getList()
}

function handleDelete(row) {
  ElMessageBox.confirm('确定删除该菜单?', '提示', { type: 'warning' }).then(async () => {
    await deleteMenu(row.id)
    ElMessage.success('删除成功')
    getList()
  })
}
</script>
