package com.awspaas.user.apps.tjhtgl.event;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.bpmn.engine.core.delegate.ProcessExecutionContext;
import com.actionsoft.bpms.bpmn.engine.listener.ExecuteListener;
import com.actionsoft.bpms.bpmn.engine.listener.ExecuteListenerInterface;
import com.actionsoft.sdk.local.SDK;

public class automaticComplete extends ExecuteListener implements ExecuteListenerInterface {
    @Override
    public String getDescription() {
        return "自动完成任务";
    }

    @Override
    public String getProvider() {
        return "梁雪冬";
    }

    @Override
    public String getVersion() {
        return "1.0";
    }

    public void execute(ProcessExecutionContext ctx) throws Exception {
    	//获取任务ID
        String taskInstId = ctx.getTaskInstance().getId();
        //获取bindId 
        String bindId = ctx.getProcessInstance().getId();
	    //获取合同信息
        BO enterpriseBo1 = SDK.getBOAPI().query("BO_EU_TJHTGLP_SPD").bindId(bindId).detail();
        String UID=enterpriseBo1.getString("SYR");
        SDK.getTaskAPI().completeTask(taskInstId, UID);
    
    }
    
    
}
