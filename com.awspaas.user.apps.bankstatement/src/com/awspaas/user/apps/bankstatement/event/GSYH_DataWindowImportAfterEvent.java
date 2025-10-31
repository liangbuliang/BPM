package com.awspaas.user.apps.bankstatement.event;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.bpmn.engine.model.run.delegate.ProcessInstance;
import com.actionsoft.bpms.bpmn.engine.model.run.delegate.TaskInstance;
import com.actionsoft.bpms.commons.database.RowMap;
import com.actionsoft.bpms.dw.exec.event.ideimport.DataWindowAfterImport;
import com.actionsoft.bpms.dw.exec.imp.model.ImportModel;
import com.actionsoft.bpms.server.UserContext;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.sdk.local.SDK;

/**
 * 视图加载前的触发器
 *
 * @return 格式化好的sql语句 说明： 1.必须实现类 com.actionsoft.bpms.dw.design.event.DataWindowBeforeLoadEventInterface 2.此示例实现的是 : admin用户不能查看此视图
 */
public class GSYH_DataWindowImportAfterEvent extends  DataWindowAfterImport  {
 

/**
 * 导入后事件
 * 
 * @param me 用户上下文
 * @param processDefId 流程定义id
 * @param formDefId 表单定义id
 * @param importModels 导入的数据
* @param type 导入类型，add 新增 update 更新
* @param extendParams 预留扩展参数
 * 说明： 1.必须继承类 com.actionsoft.bpms.dw.exec.event.ideimport.DataWindowAfterImport 
 *
 */
  

@Override
public void excute(UserContext arg0, String arg1, String arg2,
		List<ImportModel> arg3, String arg4, Map<String, Object> arg5) {
	// TODO Auto-generated method stub
	

	     
	//获取需要推送的数据
	
	String sql="SELECT  * FROM  BO_EU_YHLS_GSYH  WHERE   BINDID  NOT  IN  (SELECT SID  FROM  BO_EU_BANKSTATEMENT)";
    List<RowMap> dataList = DBSql.getMaps(sql);
    ProcessInstance processInst = SDK.getProcessAPI().createBOProcessInstance("obj_60de1c9e489440449688b90db593b0cf", "admin", "");
    
    TaskInstance taskInst = (TaskInstance) SDK.getProcessAPI().start(processInst).fetchActiveTasks().get(0);
    List<BO> lsQsfData = new ArrayList<BO>();
    if  (dataList != null && dataList.size() > 0) {
		 for (RowMap rowMap : dataList) {
			 BO boCreateTjht = new BO();
			 String datetime=rowMap.getString("JYSJ");
			 
			// 第一种：split
			 String[] parts = datetime.split(" ");
			 String datePart = parts[0];  // 2025-03-04
			 String timePart = parts[1];  // 10:08:44
			 String SID=rowMap.getString("BINDID");
			 String BFZH=rowMap.getString("BFZH");
			 String BFHM=rowMap.getString("BFHM");
			 String DFZH=rowMap.getString("DFZH");
			 String DFHM=rowMap.getString("DFHM");
			 String ZY=rowMap.getString("ZY");
			 String YT=rowMap.getString("YT");
			 String SKJE=rowMap.getString("SKJE");
			 String FKJE=rowMap.getString("FKJE");
			 String YE=rowMap.getString("YE");
			 String BFSXDM=rowMap.getString("BFSXDM");
			 String PXXH=rowMap.getString("PXXH");
			 boCreateTjht.set("PXXH", PXXH);
			 boCreateTjht.set("BFSXDM", BFSXDM);
			 boCreateTjht.set("JYRQ", datePart);
			  boCreateTjht.set("JYSJ", timePart);
			  boCreateTjht.set("DFZH", DFZH);
			  boCreateTjht.set("DFHM", DFHM);
			  boCreateTjht.set("BFZH", BFZH);
			  boCreateTjht.set("BFHM", BFHM);
			  boCreateTjht.set("ZY", ZY);
			  boCreateTjht.set("YT", YT);
			  boCreateTjht.set("SKJE", SKJE);
			  boCreateTjht.set("FKJE", FKJE);
			  boCreateTjht.set("YE", YE);
			  boCreateTjht.set("SID", SID);
			  lsQsfData.add(boCreateTjht);
		       }
	         }
    SDK.getBOAPI().create("BO_EU_BANKSTATEMENT", lsQsfData, processInst.getId(), "admin");
	
     }
}