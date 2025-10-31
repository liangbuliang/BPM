package com.awspaas.user.apps.tjhtgl.event;

import java.util.List;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.bpmn.engine.core.delegate.ProcessExecutionContext;
import com.actionsoft.bpms.bpmn.engine.listener.ExecuteListener;
import com.actionsoft.bpms.commons.database.RowMap;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.sdk.local.SDK;
import com.actionsoft.sdk.local.api.BOQueryAPI;

public class htGLCompletedAfter extends ExecuteListener
{
  public String getDescription()
  {
    return "合同关联";
  }

  public String getProvider()
  {
    return "梁雪冬";
  }

  public String getVersion()
  {
    return "1.0";
  }

  public void execute(ProcessExecutionContext ctx) throws Exception{
	  BO boFkbx = ctx.getBO("BO_EU_HBHTLCMB");
	  
	//获取bindId 
      String bindId = ctx.getProcessInstance().getId();
	  //合同单号
	  String  MA_CON_NO =boFkbx.getString("CONTRACT_NUMBER");
	  //合同ID
	  String  CONTRACT_APPLY_ID =boFkbx.getString("CONTRACT_APPLY_ID");
    
	  String dictSql = "SELECT * FROM BO_EU_HBHTLCZB where bindId='"+bindId+"'";
      
	   System.err.println("com.awspaas.user.apps.tjhtgl.event_dictSql:"+dictSql);
       List<RowMap> dictRowMaps = DBSql.getMaps(dictSql);
		 if  (dictRowMaps != null && dictRowMaps.size() > 0) {
			 for (RowMap enterpriseBo : dictRowMaps) {
				  //审批单号
				  String  SPDH =enterpriseBo.getString("SPDH");
				  //合同ID
				  String  CON_ID =enterpriseBo.getString("CON_ID");
				  
				  //根据合同ID获取合同申请表
			        BO boHtsq = SDK.getBOAPI().query("BO_TJ_HTSQJL").addQuery("ID=", CON_ID).detail();
			        if(boHtsq != null){
			         
			        	
			        	 System.err.println("com.awspaas.user.apps.tjhtgl.event_boHtsq_CON_ID合同id:"+CON_ID+"为旧版本合同无法绑定");
			        	
			        }else{
			        	boHtsq = SDK.getBOAPI().query("BO_EU_TJHTGLP_SPD").addQuery("ID=", CON_ID).detail();
			        	 if(boHtsq != null){
			        		 String  strMacono="";
			        		//申请类型
							  String  APPLY_TYPE =enterpriseBo.getString("APPLY_TYPE");
							//合同号
							  String  SPD_MA_CON_NO =enterpriseBo.getString("MA_CON_NO");
							//变更单据
							  if(APPLY_TYPE.equals("3")&&(SPD_MA_CON_NO==null||SPD_MA_CON_NO.isEmpty())){
								  DBSql.update("update  BO_EU_TJHTGLP_SPD set  SPDH='"+SPDH+"'  where id= '"+CON_ID+"'");
							  }else{
								  
						        	 String strFdate=MA_CON_NO.substring(0,MA_CON_NO.length() - 5);
						             String strDjbhCntSql = "SELECT MA_CON_NO FROM  (SELECT  MA_CON_NO from  BO_EU_TJHTGLP_SPD WHERE MA_CON_NO like '%"+ strFdate+"%'   ORDER BY MA_CON_NO DESC ) where ROWNUM=1";
						             String strMaxDjbh = DBSql.getString(strDjbhCntSql);
						           
						                 strMaxDjbh = strMaxDjbh.substring(strMaxDjbh.length() - 5);
						                 int iMaxDjbh = Integer.parseInt(strMaxDjbh);
						                 String strTmpno = String.format("%05d", iMaxDjbh + 1);
						                 strMacono =  strFdate + strTmpno;
								  
								  DBSql.update("update  BO_EU_TJHTGLP_SPD set  SPDH='"+SPDH+"',MA_CON_NO='"+MA_CON_NO+"',CON_NO='"+strMacono+"'  where id= '"+CON_ID+"'");
							  }
			        		
			        	 }
			        }
				 
				 
			 }
	   }
      
      
  }
}