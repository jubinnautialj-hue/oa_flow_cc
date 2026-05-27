package com.oaflow.workflow.service;

import java.util.Map;

public interface WfProcessService {
    Map<String, Object> startProcess(String processDefinitionId, String businessKey, Map<String, Object> variables, String userId);
    Map<String, Object> getTasksByUser(String userId, Integer pageNum, Integer pageSize);
    void completeTask(String taskId, Map<String, Object> variables, String comment, String userId);
    Map<String, Object> getProcessHistory(String processInstanceId);
}
