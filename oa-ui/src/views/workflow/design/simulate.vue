<template>
  <div class="simulate-container">
    <div class="simulate-toolbar">
      <el-button icon="Back" @click="goBack">返回设计</el-button>
      <el-divider direction="vertical" />
      <span class="title">流程模拟 - {{ processName }}</span>
      <div style="flex: 1"></div>
      <el-button type="primary" icon="VideoPlay" @click="startSimulation" :disabled="simulating">开始模拟</el-button>
      <el-button icon="RefreshRight" @click="resetSimulation">重置</el-button>
    </div>

    <div class="simulate-body">
      <div class="simulate-canvas" ref="canvasRef"></div>

      <div class="simulate-panel">
        <el-card header="模拟进度">
          <el-timeline>
            <el-timeline-item
              v-for="(step, index) in simulationSteps"
              :key="index"
              :type="step.active ? 'primary' : step.completed ? 'success' : 'info'"
              :hollow="!step.completed && !step.active"
              :timestamp="step.type"
            >
              {{ step.name || step.id }}
            </el-timeline-item>
          </el-timeline>
          <el-empty v-if="simulationSteps.length === 0" description="点击开始模拟查看流程" />
        </el-card>

        <el-card header="节点信息" style="margin-top: 15px" v-if="nodes.length > 0">
          <el-table :data="nodes" size="small" max-height="300">
            <el-table-column label="ID" prop="id" width="120" />
            <el-table-column label="名称" prop="name" />
            <el-table-column label="类型" prop="type" width="130" />
          </el-table>
        </el-card>

        <el-card header="流转路径" style="margin-top: 15px" v-if="flows.length > 0">
          <el-table :data="flows" size="small" max-height="200">
            <el-table-column label="来源" prop="sourceRef" width="120" />
            <el-table-column label="目标" prop="targetRef" width="120" />
            <el-table-column label="条件" prop="conditionExpression" />
          </el-table>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { simulateDesign, getDesign } from '@/api/workflow'
import BpmnViewer from 'bpmn-js/lib/NavigatedViewer'

const route = useRoute()
const router = useRouter()
const canvasRef = ref(null)
const designId = route.query.id
const processName = ref('')
const nodes = ref([])
const flows = ref([])
const simulationSteps = ref([])
const simulating = ref(false)

let bpmnViewer = null

onMounted(async () => {
  await nextTick()
  bpmnViewer = new BpmnViewer({ container: canvasRef.value })
  await loadSimulation()
})

onBeforeUnmount(() => {
  if (bpmnViewer) bpmnViewer.destroy()
})

async function loadSimulation() {
  try {
    const res = await simulateDesign(designId)
    const data = res.data
    processName.value = data.processName || '流程'
    nodes.value = data.nodes || []
    flows.value = data.flows || []

    if (data.xml) {
      await bpmnViewer.importXML(data.xml)
      const canvas = bpmnViewer.get('canvas')
      canvas.zoom('fit-viewport', 'auto')
    }
  } catch (e) {
    const designRes = await getDesign(designId)
    if (designRes.data && designRes.data.xmlContent) {
      processName.value = designRes.data.name
      await bpmnViewer.importXML(designRes.data.xmlContent)
      const canvas = bpmnViewer.get('canvas')
      canvas.zoom('fit-viewport', 'auto')
    } else {
      ElMessage.error('无法加载流程设计')
    }
  }
}

function startSimulation() {
  simulating.value = true
  simulationSteps.value = []

  const sortedNodes = [...nodes.value]
  let index = 0

  const interval = setInterval(() => {
    if (index >= sortedNodes.length) {
      clearInterval(interval)
      simulating.value = false
      simulationSteps.value.forEach(s => { s.active = false; s.completed = true })
      return
    }

    if (index > 0) {
      simulationSteps.value[index - 1].active = false
      simulationSteps.value[index - 1].completed = true
    }

    const node = sortedNodes[index]
    simulationSteps.value.push({
      id: node.id,
      name: node.name || node.id,
      type: node.type,
      active: true,
      completed: false
    })

    highlightNode(node.id)
    index++
  }, 1000)
}

function highlightNode(nodeId) {
  try {
    const canvas = bpmnViewer.get('canvas')
    canvas.addMarker(nodeId, 'highlight')
  } catch (e) {}
}

function resetSimulation() {
  simulationSteps.value = []
  simulating.value = false
  nodes.value.forEach(node => {
    try {
      const canvas = bpmnViewer.get('canvas')
      canvas.removeMarker(node.id, 'highlight')
    } catch (e) {}
  })
}

function goBack() {
  router.push({ path: '/workflow/design/editor', query: { id: designId } })
}
</script>

<style lang="scss" scoped>
.simulate-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #fff;
}

.simulate-toolbar {
  display: flex;
  align-items: center;
  padding: 8px 16px;
  border-bottom: 1px solid #dcdfe6;
  background: #fafafa;

  .title {
    font-size: 16px;
    font-weight: bold;
    margin-left: 10px;
  }
}

.simulate-body {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.simulate-canvas {
  flex: 1;
  height: 100%;
}

.simulate-panel {
  width: 380px;
  padding: 15px;
  overflow-y: auto;
  border-left: 1px solid #dcdfe6;
}

:deep(.highlight .djs-visual > :nth-child(1)) {
  stroke: #1890ff !important;
  fill: rgba(24, 144, 255, 0.15) !important;
  stroke-width: 2px !important;
}

:deep(.bjs-powered-by) {
  display: none;
}
</style>
