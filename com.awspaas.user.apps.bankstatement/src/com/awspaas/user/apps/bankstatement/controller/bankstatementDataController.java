package com.awspaas.user.apps.bankstatement.controller;


import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.bpmn.engine.model.run.delegate.ProcessInstance;
import com.actionsoft.bpms.bpmn.engine.model.run.delegate.TaskInstance;
import com.actionsoft.bpms.commons.database.RowMap;
import com.actionsoft.bpms.commons.mvc.view.ResponseObject;
import com.actionsoft.bpms.server.UserContext;
import com.actionsoft.bpms.server.bind.annotation.Controller;
import com.actionsoft.bpms.server.bind.annotation.Mapping;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.sdk.local.SDK;

@Controller
public class bankstatementDataController {
       
	 //出纳转单
	   @Mapping("com.awspaas.user.apps.bankstatement.CNZB")
	    public String CNZBChange(UserContext me, String bind  ) {
			
		ResponseObject ro = ResponseObject.newOkResponse();
        bind=bind.replaceAll("&#39;", "'");
		 // 获取当前日期和时间
        Calendar calendar = Calendar.getInstance();
        Date currentDate = calendar.getTime();
        
        // 定义日期格式
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        
        // 格式化输出
        String formattedDate = dateFormat.format(currentDate);
        DBSql.update("update  BO_EU_BANKSTATEMENT  set ZCRQ=  CASE WHEN ZCRQ IS NULL THEN '"+me.getUserName()+formattedDate+"' ELSE NULL  END   where  ID in  "+bind  +" ");
        
	       
         ro.ok("出纳转单发起成功!");
         return ro.toString();
	   }
		
	   
	   //会计收单
	   @Mapping("com.awspaas.user.apps.bankstatement.KJSD")
	   public String KJSDChange(UserContext me, String bind  ) {
		   
		   
		   ResponseObject ro = ResponseObject.newOkResponse();
		   bind=bind.replaceAll("&#39;", "'");
			 // 获取当前日期和时间
	        Calendar calendar = Calendar.getInstance();
	        Date currentDate = calendar.getTime();
	        
	        // 定义日期格式
	        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
	        
	        // 格式化输出
	        String formattedDate = dateFormat.format(currentDate);
		   
		   DBSql.update("update  BO_EU_BANKSTATEMENT  set QRDJ=  CASE WHEN QRDJ IS NULL THEN '"+me.getUserName()+formattedDate+"' ELSE NULL  END where  ID in  "+bind  +" ");
	          
		   ro.ok("会计收单发起成功!");
		   return ro.toString();
	   }
	   //会计入账
	   @Mapping("com.awspaas.user.apps.bankstatement.KJRZ")
	   public String KJRZChange(UserContext me, String bind  ) {
		   
		   
		   ResponseObject ro = ResponseObject.newOkResponse();
		   bind=bind.replaceAll("&#39;", "'");
			 // 获取当前日期和时间
	        Calendar calendar = Calendar.getInstance();
	        Date currentDate = calendar.getTime();
	        
	        // 定义日期格式
	        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
	        
	        // 格式化输出
	        String formattedDate = dateFormat.format(currentDate);
		   DBSql.update("update  BO_EU_BANKSTATEMENT  set SFRZ=  CASE WHEN SFRZ IS NULL THEN '"+me.getUserName()+formattedDate+"' ELSE NULL  END where  ID in  "+bind  +" ");
		   
		   ro.ok("会计入账发起成功!");
		   return ro.toString();
	   }
	   //财务官已处理
	   @Mapping("com.awspaas.user.apps.bankstatement.CWGYCL")
	   public String CWGYCLChange(UserContext me, String bind  ) {
		   
		   
		   ResponseObject ro = ResponseObject.newOkResponse();
		   bind=bind.replaceAll("&#39;", "'");
			 // 获取当前日期和时间
	        Calendar calendar = Calendar.getInstance();
	        Date currentDate = calendar.getTime();
	        
	        // 定义日期格式
	        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
	        
	        // 格式化输出
	        String formattedDate = dateFormat.format(currentDate);
		   DBSql.update("update  BO_EU_BANKSTATEMENT  set YSYF=  CASE WHEN YSYF IS NULL THEN '"+me.getUserName()+formattedDate+"' ELSE NULL  END where  ID in  "+bind  +" ");
		   
		   ro.ok("财务官已处理发起成功!");
		   return ro.toString();
	   }
	   //删除处理
	   @Mapping("com.awspaas.user.apps.bankstatement.YHLSDEL")
	   public String YHLSDELChange(UserContext me, String bind  ) {
		   
		   bind=bind.replaceAll("&#39;", "'");
		   ResponseObject ro = ResponseObject.newOkResponse();
		 
		   DBSql.update("delete from  BO_EU_BANKSTATEMENT  where  ID in  "+bind  +" ");
		   
		   ro.ok("删除成功!");
		   return ro.toString();
	   }
	   //生成银行手续费
	   @Mapping("com.awspaas.user.apps.bankstatement.SCYHSXF")
	   public String SCYHSXFChange(UserContext me, String bind  ) {
		   
		   System.out.println("com.awspaas.user.apps.bankstatement.SCYHSXF");
		   ResponseObject ro = ResponseObject.newOkResponse();
		   bind=bind.replaceAll("&#39;", "'");
			// 创建一个流程实例
			String title = "【对公付款与报销】"+me.getUserName() + "的申请(付款方:-收款方:-付款:-报销:)";
			ProcessInstance processInstance = SDK.getProcessAPI()
					.createProcessInstance("obj_865d8b46b8ac483c9c4d7020db7d8e86", me.getUID(), title);
			TaskInstance taskInst = SDK.getProcessAPI().start(processInstance).fetchActiveTasks().get(0);
			SDK.getProcessAPI().setTrash(processInstance.getId(), false);
			SDK.getTaskAPI().setTrash(taskInst.getId(), false);
			String PAYMENT_UNIT=DBSql.getString("select DISTINCT BFHM  from   BO_EU_BANKSTATEMENT  where  id  in "+bind);
			String PAYMENT_ACCOUNT=DBSql.getString("select DISTINCT BFZH  from   BO_EU_BANKSTATEMENT  where  id  in "+bind);
			String UNIFIED_CD=DBSql.getString(" select  DISTINCT  UNIFIED_CD  from  BO_TJ_TJFRDW_DA  where  DEPARTMENTNAME='"+PAYMENT_UNIT+"'");
			
			String  DJH=SDK.getRuleAPI().executeAtScript("@strAdd(ZF,@year(),@month(),@dayOfMonth(),@sequence(@date,4,0))");
			
			//对公付款主表
			BO boJnyhsjl = new BO();
//			boJnyhsjl.set("YWX", "财务管理中心"); // 业务线
			boJnyhsjl.set("SSJT", "d07454c6-2f05-4e53-ba3b-9f7f88e25d2e"); // 所属集团
			boJnyhsjl.set("SETTLEMENT_METHOD", "线下已付"); // 线下已付
			boJnyhsjl.set("ABSTRACT", "利息支出"); // 摘要
			boJnyhsjl.set("PAYEE", "财务费用专户"); //  收款单位
			boJnyhsjl.set("COLLECTION_ACCOUNT", "caiwufeiyomgzhuanhu"); //收款账户
			boJnyhsjl.set("PAYMENT_UNIT", PAYMENT_UNIT); // 付款单位
			boJnyhsjl.set("PAYMENT_ACCOUNT", PAYMENT_ACCOUNT); // 付款账户
			boJnyhsjl.set("PAYMENT_UNIT_PK", UNIFIED_CD); // 付款单位PK
			boJnyhsjl.set("DOCUMENT_NUMBER", DJH); // 单据号
			boJnyhsjl.set("PAYMENT_TYPE", "1"); // 付款类型
			SDK.getBOAPI().create("BO_EU_APMGT_DGM", boJnyhsjl, processInstance, me);
			
			String sql="SELECT  * FROM  BO_EU_BANKSTATEMENT  WHERE   ID in "+bind;
		    List<RowMap> dataList = DBSql.getMaps(sql);
		    if  (dataList != null && dataList.size() > 0) {
				 for (RowMap rowMap : dataList) {
					 BO boCreateTjht = new BO();
					 boCreateTjht.set("BUSINESS_TYPE", "银行手续费");//业务类型
					 boCreateTjht.set("ENTRY_NAME", "无");//项目名称
					 boCreateTjht.set("ENTRY_NAME_PK", "XM180010001");//项目名称
					 boCreateTjht.set("DETAILED_AMOUNT", rowMap.getString("FKJE"));//明细人民币金额
					 boCreateTjht.set("PURPOSE", "支付银行手续费");//用途
					 boCreateTjht.set("PURPOSE_PK", "YT-LC150102-01");//用途PK
					 SDK.getBOAPI().create("BO_EU_APMGT_DGPD", boCreateTjht, processInstance, me);
				 }
		  }
		    System.out.println("com.awspaas.user.apps.bankstatement.SCYHSXF DJH:"+DJH+"");
		    DBSql.update("update   BO_EU_BANKSTATEMENT   set  DJH='"+DJH+"' ,DSID='"+processInstance.getId()+"' ,TID='"+taskInst.getId()+"'   where    ID in "+bind);
		    System.out.println("com.awspaas.user.apps.bankstatement.SCYHSXF DBSql:"+"update   BO_EU_BANKSTATEMENT   set  DJH='"+DJH+"',DSID='"+processInstance.getId()+"'   where    ID in "+bind);
			
		   ro.ok("【对公付款与报销】发起成功!");
		   return ro.toString();
	   }
	   
}

