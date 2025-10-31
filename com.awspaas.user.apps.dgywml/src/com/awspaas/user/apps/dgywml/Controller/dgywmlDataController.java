package com.awspaas.user.apps.dgywml.Controller;


import net.sf.json.JSONObject;

import com.actionsoft.bpms.bpmn.engine.model.run.delegate.ProcessInstance;
import com.actionsoft.bpms.bpmn.engine.model.run.delegate.TaskInstance;
import com.actionsoft.bpms.commons.mvc.view.ResponseObject;
import com.actionsoft.bpms.server.RequestParams;
import com.actionsoft.bpms.server.UserContext;
import com.actionsoft.bpms.server.bind.annotation.Controller;
import com.actionsoft.bpms.server.bind.annotation.Mapping;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.sdk.local.SDK;

@Controller
public class dgywmlDataController {
       
	 //跳转合同明细
	   @Mapping("com.awspaas.user.apps.dgywmlDataController.YWBH")
	    public String CNZBChange(UserContext me, RequestParams params    ) {
		   System.out.println("com.awspaas.user.apps.dgywmlDataController.YWBH：开始")  ;
		   //业务编号
		String  YWBH= params.get("YWBH");
		String BINDIDn=DBSql.getString("SELECT  BINDID   FROM  BO_EU_HTMC_M  WHERE  YWBH='"+YWBH+"'");
		
		ResponseObject ro = ResponseObject.newOkResponse();
		JSONObject joUrl = new JSONObject();
		        if (BINDIDn != null && !BINDIDn.isEmpty()) {
		            System.out.println("字符串非空非null")  ;
		            System.out.println("me.getSessionId():"+me.getSessionId())  ;
		            System.out.println("BINDIDn:"+BINDIDn)  ;
		            String url = SDK.getFormAPI().getFormURL("", me.getSessionId(), BINDIDn,"",
		                    1, "", "", "");
		            System.out.println("com.awspaas.user.apps.dgywmlDataController.YWBH——url："+url)  ;
		            joUrl.put("formUrl", url); 
		        } else {
		           
		        	 System.out.println("字符串空！")  ;
		            String strTitle = "合同明细";
		            ProcessInstance processInst=null;
		            
		            String strProcessdefid="obj_783655620af247c78c4e44db3f6a976a";
		            String strChangePk=DBSql.getString("SELECT  BINDID   FROM  BO_EU_HTFKYBX  WHERE  YWBH='"+YWBH+"'");
	                //流程创建者部门标识  CREATEUSERDEPTID  CREATEUSERROLEID
	                String createUserDeptId=DBSql.getString("SELECT createUserDeptId  from  WFC_PROCESS  WHERE id='"+strChangePk+"'");
	                //流程创建者角色标识
	                String createUserRoleId=DBSql.getString("SELECT createUserRoleId  from  WFC_PROCESS  WHERE id='"+strChangePk+"'");
	                String cDeptId=DBSql.getString("SELECT ID  from  orgdepartment  WHERE id='"+createUserDeptId+"'");
	                String cRoleId=DBSql.getString("SELECT ID  from  orgrole  WHERE id='"+createUserRoleId+"'");
	                String close=DBSql.getString("SELECT CLOSED from  ORGDEPARTMENT  where  ID='"+createUserDeptId+"' ");
	                if(cDeptId!=null&&cRoleId!=null&&!cDeptId.isEmpty()&&!cRoleId.isEmpty()&&close.equals("0")){
	                	   //根据部门标识角色标识 创建身份一致的表单数据
	                    processInst = SDK.getProcessAPI().createProcessInstance(strProcessdefid, me.getUID(), createUserDeptId, createUserRoleId, strTitle, null);
	                    String strAccount = me.getUID();
	                    System.out.println("strAccount1："+strAccount)  ;
	                }else{
	                    String strAccount = me.getUID();
	                     processInst = SDK.getProcessAPI().createProcessInstance(strProcessdefid, strAccount,
	                            strTitle);
	                     System.out.println("strAccount："+strAccount)  ;
	                } 
	                    TaskInstance taskInst = (TaskInstance) SDK.getProcessAPI().start(processInst).fetchActiveTasks().get(0);
	                    SDK.getProcessAPI().setTrash(processInst.getId(), false);
	                    SDK.getTaskAPI().setTrash(taskInst.getId(), false);
                        DBSql.update("update  BO_EU_HTFKYBX  set YBINDID='"+processInst.getId()+"'  where  YWBH='"+YWBH +"'");
                    	String strFormUrl = SDK.getFormAPI().getFormURL("", me.getSessionId(), processInst.getId(), taskInst.getId(),
            					1, "", "", "");
                    	
                    	 System.out.println("strFormUrl:"+strFormUrl);
            			joUrl.put("formUrl", strFormUrl);
	                   
		        
		        }

        
		 ro.setData(joUrl);  
         ro.ok("跳转合合同明细成功!");
         return ro.toString();
	   }
		
	   
	   //新建合同
	   @Mapping("com.awspaas.user.apps.dgywmlDataController.NEWYWBH")
	   public String NEWYWBH(UserContext me, RequestParams params  ) {
		   
		   
		   ResponseObject ro = ResponseObject.newOkResponse();
		   //业务编号
		   String  YWBH= params.get("YWBH");
		   
		   String strChangePk=DBSql.getString("select  bindid from  BO_EU_HTFKYBX  where  YWBH='"+YWBH+"'  ");
		   String  uid=me.getUID();
		   String strTitle = me.getUserName() + "发起的" + "的合同和支付审批流程";
		   String strProcessdefid = "obj_a9475ba97cab4fa8a860fc0b6d006eb5";
		    ProcessInstance processInst=null;
		    processInst = SDK.getProcessAPI().createBOProcessInstance(strProcessdefid, uid, strTitle);	
		    
		    //流程创建者部门标识  CREATEUSERDEPTID  CREATEUSERROLEID
            String createUserDeptId=DBSql.getString("SELECT createUserDeptId  from  WFC_PROCESS  WHERE id='"+strChangePk+"'");
            //流程创建者角色标识
            String createUserRoleId=DBSql.getString("SELECT createUserRoleId  from  WFC_PROCESS  WHERE id='"+strChangePk+"'");
            String cDeptId=DBSql.getString("SELECT ID  from  orgdepartment  WHERE id='"+createUserDeptId+"'");
            String cRoleId=DBSql.getString("SELECT ID  from  orgrole  WHERE id='"+createUserRoleId+"'");
            String close=DBSql.getString("SELECT CLOSED from  ORGDEPARTMENT  where  ID='"+createUserDeptId+"' ");
            if(cDeptId!=null&&cRoleId!=null&&!cDeptId.isEmpty()&&!cRoleId.isEmpty()&&close.equals("0")){
            	
                String state=DBSql.getString("SELECT COUNT(*) FROM  VIEW_EU_JZST where userid='"+uid+"'  and ROLEID='"+createUserRoleId+"'  AND DEPARTMENTID='"+createUserDeptId+"'");
                if(state.equals("0")){
           		 ro.err("因组织架构调整,请到【合同业务】-【对公业务目录起草身份配置】节点配置新的身份用于流程发起。");
             		return ro.toString(); 
            	}
                //根据部门标识角色标识 创建身份一致的表单数据
                processInst = SDK.getProcessAPI().createProcessInstance(strProcessdefid, uid, createUserDeptId, createUserRoleId, strTitle, null);
              }else{
            	  ro.err("因组织架构调整,请到【合同业务】-【对公业务目录起草身份配置】节点配置新的身份用于流程发起。");
           		  return ro.toString(); 
             }
            TaskInstance taskInst = (TaskInstance) SDK.getProcessAPI().start(processInst).fetchActiveTasks().get(0);
         	SDK.getProcessAPI().setTrash(processInst.getId(), false);
         	SDK.getTaskAPI().setTrash(taskInst.getId(), false);
         	String SPDH=SDK.getRuleAPI().executeAtScript("@year@month@date2Timestamp(@datetime())");
            SDK.getBOAPI().query("BO_EU_HTFKYBX").bindId(strChangePk).copyTo("BO_EU_TJHTGLP_SPD", processInst).addNewData("YWBH", YWBH).addNewData("SPDH", SPDH).exec();
         	JSONObject joUrl = new JSONObject();
    		String strFormUrl = SDK.getFormAPI().getFormURL("", me.getSessionId(), processInst.getId(), taskInst.getId(),
					1, "", "", "");
			joUrl.put("formUrl", strFormUrl);
			ro.setData(joUrl); 		
		    ro.ok("跳转新建合同成功!");
		    return ro.toString();
	   }
	   
	   //拆分合同
	   @Mapping("com.awspaas.user.apps.dgywmlDataController.DELYWBH")
	   public String DELYWBH(UserContext me, String bind   ) {
		   
		   
		   ResponseObject ro = ResponseObject.newOkResponse();
		    bind=bind.replaceAll("&#39;", "'");
	        DBSql.update("UPDATE BO_EU_TJHTGLP_SPD   SET YWBH = ''     WHERE  BINDID in "+bind+"");
	        DBSql.update("UPDATE BO_TJ_HTSQJL  SET YWBH = ''      WHERE BINDID in "+bind+"");
		   ro.ok("合同拆分成功!");
		   return ro.toString();
	   }
	   
	   
	 
}

