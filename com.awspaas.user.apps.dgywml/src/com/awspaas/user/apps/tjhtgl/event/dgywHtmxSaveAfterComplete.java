package com.awspaas.user.apps.tjhtgl.event;

import java.util.List;

import com.actionsoft.bpms.bpmn.engine.core.delegate.ProcessExecutionContext;
import com.actionsoft.bpms.bpmn.engine.listener.ExecuteListener;
import com.actionsoft.bpms.bpmn.engine.listener.ExecuteListenerInterface;
import com.actionsoft.bpms.commons.database.RowMap;
import com.actionsoft.bpms.util.DBSql;

public class dgywHtmxSaveAfterComplete extends ExecuteListener implements ExecuteListenerInterface {
    @Override
    public String getDescription() {
        return "保存后更新业务编码";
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
   

        String  YWBH =DBSql.getString("select YWBH  from  BO_EU_HTFKYBX where  YBINDID='"+bindId+"'");
  	    
 	   String dictSql = "SELECT * FROM BO_EU_HTMX_Z where bindid='"+bindId+"'";
       
 	   System.err.println("dgywHtmxSaveAfterComplete_dictSql:"+dictSql);
        List<RowMap> dictRowMaps = DBSql.getMaps(dictSql);
 		 if  (dictRowMaps != null && dictRowMaps.size() > 0) {
 			 for (RowMap enterpriseBo : dictRowMaps) {
 				 String HTBINDID=enterpriseBo.getString("HTBINDID");
 				 
 		        DBSql.update("UPDATE BO_EU_TJHTGLP_SPD   SET YWBH = '"+YWBH+"'     WHERE  BINDID = '"+HTBINDID+"'");
 		        DBSql.update("UPDATE BO_TJ_HTSQJL  SET YWBH = '"+YWBH+"'      WHERE BINDID = '"+HTBINDID+"'");
 		        
 			 }
 		}
    }
        
    
    
    
}
