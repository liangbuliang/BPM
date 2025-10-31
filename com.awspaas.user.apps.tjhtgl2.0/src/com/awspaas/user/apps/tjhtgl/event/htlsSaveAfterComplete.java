package com.awspaas.user.apps.tjhtgl.event;

import java.util.List;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.bpmn.engine.core.delegate.ProcessExecutionContext;
import com.actionsoft.bpms.bpmn.engine.listener.ExecuteListener;
import com.actionsoft.bpms.bpmn.engine.listener.ExecuteListenerInterface;
import com.actionsoft.bpms.commons.database.RowMap;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.sdk.local.SDK;

public class htlsSaveAfterComplete extends ExecuteListener implements ExecuteListenerInterface {
    @Override
    public String getDescription() {
        return "保存后替换流程部门id";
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
    	//获取bindId 
        String bindId = ctx.getProcessInstance().getId();
        String TaskId = ctx.getTaskInstance().getId();

		    //获取合同信息
        BO enterpriseBo1 = SDK.getBOAPI().query("BO_EU_TJHTGLP_SPD").bindId(bindId).detail();
		   //单据编号
        if(enterpriseBo1!=null){
        String BMPATH=enterpriseBo1.getString("BMPATH");
        
        if(!BMPATH.isEmpty()){
        	DBSql.update("update  WFC_PROCESS  SET CREATEUSERDEPTID='"+BMPATH+"'  WHERE ID='"+bindId+"' ");
         }
        }
        
    
    }
    
    
}
