package com.tojoy.apps.fygl1.event;

import java.util.List;

import com.actionsoft.bpms.bpmn.engine.core.delegate.ProcessExecutionContext;
import com.actionsoft.bpms.bpmn.engine.listener.ExecuteListener;
import com.actionsoft.bpms.commons.database.RowMap;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.exception.BPMNError;

public class htjcFormAfterSave extends ExecuteListener {
   
	   public void execute(ProcessExecutionContext pec) throws Exception {
		   
		   String tbName="BO_TJ_TJFRDW_DA";
	        //流程实例id
		   String dictSql = "SELECT   COUNT(*) as count FROM "+tbName+" GROUP BY HSDW_SHORT_CD, HSDW_SHORT_NM,HSDW_NM HAVING COUNT(*) > 1";
	        
		   System.err.println("job.pdrypushData_dictSql:"+dictSql);
	        List<RowMap> dictRowMaps = DBSql.getMaps(dictSql);
			 if  (dictRowMaps != null && dictRowMaps.size() > 0) {
				 for (RowMap dictRowMap : dictRowMaps) {
				 throw new BPMNError("jbrNode02", "统一授信代码："+dictRowMap.getString("UNIFIED_CD")+"  单位名称："+dictRowMap.getString("HSDW_NM")+
				 		"数据重复请检查数据！");
				 }
			 }

	      
	    }

	    @Override
	    public String getDescription() {
	        return "数据重复校验提醒";
	    }

	    @Override
	    public String getVersion() {
	        return "1.0";
	    }

	    @Override
	    public String getProvider() {
	        return "梁雪冬";
	    }
	    
	    
	    
		
}
