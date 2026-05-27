<template>
  <div class="app-container">
    <el-card>
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="角色名称">
          <el-input v-model="queryParams.roleName" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="权限标识">
          <el-input v-model="queryParams.roleKey" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable>
            <el-option label="正常" :value="0" />
            <el-option label="停用" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <el-row :gutter="10" style="margin-bottom: 15px">
        <el-col :span="1.5">
          <el-button type="primary" icon="Plus" @click="handleAdd">新增</el-button>
        </el-col>
      </el-row>

      <el-table v-loading="loading" :data="roleList" border>
        <el-table-column label="角色名称" prop="roleName" />
        <el-table-column label="权限标识" prop="roleKey" />
        <el-table-column label="排序" prop="roleSort" width="80" />
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'danger'">{{ row.status === 0 ? '正常' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" prop="createTime" width="160" />
        <el-table-column label="操作" width="200" align="center">
          <template #default="{ row }">
            <el-button link type="primary" icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        style="margin-top: 15px; justify-content: flex-end"
        @size-change="getList"
        @current-change="getList"
      />
    </el-card>

    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" />
        </el-form-item>
        <el-form-item label="权限标识" prop="roleKey">
          <el-input v-model="form.roleKey" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.roleSort" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="0">正常</el-radio>
            <el-radio :value="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="菜单权限">
          <el-tree ref="menuTreeRef" :data="menuTree" show-checkbox node-key="id" :props="{ label: 'label', children: 'children' }" default-expand-all />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" />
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
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listRole, addRole, updateRole, deleteRole, getRoleMenuIds, getMenuTree } from '@/api/system'

const loading = ref(false)
const roleList = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const menuTree = ref([])
const menuTreeRef = ref(null)
const formRef = ref(null)

const queryParams = reactive({ pageNum: 1, pageSize: 10, roleName: undefined, roleKey: undefined, status: undefined })
const form = reactive({ id: undefined, roleName: '', roleKey: '', roleSort: 0, status: 0, remark: '', menuIds: [] })
const rules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleKey: [{ required: true, message: '请输入权限标识', trigger: 'blur' }]
}

onMounted(() => {
  getList()
  loadMenuTree()
})

async function getList() {
  loading.value = true
  try {
    const res = await listRole(queryParams)
    roleList.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

async function loadMenuTree() {
  const res = await getMenuTree()
  menuTree.value = res.data
}

function handleQuery() { queryParams.pageNum = 1; getList() }
function resetQuery() { queryParams.roleName = undefined; queryParams.roleKey = undefined; queryParams.status = undefined; handleQuery() }

function handleAdd() {
  resetForm()
  dialogTitle.value = '新增角色'
  dialogVisible.value = true
  nextTick(() => { menuTreeRef.value?.setCheckedKeys([]) })
}

async function handleEdit(row) {
  resetForm()
  Object.assign(form, row)
  dialogTitle.value = '编辑角色'
  dialogVisible.value = true
  const res = await getRoleMenuIds(row.id)
  nextTick(() => { menuTreeRef.value?.setCheckedKeys(res.data) })
}

function resetForm() { form.id = undefined; form.roleName = ''; form.roleKey = ''; form.roleSort = 0; form.status = 0; form.remark = '' }

async function submitForm() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  form.menuIds = menuTreeRef.value.getCheckedKeys().concat(menuTreeRef.value.getHalfCheckedKeys())
  if (form.id) {
    await updateRole(form)
    ElMessage.success('修改成功')
  } else {
    await addRole(form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  getList()
}

function handleDelete(row) {
  ElMessageBox.confirm('确定删除该角色?', '提示', { type: 'warning' }).then(async () => {
    await deleteRole(row.id)
    ElMessage.success('删除成功')
    getList()
  })
}
</script>
