package com.awspaas.user.apps.bankstatement.event;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.bpmn.engine.model.run.delegate.ProcessInstance;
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
public class PAYH_DataWindowImportAfterEvent extends  DataWindowAfterImport  {
 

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
	
	String sql="SELECT  * FROM  BO_EU_YHLS_PAYH  WHERE   BINDID  NOT  IN  (SELECT SID  FROM  BO_EU_BANKSTATEMENT)";
    List<RowMap> dataList = DBSql.getMaps(sql);
    List<BO> lsQsfData = new ArrayList<BO>();
    
    ProcessInstance processInst = SDK.getProcessAPI().createBOProcessInstance("obj_6bd3e2d64bc44ced8fee02a8e7db0889", "admin", "");
    if  (dataList != null && dataList.size() > 0) {
		 for (RowMap rowMap : dataList) {
			 BO boCreateTjht = new BO();
			 
			// 第一种：split
			 String JYRQ=rowMap.getString("JYRQ");
			 
			 
			 // 原始日期格式
		        SimpleDateFormat originalFormat = new SimpleDateFormat("yyyyMMdd");
		        
		        // 目标日期格式
		        SimpleDateFormat targetFormat = new SimpleDateFormat("yyyy-MM-dd");
		        
		        try {
		            // 解析原始日期字符串
		            Date date = originalFormat.parse(JYRQ);
		            
		            // 格式化日期为新的格式
		            String formattedDateStr = targetFormat.format(date);
		            
		            // 输出转换后的日期字符串
		            JYRQ=formattedDateStr;
		            System.out.println("com.awspaas.user.apps.bankstatement.event.ZGYH_DataWindowImportAfterEvent_formattedDateStr:"+formattedDateStr); // 输出: 2025-02-17
		        } catch (Exception e) {
		        	System.out.println("com.awspaas.user.apps.bankstatement.event.ZGYH_DataWindowImportAfterEvent_printStackTrace:"+e.toString()); // 输出: 2025-02-17
		            e.printStackTrace();
		        }
			 
			 
			 String JYSJ=rowMap.getString("JYSJ");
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
			  boCreateTjht.set("JYRQ", JYRQ);
			  boCreateTjht.set("JYSJ", JYSJ);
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
			  boCreateTjht.set("SID", SID);
			  lsQsfData.add(boCreateTjht);
		       }
	         }
    SDK.getBOAPI().create("BO_EU_BANKSTATEMENT", lsQsfData, processInst.getId(), "admin");
	
     }
}