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
public class ZGYH_DataWindowImportAfterEvent extends  DataWindowAfterImport  {
 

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
	
	String sql="SELECT  * FROM  BO_EU_YHLS_ZGYH  WHERE   BINDID  NOT  IN  (SELECT SID  FROM  BO_EU_BANKSTATEMENT)";
    List<RowMap> dataList = DBSql.getMaps(sql);
    List<BO> lsQsfData = new ArrayList<BO>();
    
    System.out.println("com.awspaas.user.apps.bankstatement.event.ZGYH_DataWindowImportAfterEvent:中国银行！");
    try {
    ProcessInstance processInst = SDK.getProcessAPI().createBOProcessInstance("obj_aef334e932ca4b43bbfaf804b54d1ac9", "admin", "中国银行数据导入！");
    if  (dataList != null && dataList.size() > 0) {
    	System.out.println("com.awspaas.user.apps.bankstatement.event.ZGYH_dataList.size():"+dataList.size());
		 for (RowMap rowMap : dataList) {
			 BO boCreateTjht = new BO();
			 //交易金额
			 String TRADEAMOUNT=rowMap.getString("TRADEAMOUNT");
			 String BFZH="";
			 String BFHM="";
			 String DFZH="";
			 String DFHM="";
			 String SKJE="";
			 String FKJE="";
			 if(TRADEAMOUNT.indexOf("-")!=-1){
				 TRADEAMOUNT=TRADEAMOUNT.replace("-", "");
				 BFZH=rowMap.getString("BFZH");
				 BFHM=rowMap.getString("BFHM");
				 DFZH=rowMap.getString("DFZH");
				 DFHM=rowMap.getString("DFHM");
				 FKJE=TRADEAMOUNT;
				 SKJE="0";
			 }else{
				 TRADEAMOUNT=TRADEAMOUNT.replace("-", "");
				 BFZH=rowMap.getString("DFZH");
				 BFHM=rowMap.getString("DFHM");
				 DFZH=rowMap.getString("BFZH");
				 DFHM=rowMap.getString("BFHM");
				 FKJE="0";
				 SKJE=TRADEAMOUNT;
				 
				 
			 }
			 String JYRQ=rowMap.getString("JYRQ");
			 String JYSJ=rowMap.getString("JYSJ");
			 String SID=rowMap.getString("BINDID");
			 String ZY=rowMap.getString("ZY");
			 String YT=rowMap.getString("YT");
			 String YE=rowMap.getString("YE");
			 
			 // 原始日期格式
		        SimpleDateFormat originalFormat = new SimpleDateFormat("yyyyMMdd");
		        
		        // 目标日期格式
		        SimpleDateFormat targetFormat = new SimpleDateFormat("yyyy-MM-dd");
		        
		      
		            // 解析原始日期字符串
		            Date date = originalFormat.parse(JYRQ);
		            
		            // 格式化日期为新的格式
		            String formattedDateStr = targetFormat.format(date);
		            
		            // 输出转换后的日期字符串
		            JYRQ=formattedDateStr;
		            System.out.println("com.awspaas.user.apps.bankstatement.event.ZGYH_DataWindowImportAfterEvent_formattedDateStr:"+formattedDateStr); // 输出: 2025-02-17
		       
		       	 String BFSXDM=rowMap.getString("BFSXDM");
				 boCreateTjht.set("BFSXDM", BFSXDM);
				 String PXXH=rowMap.getString("PXXH");
				 boCreateTjht.set("PXXH", PXXH);
			  boCreateTjht.set("JYRQ", JYRQ);
			  boCreateTjht.set("JYSJ", JYSJ);
			  boCreateTjht.set("DFZH", DFZH);
			  boCreateTjht.set("DFHM", DFHM);
			  boCreateTjht.set("BFZH", BFZH);
			  boCreateTjht.set("BFHM", BFHM);
			  boCreateTjht.set("ZY", ZY);
			  boCreateTjht.set("YT", YT);
			  boCreateTjht.set("SKJE", SKJE.replace(",", ""));
			  boCreateTjht.set("FKJE", FKJE.replace(",", ""));
			  boCreateTjht.set("YE", YE);
			  boCreateTjht.set("SID", SID);
			  lsQsfData.add(boCreateTjht);
			  System.out.println("com.awspaas.user.apps.bankstatement.event.ZGYH_DataWindowImportAfterEvent_SID:"+SID); 
			  System.out.println("com.awspaas.user.apps.bankstatement.event.ZGYH_DataWindowImportAfterEvent_lsQsfData:"+lsQsfData.toString());  
		       }
	         }
    int[] s=SDK.getBOAPI().create("BO_EU_BANKSTATEMENT", lsQsfData, processInst.getId(), "admin");
    System.out.println("com.awspaas.user.apps.bankstatement.event.ZGYH_DataWindowImportAfterEvent_S:"+s); 
    System.out.println("com.awspaas.user.apps.bankstatement.event.ZGYH_DataWindowImportAfterEvent_processInst.getId():"+processInst.getId()); 
    } catch (Exception e) {
    	System.out.println("com.awspaas.user.apps.bankstatement.event.ZGYH_DataWindowImportAfterEvent_printStackTrace:"+e.toString()); // 输出: 2025-02-17
        e.printStackTrace();
    }
	
     }
}