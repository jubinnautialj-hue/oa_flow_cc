package com.oaflow.workflow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oaflow.common.exception.BusinessException;
import com.oaflow.workflow.domain.entity.WfDesign;
import com.oaflow.workflow.mapper.WfDesignMapper;
import com.oaflow.workflow.service.WfDesignService;
import lombok.RequiredArgsConstructor;
import org.flowable.bpmn.model.BpmnModel;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.bpmn.model.Process;
import org.flowable.bpmn.model.SequenceFlow;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.ProcessDefinition;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
@RequiredArgsConstructor
public class WfDesignServiceImpl extends ServiceImpl<WfDesignMapper, WfDesign> implements WfDesignService {

    private final RepositoryService repositoryService;

    @Override
    public Page<WfDesign> pageList(Integer pageNum, Integer pageSize, String name, String categoryId, Integer status) {
        LambdaQueryWrapper<WfDesign> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null, WfDesign::getName, name)
               .eq(categoryId != null, WfDesign::getCategoryId, categoryId)
               .eq(status != null, WfDesign::getStatus, status)
               .orderByDesc(WfDesign::getCreateTime);
        return page(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    @Transactional
    public boolean saveDesign(WfDesign design) {
        if (design.getId() != null) {
            WfDesign existing = getById(design.getId());
            if (existing != null) {
                design.setVersion(existing.getVersion() + 1);
            }
            updateById(design);
        } else {
            design.setVersion(1);
            design.setStatus(0);
            save(design);
        }
        return true;
    }

    @Override
    @Transactional
    public boolean deploy(Long id) {
        WfDesign design = getById(id);
        if (design == null) {
            throw new BusinessException("流程设计不存在");
        }
        if (design.getXmlContent() == null || design.getXmlContent().isEmpty()) {
            throw new BusinessException("流程XML内容为空，请先设计流程");
        }

        String resourceName = design.getName() + ".bpmn20.xml";
        Deployment deployment = repositoryService.createDeployment()
                .name(design.getName())
                .category(design.getCategoryId())
                .addBytes(resourceName, design.getXmlContent().getBytes(StandardCharsets.UTF_8))
                .deploy();

        ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
                .deploymentId(deployment.getId())
                .singleResult();

        design.setDeploymentId(deployment.getId());
        design.setProcessDefinitionId(processDefinition.getId());
        design.setStatus(1);
        updateById(design);
        return true;
    }

    @Override
    public Map<String, Object> simulate(Long id) {
        WfDesign design = getById(id);
        if (design == null) {
            throw new BusinessException("流程设计不存在");
        }
        if (design.getProcessDefinitionId() == null) {
            if (design.getXmlContent() == null || design.getXmlContent().isEmpty()) {
                throw new BusinessException("流程XML内容为空");
            }
            Map<String, Object> result = new HashMap<>();
            result.put("xml", design.getXmlContent());
            result.put("nodes", Collections.emptyList());
            result.put("message", "流程尚未部署，仅显示设计内容");
            return result;
        }

        BpmnModel bpmnModel = repositoryService.getBpmnModel(design.getProcessDefinitionId());
        Process process = bpmnModel.getMainProcess();
        Collection<FlowElement> elements = process.getFlowElements();

        List<Map<String, Object>> nodes = new ArrayList<>();
        List<Map<String, Object>> flows = new ArrayList<>();

        for (FlowElement element : elements) {
            if (element instanceof SequenceFlow sf) {
                Map<String, Object> flow = new HashMap<>();
                flow.put("id", sf.getId());
                flow.put("name", sf.getName());
                flow.put("sourceRef", sf.getSourceRef());
                flow.put("targetRef", sf.getTargetRef());
                flow.put("conditionExpression", sf.getConditionExpression());
                flows.add(flow);
            } else {
                Map<String, Object> node = new HashMap<>();
                node.put("id", element.getId());
                node.put("name", element.getName());
                node.put("type", element.getClass().getSimpleName());
                nodes.add(node);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("xml", design.getXmlContent());
        result.put("nodes", nodes);
        result.put("flows", flows);
        result.put("processName", process.getName());
        return result;
    }

    @Override
    public String getXml(Long id) {
        WfDesign design = getById(id);
        if (design == null) {
            throw new BusinessException("流程设计不存在");
        }
        return design.getXmlContent();
    }
}
