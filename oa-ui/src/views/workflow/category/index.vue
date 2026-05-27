<template>
  <div class="app-container">
    <el-card>
      <el-row :gutter="10" style="margin-bottom: 15px">
        <el-col :span="1.5">
          <el-button type="primary" icon="Plus" @click="handleAdd">新增</el-button>
        </el-col>
      </el-row>
      <el-table v-loading="loading" :data="categoryList" border>
        <el-table-column label="分类名称" prop="categoryName" />
        <el-table-column label="分类编码" prop="categoryCode" />
        <el-table-column label="排序" prop="orderNum" width="80" />
        <el-table-column label="备注" prop="remark" />
        <el-table-column label="操作" width="200" align="center">
          <template #default="{ row }">
            <el-button link type="primary" icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="form.categoryName" />
        </el-form-item>
        <el-form-item label="分类编码" prop="categoryCode">
          <el-input v-model="form.categoryCode" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.orderNum" :min="0" />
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listCategory, addCategory, updateCategory, deleteCategory } from '@/api/workflow'

const loading = ref(false)
const categoryList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const form = reactive({ id: undefined, categoryName: '', categoryCode: '', orderNum: 0, remark: '' })
const rules = {
  categoryName: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
  categoryCode: [{ required: true, message: '请输入分类编码', trigger: 'blur' }]
}

onMounted(() => getList())

async function getList() {
  loading.value = true
  try { const res = await listCategory(); categoryList.value = res.data } finally { loading.value = false }
}

function handleAdd() { Object.assign(form, { id: undefined, categoryName: '', categoryCode: '', orderNum: 0, remark: '' }); dialogTitle.value = '新增分类'; dialogVisible.value = true }
function handleEdit(row) { Object.assign(form, row); dialogTitle.value = '编辑分类'; dialogVisible.value = true }

async function submitForm() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (form.id) { await updateCategory(form); ElMessage.success('修改成功') }
  else { await addCategory(form); ElMessage.success('新增成功') }
  dialogVisible.value = false
  getList()
}

function handleDelete(row) {
  ElMessageBox.confirm('确定删除?', '提示', { type: 'warning' }).then(async () => { await deleteCategory(row.id); ElMessage.success('删除成功'); getList() })
}
</script>
