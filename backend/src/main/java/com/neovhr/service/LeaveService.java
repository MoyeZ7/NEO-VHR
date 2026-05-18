package com.neovhr.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.neovhr.common.BusinessException;
import com.neovhr.domain.BizLeave;
import com.neovhr.dto.LeaveDtos.LeaveRequest;
import com.neovhr.dto.LeaveDtos.LeaveTaskDto;
import com.neovhr.mapper.BizLeaveMapper;
import com.neovhr.security.SecurityUtils;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.task.api.Task;
import org.flowable.engine.task.Comment;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LeaveService {
  private final BizLeaveMapper leaveMapper;
  private final ObjectProvider<RuntimeService> runtimeServiceProvider;
  private final ObjectProvider<TaskService> taskServiceProvider;
  private final ObjectProvider<HistoryService> historyServiceProvider;

  public LeaveService(BizLeaveMapper leaveMapper, ObjectProvider<RuntimeService> runtimeServiceProvider, ObjectProvider<TaskService> taskServiceProvider, ObjectProvider<HistoryService> historyServiceProvider) {
    this.leaveMapper = leaveMapper;
    this.runtimeServiceProvider = runtimeServiceProvider;
    this.taskServiceProvider = taskServiceProvider;
    this.historyServiceProvider = historyServiceProvider;
  }

  public List<BizLeave> mine() {
    Long userId = SecurityUtils.currentUser().getUserId();
    return leaveMapper.selectList(new LambdaQueryWrapper<BizLeave>().eq(BizLeave::getUserId, userId)
        .orderByDesc(BizLeave::getCreateTime));
  }

  @Transactional
  public BizLeave submit(LeaveRequest request) {
    BizLeave leave = new BizLeave();
    leave.setUserId(SecurityUtils.currentUser().getUserId());
    leave.setStartDate(request.startDate());
    leave.setEndDate(request.endDate());
    leave.setReason(request.reason());
    leave.setApprovalStatus("SUBMITTED");
    leaveMapper.insert(leave);

    RuntimeService runtimeService = runtimeServiceProvider.getIfAvailable();
    if (runtimeService != null) {
      try {
        var instance = runtimeService.startProcessInstanceByKey("neo_leave", String.valueOf(leave.getLeaveId()));
        leave.setProcessInstanceId(instance.getProcessInstanceId());
      } catch (Exception ignored) {
        leave.setProcessInstanceId("DEMO-NO-BPMN-" + leave.getLeaveId());
      }
    }
    leaveMapper.updateById(leave);
    return leave;
  }

  public void markApproved(Long leaveId) {
    BizLeave leave = leaveMapper.selectById(leaveId);
    if (leave != null) {
      leave.setApprovalStatus("APPROVED");
      leaveMapper.updateById(leave);
    }
  }

  public List<LeaveTaskDto> getTasks() {
    TaskService taskService = taskServiceProvider.getIfAvailable();
    if (taskService == null) {
      return Collections.emptyList();
    }
    String userId = String.valueOf(SecurityUtils.currentUser().getUserId());
    List<Task> tasks = taskService.createTaskQuery().taskCandidateOrAssigned(userId).list();
    if (tasks.isEmpty()) {
      return Collections.emptyList();
    }
    RuntimeService runtimeService = runtimeServiceProvider.getIfAvailable();
    return tasks.stream().map(task -> {
      String processInstanceId = task.getProcessInstanceId();
      String businessKey = runtimeService.createProcessInstanceQuery().processInstanceId(processInstanceId).singleResult().getBusinessKey();
      BizLeave leave = leaveMapper.selectById(businessKey);
      LocalDateTime createTime = LocalDateTime.ofInstant(task.getCreateTime().toInstant(), ZoneId.systemDefault());
      return new LeaveTaskDto(task.getId(), task.getName(), createTime, leave);
    }).collect(Collectors.toList());
  }

  @Transactional
  public void approveTask(String taskId, boolean approved, String comment) {
    TaskService taskService = taskServiceProvider.getIfAvailable();
    if (taskService == null) {
      throw new BusinessException(500, "Workflow engine not available");
    }
    Task task = taskService.createTaskQuery().taskId(taskId).singleResult();
    if (task == null) {
      throw new BusinessException(404, "Task not found");
    }

    if (comment != null && !comment.isEmpty()) {
      taskService.addComment(taskId, task.getProcessInstanceId(), comment);
    }
    
    Map<String, Object> variables = new HashMap<>();
    variables.put("approved", approved);
    taskService.complete(taskId, variables);
    
    if (!approved) {
      RuntimeService runtimeService = runtimeServiceProvider.getIfAvailable();
      String businessKey = runtimeService.createProcessInstanceQuery().processInstanceId(task.getProcessInstanceId()).singleResult().getBusinessKey();
      BizLeave leave = leaveMapper.selectById(businessKey);
      if (leave != null) {
        leave.setApprovalStatus("REJECTED");
        leaveMapper.updateById(leave);
      }
    }
  }

  public List<Map<String, Object>> getTaskComments(String processInstanceId) {
    HistoryService historyService = historyServiceProvider.getIfAvailable();
    TaskService taskService = taskServiceProvider.getIfAvailable();
    if (historyService == null || taskService == null || processInstanceId == null) {
      return Collections.emptyList();
    }
    List<HistoricTaskInstance> historicTasks = historyService.createHistoricTaskInstanceQuery()
        .processInstanceId(processInstanceId).orderByHistoricTaskInstanceEndTime().asc().list();

    return historicTasks.stream().map(ht -> {
      List<Comment> comments = taskService.getTaskComments(ht.getId());
      Map<String, Object> map = new HashMap<>();
      map.put("taskName", ht.getName());
      map.put("assignee", ht.getAssignee());
      map.put("endTime", ht.getEndTime() != null ? LocalDateTime.ofInstant(ht.getEndTime().toInstant(), ZoneId.systemDefault()) : null);
      map.put("comments", comments.stream().map(Comment::getFullMessage).collect(Collectors.toList()));
      return map;
    }).collect(Collectors.toList());
  }
}
