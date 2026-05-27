<template>
  <div class="app-container">
    <el-card>
      <!-- Top action bar with new and category filter -->
      <el-row :gutter="10" style="margin-bottom: 15px">
        <el-col :span="1.5">
          <el-button type="primary" icon="Plus" @click="handleAdd">新增</el-button>
        </el-col>
        <el-col :span="1.5">
          <el-button type="success" icon="FolderAdd" @click="showCategoryDialog = true">修改分类</el-button>
        </el-col>
        <el-col :span="12">
          <el-radio-group v-model="queryParams.categoryId" @change="handleQuery" style="margin-left: 20px">
            <el-radio-button :value="undefined">全部</el-radio-button>
            <el-radio-button v-for="cat in categoryList" :key="cat.id" :value="String(cat.id)">{{ cat.categoryName }}</el-radio-button>
          </el-radio-group>
        </el-col>
      </el-row>

      <el-table v-loading="loading" :data="designList" border>
        <el-table-column label="流程名称" prop="name" min-width="150" />
        <el-table-column label="分类" width="120">
          <template #default="{ row }">
            {{ getCategoryName(row.categoryId) }}
          </template>
        </el-table-column>
        <el-table-column label="版本" prop="version" width="80" align="center">
          <template #default="{ row }">
            <el-tag>V{{ row.version }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '已部署' : '未部署' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="描述" prop="description" min-width="150" show-overflow-tooltip />
        <el-table-column label="创建时间" prop="createTime" width="160" />
        <el-table-column label="操作" width="320" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" icon="EditPen" @click="handleDesign(row)">设计</el-button>
            <el-button link type="success" icon="Upload" @click="handleDeploy(row)">部署</el-button>
            <el-button link type="warning" icon="Lock" @click="handlePermission(row)">权限</el-button>
            <el-dropdown style="margin-left: 12px" @command="(cmd) => handleMore(cmd, row)">
              <el-button link type="primary">
                更多操作<el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="simulate" icon="VideoPlay">流程模拟</el-dropdown-item>
                  <el-dropdown-item command="viewXml" icon="Document">查看XML</el-dropdown-item>
                  <el-dropdown-item command="importXml" icon="Upload">导入XML</el-dropdown-item>
                  <el-dropdown-item command="delete" icon="Delete">删除</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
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

    <!-- Add/Edit Dialog -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="流程名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.categoryId" placeholder="请选择分类" clearable>
            <el-option v-for="cat in categoryList" :key="cat.id" :label="cat.categoryName" :value="String(cat.id)" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- Permission Dialog -->
    <el-dialog title="流程权限配置" v-model="permDialogVisible" width="600px">
      <el-form label-width="80px">
        <el-form-item label="授权角色">
          <el-select v-model="permForm.roleIds" multiple placeholder="选择角色" style="width: 100%">
            <el-option v-for="role in roleList" :key="role.id" :label="role.roleName" :value="role.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="permDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPermission">确定</el-button>
      </template>
    </el-dialog>

    <!-- Category Management Dialog -->
    <el-dialog title="流程分类管理" v-model="showCategoryDialog" width="500px">
      <el-table :data="categoryList" border size="small">
        <el-table-column label="分类名称" prop="categoryName" />
        <el-table-column label="编码" prop="categoryCode" />
        <el-table-column label="操作" width="120" align="center">
          <template #default="{ row }">
            <el-button link type="danger" size="small" @click="handleDeleteCategory(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-divider />
      <el-form :inline="true" :model="categoryForm">
        <el-form-item>
          <el-input v-model="categoryForm.categoryName" placeholder="分类名称" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="categoryForm.categoryCode" placeholder="编码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleAddCategory">添加</el-button>
        </el-form-item>
      </el-form>
    </el-dialog>

    <!-- XML Viewer Dialog -->
    <el-dialog title="查看XML" v-model="xmlDialogVisible" width="800px">
      <el-input type="textarea" :model-value="xmlContent" :rows="20" readonly style="font-family: monospace" />
      <template #footer>
        <el-button @click="xmlDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="copyXml">复制</el-button>
      </template>
    </el-dialog>

    <!-- Import XML Dialog -->
    <el-dialog title="导入XML" v-model="importDialogVisible" width="700px">
      <el-form :model="importForm" label-width="80px">
        <el-form-item label="流程名称">
          <el-input v-model="importForm.name" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="importForm.categoryId" placeholder="选择分类" clearable>
            <el-option v-for="cat in categoryList" :key="cat.id" :label="cat.categoryName" :value="String(cat.id)" />
          </el-select>
        </el-form-item>
        <el-form-item label="XML内容">
          <el-input v-model="importForm.xmlContent" type="textarea" :rows="12" placeholder="粘贴BPMN XML内容" style="font-family: monospace" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="importDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitImport">确定导入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listDesign, saveDesign, deployDesign, deleteDesign, getDesignXml, importXml, savePermission, getPermission, listCategory, addCategory, deleteCategory } from '@/api/workflow'
import { allRoles } from '@/api/system'

const router = useRouter()
const loading = ref(false)
const designList = ref([])
const total = ref(0)
const categoryList = ref([])
const roleList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const permDialogVisible = ref(false)
const showCategoryDialog = ref(false)
const xmlDialogVisible = ref(false)
const importDialogVisible = ref(false)
const xmlContent = ref('')
const formRef = ref(null)

const queryParams = reactive({ pageNum: 1, pageSize: 10, name: undefined, categoryId: undefined, status: undefined })
const form = reactive({ id: undefined, name: '', categoryId: '', description: '' })
const rules = { name: [{ required: true, message: '请输入流程名称', trigger: 'blur' }] }
const permForm = reactive({ designId: null, roleIds: [] })
const categoryForm = reactive({ categoryName: '', categoryCode: '' })
const importForm = reactive({ name: '', categoryId: '', xmlContent: '' })

onMounted(() => {
  getList()
  loadCategories()
  loadRoles()
})

async function getList() {
  loading.value = true
  try {
    const res = await listDesign(queryParams)
    designList.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

async function loadCategories() {
  const res = await listCategory()
  categoryList.value = res.data
}

async function loadRoles() {
  const res = await allRoles()
  roleList.value = res.data
}

function getCategoryName(categoryId) {
  const cat = categoryList.value.find(c => String(c.id) === String(categoryId))
  return cat ? cat.categoryName : '-'
}

function handleQuery() { queryParams.pageNum = 1; getList() }

function handleAdd() {
  form.id = undefined; form.name = ''; form.categoryId = ''; form.description = ''
  dialogTitle.value = '新增流程设计'
  dialogVisible.value = true
}

async function submitForm() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  await saveDesign(form)
  ElMessage.success('保存成功')
  dialogVisible.value = false
  getList()
}

function handleDesign(row) {
  router.push({ path: '/workflow/design/editor', query: { id: row.id } })
}

async function handleDeploy(row) {
  await ElMessageBox.confirm('确定部署该流程?', '提示', { type: 'warning' })
  await deployDesign(row.id)
  ElMessage.success('部署成功')
  getList()
}

async function handlePermission(row) {
  permForm.designId = row.id
  permForm.roleIds = []
  const res = await getPermission(row.id)
  permForm.roleIds = (res.data || []).filter(p => p.roleId).map(p => p.roleId)
  permDialogVisible.value = true
}

async function submitPermission() {
  const permissions = permForm.roleIds.map(roleId => ({ roleId }))
  await savePermission({ designId: permForm.designId, permissions })
  ElMessage.success('权限配置成功')
  permDialogVisible.value = false
}

function handleMore(command, row) {
  switch (command) {
    case 'simulate': router.push({ path: '/workflow/design/simulate', query: { id: row.id } }); break
    case 'viewXml': handleViewXml(row); break
    case 'importXml': importForm.name = ''; importForm.categoryId = ''; importForm.xmlContent = ''; importDialogVisible.value = true; break
    case 'delete': handleDelete(row); break
  }
}

async function handleViewXml(row) {
  const res = await getDesignXml(row.id)
  xmlContent.value = res.data || '暂无XML内容'
  xmlDialogVisible.value = true
}

function copyXml() {
  navigator.clipboard.writeText(xmlContent.value)
  ElMessage.success('已复制到剪贴板')
}

async function submitImport() {
  if (!importForm.name || !importForm.xmlContent) {
    ElMessage.warning('请填写流程名称和XML内容')
    return
  }
  await importXml(importForm)
  ElMessage.success('导入成功')
  importDialogVisible.value = false
  getList()
}

function handleDelete(row) {
  ElMessageBox.confirm('确定删除该流程设计?', '提示', { type: 'warning' }).then(async () => {
    await deleteDesign(row.id)
    ElMessage.success('删除成功')
    getList()
  })
}

async function handleAddCategory() {
  if (!categoryForm.categoryName) { ElMessage.warning('请输入分类名称'); return }
  await addCategory(categoryForm)
  ElMessage.success('添加成功')
  categoryForm.categoryName = ''
  categoryForm.categoryCode = ''
  loadCategories()
}

async function handleDeleteCategory(row) {
  await ElMessageBox.confirm('确定删除该分类?', '提示', { type: 'warning' })
  await deleteCategory(row.id)
  ElMessage.success('删除成功')
  loadCategories()
}
</script>
