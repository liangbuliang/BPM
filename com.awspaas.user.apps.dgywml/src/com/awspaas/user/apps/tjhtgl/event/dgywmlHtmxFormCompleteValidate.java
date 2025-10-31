package com.awspaas.user.apps.tjhtgl.event;

import com.actionsoft.bpms.bpmn.engine.core.delegate.ProcessExecutionContext;
import com.actionsoft.bpms.bpmn.engine.listener.InterruptListener;
import com.actionsoft.bpms.bpmn.engine.listener.InterruptListenerInterface;

public class dgywmlHtmxFormCompleteValidate extends InterruptListener implements InterruptListenerInterface {
	@Override
	public String getDescription() {
		return "组织提交";
	}

	@Override
	public String getProvider() {
		return "梁雪冬";
	}

	@Override
	public String getVersion() {
		return "1.0";
	}

	@Override
	public boolean execute(ProcessExecutionContext ctx) throws Exception {
		
		  return false;
	}

}
