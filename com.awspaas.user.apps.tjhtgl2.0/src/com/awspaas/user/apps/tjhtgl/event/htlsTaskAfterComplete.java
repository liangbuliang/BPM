package com.awspaas.user.apps.tjhtgl.event;

import java.util.List;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.bpmn.engine.core.delegate.ProcessExecutionContext;
import com.actionsoft.bpms.bpmn.engine.listener.ExecuteListener;
import com.actionsoft.bpms.bpmn.engine.listener.ExecuteListenerInterface;
import com.actionsoft.bpms.commons.database.RowMap;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.bpms.util.UtilString;
import com.actionsoft.sdk.local.SDK;

public class htlsTaskAfterComplete extends ExecuteListener implements ExecuteListenerInterface {
    @Override
    public String getDescription() {
        return "流程结束后更新合同历史记录";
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

		    //获取合同信息
        BO enterpriseBo1 = SDK.getBOAPI().query("BO_EU_TJHTGLP_SPD").bindId(bindId).detail();
		   //单据编号
        String MA_CON_NO=enterpriseBo1.getString("MA_CON_NO");
        //审批单号
        String SPDH=enterpriseBo1.getString("SPDH");
        //申请类型
        String APPLY_TYPE=enterpriseBo1.getString("APPLY_TYPE");
        //单据编号
        String SQLX=enterpriseBo1.getString("SQLX");
        if(SQLX.equals("补充")&&(APPLY_TYPE==null||APPLY_TYPE.isEmpty())){
        	
        	DBSql.update("update BO_EU_TJHTGLP_SPD set APPLY_TYPE='1' where  bindid='"+bindId+"'   ");
        }
        
        String strZfphjamt = "";
        //如果支付总额为空置换为0
        if (UtilString.isEmpty(enterpriseBo1.get("ZFPHJ_AMT"))) {
            strZfphjamt = "0";
        } else {
            strZfphjamt = enterpriseBo1.getString("ZFPHJ_AMT");
        }
        //资金计划总额
        double bdZfphjamt =Double.parseDouble(strZfphjamt);
        
        
        String OCCURRED_AMTamt = "";
        //如果金额总额为空置换为0
        if (UtilString.isEmpty(enterpriseBo1.get("OCCURRED_AMT"))) {
        	OCCURRED_AMTamt = "0";
        } else {
        	OCCURRED_AMTamt = enterpriseBo1.getString("OCCURRED_AMT");
        }
        //已付累计金额
        double OCCURRED_AMT =Double.parseDouble(OCCURRED_AMTamt);
        
        //可用余额=资金计划总额-已付累计金额
        double KYYE=bdZfphjamt-OCCURRED_AMT;
        DBSql.update("update BO_EU_TJHTGLP_SPD set KYYE='"+KYYE+"' where  bindid='"+bindId+"'   ");
        
        
           //变更记录主要事项
        String BGJLSX=enterpriseBo1.getString("BGJLSX");
        System.err.println("fygl1.event.htlsTaskAfterComplete_BGJLSX:"+BGJLSX);
        //开始处理历史数据
		   String dictSql = "SELECT * FROM BO_EU_TJHTGLP_SPD where bindId='"+bindId+"'";
	        
		   System.err.println("fygl1.event.htlsTaskAfterComplete_dictSql:"+dictSql);
	        List<RowMap> dictRowMaps = DBSql.getMaps(dictSql);
			 if  (dictRowMaps != null && dictRowMaps.size() > 0) {
				 for (RowMap enterpriseBo : dictRowMaps) {
					 //经办人
				        String OPERATOR=enterpriseBo.getString("OPERATOR");
				        //单据编号
				         MA_CON_NO=enterpriseBo.getString("MA_CON_NO");
				        //子单据编号
				        String CON_NO=enterpriseBo.getString("CON_NO");
				        //单据标识码
				        String APV_BINDID=enterpriseBo.getString("BINDID");
				        //变更日期
				        String CHANGE_DATE=enterpriseBo.getString("CREATEDATE");
				        	
				        
				        	  BO bo = new BO();
				        	  //经办人
				              bo.set("OPERATOR",OPERATOR);
				              //单据编号
				              bo.set("MA_CON_NO", MA_CON_NO);
				              //子单据编号
				              bo.set("CON_NO", CON_NO);
				              //单据标识码
				              bo.set("APV_BINDID",APV_BINDID);
				              //变更日期
				              
				              bo.set("CHANGE_DATE",CHANGE_DATE);
				              //变更记录主要事项
				              bo.set("F_DZOYZRBJ",BGJLSX);
				              //审批单号
				              bo.set("SPDH",SPDH);
				              //插入变更记录
				              SDK.getBOAPI().create("BO_EU_TJHTGLS_BGR", bo,bindId,null);
				              System.err.println("fygl1.event.htlsTaskAfterComplete_完成！！！！！");
				              break;
				       
				 }
			 }    
			 //开始处理OWNERSHIP 为 null的 数据
			   dictSql = "SELECT OWNERSHIP,JBRBMNM,BINDID FROM  VIEW_EU_TJHTGLP_SPD where OWNERSHIP  is null ";
		        
			   System.err.println("fygl1.event.htlsTaskAfterComplete_dictSqlsssssss:"+dictSql);
		         dictRowMaps = DBSql.getMaps(dictSql);
				 if  (dictRowMaps != null && dictRowMaps.size() > 0) {
					 for (RowMap enterpriseBo : dictRowMaps) {
						 //bindid
						String BINDID=enterpriseBo.getString("BINDID");
						//经办人部门
						String JBRBMNM=enterpriseBo.getString("JBRBMNM");
						
						String OWNERSHIP=DBSql.getString("SELECT id from  ORGDEPARTMENT    WHERE INSTR('"+JBRBMNM+"',DEPARTMENTNAME)>0 AND PARENTDEPARTMENTID='0'");
						DBSql.update(" UPDATE  BO_EU_TJHTGLP_SPD  SET OWNERSHIP='"+OWNERSHIP+"'  where BINDID='"+BINDID+"'");
						DBSql.update(" UPDATE  BO_TJ_HTSQJL  SET OWNERSHIP='"+OWNERSHIP+"'  where BINDID='"+BINDID+"'");
					 }
				}
    
    }
    
    
}
