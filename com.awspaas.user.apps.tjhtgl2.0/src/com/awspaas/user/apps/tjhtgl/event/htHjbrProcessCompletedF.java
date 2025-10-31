package com.awspaas.user.apps.tjhtgl.event;

import java.util.List;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.bpmn.engine.core.delegate.ProcessExecutionContext;
import com.actionsoft.bpms.bpmn.engine.listener.ExecuteListener;
import com.actionsoft.bpms.bpmn.engine.listener.ExecuteListenerInterface;
import com.actionsoft.bpms.commons.database.RowMap;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.sdk.local.SDK;

public class htHjbrProcessCompletedF extends ExecuteListener implements ExecuteListenerInterface {
    @Override
    public String getDescription() {
        return "替换经办人流程完成后，将范围内的申请更新成新的经办人";
    }

    @Override
    public String getProvider() {
        return "梁雪冬";
    }

    @Override
    public String getVersion() {
        return "3.0";
    }

    @Override
    public void execute(ProcessExecutionContext ctx) throws Exception {
        BO boHtjbrth = ctx.getBO("BO_EU_HTJBRZB");
        //工作接收人账号
        String strXsqr = boHtjbrth.getString("OPERATOR_OLD");
        //工作接收人起草身份
        String QCSF = boHtjbrth.getString("QCSF");
        //角色ID
        String JSID = boHtjbrth.getString("JSID");
        //部门ID
        String BMID = boHtjbrth.getString("BMID");
        //工作接收人部门ID
        String strXsqrDep = boHtjbrth.getString("OPERATOR_OLDDEPTID");
        String strUserNmSql = "select USERNAME from ORGUSER where USERID='" + strXsqr + "'";
        String strUserNm = DBSql.getString(strUserNmSql);
        // 1:选择经办人|2:选择合同
        String strThlx = boHtjbrth.getString("THLX");
        System.out.println("com.tojoy.apps.fygl1.event.htHjbrProcessCompletedF_strXsqr:"+strXsqr);
        System.out.println("com.tojoy.apps.fygl1.event.htHjbrProcessCompletedF_strXsqrDep:"+strXsqrDep);
        
        
     	//获取bindId 
        String bindId = ctx.getProcessInstance().getId();
        //遍历合同替换记录
		   String dictSql = "SELECT * FROM BO_EU_HTJBRJJZB where bindid='"+bindId+"' ";
        
		   System.err.println("fygl1.event.htlsTaskAfterComplete_dictSql:"+dictSql);
	       List<RowMap> dictRowMaps = DBSql.getMaps(dictSql);
        
        if ("1".equals(strThlx)) {
            if  (dictRowMaps != null && dictRowMaps.size() > 0) {
                for (RowMap boData : dictRowMaps) {
                    String strConno = boData.getString("CON_NO");
                    String SPDH = boData.getString("SPDH");
                     if(strConno==null||strConno.isEmpty()){
                    	    String updSql = "UPDATE BO_EU_TJHTGLP_SPD SET OPERATOR='" + strXsqr + "',RESP_DEPT='" + strXsqrDep
                                    + "' WHERE SPDH='" + SPDH + "'";
                            DBSql.update(updSql);
                    	 
                     }else{                        
                    String strXjbrSql = "update BO_TJ_HTSQJL set OPERATOR='" + strXsqr + "',RESP_DEPT='" + strXsqrDep
                            + "' where CON_NO='" + strConno + "' OR MA_CON_NO='" + strConno + "'";
                    DBSql.update(strXjbrSql);
                    String updSql1 = "UPDATE BO_EU_HT_MAIN SET JBR='" + strUserNm + "' ,JBRID='" + strXsqr
                            + "' WHERE CONTRACTNO = '" + strConno + "'";
                    DBSql.update(updSql1);
                    String updSql2 = "UPDATE BO_EU_HTTZ_MAIN SET JBR='" + strUserNm + "' ,JBRID='" + strXsqr
                            + "' WHERE CONTRACTNO = '" + strConno + "'";
                    DBSql.update(updSql2);
                    String updSql3 = "UPDATE BO_EU_TJHTGLP_SPD SET OPERATOR='" + strXsqr + "',RESP_DEPT='" + strXsqrDep
                            + "' WHERE MA_CON_NO='" + strConno + "' OR CON_NO='"+ strConno + "'";
                    DBSql.update(updSql3);
                    //处理对公报销业务
//                    String updSqDGM = "UPDATE BO_EU_APMGT_DGM SET OPERATOR='" + strXsqr + "',OPERATOR_DEPARTMENT='" + strXsqrDep
//                    		+ "' WHERE CONTRACT_NUMBER='" + strConno + "'";
//                    DBSql.update(updSqDGM);
//                    String updSqBXM = "UPDATE BO_TJ_YC_FKBX_M SET JBR='" + strXsqr + "',JBRBM='" + strXsqrDep
//                    		+ "' WHERE HTDH='" + strConno + "'";
//                    DBSql.update(updSqBXM);
                     }
                String dictSqls = "SELECT ID FROM  VIEW_EU_TJHTGLP_SPD where SPDH='"+SPDH+"' ";
     		        
      			   System.err.println("fygl1.event.htlsTaskAfterComplete_dictSqlsssssss:"+dictSqls);
      			 List<RowMap>  dictRowMapss = DBSql.getMaps(dictSqls);
      				 if  (dictRowMapss != null && dictRowMapss.size() > 0) {
      					 for (RowMap enterpriseBos : dictRowMapss) { 
                     
                     BO bo = new BO();
                      //审批单号
                      bo.set("SPDH",SPDH);
		              //起草身份
		              bo.set("QCSF",QCSF);
		              //角色ID
		              bo.set("JSID",JSID);
		              //部门ID
		              bo.set("BMID",BMID);
		              //合同ID
		              bo.set("HTID",enterpriseBos.getString("ID"));
		              //插入变更记录
		              SDK.getBOAPI().create("BO_EU_HTQCPZ", bo,bindId,strXsqr);
		              }
      					 }
                }
            }else{
            String strYjbr = boHtjbrth.getString("OPERATOR_NEW");
            System.out.println("com.tojoy.apps.fygl1.event.htHjbrProcessCompletedF_strYjbr:"+strYjbr);
            String strXjbrSql = "update BO_TJ_HTSQJL set OPERATOR='" + strXsqr + "',RESP_DEPT='" + strXsqrDep
                    + "' where OPERATOR='" + strYjbr + "'";
            DBSql.update(strXjbrSql);

            String updSql = "UPDATE BO_EU_TJHTGLP_SPD SET OPERATOR='" + strXsqr + "' ,RESP_DEPT='" + strXsqrDep + "' WHERE OPERATOR = '"
                    + strYjbr + "'";
            DBSql.update(updSql);
            String updSql1 = "UPDATE BO_EU_HT_MAIN SET JBR='" + strUserNm + "' ,JBRID='" + strXsqr + "' WHERE JBRID = '"
            		+ strYjbr + "'";
            DBSql.update(updSql1);
            String updSql2 = "UPDATE BO_EU_HTTZ_MAIN SET JBR='" + strUserNm + "' ,JBRID='" + strXsqr
                    + "' WHERE JBRID = '" + strYjbr + "'";
            DBSql.update(updSql2);
            String updSql3 = "UPDATE BO_EU_TJHTGLP_SPD SET OPERATOR='" + strXsqr + "',RESP_DEPT='" + strXsqrDep
                    + "' WHERE OPERATOR='" + strYjbr + "'";
            DBSql.update(updSql3);
            }
        }else{
           // List<BO> lsBoHtthrec = ctx.getBOQuery("BO_TJ_HTTHREC").list();

     
            if  (dictRowMaps != null && dictRowMaps.size() > 0) {
            for (RowMap boData : dictRowMaps) {
                String strConno = boData.getString("CON_NO");
                String SPDH = boData.getString("SPDH");
                 if(strConno==null||strConno.isEmpty()){
                	    String updSql = "UPDATE BO_EU_TJHTGLP_SPD SET OPERATOR='" + strXsqr + "',RESP_DEPT='" + strXsqrDep
                                + "' WHERE SPDH='" + SPDH + "'";
                        DBSql.update(updSql);
                	 
                 }else{                        
                String strXjbrSql = "update BO_TJ_HTSQJL set OPERATOR='" + strXsqr + "',RESP_DEPT='" + strXsqrDep
                        + "' where CON_NO='" + strConno + "' OR MA_CON_NO='" + strConno + "'";
                DBSql.update(strXjbrSql);
                String updSql1 = "UPDATE BO_EU_HT_MAIN SET JBR='" + strUserNm + "' ,JBRID='" + strXsqr
                        + "' WHERE CONTRACTNO = '" + strConno + "'";
                DBSql.update(updSql1);
                String updSql2 = "UPDATE BO_EU_HTTZ_MAIN SET JBR='" + strUserNm + "' ,JBRID='" + strXsqr
                        + "' WHERE CONTRACTNO = '" + strConno + "'";
                DBSql.update(updSql2);
                String updSql3 = "UPDATE BO_EU_TJHTGLP_SPD SET OPERATOR='" + strXsqr + "',RESP_DEPT='" + strXsqrDep
                        + "' WHERE MA_CON_NO='" + strConno + "' OR CON_NO='"+ strConno + "'";
                DBSql.update(updSql3);
                //处理对公报销业务
//                String updSqDGM = "UPDATE BO_EU_APMGT_DGM SET OPERATOR='" + strXsqr + "',OPERATOR_DEPARTMENT='" + strXsqrDep
//                		+ "' WHERE CONTRACT_NUMBER='" + strConno + "'";
//                DBSql.update(updSqDGM);
//                String updSqBXM = "UPDATE BO_TJ_YC_FKBX_M SET JBR='" + strXsqr + "',JBRBM='" + strXsqrDep
//                		+ "' WHERE HTDH='" + strConno + "'";
//                DBSql.update(updSqBXM);
                
                String dictSqls = "SELECT ID FROM  VIEW_EU_TJHTGLP_SPD where SPDH='"+SPDH+"' ";
 		        
      			   System.err.println("fygl1.event.htlsTaskAfterComplete_dictSqlsssssss:"+dictSqls);
      			 List<RowMap>  dictRowMapss = DBSql.getMaps(dictSqls);
      				 if  (dictRowMapss != null && dictRowMapss.size() > 0) {
      					 for (RowMap enterpriseBos : dictRowMapss) { 
                     
                     BO bo = new BO();
                      //审批单号
                      bo.set("SPDH",SPDH);
		              //起草身份
		              bo.set("QCSF",QCSF);
		              //角色ID
		              bo.set("JSID",JSID);
		              //部门ID
		              bo.set("BMID",BMID);
		              //合同ID
		              bo.set("HTID",enterpriseBos.getString("ID"));
		              //插入变更记录
		              SDK.getBOAPI().create("BO_EU_HTQCPZ", bo,bindId,strXsqr);
		              }
      					 }
                 }
//            
            }
        }
    }
        
        
        
   }
}
