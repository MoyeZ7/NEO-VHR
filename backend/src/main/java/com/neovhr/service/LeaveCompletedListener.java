package com.neovhr.service;

import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.ExecutionListener;
import org.springframework.stereotype.Component;

@Component("leaveCompletedListener")
public class LeaveCompletedListener implements ExecutionListener {
  private final LeaveService leaveService;

  public LeaveCompletedListener(LeaveService leaveService) {
    this.leaveService = leaveService;
  }

  @Override
  public void notify(DelegateExecution execution) {
    leaveService.markApproved(Long.valueOf(execution.getProcessInstanceBusinessKey()));
  }
}
