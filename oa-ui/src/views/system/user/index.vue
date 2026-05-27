<template>
  <div class="app-container">
    <el-row :gutter="20">
      <el-col :span="4">
        <el-card>
          <el-input v-model="deptName" placeholder="部门名称" prefix-icon="Search" clearable style="margin-bottom: 10px" />
          <el-tree :data="deptTree" :props="{ label: 'label', children: 'children' }" default-expand-all highlight-current @node-click="handleDeptClick" />
        </el-card>
      </el-col>
      <el-col :span="20">
        <el-card>
          <el-form :inline="true" :model="queryParams">
            <el-form-item label="用户名">
              <el-input v-model="queryParams.username" placeholder="请输入" clearable />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="queryParams.phone" placeholder="请输入" clearable />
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

          <el-table v-loading="loading" :data="userList" border>
            <el-table-column label="用户名" prop="username" width="120" />
            <el-table-column label="昵称" prop="nickname" width="120" />
            <el-table-column label="手机号" prop="phone" width="130" />
            <el-table-column label="邮箱" prop="email" min-width="150" />
            <el-table-column label="状态" width="80" align="center">
              <template #default="{ row }">
                <el-switch :model-value="row.status === 0" @change="handleStatusChange(row)" />
              </template>
            </el-table-column>
            <el-table-column label="创建时间" prop="createTime" width="160" />
            <el-table-column label="操作" width="200" align="center">
              <template #default="{ row }">
                <el-button link type="primary" icon="Edit" @click="handleEdit(row)">编辑</el-button>
                <el-button link type="primary" icon="Key" @click="handleResetPwd(row)">重置</el-button>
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
      </el-col>
    </el-row>

    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="form.username" :disabled="!!form.id" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="form.nickname" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20" v-if="!form.id">
          <el-col :span="12">
            <el-form-item label="密码" prop="password">
              <el-input v-model="form.password" type="password" show-password />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="手机号">
              <el-input v-model="form.phone" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱">
              <el-input v-model="form.email" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="部门">
              <el-tree-select v-model="form.deptId" :data="deptTree" :props="{ label: 'label', value: 'id' }" check-strictly clearable />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别">
              <el-select v-model="form.sex" placeholder="请选择">
                <el-option label="男" :value="0" />
                <el-option label="女" :value="1" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="角色">
              <el-select v-model="form.roleIds" multiple placeholder="请选择">
                <el-option v-for="role in roleList" :key="role.id" :label="role.roleName" :value="role.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="岗位">
              <el-select v-model="form.postIds" multiple placeholder="请选择">
                <el-option v-for="post in postList" :key="post.id" :label="post.postName" :value="post.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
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
import { listUser, addUser, updateUser, deleteUser, resetUserPwd, changeUserStatus } from '@/api/system'
import { getDeptTree, allRoles, allPosts } from '@/api/system'

const loading = ref(false)
const userList = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const deptTree = ref([])
const deptName = ref('')
const roleList = ref([])
const postList = ref([])
const formRef = ref(null)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  username: undefined,
  phone: undefined,
  status: undefined,
  deptId: undefined
})

const form = reactive({
  id: undefined,
  username: '',
  password: '',
  nickname: '',
  phone: '',
  email: '',
  sex: 0,
  status: 0,
  deptId: undefined,
  roleIds: [],
  postIds: []
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

onMounted(() => {
  getList()
  loadDeptTree()
  loadRoles()
  loadPosts()
})

async function getList() {
  loading.value = true
  try {
    const res = await listUser(queryParams)
    userList.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

async function loadDeptTree() {
  const res = await getDeptTree()
  deptTree.value = res.data
}

async function loadRoles() {
  const res = await allRoles()
  roleList.value = res.data
}

async function loadPosts() {
  const res = await allPosts()
  postList.value = res.data
}

function handleQuery() {
  queryParams.pageNum = 1
  getList()
}

function resetQuery() {
  queryParams.username = undefined
  queryParams.phone = undefined
  queryParams.status = undefined
  queryParams.deptId = undefined
  handleQuery()
}

function handleDeptClick(data) {
  queryParams.deptId = data.id
  handleQuery()
}

function handleAdd() {
  resetForm()
  dialogTitle.value = '新增用户'
  dialogVisible.value = true
}

function handleEdit(row) {
  resetForm()
  Object.assign(form, row)
  dialogTitle.value = '编辑用户'
  dialogVisible.value = true
}

function resetForm() {
  form.id = undefined
  form.username = ''
  form.password = ''
  form.nickname = ''
  form.phone = ''
  form.email = ''
  form.sex = 0
  form.status = 0
  form.deptId = undefined
  form.roleIds = []
  form.postIds = []
}

async function submitForm() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (form.id) {
    await updateUser(form)
    ElMessage.success('修改成功')
  } else {
    await addUser(form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  getList()
}

function handleDelete(row) {
  ElMessageBox.confirm('确定删除该用户?', '提示', { type: 'warning' }).then(async () => {
    await deleteUser(row.id)
    ElMessage.success('删除成功')
    getList()
  })
}

function handleResetPwd(row) {
  ElMessageBox.prompt('请输入新密码', '重置密码', { inputPattern: /.{5,}/, inputErrorMessage: '密码不能少于5位' })
    .then(async ({ value }) => {
      await resetUserPwd({ userId: row.id, password: value })
      ElMessage.success('重置成功')
    })
}

function handleStatusChange(row) {
  const newStatus = row.status === 0 ? 1 : 0
  changeUserStatus({ userId: row.id, status: newStatus }).then(() => {
    ElMessage.success('修改成功')
    getList()
  })
}
</script>
