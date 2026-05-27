package com.oaflow.workflow.controller;

import com.oaflow.common.result.R;
import com.oaflow.workflow.service.WfProcessService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/workflow/process")
@RequiredArgsConstructor
public class WfProcessController {

    private final WfProcessService processService;

    @PostMapping("/start")
    public R<?> start(@RequestBody Map<String, Object> params, @RequestHeader("X-User-Id") String userId) {
        String processDefinitionId = (String) params.get("processDefinitionId");
        String businessKey = (String) params.get("businessKey");
        Map<String, Object> variables = (Map<String, Object>) params.get("variables");
        return R.ok(processService.startProcess(processDefinitionId, businessKey, variables, userId));
    }

    @GetMapping("/tasks")
    public R<?> getTasks(
            @RequestHeader("X-User-Id") String userId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return R.ok(processService.getTasksByUser(userId, pageNum, pageSize));
    }

    @PostMapping("/complete")
    public R<?> complete(@RequestBody Map<String, Object> params, @RequestHeader("X-User-Id") String userId) {
        String taskId = (String) params.get("taskId");
        Map<String, Object> variables = (Map<String, Object>) params.get("variables");
        String comment = (String) params.get("comment");
        processService.completeTask(taskId, variables, comment, userId);
        return R.ok();
    }

    @GetMapping("/history/{processInstanceId}")
    public R<?> getHistory(@PathVariable String processInstanceId) {
        return R.ok(processService.getProcessHistory(processInstanceId));
    }
}
