package com.awspaas.user.apps.tjhtgl.event;

import java.util.List;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.bpmn.engine.core.delegate.ProcessExecutionContext;
import com.actionsoft.bpms.bpmn.engine.listener.ExecuteListener;
import com.actionsoft.bpms.commons.database.RowMap;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.sdk.local.SDK;

public class dgywmlHtmxBeforeLOAD extends ExecuteListener
{
  public String getDescription()
  {
    return "加载该业务编号合同";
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
	  
	//获取bindId 
      String bindId = ctx.getProcessInstance().getId();
	  //合同单号
	  String  YWBH =DBSql.getString("select YWBH  from  BO_EU_HTFKYBX where  YBINDID='"+bindId+"'");
	  String  YWSM =DBSql.getString("select YWSM  from  BO_EU_HTFKYBX where  YBINDID='"+bindId+"'");
	  
	  
	  DBSql.update("update  BO_EU_HTMC_M set  YWBH='"+YWBH+"'  where  bindid='"+bindId+"'");
	  DBSql.update("update  BO_EU_HTMC_M set  YWSM='"+YWSM+"'  where  bindid='"+bindId+"'");
	  DBSql.update("delete  from  BO_EU_HTMX_Z  where  bindid='"+bindId+"'");
	  
	 // SDK.getBOAPI().query("BO_EU_TJHTGLP_SPD").addQuery("YWBH=",YWBH).copyTo("BO_EU_HTMX_Z", bindId).addNewData("YWSM", YWSM).addNewData("YBINDID", "BINDID").addNewData("BINDID", bindId).exec();
	   //开始处理历史数据
	   String dictSql = "SELECT * FROM VIEW_EU_TJHTGLP_SPD where YWBH='"+YWBH+"'";
       
	   System.err.println("dgywmlHtmxBeforeLOAD_dictSql:"+dictSql);
       List<RowMap> dictRowMaps = DBSql.getMaps(dictSql);
		 if  (dictRowMaps != null && dictRowMaps.size() > 0) {
			 for (RowMap enterpriseBo : dictRowMaps) {
			        //单据编号
			        String  MA_CON_NO=enterpriseBo.getString("MA_CON_NO");
			        //子单据编号
			        String CON_NO=enterpriseBo.getString("CON_NO");
			        //合同名称
			        String CON_NM=enterpriseBo.getString("CON_NM");
			        //合同金额
			        String CON_AMT=enterpriseBo.getString("CON_AMT");
			        //付款金额
			        String ZFPHJ_AMT=enterpriseBo.getString("ZFPHJ_AMT");
			        //冲销金额
			        String INVOICE_AMT=enterpriseBo.getString("INVOICE_AMT");
			        //冲销金额
			        String HTBINDID=enterpriseBo.getString("BINDID");
			        //冲销金额
			        String SPDH=enterpriseBo.getString("SPDH");
			        	
			        
			        	  BO bo = new BO();
			        	  //业务说明
			              bo.set("YWSM",YWSM);
			              //业务说明
			              bo.set("YWBH",YWBH);
			              //单据编号
			              bo.set("MA_CON_NO", MA_CON_NO);
			              //子单据编号
			              bo.set("CON_NO", CON_NO);
			              //合同名称
			              bo.set("CON_NM",CON_NM);
			              //合同金额
			              
			              bo.set("CON_AMT",CON_AMT);
			              //付款金额
			              
			              bo.set("ZFPHJ_AMT",ZFPHJ_AMT);
			              //冲销金额
			              
			              bo.set("INVOICE_AMT",INVOICE_AMT);
			              //冲销金额
			              bo.set("HTBINDID",HTBINDID);
			              //冲销金额
			              bo.set("SPDH",SPDH);
			              //插入变更记录
			              SDK.getBOAPI().create("BO_EU_HTMX_Z", bo,bindId,null);
			       
			 }
		 }    
  
  
  }
}