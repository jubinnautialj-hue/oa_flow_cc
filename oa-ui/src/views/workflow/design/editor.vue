<template>
  <div class="designer-container">
    <!-- Toolbar -->
    <div class="designer-toolbar">
      <el-button-group>
        <el-button icon="ZoomIn" @click="zoomIn">放大</el-button>
        <el-button icon="ZoomOut" @click="zoomOut">缩小</el-button>
        <el-button icon="Rank" @click="fitViewport">适应</el-button>
      </el-button-group>
      <el-button-group style="margin-left: 10px">
        <el-button icon="Back" @click="undo">撤销</el-button>
        <el-button icon="Right" @click="redo">重做</el-button>
      </el-button-group>
      <div style="flex: 1"></div>
      <el-button @click="handleViewXml">查看XML</el-button>
      <el-button @click="handleImportXml">导入XML</el-button>
      <el-button type="primary" @click="handleSave">保存</el-button>
      <el-button type="success" @click="handleNext">下一步(模拟)</el-button>
      <el-button @click="goBack">返回</el-button>
    </div>

    <div class="designer-body">
      <!-- BPMN Canvas -->
      <div class="designer-canvas" ref="canvasRef"></div>

      <!-- Right Panel: Node & Process Configuration -->
      <div class="designer-panel">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="流程配置" name="process">
            <el-form label-width="80px" size="small">
              <el-form-item label="流程ID">
                <el-input v-model="processConfig.id" @change="updateProcessId" />
              </el-form-item>
              <el-form-item label="流程名称">
                <el-input v-model="processConfig.name" @change="updateProcessName" />
              </el-form-item>
              <el-form-item label="流程描述">
                <el-input v-model="processConfig.documentation" type="textarea" :rows="3" />
              </el-form-item>
            </el-form>
          </el-tab-pane>
          <el-tab-pane label="节点配置" name="node">
            <div v-if="selectedElement">
              <el-form label-width="80px" size="small">
                <el-form-item label="节点ID">
                  <el-input :model-value="selectedElement.id" disabled />
                </el-form-item>
                <el-form-item label="节点名称">
                  <el-input v-model="nodeConfig.name" @change="updateNodeName" />
                </el-form-item>
                <el-form-item label="节点类型">
                  <el-tag>{{ getNodeType(selectedElement.type) }}</el-tag>
                </el-form-item>
                <template v-if="isUserTask">
                  <el-divider>任务配置</el-divider>
                  <el-form-item label="处理人">
                    <el-input v-model="nodeConfig.assignee" @change="updateNodeAssignee" placeholder="如: ${assignee}" />
                  </el-form-item>
                  <el-form-item label="候选人">
                    <el-input v-model="nodeConfig.candidateUsers" @change="updateNodeCandidateUsers" placeholder="逗号分隔" />
                  </el-form-item>
                  <el-form-item label="候选组">
                    <el-input v-model="nodeConfig.candidateGroups" @change="updateNodeCandidateGroups" placeholder="角色标识,逗号分隔" />
                  </el-form-item>
                  <el-form-item label="到期日">
                    <el-input v-model="nodeConfig.dueDate" placeholder="如: PT3H" />
                  </el-form-item>
                </template>
                <template v-if="isSequenceFlow">
                  <el-divider>条件配置</el-divider>
                  <el-form-item label="条件表达式">
                    <el-input v-model="nodeConfig.conditionExpression" type="textarea" :rows="2" @change="updateCondition" placeholder="如: ${approved == true}" />
                  </el-form-item>
                </template>
              </el-form>
            </div>
            <div v-else class="no-selection">
              <el-empty description="请在画布中选择节点" />
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>

    <!-- XML Dialog -->
    <el-dialog title="查看XML" v-model="xmlDialogVisible" width="800px">
      <el-input type="textarea" v-model="currentXml" :rows="20" style="font-family: monospace" />
      <template #footer>
        <el-button @click="xmlDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="applyXml">应用修改</el-button>
      </template>
    </el-dialog>

    <!-- Import XML Dialog -->
    <el-dialog title="导入XML" v-model="importXmlDialogVisible" width="700px">
      <el-input v-model="importXmlContent" type="textarea" :rows="15" placeholder="粘贴BPMN XML" style="font-family: monospace" />
      <template #footer>
        <el-button @click="importXmlDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="doImportXml">导入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, computed, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getDesign, saveDesign } from '@/api/workflow'
import BpmnModeler from 'bpmn-js/lib/Modeler'

const route = useRoute()
const router = useRouter()
const canvasRef = ref(null)
const activeTab = ref('process')
const xmlDialogVisible = ref(false)
const importXmlDialogVisible = ref(false)
const currentXml = ref('')
const importXmlContent = ref('')
const selectedElement = ref(null)

let bpmnModeler = null
const designId = ref(route.query.id)
const designData = ref(null)

const processConfig = reactive({ id: 'Process_1', name: '', documentation: '' })
const nodeConfig = reactive({ name: '', assignee: '', candidateUsers: '', candidateGroups: '', dueDate: '', conditionExpression: '' })

const isUserTask = computed(() => selectedElement.value && selectedElement.value.type === 'bpmn:UserTask')
const isSequenceFlow = computed(() => selectedElement.value && selectedElement.value.type === 'bpmn:SequenceFlow')

const defaultXml = `<?xml version="1.0" encoding="UTF-8"?>
<definitions xmlns="http://www.omg.org/spec/BPMN/20100524/MODEL"
  xmlns:bpmndi="http://www.omg.org/spec/BPMN/20100524/DI"
  xmlns:dc="http://www.omg.org/spec/DD/20100524/DC"
  xmlns:di="http://www.omg.org/spec/DD/20100524/DI"
  xmlns:flowable="http://flowable.org/bpmn"
  targetNamespace="http://flowable.org/bpmn">
  <process id="Process_1" name="新流程" isExecutable="true">
    <startEvent id="StartEvent_1" name="开始" />
  </process>
  <bpmndi:BPMNDiagram id="BPMNDiagram_1">
    <bpmndi:BPMNPlane id="BPMNPlane_1" bpmnElement="Process_1">
      <bpmndi:BPMNShape id="StartEvent_1_di" bpmnElement="StartEvent_1">
        <dc:Bounds x="180" y="160" width="36" height="36" />
        <bpmndi:BPMNLabel>
          <dc:Bounds x="187" y="203" width="22" height="14" />
        </bpmndi:BPMNLabel>
      </bpmndi:BPMNShape>
    </bpmndi:BPMNPlane>
  </bpmndi:BPMNDiagram>
</definitions>`

onMounted(async () => {
  await nextTick()
  initModeler()
  if (designId.value) {
    await loadDesign()
  }
})

onBeforeUnmount(() => {
  if (bpmnModeler) bpmnModeler.destroy()
})

function initModeler() {
  bpmnModeler = new BpmnModeler({
    container: canvasRef.value,
    additionalModules: [],
    moddleExtensions: {}
  })

  bpmnModeler.on('selection.changed', (e) => {
    const element = e.newSelection[0]
    if (element && element.type !== 'bpmn:Process') {
      selectedElement.value = element
      activeTab.value = 'node'
      loadNodeConfig(element)
    } else {
      selectedElement.value = null
    }
  })

  bpmnModeler.on('element.changed', (e) => {
    if (e.element && e.element.type === 'bpmn:Process') {
      processConfig.id = e.element.businessObject.id
      processConfig.name = e.element.businessObject.name || ''
    }
  })

  loadXml(defaultXml)
}

async function loadDesign() {
  try {
    const res = await getDesign(designId.value)
    designData.value = res.data
    if (res.data.xmlContent) {
      await loadXml(res.data.xmlContent)
    }
    processConfig.name = res.data.name || ''
  } catch (e) {
    ElMessage.error('加载流程设计失败')
  }
}

async function loadXml(xml) {
  try {
    await bpmnModeler.importXML(xml)
    fitViewport()
    const canvas = bpmnModeler.get('canvas')
    const rootElement = canvas.getRootElement()
    if (rootElement && rootElement.businessObject) {
      processConfig.id = rootElement.businessObject.id || 'Process_1'
      processConfig.name = rootElement.businessObject.name || ''
    }
  } catch (e) {
    console.error('Import XML failed:', e)
  }
}

function loadNodeConfig(element) {
  const bo = element.businessObject
  nodeConfig.name = bo.name || ''
  if (element.type === 'bpmn:UserTask') {
    nodeConfig.assignee = bo.assignee || ''
    nodeConfig.candidateUsers = bo.candidateUsers || ''
    nodeConfig.candidateGroups = bo.candidateGroups || ''
    nodeConfig.dueDate = bo.dueDate || ''
  }
  if (element.type === 'bpmn:SequenceFlow') {
    const condExpr = bo.conditionExpression
    nodeConfig.conditionExpression = condExpr ? condExpr.body : ''
  }
}

function updateNodeName() {
  if (!selectedElement.value) return
  const modeling = bpmnModeler.get('modeling')
  modeling.updateLabel(selectedElement.value, nodeConfig.name)
}

function updateNodeAssignee() {
  if (!selectedElement.value) return
  const modeling = bpmnModeler.get('modeling')
  modeling.updateProperties(selectedElement.value, { 'flowable:assignee': nodeConfig.assignee })
}

function updateNodeCandidateUsers() {
  if (!selectedElement.value) return
  const modeling = bpmnModeler.get('modeling')
  modeling.updateProperties(selectedElement.value, { 'flowable:candidateUsers': nodeConfig.candidateUsers })
}

function updateNodeCandidateGroups() {
  if (!selectedElement.value) return
  const modeling = bpmnModeler.get('modeling')
  modeling.updateProperties(selectedElement.value, { 'flowable:candidateGroups': nodeConfig.candidateGroups })
}

function updateCondition() {
  if (!selectedElement.value) return
  const modeling = bpmnModeler.get('modeling')
  const moddle = bpmnModeler.get('moddle')
  const conditionExpression = moddle.create('bpmn:FormalExpression', { body: nodeConfig.conditionExpression })
  modeling.updateProperties(selectedElement.value, { conditionExpression })
}

function updateProcessId() {
  const canvas = bpmnModeler.get('canvas')
  const modeling = bpmnModeler.get('modeling')
  const rootElement = canvas.getRootElement()
  modeling.updateProperties(rootElement, { id: processConfig.id })
}

function updateProcessName() {
  const canvas = bpmnModeler.get('canvas')
  const modeling = bpmnModeler.get('modeling')
  const rootElement = canvas.getRootElement()
  modeling.updateProperties(rootElement, { name: processConfig.name })
}

function getNodeType(type) {
  const map = {
    'bpmn:StartEvent': '开始事件',
    'bpmn:EndEvent': '结束事件',
    'bpmn:UserTask': '用户任务',
    'bpmn:ServiceTask': '服务任务',
    'bpmn:ExclusiveGateway': '排他网关',
    'bpmn:ParallelGateway': '并行网关',
    'bpmn:SequenceFlow': '顺序流'
  }
  return map[type] || type
}

function zoomIn() { bpmnModeler.get('zoomScroll').stepZoom(1) }
function zoomOut() { bpmnModeler.get('zoomScroll').stepZoom(-1) }
function fitViewport() { const canvas = bpmnModeler.get('canvas'); canvas.zoom('fit-viewport', 'auto') }
function undo() { bpmnModeler.get('commandStack').undo() }
function redo() { bpmnModeler.get('commandStack').redo() }

async function handleViewXml() {
  const { xml } = await bpmnModeler.saveXML({ format: true })
  currentXml.value = xml
  xmlDialogVisible.value = true
}

async function applyXml() {
  try {
    await loadXml(currentXml.value)
    xmlDialogVisible.value = false
    ElMessage.success('XML已应用')
  } catch (e) {
    ElMessage.error('XML格式错误')
  }
}

function handleImportXml() {
  importXmlContent.value = ''
  importXmlDialogVisible.value = true
}

async function doImportXml() {
  if (!importXmlContent.value.trim()) { ElMessage.warning('请输入XML'); return }
  try {
    await loadXml(importXmlContent.value)
    importXmlDialogVisible.value = false
    ElMessage.success('导入成功')
  } catch (e) {
    ElMessage.error('XML格式错误')
  }
}

async function handleSave() {
  const { xml } = await bpmnModeler.saveXML({ format: true })
  const data = {
    id: designId.value ? Number(designId.value) : undefined,
    name: processConfig.name || (designData.value && designData.value.name) || '未命名流程',
    xmlContent: xml,
    categoryId: designData.value ? designData.value.categoryId : undefined,
    description: designData.value ? designData.value.description : undefined
  }
  const res = await saveDesign(data)
  if (!designId.value && res.data && res.data.id) {
    designId.value = res.data.id
  }
  ElMessage.success('保存成功')
}

async function handleNext() {
  await handleSave()
  router.push({ path: '/workflow/design/simulate', query: { id: designId.value } })
}

function goBack() {
  router.push('/workflow/design')
}
</script>

<style lang="scss" scoped>
.designer-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #fff;
}

.designer-toolbar {
  display: flex;
  align-items: center;
  padding: 8px 16px;
  border-bottom: 1px solid #dcdfe6;
  background: #fafafa;
}

.designer-body {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.designer-canvas {
  flex: 1;
  height: 100%;
  overflow: hidden;
}

.designer-panel {
  width: 350px;
  border-left: 1px solid #dcdfe6;
  padding: 15px;
  overflow-y: auto;
}

.no-selection {
  padding-top: 50px;
}

:deep(.bjs-powered-by) {
  display: none;
}
</style>
