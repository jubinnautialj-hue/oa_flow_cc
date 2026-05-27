<template>
  <div class="app-container">
    <el-card>
      <el-table v-loading="loading" :data="taskList" border>
        <el-table-column label="任务名称" prop="taskName" />
        <el-table-column label="流程实例ID" prop="processInstanceId" />
        <el-table-column label="创建时间" prop="createTime" width="160" />
        <el-table-column label="操作" width="200" align="center">
          <template #default="{ row }">
            <el-button link type="primary" icon="Check" @click="handleComplete(row)">办理</el-button>
            <el-button link type="primary" icon="View" @click="handleHistory(row)">流转记录</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :total="total"
        layout="total, prev, pager, next"
        style="margin-top: 15px; justify-content: flex-end"
        @current-change="getList"
      />
    </el-card>

    <el-dialog title="办理任务" v-model="completeDialogVisible" width="500px">
      <el-form label-width="80px">
        <el-form-item label="审批意见">
          <el-input v-model="completeForm.comment" type="textarea" :rows="3" placeholder="请输入审批意见" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="completeDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="submitComplete('reject')">驳回</el-button>
        <el-button type="primary" @click="submitComplete('approve')">通过</el-button>
      </template>
    </el-dialog>

    <el-dialog title="流转记录" v-model="historyDialogVisible" width="700px">
      <el-timeline>
        <el-timeline-item v-for="(item, index) in historyList" :key="index" :timestamp="item.startTime" placement="top">
          <el-card>
            <h4>{{ item.activityName || item.activityId }}</h4>
            <p>类型: {{ item.activityType }} | 处理人: {{ item.assignee || '-' }}</p>
            <p v-if="item.endTime">耗时: {{ item.durationInMillis }}ms</p>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyTasks, completeTask, getProcessHistory } from '@/api/workflow'

const loading = ref(false)
const taskList = ref([])
const total = ref(0)
const completeDialogVisible = ref(false)
const historyDialogVisible = ref(false)
const historyList = ref([])
const queryParams = reactive({ pageNum: 1, pageSize: 10 })
const completeForm = reactive({ taskId: '', comment: '' })

onMounted(() => getList())

async function getList() {
  loading.value = true
  try {
    const res = await getMyTasks(queryParams)
    taskList.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function handleComplete(row) {
  completeForm.taskId = row.taskId
  completeForm.comment = ''
  completeDialogVisible.value = true
}

async function submitComplete(action) {
  await completeTask({
    taskId: completeForm.taskId,
    comment: completeForm.comment,
    variables: { approved: action === 'approve' }
  })
  ElMessage.success('办理成功')
  completeDialogVisible.value = false
  getList()
}

async function handleHistory(row) {
  const res = await getProcessHistory(row.processInstanceId)
  historyList.value = res.data.activities || []
  historyDialogVisible.value = true
}
</script>
