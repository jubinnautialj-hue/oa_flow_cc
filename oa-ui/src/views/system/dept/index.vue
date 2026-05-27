<template>
  <div class="app-container">
    <el-card>
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="部门名称">
          <el-input v-model="queryParams.deptName" placeholder="请输入" clearable />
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
      <el-table v-loading="loading" :data="deptList" row-key="id" border default-expand-all :tree-props="{ children: 'children' }">
        <el-table-column label="部门名称" prop="label" min-width="200" />
        <el-table-column label="排序" prop="orderNum" width="80" />
        <el-table-column label="负责人" prop="leader" width="120" />
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'danger'">{{ row.status === 0 ? '正常' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center">
          <template #default="{ row }">
            <el-button link type="primary" icon="Plus" @click="handleAdd(row)">新增</el-button>
            <el-button link type="primary" icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="上级部门">
          <el-tree-select v-model="form.parentId" :data="deptOptions" :props="{ label: 'label', value: 'id', children: 'children' }" check-strictly clearable />
        </el-form-item>
        <el-form-item label="部门名称" prop="deptName">
          <el-input v-model="form.deptName" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.orderNum" :min="0" />
        </el-form-item>
        <el-form-item label="负责人">
          <el-input v-model="form.leader" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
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
import { getDeptTree, getDept, addDept, updateDept, deleteDept } from '@/api/system'

const loading = ref(false)
const deptList = ref([])
const deptOptions = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const queryParams = reactive({ deptName: undefined, status: undefined })
const form = reactive({ id: undefined, parentId: 0, deptName: '', orderNum: 0, leader: '', phone: '', email: '', status: 0 })
const rules = { deptName: [{ required: true, message: '请输入部门名称', trigger: 'blur' }] }

onMounted(() => getList())

async function getList() {
  loading.value = true
  try {
    const res = await getDeptTree(queryParams)
    deptList.value = res.data
    deptOptions.value = [{ id: 0, label: '顶级部门', children: res.data }]
  } finally {
    loading.value = false
  }
}

function resetQuery() { queryParams.deptName = undefined; queryParams.status = undefined; getList() }
function handleAdd(row) { resetForm(); if (row && row.id) form.parentId = row.id; dialogTitle.value = '新增部门'; dialogVisible.value = true }
function handleEdit(row) { resetForm(); Object.assign(form, { id: row.id, parentId: row.parentId, deptName: row.label, orderNum: row.orderNum, leader: row.leader, phone: row.phone, email: row.email, status: row.status }); dialogTitle.value = '编辑部门'; dialogVisible.value = true }
function resetForm() { Object.assign(form, { id: undefined, parentId: 0, deptName: '', orderNum: 0, leader: '', phone: '', email: '', status: 0 }) }

async function submitForm() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (form.id) { await updateDept(form); ElMessage.success('修改成功') }
  else { await addDept(form); ElMessage.success('新增成功') }
  dialogVisible.value = false
  getList()
}

function handleDelete(row) {
  ElMessageBox.confirm('确定删除该部门?', '提示', { type: 'warning' }).then(async () => { await deleteDept(row.id); ElMessage.success('删除成功'); getList() })
}
</script>
