package com.awspaas.user.apps.tjhtgl.conutroller;


import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.bpmn.constant.ProcessRuntimeConst;
import com.actionsoft.bpms.bpmn.engine.model.run.delegate.ProcessInstance;
import com.actionsoft.bpms.bpmn.engine.model.run.delegate.TaskInstance;
import com.actionsoft.bpms.commons.database.RowMap;
import com.actionsoft.bpms.commons.formfile.model.delegate.FormFile;
import com.actionsoft.bpms.commons.mvc.view.ResponseObject;
import com.actionsoft.bpms.server.RequestParams;
import com.actionsoft.bpms.server.UserContext;
import com.actionsoft.bpms.server.bind.annotation.Controller;
import com.actionsoft.bpms.server.bind.annotation.Mapping;
import com.actionsoft.bpms.server.fs.DCContext;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.bpms.util.UtilDate;
import com.actionsoft.bpms.util.UtilString;
import com.actionsoft.sdk.local.SDK;
import com.alipay.sofa.common.profile.StringUtil;
import com.awspaas.user.apps.tjhtgl1.Const.tjhtglConst;

@Controller
public class DataToQXController {

    
	 /* ID  数据唯一标识
     * */
    @Mapping("com.awspaas.user.apps.gblc.FileGetDa_LIST")
    public String FileGetDa_LIST(String BINDID,String fj,String tablename) {
        ResponseObject ro = ResponseObject.newOkResponse();
        
        if(tablename==null||tablename.isEmpty()){
        	tablename="VIEW_EU_TJHTGLP_SPD";
        }
        // 合同附件
        String strLsHtfjSql = "select ID,"+fj+" from "+tablename+" where BINDID='" +BINDID
                + "' and ("+fj+" is not null )";
        List<RowMap> lsLsHtfj = DBSql.getMaps(strLsHtfjSql, new Object[] {});
        
     // 附件
        JSONArray jaFjs = new JSONArray();
        if (lsLsHtfj.size() > 0) {
            for (RowMap rmLsHtfj : lsLsHtfj) {
                if (!UtilString.isEmpty(rmLsHtfj.get(fj))) {
                    // 附件url
                    List<FormFile> lsFF = SDK.getBOAPI().getFiles(rmLsHtfj.getString("ID"), fj);
                    if (lsFF.size() > 0) {
                        for (int m = 0; m < lsFF.size(); m++) {
                            JSONObject joFjData = new JSONObject();
                            FormFile iform = lsFF.get(m);
                            DCContext dccFile = SDK.getBOAPI().getFileDCContext(iform);
                            joFjData.put("fileurl", dccFile.getDownloadURL().substring(1));
                            jaFjs.add(joFjData);
                        }
                    }
                    ro.put("res", jaFjs);
                }
            } 
        }  
        return ro.toString();  
    }
	
	
	
    /*DEPARTMENTNAME  部门名称
     * HSDW_SHORT_NM       单位简称
     * HSDW_SHORT_CD       单位简码   
     * */
    @Mapping("com.awspaas.user.apps.gblc.GetDa_LIST")
    public String getDaList(String DEPARTMENTNAME, String HSDW_SHORT_NM, String HSDW_SHORT_CD) {
        ResponseObject ro = ResponseObject.newOkResponse();
        
        String sql="select COUNT(*) from  BO_TJ_TJFRDW_DA where  HSDW_SHORT_NM='"+HSDW_SHORT_NM+"'";
        
        String sql1="select COUNT(*) from  BO_TJ_TJFRDW_DA where HSDW_SHORT_CD='"+HSDW_SHORT_CD+"'";
        
        String count=DBSql.getString(sql);
        String count1=DBSql.getString(sql1);
        
        System.err.println("com.awspaas.user.apps.gblc.GetDa_LIST_sql:"+sql);
        if(count.equals("0")&&count1.equals("0")){
        	
        	  ro.put("res", "T");
        }else{
        	
        	  ro.put("res", "F");
        }
        return ro.toString();
    }
   
    
    /*sqlValue  sql
     * 
     * */
    @Mapping("com.awspaas.user.apps.gblc.sqlValue")
    public String getsqlValue(String sql) {
        ResponseObject ro = ResponseObject.newOkResponse();
    
        	
        ro.put("res", SDK.getRuleAPI().executeAtScript("@sqlValue("+sql+")"));
        return ro.toString();
    }
    
    /*UserContext     用户实体
     * params         参数
     *        com.awspaas.user.apps.tjhtgl.htordjChangeT  变更
     * */
    @Mapping("com.awspaas.user.apps.tjhtgl.htordjChangeT")
    public String htordjChange(UserContext me, RequestParams params) {
        //bindid
    	String strChangePk = params.get("ChangePk");
        //经办人
    	String ope = params.get("ope");
        System.out.println(strChangePk);
        
        String strProcessdefid = params.get("strProcessdefid");
        //当前办理人
        String uid=me.getUID();
        
        
        ResponseObject ro = ResponseObject.newOkResponse();
        if(!ope.equals(uid)){
        	 ro.err("请联系当前合同的经办人发起变更流程！");
        	 return ro.toString();
        }
        BO boTjhtgl = SDK.getBOAPI().query("VIEW_EU_TJHTGLP_SPD").addQuery("BINDID=", strChangePk).detail();
        String strProcessDefid = boTjhtgl.getString("PROCESSDEFID");
		 String  MA_CON_NO=boTjhtgl.getString("MA_CON_NO");
         if(MA_CON_NO.isEmpty()){
         	MA_CON_NO=boTjhtgl.getString("CON_NO");
         }
         String isok=DBSql.getString("SELECT count(*) from  VIEW_EU_TJHTGLP_SPD  where (MA_CON_NO='"+MA_CON_NO+"' or CON_NO='"+MA_CON_NO+"') and isend='0'");
    	 if(!isok.equals("0")){
    		 ro.err("有正在变更中的流程请变更结束后再变更！");
     		return ro.toString(); 
    	 }
        
        
        try {
            ProcessInstance processBgyInst = SDK.getProcessAPI().getInstanceById(strChangePk);
            if (ProcessRuntimeConst.INST_STATE_END.equals(processBgyInst.getControlState())) {
//                BO boTjhtgl = SDK.getBOAPI().query("VIEW_EU_TJHTGLP_SPD").addQuery("BINDID=", strChangePk).detail();
//                String strProcessDefid = boTjhtgl.getString("PROCESSDEFID");
//                String  MA_CON_NO=boTjhtgl.getString("MA_CON_NO");
//                if(MA_CON_NO.isEmpty()){
//                	MA_CON_NO=boTjhtgl.getString("CON_NO");
//                }
                String strTitle = me.getUserName() + "发起的" + MA_CON_NO + "的合同和支付审批变更流程";
//                String strProcessdefid = "obj_a9475ba97cab4fa8a860fc0b6d006eb5";
//                String strAccount = me.getUID();
                ProcessInstance processInst=null;
                
                String ID =boTjhtgl.getId();
                //流程创建者部门标识  CREATEUSERDEPTID  CREATEUSERROLEID
                String createUserDeptId=DBSql.getString("SELECT createUserDeptId  from  WFC_PROCESS  WHERE id='"+strChangePk+"'");
                //流程创建者角色标识
                String createUserRoleId=DBSql.getString("SELECT createUserRoleId  from  WFC_PROCESS  WHERE id='"+strChangePk+"'");
                
                String cDeptId=DBSql.getString("SELECT ID  from  orgdepartment  WHERE id='"+createUserDeptId+"'");
                String cRoleId=DBSql.getString("SELECT ID  from  orgrole  WHERE id='"+createUserRoleId+"'");
                String close=DBSql.getString("SELECT CLOSED from  ORGDEPARTMENT  where  ID='"+createUserDeptId+"' ");
                if(cDeptId!=null&&cRoleId!=null&&!cDeptId.isEmpty()&&!cRoleId.isEmpty()&&close.equals("0")){
                
                	String state=DBSql.getString("SELECT COUNT(*) FROM  VIEW_EU_JZST where userid='"+uid+"' and ROLEID='"+createUserRoleId+"'  AND DEPARTMENTID='"+createUserDeptId+"'");
                	if(state.equals("0")){
                		 //流程创建者部门标识  CREATEUSERDEPTID  CREATEUSERROLEID
                        createUserDeptId=DBSql.getString("SELECT BMID from  BO_EU_HTQCPZ WHERE  HTID='"+ID+"'");
                       //流程创建者角色标识
                        createUserRoleId=DBSql.getString("SELECT JSID from  BO_EU_HTQCPZ WHERE  HTID='"+ID+"'");
                        
                         state=DBSql.getString("SELECT COUNT(*) FROM  VIEW_EU_JZST where userid='"+uid+"'  and ROLEID='"+createUserRoleId+"'  AND DEPARTMENTID='"+createUserDeptId+"'");
                        if(state.equals("0")){
                   		 ro.err("因组织架构调整,请到【合同业务】-【合同起草身份配置】节点配置新的身份用于流程发起。");
                     		return ro.toString(); 
                   		
                   	}
                		
                	}
               //根据部门标识角色标识 创建身份一致的表单数据
                processInst = SDK.getProcessAPI().createProcessInstance(strProcessdefid, uid, createUserDeptId, createUserRoleId, strTitle, null);
               
                }else{
                	
                	
                	
                    //流程创建者部门标识  CREATEUSERDEPTID  CREATEUSERROLEID
                     createUserDeptId=DBSql.getString("SELECT BMID from  BO_EU_HTQCPZ WHERE  HTID='"+ID+"'");
                    //流程创建者角色标识
                     createUserRoleId=DBSql.getString("SELECT JSID from  BO_EU_HTQCPZ WHERE  HTID='"+ID+"'");
                     
                     String state=DBSql.getString("SELECT COUNT(*) FROM  VIEW_EU_JZST where userid='"+uid+"'  and ROLEID='"+createUserRoleId+"'  AND DEPARTMENTID='"+createUserDeptId+"'");
                     if(state.equals("0")){
                		 ro.err("因组织架构调整,请到【合同业务】-【合同起草身份配置】节点配置新的身份用于流程发起。");
                  		return ro.toString(); 
                		
                	}
                     
                      
                }
                //根据部门标识角色标识 创建身份一致的表单数据
                processInst = SDK.getProcessAPI().createProcessInstance(strProcessdefid, uid, createUserDeptId, createUserRoleId, strTitle, null);
               
                TaskInstance taskInst = (TaskInstance) SDK.getProcessAPI().start(processInst).fetchActiveTasks().get(0);
                SDK.getProcessAPI().setTrash(processInst.getId(), false);
                SDK.getTaskAPI().setTrash(taskInst.getId(), false);

                if ("obj_8ce3d91e7fbe43a58336a91263618603".equals(strProcessDefid)||"obj_a9475ba97cab4fa8a860fc0b6d006eb5".equals(strProcessDefid)) {
                	
                	boTjhtgl = SDK.getBOAPI().query("BO_EU_TJHTGLP_SPD").addQuery("BINDID=", strChangePk).detail();
                   
            		  MA_CON_NO=boTjhtgl.getString("MA_CON_NO");
                     if(MA_CON_NO.isEmpty()){
                     	MA_CON_NO=boTjhtgl.getString("CON_NO");
                     }
                	
                	String JBRBMNM=SDK.getRuleAPI().executeAtScript("@departmentPathName(process,"+processInst.getId()+")");
                    SDK.getBOAPI().query("BO_EU_TJHTGLP_SPD").bindId(strChangePk).copyTo("BO_EU_TJHTGLP_SPD", processInst)
                            .removeMapping("KYYE").removeMapping("SIGN_DT").removeMapping("EFF_DT").removeMapping("EXP_DT").removeMapping("APPLY_TYPE").removeMapping("CON_NO").removeMapping("MEMO_MSG")
                            .removeMapping("OWNERSHIP").removeMapping("CON_PTY").removeMapping("REV_COMP").removeMapping("ARCHIVES_FILE").removeMapping("APPLY_TYPE")
                            .removeMapping("").removeMapping("").addNewData("MA_CON_NO",MA_CON_NO).addNewData("SQLX", "变更").addNewData("APV_ST", "草稿").addNewData("JBRBMNM", JBRBMNM).removeMapping("YWX").exec();
                    
                    
                    // 资金计划
                    List<BO> lsZjjh = SDK.getBOAPI().query("BO_EU_TJHTGLS_ZFP").bindId(strChangePk).list();
                    if (lsZjjh.size() > 0) {
                    	SDK.getBOAPI().query("BO_EU_TJHTGLS_ZFP").bindId(strChangePk).copyTo("BO_EU_TJHTGLS_ZFP", processInst).exec();
                    }                                                                                                                                                                                                                                                                                                                                                                                                                             
                    // 履约方
                    List<BO> lsQsf = SDK.getBOAPI().query("BO_EU_TJHTGLS_QSF").bindId(strChangePk).list();
                    if (lsQsf.size() > 0) {
                        SDK.getBOAPI().query("BO_EU_TJHTGLS_QSF").bindId(strChangePk).copyTo("BO_EU_TJHTGLS_QSF", processInst).exec();
                    }
                    // 执行跟踪(付款记录)
                    List<BO> lsZfr = SDK.getBOAPI().query("BO_EU_TJHTGLS_ZFR").bindId(strChangePk).list();
                    if (lsZfr.size() > 0) {
                        SDK.getBOAPI().query("BO_EU_TJHTGLS_ZFR").bindId(strChangePk).copyTo("BO_EU_TJHTGLS_ZFR", processInst).exec();
                    }
                    
                    // 执行跟踪(变更记录)
                    List<BO> lsBgr = SDK.getBOAPI().query("BO_EU_TJHTGLS_BGR").bindId(strChangePk).list();
                    if (lsBgr.size() > 0) {
                        SDK.getBOAPI().query("BO_EU_TJHTGLS_BGR").bindId(strChangePk).copyTo("BO_EU_TJHTGLS_BGR", processInst).exec();
                    }
                } else {
                	
                	

                	boTjhtgl = SDK.getBOAPI().query("BO_TJ_HTSQJL").addQuery("BINDID=", strChangePk).detail();
                   
            		  MA_CON_NO=boTjhtgl.getString("MA_CON_NO");
                     if(MA_CON_NO.isEmpty()){
                     	MA_CON_NO=boTjhtgl.getString("CON_NO");
                     }
                    BO boCreateTjht = new BO();
                   // boCreateTjht.set("REV_COMP", me.getUID());
                    String strJbrBmnm = SDK.getRuleAPI().executeAtScript("@getCreateUserPathnm(" + processInst.getId() + ")");
                    boCreateTjht.set("JBRBMNM", strJbrBmnm);
                    String strRespDept = SDK.getRuleAPI().executeAtScript("@getCreateUserPathid(" + processInst.getId() + ")");
                    boCreateTjht.set("RESP_DEPT", strRespDept);
//                    String strHsbmSql = "SELECT * FROM BO_TJ_TJFRDW_DA WHERE UNIFIED_CD='"
//                            + boTjhtgl.getString("REV_COMP") + "' or   HSDW_SHORT_NM='"+boTjhtgl.getString("REV_COMP")+"'";
//                    RowMap rmHsbm = DBSql.getMap(strHsbmSql, new Object[]{});
                    //boCreateTjht.set("REV_COMP", rmHsbm.getString("DEPARTMENTNAME"));
                    boCreateTjht.set("REV_COMP_PK", boTjhtgl.getString("UNIFIED_CD"));
//                    boCreateTjht.set("REV_COMP_JC", rmHsbm.getString("HSDW_SHORT_NM"));
//                    boCreateTjht.set("REV_COMP_JCID", rmHsbm.getString("HSDW_SHORT_CD"));
                    boCreateTjht.set("MA_CON_NO", MA_CON_NO);
                    boCreateTjht.set("SPDH", MA_CON_NO);
                    if (UtilString.isEmpty(boTjhtgl.get("WORKPLACE"))) {
                        boCreateTjht.set("WORKPLACE", boTjhtgl.getString("WORKPLACE"));
                        boCreateTjht.set("LEASE_ADD", boTjhtgl.getString("LEASE_ADD"));
                        boCreateTjht.set("LEASE_AREA", boTjhtgl.getString("LEASE_AREA"));
                        boCreateTjht.set("LEASE_START", boTjhtgl.getString("LEASE_START"));
                        boCreateTjht.set("LEASE_FINAL", boTjhtgl.getString("LEASE_FINAL"));
                        boCreateTjht.set("RENT_FREE", boTjhtgl.getString("RENT_FREE"));
                        boCreateTjht.set("MLY_RENT", boTjhtgl.getString("MLY_RENT"));
                        boCreateTjht.set("YR_RENT", boTjhtgl.getString("YR_RENT"));
                        boCreateTjht.set("JSFS", boTjhtgl.getString("JSFS"));
                        boCreateTjht.set("PAY_PERIOD", boTjhtgl.getString("PAY_PERIOD"));
                        boCreateTjht.set("LEASE_DEPOSIT", boTjhtgl.getString("LEASE_DEPOSIT"));
                    }
                    if (UtilString.isEmpty(boTjhtgl.get("CON_NM"))) {
                        boCreateTjht.set("CON_NM", boTjhtgl.getString("CON_NM"));
                        boCreateTjht.set("HTQSFH", 0);
                        boCreateTjht.set("CON_AMT", boTjhtgl.getString("CON_AMT"));
                        boCreateTjht.set("PRJ_NM_LVL1", boTjhtgl.getString("PRJ_NM_LVL1"));
                        boCreateTjht.set("PRJ_NM_LVL2", boTjhtgl.getString("PRJ_NM_LVL2"));
                        boCreateTjht.set("PRJ_NM_LVL3", boTjhtgl.getString("PRJ_NM_LVL3"));
                        boCreateTjht.set("PRJ_CODE", boTjhtgl.getString("PRJ_CODE"));
                        boCreateTjht.set("IS_KAIKOU", 0);
                        boCreateTjht.set("SIG", boTjhtgl.getString("SIG"));
                        boCreateTjht.set("COPIES", boTjhtgl.getString("COPIES"));
                        
                        
                        
                        //已付累计金额
       			     String strJehjSql = DBSql.getString("SELECT SUM(FKJEHJ) AS FKJEHJ FROM (" +
       	                        " SELECT SUM( CASE WHEN M.FKTYPE = '1' THEN M.FKJEHJ ELSE ( - 1 * M.FKJEHJ ) END ) AS FKJEHJ" +
       	                        " FROM BO_TJ_YC_FKBX_M M,WFC_PROCESS P" +
       	                        " WHERE M.BINDID = P.ID" +
       	                        " AND   P.CONTROLSTATE = 'end' AND M.PROCESSDEFID  in ('obj_fd6a8933299e4d4481e7dbd75ed0dadc','obj_6078c19f550143a19e936e40ca95f464')  " +
       	                        " AND M.HTDH = '" + MA_CON_NO + "'" +
       	                        " GROUP BY M.HTDH" +
       	                        " UNION ALL" +
       	                        " SELECT SUM( CASE WHEN M.PAYMENT_TYPE = '1' THEN M.TOTAL_PAYMENT ELSE ( - 1 * M.TOTAL_PAYMENT ) END ) AS FKJEHJ" +
       	                        " FROM BO_EU_APMGT_DGM M,WFC_PROCESS P" +
       	                        " WHERE M.BINDID = P.ID" +
       	                        " AND  P.CONTROLSTATE = 'end'  AND M.PROCESSDEFID in ('obj_e51d4f13cde74312abada482104e0c27','obj_865d8b46b8ac483c9c4d7020db7d8e86')" +
       	                        " AND M.CONTRACT_NUMBER = '" + MA_CON_NO + "'" +
       	                        " GROUP BY M.CONTRACT_NUMBER )");
       	              //冲销总额
       				     String cxJehjSql = DBSql.getString("SELECT SUM(BXJEHJ) AS BXJEHJ FROM (" +
       		                        " SELECT SUM( CASE WHEN M.YFTYPE = '1' THEN M.BXJEHJ ELSE ( - 1 * M.BXJEHJ ) END ) AS BXJEHJ" +
       		                        " FROM BO_TJ_YC_FKBX_M M,WFC_PROCESS P" +
       		                        " WHERE M.BINDID = P.ID" +
       		                        " AND   P.CONTROLSTATE = 'end' AND M.PROCESSDEFID  in ('obj_fd6a8933299e4d4481e7dbd75ed0dadc','obj_6078c19f550143a19e936e40ca95f464')  " +
       		                        " AND M.HTDH = '" + MA_CON_NO + "'" +
       		                        " GROUP BY M.HTDH" +
       		                        " UNION ALL" +
       		                        " SELECT SUM( CASE WHEN M.REIMBURSEMENT_TYPE = '1' THEN M.TOTAL_REIMBURSEMENT ELSE ( - 1 * M.TOTAL_REIMBURSEMENT ) END ) AS BXJEHJ" +
       		                        " FROM BO_EU_APMGT_DGM M,WFC_PROCESS P" +
       		                        " WHERE M.BINDID = P.ID" +
       		                        " AND  P.CONTROLSTATE = 'end'  AND M.PROCESSDEFID in ('obj_e51d4f13cde74312abada482104e0c27','obj_865d8b46b8ac483c9c4d7020db7d8e86')" +
       		                        " AND M.CONTRACT_NUMBER = '" + MA_CON_NO + "'" +
       		                        " GROUP BY M.CONTRACT_NUMBER )");
       				    BigDecimal bdInvoAmt=null;
       				    BigDecimal bdOccAmt=null;
       				    BigDecimal bdUninAmt=null;
    			    	 if(strJehjSql!=null&&!strJehjSql.equals("null")&&!strJehjSql.isEmpty()){
    			    	 
                        //已付累计金额
                        boCreateTjht.set("OCCURRED_AMT", strJehjSql);
                        bdOccAmt = new BigDecimal(boTjhtgl.getString("OCCURRED_AMT"));  
    			    	 }
    			    	 if(cxJehjSql!=null&&!cxJehjSql.equals("null")&&!cxJehjSql.isEmpty()){
                        //冲销总额
                        boCreateTjht.set("INVOICE_AMT", cxJehjSql);
                         bdInvoAmt = new BigDecimal(boTjhtgl.getString("INVOICE_AMT"));
                        //应冲金额
    			    	 }
    			    	 if(bdInvoAmt!=null&&bdOccAmt!=null){
    			    	 bdUninAmt = bdOccAmt.subtract(bdInvoAmt);
    			    	 boCreateTjht.set("UNINVOICED_AMT", bdUninAmt);
    			    	 }
                    }
                    //boCreateTjht.set("APPLY_TYPE", "3");
                    boCreateTjht.set("SQLX", "变更");
                    boCreateTjht.set("APV_ST", "草稿");
                	boCreateTjht.set("KYYE", "0");
    				boCreateTjht.set("SIGN_DT", "");
    				boCreateTjht.set("EFF_DT", "");
    				boCreateTjht.set("EXP_DT", "");
                    SDK.getBOAPI().create("BO_EU_TJHTGLP_SPD", boCreateTjht, processInst, me);
                     
                    // 履约方
                    List<BO> lsQsf = SDK.getBOAPI().query("BO_TJ_HTQYF").bindId(strChangePk).list();
                    if (lsQsf.size() > 0) {
                        List<BO> lsQsfData = new ArrayList<BO>();
                        for (BO boQsfData : lsQsf) {
                            BO boHtqsf = new BO();
                            boHtqsf.set("CUST_NM", boQsfData.getString("CUST_NM"));
                            boHtqsf.set("SIGNER", boQsfData.getString("SIGNER"));
                            boHtqsf.set("CUST_CODE", boQsfData.getString("CUST_CODE"));
                            boHtqsf.set("CUSTSUPPROP", boQsfData.getString("CUSTSUPPROP"));
                            lsQsfData.add(boHtqsf);
                        }
                        SDK.getBOAPI().create("BO_EU_TJHTGLS_QSF", lsQsfData, processInst, me);
                    }

                    // 执行跟踪(付款记录)
//                    List<BO> lsZfr = SDK.getBOAPI().query("BO_TJ_SJFKJL").bindId(strChangePk).list();
//                    if (lsZfr.size() > 0) {
//                        List<BO> lsZfrData = new ArrayList<BO>();
//                        for (BO boZfrData : lsZfrData) {
//                            BO boZfr = new BO();
//                            boZfr.set("DJBH", boZfrData.getString("DJBH"));
//                            boZfr.set("FKJEHJ", boZfrData.getString("FKJEHJ"));
//                            boZfr.set("BXJEHJ", boZfrData.getString("BXJEHJ"));
//                            String strFkrqSql = "select ZFRQ from BO_TJ_YC_FKBX_M where DJBH='" + boZfrData.getString("DJBH") + "'";
//                            String strFkrq = DBSql.getString(strFkrqSql);
//                            boZfr.set("FK_DATE", strFkrq);
//                            lsZfrData.add(boZfr);
//                        }
//                        SDK.getBOAPI().create("BO_EU_TJHTGLS_ZFR", lsZfrData, processInst, me);
//                    }
                    
                    String ETSql = "SELECT CREATEDATE,FKJEHJ,BXJEHJ,DJBH FROM (" +
	                        " SELECT M.CREATEDATE,M.FKJEHJ,M.BXJEHJ,M.DJBH" +
	                        " FROM BO_TJ_YC_FKBX_M M,WFC_PROCESS P" +
	                        " WHERE M.BINDID = P.ID" +
	                        " AND   P.CONTROLSTATE = 'end' AND M.PROCESSDEFID  in ('obj_fd6a8933299e4d4481e7dbd75ed0dadc','obj_6078c19f550143a19e936e40ca95f464')  " +
	                        " AND M.HTDH = '" + MA_CON_NO + "'" +
	                        " " +
	                        " UNION ALL" +
	                        " SELECT  M.CREATEDATE,M.TOTAL_PAYMENT AS FKJEHJ,M.TOTAL_REIMBURSEMENT AS BXJEHJ,M.DOCUMENT_NUMBER AS DJBH" +
	                        " FROM BO_EU_APMGT_DGM M,WFC_PROCESS P" +
	                        " WHERE M.BINDID = P.ID" +
	                        " AND  P.CONTROLSTATE = 'end'  AND M.PROCESSDEFID in ('obj_e51d4f13cde74312abada482104e0c27','obj_865d8b46b8ac483c9c4d7020db7d8e86')" +
	                        " AND M.CONTRACT_NUMBER = '" + MA_CON_NO + "'" +
	                        ")";
		         
		         
		         
		         List<RowMap> dataLists = DBSql.getMaps(ETSql);
		         if  (dataLists != null && dataLists.size() > 0) {
		 			 for (RowMap rowMaps : dataLists) {
		 				   
		 				 BO boZfr = new BO();
		                    boZfr.set("DJBH", rowMaps.getString("DJBH"));
		                    boZfr.set("FKJEHJ", rowMaps.getString("FKJEHJ"));
		                    boZfr.set("BXJEHJ", rowMaps.getString("BXJEHJ"));
		                    boZfr.set("FK_DATE", rowMaps.getString("CREATEDATE"));
		                    boZfr.set("STATE", "T");
		                    SDK.getBOAPI().create("BO_EU_TJHTGLS_ZFR", boZfr, processInst, me);
		 			    }
		 			 }
                    
                    
                    
                    // 执行跟踪(变更记录)
                    List<BO> lsBgr = SDK.getBOAPI().query("BO_TJ_HTSQPC").bindId(strChangePk).list();
                    if (lsBgr.size() > 0) {
                        List<BO> lsBgrData = new ArrayList<BO>();
                        for (BO boBgrData : lsBgrData) {
                            BO boBgr = new BO();
                            boBgr.set("CHANGE_DATE", boBgrData.getCreateDate());
                            boBgr.set("OPERATOR", boBgrData.getCreateUser());
                            boBgr.set("MA_CON_NO", boBgrData.getString("MA_CON_NO"));
                            boBgr.set("CON_NO", boBgrData.getString("CON_NO"));
                            boBgr.set("APV_BINDID", boBgrData.getString("APV_BINDID"));
                            lsBgrData.add(boBgr);
                        }
                        SDK.getBOAPI().create("BO_EU_TJHTGLS_BGR", lsBgrData, processInst, me);
                    }
                }

                // 增加新的变更记录
//                BO boTjhtbgr = new BO();
//                Date dSysRq = new Date();
//                String strDjcjrq = UtilDate.datetimeFormat(dSysRq, "yyyy-MM-dd HH:mm:ss");
//                boTjhtbgr.set("APV_BINDID", strChangePk);
//                boTjhtbgr.set("CHANGE_DATE", strDjcjrq);
//                boTjhtbgr.set("OPERATOR", boTjhtgl.getString("OPERATOR"));
//                boTjhtbgr.set("MA_CON_NO", boTjhtgl.getString("MA_CON_NO"));
//                boTjhtbgr.set("CON_NO", boTjhtgl.getString("CON_NO"));
//                SDK.getBOAPI().create("BO_EU_TJHTGLS_BGR", boTjhtbgr, processInst, me);

                String strFormUrl = SDK.getFormAPI().getFormURL("", me.getSessionId(), processInst.getId(), taskInst.getId(),
                        1, "", "", "");
                JSONObject joUrl = new JSONObject();
                joUrl.put("formUrl", strFormUrl);
                ro.ok("合同和支付审批变更发起成功!");
                ro.setData(joUrl);
            } else {
                ro.err("当前单据的流程未结束，不能发起变更流程！");
            }
        } catch (Exception ex) {
            ro.err(ex);
        }
        return ro.toString();
    }
    
    
    /*UserContext     用户实体
     * params         参数
     *        com.awspaas.user.apps.tjhtgl.htordjChangeT    补充合同
     * */
    @Mapping("com.awspaas.user.apps.tjhtgl.htordjChangeBC")
    public String htordjBc(UserContext me, RequestParams params) {
    	//bindid
    	String strChangePk = params.get("ChangePk");
    	//经办人
    	String ope = params.get("ope");
    	//经办人
    	String strProcessdefid = params.get("strProcessdefid");
    	System.out.println(strChangePk);
    	//当前办理人
    	String uid=me.getUID();
    	
    	
    	
    	ResponseObject ro = ResponseObject.newOkResponse();
    	if(!ope.equals(uid)){
    		ro.err("请联系当前合同的经办人发起补充流程！");
    		return ro.toString();
    	}
    	
    	
    	BO boTjhtgl = SDK.getBOAPI().query("VIEW_EU_TJHTGLP_SPD").addQuery("BINDID=", strChangePk).detail();
		String strProcessDefid = boTjhtgl.getString("PROCESSDEFID");
		 String  MA_CON_NO=boTjhtgl.getString("MA_CON_NO");
		 //有无合同
		 String  SFFHTJH=boTjhtgl.getString("SFFHTJH");
		 if(SFFHTJH.equals("0")){
			 ro.err("有合同的请发起合同变更！");
	       		return ro.toString(); 
		 }
         if(MA_CON_NO.isEmpty()){
         	MA_CON_NO=boTjhtgl.getString("CON_NO");
         }
         
         String isok=DBSql.getString("SELECT count(*) from  VIEW_EU_TJHTGLP_SPD  where (MA_CON_NO='"+MA_CON_NO+"' or CON_NO='"+MA_CON_NO+"') and isend='0'");
      	 if(!isok.equals("0")){
      		 ro.err("有正在变更中的流程请变更结束后再补签！");
       		return ro.toString(); 
      	 }
//         String isok=DBSql.getString("SELECT count(*) from  BO_EU_TJHTGLP_SPD  where MA_CON_NO='"+MA_CON_NO+"' or CON_NO='"+MA_CON_NO+"' and isend='0'");
//    	 if(!isok.equals("0")){
//    		 ro.err("有正在变更中的流程请变更结束后再变更！");
//     		return ro.toString(); 
//    	 }
    	
    	try {
    		ProcessInstance processBgyInst = SDK.getProcessAPI().getInstanceById(strChangePk);
    		if (ProcessRuntimeConst.INST_STATE_END.equals(processBgyInst.getControlState())) {
    			
    			String strTitle = me.getUserName() + "发起的" + MA_CON_NO + "的合同和支付审批变更流程";
    			//String strProcessdefid = "obj_a9475ba97cab4fa8a860fc0b6d006eb5";
//    			String strAccount = me.getUID();
//    		    //流程创建者部门标识
//                String createUserDeptId=DBSql.getString("SELECT CREATEUSERDEPTID from  wfc_process WHERE  ID='"+strChangePk+"'");
//                //流程创建者角色标识
//                String createUserRoleId=DBSql.getString("SELECT CREATEUSERROLEID from  wfc_process WHERE  ID='"+strChangePk+"'");
//                //根据部门标识角色标识 创建身份一致的表单数据
//                ProcessInstance processInst = SDK.getProcessAPI().createProcessInstance(strProcessdefid, uid, createUserDeptId, createUserRoleId, strTitle, null);
//    			
    			  String ID =boTjhtgl.getId();
                  ProcessInstance processInst=null;
                  //流程创建者部门标识  CREATEUSERDEPTID  CREATEUSERROLEID
                  String createUserDeptId=DBSql.getString("SELECT createUserDeptId  from  WFC_PROCESS  WHERE id='"+strChangePk+"'");
                  //流程创建者角色标识
                  String createUserRoleId=DBSql.getString("SELECT createUserRoleId  from  WFC_PROCESS  WHERE id='"+strChangePk+"'");
                  
                  String cDeptId=DBSql.getString("SELECT ID  from  orgdepartment  WHERE id='"+createUserDeptId+"'");
                  String cRoleId=DBSql.getString("SELECT ID  from  orgrole  WHERE id='"+createUserRoleId+"'");
                  String close=DBSql.getString("SELECT CLOSED from  ORGDEPARTMENT  where  ID='"+createUserDeptId+"' ");
                  if(cDeptId!=null&&cRoleId!=null&&!cDeptId.isEmpty()&&!cRoleId.isEmpty()&&close.equals("0")){
                  //根据部门标识角色标识 创建身份一致的表单数据
                	  
                   
                  	String state=DBSql.getString("SELECT COUNT(*) FROM  VIEW_EU_JZST where userid='"+uid+"' and ROLEID='"+createUserRoleId+"'  AND DEPARTMENTID='"+createUserDeptId+"'");
                	if(state.equals("0")){
                		 //流程创建者部门标识  CREATEUSERDEPTID  CREATEUSERROLEID
                        createUserDeptId=DBSql.getString("SELECT BMID from  BO_EU_HTQCPZ WHERE  HTID='"+ID+"'");
                       //流程创建者角色标识
                        createUserRoleId=DBSql.getString("SELECT JSID from  BO_EU_HTQCPZ WHERE  HTID='"+ID+"'");
                        
                         state=DBSql.getString("SELECT COUNT(*) FROM  VIEW_EU_JZST where userid='"+uid+"'  and ROLEID='"+createUserRoleId+"'  AND DEPARTMENTID='"+createUserDeptId+"'");
                        if(state.equals("0")){
                   		 ro.err("因组织架构调整,请到【合同业务】-【合同起草身份配置】节点配置新的身份用于流程发起。");
                     		return ro.toString(); 
                   		
                     	}
                	}   
                  processInst = SDK.getProcessAPI().createProcessInstance(strProcessdefid, uid, createUserDeptId, createUserRoleId, strTitle, null);
                  }else{
                  	
                     
                      //流程创建者部门标识  CREATEUSERDEPTID  CREATEUSERROLEID
                       createUserDeptId=DBSql.getString("SELECT BMID from  BO_EU_HTQCPZ WHERE  HTID='"+ID+"'");
                      //流程创建者角色标识
                       createUserRoleId=DBSql.getString("SELECT JSID from  BO_EU_HTQCPZ WHERE  HTID='"+ID+"'");
                       if(!createUserDeptId.isEmpty()&&!createUserRoleId.isEmpty()){
                           //根据部门标识角色标识 创建身份一致的表单数据
                    	   
                           String state=DBSql.getString("SELECT COUNT(*) FROM  VIEW_EU_JZST where userid='"+uid+"'  and ROLEID='"+createUserRoleId+"'  AND DEPARTMENTID='"+createUserDeptId+"'");
                           if(state.equals("0")){
                      		 //流程创建者部门标识  CREATEUSERDEPTID  CREATEUSERROLEID
                               createUserDeptId=DBSql.getString("SELECT BMID from  BO_EU_HTQCPZ WHERE  HTID='"+ID+"'");
                              //流程创建者角色标识
                               createUserRoleId=DBSql.getString("SELECT JSID from  BO_EU_HTQCPZ WHERE  HTID='"+ID+"'");
                               
                                state=DBSql.getString("SELECT COUNT(*) FROM  VIEW_EU_JZST where userid='"+uid+"'  and ROLEID='"+createUserRoleId+"'  AND DEPARTMENTID='"+createUserDeptId+"'");
                               if(state.equals("0")){
                          		 ro.err("因组织架构调整,请到【合同业务】-【合同起草身份配置】节点配置新的身份用于流程发起。");
                            		return ro.toString(); 
                          		
                            	}
                      		
                      	}
                           processInst = SDK.getProcessAPI().createProcessInstance(strProcessdefid, uid, createUserDeptId, createUserRoleId, strTitle, null);
                           }else{
                            processInst = SDK.getProcessAPI().createBOProcessInstance(strProcessdefid, uid, strTitle);
                           }
                  }
                  
                
                
                TaskInstance taskInst = (TaskInstance) SDK.getProcessAPI().start(processInst).fetchActiveTasks().get(0);
    			SDK.getProcessAPI().setTrash(processInst.getId(), false);
    			SDK.getTaskAPI().setTrash(taskInst.getId(), false);
    			
    			if ("obj_a9475ba97cab4fa8a860fc0b6d006eb5".equals(strProcessDefid)) {
    				
    				String JBRBMNM=SDK.getRuleAPI().executeAtScript("@departmentPathName(process,"+processInst.getId()+")");
    				SDK.getBOAPI().query("BO_EU_TJHTGLP_SPD").bindId(strChangePk).copyTo("BO_EU_TJHTGLP_SPD", processInst).removeMapping("SFBQ").removeMapping("ARCHIVES_FILE").removeMapping("ARCHIVES_FILE")
    				.addNewData("APPLY_TYPE", "1").addNewData("SQLX", "补充").addNewData("APV_ST", "草稿").addNewData("SFFHTJH", "0").addNewData("JBRBMNM", JBRBMNM).removeMapping("YWX").exec();
    				
    				 // 资金计划
                    List<BO> lsZjjh = SDK.getBOAPI().query("BO_EU_TJHTGLS_ZFP").bindId(strChangePk).list();
                    if (lsZjjh.size() > 0) {
                    	SDK.getBOAPI().query("BO_EU_TJHTGLS_ZFP").bindId(strChangePk).copyTo("BO_EU_TJHTGLS_ZFP", processInst).exec();
                    }
    				// 履约方
    				List<BO> lsQsf = SDK.getBOAPI().query("BO_EU_TJHTGLS_QSF").bindId(strChangePk).list();
    				if (lsQsf.size() > 0) {
    					SDK.getBOAPI().query("BO_EU_TJHTGLS_QSF").bindId(strChangePk).copyTo("BO_EU_TJHTGLS_QSF", processInst).exec();
    				}
    				// 执行跟踪(付款记录)
    				List<BO> lsZfr = SDK.getBOAPI().query("BO_EU_TJHTGLS_ZFR").bindId(strChangePk).list();
    				if (lsZfr.size() > 0) {
    					SDK.getBOAPI().query("BO_EU_TJHTGLS_ZFR").bindId(strChangePk).copyTo("BO_EU_TJHTGLS_ZFR", processInst).exec();
    				}
    				// 执行跟踪(变更记录)
    				List<BO> lsBgr = SDK.getBOAPI().query("BO_EU_TJHTGLS_BGR").bindId(strChangePk).list();
    				if (lsBgr.size() > 0) {
    					SDK.getBOAPI().query("BO_EU_TJHTGLS_BGR").bindId(strChangePk).copyTo("BO_EU_TJHTGLS_BGR", processInst).exec();
    				}
    			} else {
    				BO boCreateTjht = new BO();
//    				boCreateTjht.set("REV_COMP", me.getUID());
    				String strJbrBmnm = SDK.getRuleAPI().executeAtScript("@getCreateUserPathnm(" + processInst.getId() + ")");
    				boCreateTjht.set("JBRBMNM", strJbrBmnm);
    				String strRespDept = SDK.getRuleAPI().executeAtScript("@getCreateUserPathid(" + processInst.getId() + ")");
    				boCreateTjht.set("RESP_DEPT", strRespDept);
//    				   String strHsbmSql = "SELECT * FROM BO_TJ_TJFRDW_DA WHERE UNIFIED_CD='"
//                               + boTjhtgl.getString("REV_COMP") + "' or   HSDW_SHORT_NM='"+boTjhtgl.getString("REV_COMP")+"'";
//                       RowMap rmHsbm = DBSql.getMap(strHsbmSql, new Object[]{});
//                       boCreateTjht.set("REV_COMP", rmHsbm.getString("DEPARTMENTNAME"));
//                       boCreateTjht.set("REV_COMP_PK", boTjhtgl.getString("UNIFIED_CD"));
//                       boCreateTjht.set("REV_COMP_JC", rmHsbm.getString("HSDW_SHORT_NM"));
//                       boCreateTjht.set("REV_COMP_JCID", rmHsbm.getString("HSDW_SHORT_CD"));
    			       boCreateTjht.set("MA_CON_NO", MA_CON_NO);
    			       
    			       String CON_TYPE_NM=DBSql.getString("SELECT CON_TYPE_NM  from  BO_TJ_HTSQJL  where  bindid='"+strChangePk+"'");
    			       String CON_TYPE_NM1=DBSql.getString("SELECT DJ_TYPE_NM  from  BO_EU_TJHTGL_DJTYPE  where  DJ_TYPE_NM like '%"+CON_TYPE_NM+"%'");
    			       String CON_CATEGORY=DBSql.getString("SELECT DJ_CATEGORY  from  BO_EU_TJHTGL_DJTYPE  where  DJ_TYPE_NM like '%"+CON_TYPE_NM+"%'");
    			       
    			       boCreateTjht.set("CON_TYPE_NM", CON_TYPE_NM1);
    			       boCreateTjht.set("CON_CATEGORY", CON_CATEGORY);
    				if (UtilString.isEmpty(boTjhtgl.get("WORKPLACE"))) {
    					boCreateTjht.set("WORKPLACE", boTjhtgl.getString("WORKPLACE"));
    					boCreateTjht.set("LEASE_ADD", boTjhtgl.getString("LEASE_ADD"));
    					boCreateTjht.set("LEASE_AREA", boTjhtgl.getString("LEASE_AREA"));
    					boCreateTjht.set("LEASE_START", boTjhtgl.getString("LEASE_START"));
    					boCreateTjht.set("LEASE_FINAL", boTjhtgl.getString("LEASE_FINAL"));
    					boCreateTjht.set("RENT_FREE", boTjhtgl.getString("RENT_FREE"));
    					boCreateTjht.set("MLY_RENT", boTjhtgl.getString("MLY_RENT"));
    					boCreateTjht.set("YR_RENT", boTjhtgl.getString("YR_RENT"));
    					boCreateTjht.set("JSFS", boTjhtgl.getString("JSFS"));
    					boCreateTjht.set("PAY_PERIOD", boTjhtgl.getString("PAY_PERIOD"));
    					boCreateTjht.set("LEASE_DEPOSIT", boTjhtgl.getString("LEASE_DEPOSIT"));
    				}
    				if (UtilString.isEmpty(boTjhtgl.get("CON_NM"))) {
    					boCreateTjht.set("CON_NM", boTjhtgl.getString("CON_NM"));
    					boCreateTjht.set("HTQSFH", 0);
    					boCreateTjht.set("CON_AMT", boTjhtgl.getString("CON_AMT"));
    					boCreateTjht.set("PRJ_NM_LVL1", boTjhtgl.getString("PRJ_NM_LVL1"));
    					boCreateTjht.set("PRJ_NM_LVL2", boTjhtgl.getString("PRJ_NM_LVL2"));
    					boCreateTjht.set("PRJ_NM_LVL3", boTjhtgl.getString("PRJ_NM_LVL3"));
    					boCreateTjht.set("PRJ_CODE", boTjhtgl.getString("PRJ_CODE"));
    					boCreateTjht.set("IS_KAIKOU", 0);
    					boCreateTjht.set("SIG", boTjhtgl.getString("SIG"));
    					boCreateTjht.set("COPIES", boTjhtgl.getString("COPIES"));
    					boCreateTjht.set("OCCURRED_AMT", boTjhtgl.getString("OCCURRED_AMT"));
    					boCreateTjht.set("INVOICE_AMT", boTjhtgl.getString("INVOICE_AMT"));
    					BigDecimal bdOccAmt = new BigDecimal(boTjhtgl.getString("OCCURRED_AMT"));
    					BigDecimal bdInvoAmt = new BigDecimal(boTjhtgl.getString("INVOICE_AMT"));
    					BigDecimal bdUninAmt = bdOccAmt.subtract(bdInvoAmt);
    					boCreateTjht.set("UNINVOICED_AMT", bdUninAmt);
    				}
    				boCreateTjht.set("APPLY_TYPE", "1");
    				boCreateTjht.set("SQLX", "补充");
    				boCreateTjht.set("APV_ST", "草稿");
    				boCreateTjht.set("SFFHTJH", "0");
    				SDK.getBOAPI().create("BO_EU_TJHTGLP_SPD", boCreateTjht, processInst, me);
    				
    				// 履约方
    				List<BO> lsQsf = SDK.getBOAPI().query("BO_TJ_HTQYF").bindId(strChangePk).list();
    				if (lsQsf.size() > 0) {
    					List<BO> lsQsfData = new ArrayList<BO>();
    					for (BO boQsfData : lsQsf) {
    						BO boHtqsf = new BO();
    						boHtqsf.set("CUST_NM", boQsfData.getString("CUST_NM"));
    						boHtqsf.set("SIGNER", boQsfData.getString("SIGNER"));
    						boHtqsf.set("CUST_CODE", boQsfData.getString("CUST_CODE"));
    						boHtqsf.set("CUSTSUPPROP", boQsfData.getString("CUSTSUPPROP"));
    						lsQsfData.add(boHtqsf);
    					}
    					SDK.getBOAPI().create("BO_EU_TJHTGLS_QSF", lsQsfData, processInst, me);
    				}
    				
    				// 执行跟踪(付款记录)
    				List<BO> lsZfr = SDK.getBOAPI().query("BO_TJ_SJFKJL").bindId(strChangePk).list();
    				if (lsZfr.size() > 0) {
    					List<BO> lsZfrData = new ArrayList<BO>();
    					for (BO boZfrData : lsZfrData) {
    						BO boZfr = new BO();
    						boZfr.set("DJBH", boZfrData.getString("DJBH"));
    						boZfr.set("FKJEHJ", boZfrData.getString("FKJEHJ"));
    						boZfr.set("BXJEHJ", boZfrData.getString("BXJEHJ"));
    						String strFkrqSql = "select ZFRQ from BO_TJ_YC_FKBX_M where DJBH='" + boZfrData.getString("DJBH") + "'";
    						String strFkrq = DBSql.getString(strFkrqSql);
    						boZfr.set("FK_DATE", strFkrq);
    						lsZfrData.add(boZfr);
    					}
    					SDK.getBOAPI().create("BO_EU_TJHTGLS_ZFR", lsZfrData, processInst, me);
    				}
    				// 执行跟踪(变更记录)
    				List<BO> lsBgr = SDK.getBOAPI().query("BO_TJ_HTSQPC").bindId(strChangePk).list();
    				if (lsBgr.size() > 0) {
    					List<BO> lsBgrData = new ArrayList<BO>();
    					for (BO boBgrData : lsBgrData) {
    						BO boBgr = new BO();
    						boBgr.set("CHANGE_DATE", boBgrData.getCreateDate());
    						boBgr.set("OPERATOR", boBgrData.getCreateUser());
    						boBgr.set("MA_CON_NO", boBgrData.getString("MA_CON_NO"));
    						boBgr.set("CON_NO", boBgrData.getString("CON_NO"));
    						boBgr.set("APV_BINDID", boBgrData.getString("APV_BINDID"));
    						lsBgrData.add(boBgr);
    					}
    					SDK.getBOAPI().create("BO_EU_TJHTGLS_BGR", lsBgrData, processInst, me);
    				}
    			}
    			
    			// 增加新的变更记录
    			BO boTjhtbgr = new BO();
    			Date dSysRq = new Date();
    			String strDjcjrq = UtilDate.datetimeFormat(dSysRq, "yyyy-MM-dd HH:mm:ss");
    			boTjhtbgr.set("APV_BINDID", strChangePk);
    			boTjhtbgr.set("CHANGE_DATE", strDjcjrq);
    			boTjhtbgr.set("OPERATOR", boTjhtgl.getString("OPERATOR"));
    			boTjhtbgr.set("MA_CON_NO", MA_CON_NO);
    			boTjhtbgr.set("CON_NO", boTjhtgl.getString("CON_NO"));
    			SDK.getBOAPI().create("BO_EU_TJHTGLS_BGR", boTjhtbgr, processInst, me);
    			
    			String strFormUrl = SDK.getFormAPI().getFormURL("", me.getSessionId(), processInst.getId(), taskInst.getId(),
    					1, "", "", "");
    			JSONObject joUrl = new JSONObject();
    			joUrl.put("formUrl", strFormUrl);
    			ro.ok("合同和支付审批补充发起成功!");
    			ro.setData(joUrl);
    		} else {
    			ro.err("当前单据的流程未结束，不能发起补充流程！");
    		}
    	} catch (Exception ex) {
    		ro.err(ex);
    	}
    	return ro.toString();
    }
    
    
    @Mapping("com.awspaas.user.apps.tjhtgl.htordjCancelT")
    public String htordjCancel(UserContext me, RequestParams params) {
    	//bindid
        String strChangePk = params.get("ChangePk");
        ResponseObject ro = ResponseObject.newOkResponse();
        
        
        
        //经办人
    	String ope = params.get("ope");
        System.out.println(strChangePk);
        //当前办理人
        String uid=me.getUID();
        
        
       
        if(!ope.equals(uid)){
        	 ro.err("请联系当前合同的经办人发起作废流程！");
        	 return ro.toString();
        }
        
        
        try {
            String strNodeSql = "SELECT ACTIVITYDEFID FROM WFC_TASK WHERE CONTROLSTATE='active' AND TASKSTATE!=9 AND PROCESSINSTID='"
                    + strChangePk + "'";
            String strNodeId = DBSql.getString(strNodeSql);
            if (UtilString.isEmpty(strNodeId)) {
                ro.err("选择的单据的流程不在单据填写节点不能作废，请确认！");
            } else {
            	int iCxwz = tjhtglConst.TJHT_DJTX_NODES.indexOf(strNodeId);
                if (iCxwz == -1) {
                    ro.err("选择的单据的流程不在单据填写节点不能作废，请确认！");
                } else {
                    ProcessInstance processInst = SDK.getProcessAPI().getInstanceById(strChangePk);
                    SDK.getProcessAPI().delete(processInst, me);
                    ro.ok("合同和支付审批作废发起成功!");
                }
            }
        } catch (Exception ex) {
            ro.err(ex);
        }
        return ro.toString();
    }
    
    
    /*UserContext     用户实体     复制合同表单
     * params         参数
     * */
    @Mapping("com.awspaas.user.apps.tjhtgl.htordjCopy")
    public String htordjCopy(UserContext me, RequestParams params) {
    	//bindid
    	String strChangePk = params.get("ChangePk");
    	System.out.println(strChangePk);
    	//当前办理人
    	String uid=me.getUID();
    	ResponseObject ro = ResponseObject.newOkResponse();
    	  //经办人
    	String ope = params.get("ope");
    	   
        if(!ope.equals(uid)){
        	 ro.err("请选择经办人为操作人的合同复制！");
        	 return ro.toString();
        }
    	
    	BO boTjhtgl = SDK.getBOAPI().query("VIEW_EU_TJHTGLP_SPD").addQuery("BINDID=", strChangePk).detail();
		String strProcessDefid = boTjhtgl.getString("PROCESSDEFID");
		 String  MA_CON_NO=boTjhtgl.getString("MA_CON_NO");
         if(MA_CON_NO.isEmpty()){
         	MA_CON_NO=boTjhtgl.getString("CON_NO");
         }
    	
    	try {
    			
    			String strTitle = me.getUserName() + "发起的" + "的合同和支付审批流程";
    			String strProcessdefid = "obj_a9475ba97cab4fa8a860fc0b6d006eb5";
//    			String strAccount = me.getUID();
//    			  String ID =boTjhtgl.getId();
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
                		 ro.err("因组织架构调整,请到【合同业务】-【合同起草身份配置】节点配置新的身份用于流程发起。");
                  		return ro.toString(); 
                		
                	}
                 //根据部门标识角色标识 创建身份一致的表单数据
                 processInst = SDK.getProcessAPI().createProcessInstance(strProcessdefid, uid, createUserDeptId, createUserRoleId, strTitle, null);
                 }else{
                      processInst = SDK.getProcessAPI().createBOProcessInstance(strProcessdefid, uid, strTitle);
                     }
                 
                 
                TaskInstance taskInst = (TaskInstance) SDK.getProcessAPI().start(processInst).fetchActiveTasks().get(0);
    			SDK.getProcessAPI().setTrash(processInst.getId(), false);
    			SDK.getTaskAPI().setTrash(taskInst.getId(), false);
    			String SPDH=SDK.getRuleAPI().executeAtScript("@year@month@date2Timestamp(@datetime())");
    			
    			
    			if ("obj_a9475ba97cab4fa8a860fc0b6d006eb5".equals(strProcessDefid)) {
    				SDK.getBOAPI().query("BO_EU_TJHTGLP_SPD").bindId(strChangePk).copyTo("BO_EU_TJHTGLP_SPD", processInst).removeMapping("SFBQ")
    				.removeMapping("KYYE").removeMapping("SIGN_DT").removeMapping("EFF_DT").removeMapping("EXP_DT").removeMapping("SFFHTJH").removeMapping("BGJLSX").removeMapping("ORIG_FILE").removeMapping("ARCHIVES_FILE").removeMapping("FILING_LOCALE")
    				.removeMapping("JS_ST").removeMapping("JSJE").removeMapping("YHSM").removeMapping("CON_AMT").removeMapping("MA_CON_NO").removeMapping("CON_NO")
    				.addNewData("OCCURRED_AMT", "0").addNewData("INVOICE_AMT", "0").addNewData("UNINVOICED_AMT", "0")
    				.addNewData("APPLY_TYPE", "0").addNewData("APV_ST", "草稿").addNewData("SPDH", SPDH).exec();
    				
    				 // 资金计划
                    List<BO> lsZjjh = SDK.getBOAPI().query("BO_EU_TJHTGLS_ZFP").bindId(strChangePk).list();
                    if (lsZjjh.size() > 0) {
                    	SDK.getBOAPI().query("BO_EU_TJHTGLS_ZFP").bindId(strChangePk).copyTo("BO_EU_TJHTGLS_ZFP", processInst).exec();
                    }
    				// 履约方
    				List<BO> lsQsf = SDK.getBOAPI().query("BO_EU_TJHTGLS_QSF").bindId(strChangePk).list();
    				if (lsQsf.size() > 0) {
    					SDK.getBOAPI().query("BO_EU_TJHTGLS_QSF").bindId(strChangePk).copyTo("BO_EU_TJHTGLS_QSF", processInst).exec();
    				}
    				String BoId=DBSql.getString("select ID from  BO_EU_TJHTGLP_SPD  where  bindid='"+processInst.getId()+"'");
    				SDK.getBOAPI().removeFiles(BoId, "ARCHIVES_FILE");
    			} else {
    				BO boCreateTjht = new BO();
//    				boCreateTjht.set("REV_COMP", me.getUID());
    				String strJbrBmnm = SDK.getRuleAPI().executeAtScript("@getCreateUserPathnm(" + processInst.getId() + ")");
    				boCreateTjht.set("JBRBMNM", strJbrBmnm);
    				boCreateTjht.set("SPDH", SPDH);
    				String strRespDept = SDK.getRuleAPI().executeAtScript("@getCreateUserPathid(" + processInst.getId() + ")");
    				boCreateTjht.set("RESP_DEPT", strRespDept);
//    				   String strHsbmSql = "SELECT * FROM BO_TJ_TJFRDW_DA WHERE UNIFIED_CD='"
//                               + boTjhtgl.getString("REV_COMP") + "' or   HSDW_SHORT_NM='"+boTjhtgl.getString("REV_COMP")+"'";
//                       RowMap rmHsbm = DBSql.getMap(strHsbmSql, new Object[]{});
    			       
    			       String CON_TYPE_NM=DBSql.getString("SELECT CON_TYPE_NM  from  BO_TJ_HTSQJL  where  bindid='"+strChangePk+"'");
    			       String CON_TYPE_NM1=DBSql.getString("SELECT DJ_TYPE_NM  from  BO_EU_TJHTGL_DJTYPE  where  DJ_TYPE_NM like '%"+CON_TYPE_NM+"%'");
    			       String CON_CATEGORY=DBSql.getString("SELECT DJ_CATEGORY  from  BO_EU_TJHTGL_DJTYPE  where  DJ_TYPE_NM like '%"+CON_TYPE_NM+"%'");
    			       
    			       boCreateTjht.set("CON_TYPE_NM", CON_TYPE_NM1);
    			       boCreateTjht.set("CON_CATEGORY", CON_CATEGORY);
    				if (UtilString.isEmpty(boTjhtgl.get("WORKPLACE"))) {
    					boCreateTjht.set("WORKPLACE", boTjhtgl.getString("WORKPLACE"));
    					boCreateTjht.set("LEASE_ADD", boTjhtgl.getString("LEASE_ADD"));
    					boCreateTjht.set("LEASE_AREA", boTjhtgl.getString("LEASE_AREA"));
    					boCreateTjht.set("LEASE_START", boTjhtgl.getString("LEASE_START"));
    					boCreateTjht.set("LEASE_FINAL", boTjhtgl.getString("LEASE_FINAL"));
    					boCreateTjht.set("RENT_FREE", boTjhtgl.getString("RENT_FREE"));
    					boCreateTjht.set("MLY_RENT", boTjhtgl.getString("MLY_RENT"));
    					boCreateTjht.set("YR_RENT", boTjhtgl.getString("YR_RENT"));
    					boCreateTjht.set("PAY_PERIOD", boTjhtgl.getString("PAY_PERIOD"));
    					boCreateTjht.set("LEASE_DEPOSIT", boTjhtgl.getString("LEASE_DEPOSIT"));
    				}
    				if (UtilString.isEmpty(boTjhtgl.get("CON_NM"))) {
    					boCreateTjht.set("CON_NM", boTjhtgl.getString("CON_NM"));
    					boCreateTjht.set("CON_AMT", boTjhtgl.getString("CON_AMT"));
    					boCreateTjht.set("PRJ_NM_LVL1", boTjhtgl.getString("PRJ_NM_LVL1"));
    					boCreateTjht.set("PRJ_NM_LVL2", boTjhtgl.getString("PRJ_NM_LVL2"));
    					boCreateTjht.set("PRJ_NM_LVL3", boTjhtgl.getString("PRJ_NM_LVL3"));
    					boCreateTjht.set("PRJ_CODE", boTjhtgl.getString("PRJ_CODE"));
    					boCreateTjht.set("SIG", boTjhtgl.getString("SIG"));
    					boCreateTjht.set("COPIES", boTjhtgl.getString("COPIES"));
    					boCreateTjht.set("OCCURRED_AMT", boTjhtgl.getString("OCCURRED_AMT"));
    					boCreateTjht.set("INVOICE_AMT", boTjhtgl.getString("INVOICE_AMT"));
    					BigDecimal bdOccAmt = new BigDecimal(boTjhtgl.getString("OCCURRED_AMT"));
    					BigDecimal bdInvoAmt = new BigDecimal(boTjhtgl.getString("INVOICE_AMT"));
    					BigDecimal bdUninAmt = bdOccAmt.subtract(bdInvoAmt);
    					boCreateTjht.set("UNINVOICED_AMT", bdUninAmt);
    				}
    				boCreateTjht.set("APPLY_TYPE", "0");
    				boCreateTjht.set("APV_ST", "草稿");
    				boCreateTjht.set("KYYE", "0");
    				boCreateTjht.set("SIGN_DT", "");
    				boCreateTjht.set("EFF_DT", "");
    				boCreateTjht.set("EXP_DT", "");
    				SDK.getBOAPI().create("BO_EU_TJHTGLP_SPD", boCreateTjht, processInst, me);
    				
    				// 履约方
    				List<BO> lsQsf = SDK.getBOAPI().query("BO_TJ_HTQYF").bindId(strChangePk).list();
    				if (lsQsf.size() > 0) {
    					List<BO> lsQsfData = new ArrayList<BO>();
    					for (BO boQsfData : lsQsf) {
    						BO boHtqsf = new BO();
    						boHtqsf.set("CUST_NM", boQsfData.getString("CUST_NM"));
    						boHtqsf.set("SIGNER", boQsfData.getString("SIGNER"));
    						boHtqsf.set("CUST_CODE", boQsfData.getString("CUST_CODE"));
    						boHtqsf.set("CUSTSUPPROP", boQsfData.getString("CUSTSUPPROP"));
    						lsQsfData.add(boHtqsf);
    					}
    					SDK.getBOAPI().create("BO_EU_TJHTGLS_QSF", lsQsfData, processInst, me);
    				}
    				
    			}
    			
    			String strFormUrl = SDK.getFormAPI().getFormURL("", me.getSessionId(), processInst.getId(), taskInst.getId(),
    					1, "", "", "");
    			JSONObject joUrl = new JSONObject();
    			joUrl.put("formUrl", strFormUrl);
    			ro.ok("合同和支付审批复制发起成功!");
    			ro.setData(joUrl);
    	} catch (Exception ex) {
    		ro.err(ex);
    	}
    	return ro.toString();
    }
    
    
    @Mapping("com.awspaas.user.apps.tjhtgl.htEHYtb")
    public String htEHYtb(UserContext me, RequestParams params) {
        ResponseObject ro = ResponseObject.newOkResponse();
        
    	String sqls="";
    	String sqls1="";
        try {
    		
            //合同执行同步事件  
       		//获取需要执行同步
       		String sqltb="SELECT * from BO_EU_ZXTB_M where STATE='0'";
       		System.out.println("获取需要补偿的合同:"+sqltb);
               List<RowMap> dataListtb = DBSql.getMaps(sqltb);
               if  (dataListtb != null && dataListtb.size() > 0) {
       			 for (RowMap rowMap : dataListtb) {
       				 //同步类型
       				 String TBLX=rowMap.getString("TBLX");
       				 //流程实例ID
       				 String BINDID=rowMap.getString("BINDID");
       				 //开始时间
       				 String KSSJ=rowMap.getString("KSSJ");
       				 //结束时间
       				 String JSSJ=rowMap.getString("JSSJ");
       				 //0:按照时间同步
       			     //1:按照审批单号同步
       				 if(TBLX.equals("0")){
       					sqls=" AND s.CREATETIME<= TO_DATE('"+JSSJ+"', 'YYYY-MM-DD')  AND s.CREATETIME => TO_DATE('"+KSSJ+"', 'YYYY-MM-DD') ";
       					sqls1=" AND s.CREATETIME<= TO_DATE('"+JSSJ+"', 'YYYY-MM-DD')  AND s.CREATETIME => TO_DATE('"+KSSJ+"', 'YYYY-MM-DD') ";
       				 }else{
       					 sqls=" AND NVL( CON_NO ,MA_CON_NO )  in (select SPDH from BO_EU_ZXTB_Z   where bindid='"+BINDID+"'  )";
       					sqls1=" AND SPDH in (select SPDH from BO_EU_ZXTB_Z   where bindid='"+BINDID+"'  )";
       				 }
       				lshttb(sqls,sqls1);
       		         DBSql.update(" update BO_EU_ZXTB_M set STATE='1' where bindid='"+BINDID+"'");
       			 }
       		}
       	
        } catch (Exception ex) {
            ro.err(ex);
        }
        return ro.toString();
    }
    
    
    public  void  lshttb(String sqls,String sqls1){
		
        //执行跟踪的补偿事件
		
		String sql="";
		List<RowMap> dataList=null;
		
		//获取需要补偿的合同
		 sql="SELECT NVL( CON_NO ,MA_CON_NO ) AS HTDH,ID,BINDID  from BO_TJ_HTSQJL  where  BINDID in (SELECT ID FROM  WFC_PROCESS WHERE CONTROLSTATE = 'end' or  CONTROLSTATE = 'active'  ) "+sqls;
		System.out.println("获取需要补偿的合同:"+sql);
        dataList = DBSql.getMaps(sql);
        if  (dataList != null && dataList.size() > 0) {
			 for (RowMap rowMap : dataList) {
				 String strHtbh=rowMap.getString("HTDH"); //审批单号
				 String BINDID=rowMap.getString("BINDID");//流程实例Id
                 //已付累计金额
			     String strJehjSql = DBSql.getString("SELECT NVL(SUM(FKJEHJ), 0) AS FKJEHJ FROM (" +
	                        " SELECT SUM( CASE WHEN M.FKTYPE = '1' THEN M.FKJEHJ ELSE ( - 1 * M.FKJEHJ ) END ) AS FKJEHJ" +
	                        " FROM BO_TJ_YC_FKBX_M M,WFC_PROCESS P" +
	                        " WHERE M.BINDID = P.ID" +
	                        " AND   P.CONTROLSTATE = 'end' AND M.PROCESSDEFID  in ('obj_fd6a8933299e4d4481e7dbd75ed0dadc','obj_6078c19f550143a19e936e40ca95f464')  " +
	                        " AND M.HTDH = '" + strHtbh + "'" +
	                        " GROUP BY M.HTDH" +
	                        " UNION ALL" +
	                        " SELECT SUM( CASE WHEN M.PAYMENT_TYPE = '1' THEN M.TOTAL_PAYMENT ELSE ( - 1 * M.TOTAL_PAYMENT ) END ) AS FKJEHJ" +
	                        " FROM BO_EU_APMGT_DGM M,WFC_PROCESS P" +
	                        " WHERE M.BINDID = P.ID" +
	                        " AND  P.CONTROLSTATE = 'end'  AND M.PROCESSDEFID in ('obj_e51d4f13cde74312abada482104e0c27','obj_865d8b46b8ac483c9c4d7020db7d8e86')" +
	                        " AND M.CONTRACT_NUMBER = '" + strHtbh + "'" +
	                        " GROUP BY M.CONTRACT_NUMBER )");
	              //冲销总额
				     String cxJehjSql = DBSql.getString("SELECT NVL(SUM(BXJEHJ), 0) AS BXJEHJ FROM (" +
		                        " SELECT SUM( CASE WHEN M.YFTYPE = '1' THEN M.BXJEHJ ELSE ( - 1 * M.BXJEHJ ) END ) AS BXJEHJ" +
		                        " FROM BO_TJ_YC_FKBX_M M,WFC_PROCESS P" +
		                        " WHERE M.BINDID = P.ID" +
		                        " AND   P.CONTROLSTATE = 'end' AND M.PROCESSDEFID  in ('obj_fd6a8933299e4d4481e7dbd75ed0dadc','obj_6078c19f550143a19e936e40ca95f464')  " +
		                        " AND M.HTDH = '" + strHtbh + "'" +
		                        " GROUP BY M.HTDH" +
		                        " UNION ALL" +
		                        " SELECT SUM( CASE WHEN M.REIMBURSEMENT_TYPE = '1' THEN M.TOTAL_REIMBURSEMENT ELSE ( - 1 * M.TOTAL_REIMBURSEMENT ) END ) AS BXJEHJ" +
		                        " FROM BO_EU_APMGT_DGM M,WFC_PROCESS P" +
		                        " WHERE M.BINDID = P.ID" +
		                        " AND  P.CONTROLSTATE = 'end'  AND M.PROCESSDEFID in ('obj_e51d4f13cde74312abada482104e0c27','obj_865d8b46b8ac483c9c4d7020db7d8e86')" +
		                        " AND M.CONTRACT_NUMBER = '" + strHtbh + "'" +
		                        " GROUP BY M.CONTRACT_NUMBER )");
			     
			    
			    	 
			     	 System.out.println("UpdateExecutionTrackingPassJob: 历史补偿开始        审批单号（strHtbh）："+strHtbh+"   BINDID："+BINDID);
			    
			    	 if(strJehjSql!=null&&!strJehjSql.equals("null")&&!strJehjSql.isEmpty()){
			    		 
			    		 System.out.println("获取需要补偿的合同UpdateExecutionTrackingPassJob_strJehjSql:"+strJehjSql);
			    	 DBSql.update("update  BO_TJ_HTSQJL  set OCCURRED_AMT='"+strJehjSql+"' where BINDID='"+BINDID+"'");
			    	 //冲销总额
			    	 DBSql.update("update  BO_TJ_HTSQJL  set INVOICE_AMT='"+cxJehjSql+"' where BINDID='"+BINDID+"'");
			    	//已付累计金额
			    	 Double OCCURRED_AMT=Double.parseDouble(strJehjSql);
			    	  //冲销总额
			    	 Double INVOICE_AMT=Double.parseDouble(cxJehjSql);
			    	 //应冲金额
			    	 Double UNINVOICED_AMT=OCCURRED_AMT-INVOICE_AMT;
			    	 DBSql.update("update  BO_TJ_HTSQJL  set YSLJ_AMT='"+UNINVOICED_AMT+"' where BINDID='"+BINDID+"'");
			    	 
                        //资金计划金额
			    	 
			    	 String  CON_AMTSql=DBSql.getString("SELECT NVL(SUM(FK_AMT), 0)  from  BO_TJ_FK_PLAN  where BINDID='"+BINDID+"'");
			    	 Double CON_AMT=Double.parseDouble(StringUtil.isNotEmpty(CON_AMTSql)?CON_AMTSql:"0");
			    	 //可用金额
			    	 Double KYYE=CON_AMT-OCCURRED_AMT;
			    	 DBSql.update("update  BO_TJ_HTSQJL  set KYYE='"+KYYE+"' where BINDID='"+BINDID+"'");
			    	 }else{
			    		 strJehjSql="0";
			    		 System.out.println("获取需要补偿的合同UpdateExecutionTrackingPassJob_strJehjSql:"+strJehjSql);
				    	 DBSql.update("update  BO_TJ_HTSQJL  set OCCURRED_AMT='"+strJehjSql+"' where BINDID='"+BINDID+"'");
				    	 //冲销总额
				    	 DBSql.update("update  BO_TJ_HTSQJL  set INVOICE_AMT='"+cxJehjSql+"' where BINDID='"+BINDID+"'");
				    	//已付累计金额
				    	 Double OCCURRED_AMT=Double.parseDouble(strJehjSql);
				    	  //冲销总额
				    	 Double INVOICE_AMT=Double.parseDouble(cxJehjSql);
				    	 //应冲金额
				    	 Double UNINVOICED_AMT=OCCURRED_AMT-INVOICE_AMT;
				    	 DBSql.update("update  BO_TJ_HTSQJL  set YSLJ_AMT='"+UNINVOICED_AMT+"' where BINDID='"+BINDID+"'");
				    	 
	                        //资金计划金额
				    	 
				    	 String  CON_AMTSql=DBSql.getString("SELECT NVL(SUM(FK_AMT), 0)  from  BO_TJ_FK_PLAN  where BINDID='"+BINDID+"'");
				    	 Double CON_AMT=Double.parseDouble(StringUtil.isNotEmpty(CON_AMTSql)?CON_AMTSql:"0");
				    	 //可用金额
				    	 Double KYYE=CON_AMT-OCCURRED_AMT;
				    	 DBSql.update("update  BO_TJ_HTSQJL  set KYYE='"+KYYE+"' where BINDID='"+BINDID+"'");
			    		 
			    	 }
			    	 
			    	 
			         String ETSql = "SELECT CREATEDATE,FKJEHJ,BXJEHJ,DJBH FROM (" +
		                        " SELECT M.CREATEDATE,M.FKJEHJ,M.BXJEHJ,M.DJBH" +
		                        " FROM BO_TJ_YC_FKBX_M M,WFC_PROCESS P" +
		                        " WHERE M.BINDID = P.ID" +
		                        " AND   P.CONTROLSTATE = 'end' AND M.PROCESSDEFID  in ('obj_fd6a8933299e4d4481e7dbd75ed0dadc','obj_6078c19f550143a19e936e40ca95f464')  " +
		                        " AND M.HTDH = '" + strHtbh + "'" +
		                        " " +
		                        " UNION ALL" +
		                        " SELECT  M.CREATEDATE,M.TOTAL_PAYMENT AS FKJEHJ,M.TOTAL_REIMBURSEMENT AS BXJEHJ,M.DOCUMENT_NUMBER AS DJBH" +
		                        " FROM BO_EU_APMGT_DGM M,WFC_PROCESS P" +
		                        " WHERE M.BINDID = P.ID" +
		                        " AND  P.CONTROLSTATE = 'end'  AND M.PROCESSDEFID in ('obj_e51d4f13cde74312abada482104e0c27','obj_865d8b46b8ac483c9c4d7020db7d8e86')" +
		                        " AND M.CONTRACT_NUMBER = '" + strHtbh + "'" +
		                        ")";
			         
			         
			         
			         List<RowMap> dataLists = DBSql.getMaps(ETSql);
			         System.out.println("获取需要补偿的合同UpdateExecutionTrackingPassJob_dataLists:"+dataLists);
			         if  (dataLists != null && dataLists.size() > 0) {
			 			 for (RowMap rowMaps : dataLists) {
			 				   
			 				 System.out.println("获取需要补偿的合同UpdateExecutionTrackingPassJob_DJBH:"+rowMaps.getString("DJBH"));
			 		    	 BO boSjfkjl = new BO();
			 				    String DJBH=rowMaps.getString("DJBH");
			 				    String DJBHSTATE=DBSql.getString("SELECT  COUNT(*)  from  BO_TJ_SJFKJL where DJBH='"+DJBH+"' and BINDID='"+BINDID+"'");
			 				    if(DJBHSTATE.equals("0")){
			
			    	//获取对公付款主表信息
			         boSjfkjl.set("DJBH", rowMaps.getString("DOCUMENT_NUMBER"));
			         boSjfkjl.set("FKJEHJ", rowMaps.getString("TOTAL_PAYMENT"));
			         boSjfkjl.set("BXJEHJ", rowMaps.getString("TOTAL_REIMBURSEMENT"));
			         
			        
			           SDK.getBOAPI().create("BO_TJ_SJFKJL", boSjfkjl, BINDID, "admin");
			         } 
			     }	 				    
			    }  
			 }
		}
        System.out.println("UpdateExecutionTrackingPassJob: 四月份以前旧的流程补偿结束  ");
		
		
		
		//获取需要补偿的合同
		 sql="SELECT  SPDH,ID,BINDID  from BO_EU_TJHTGLP_SPD  where  BINDID in (SELECT ID FROM  WFC_PROCESS WHERE CONTROLSTATE = 'end' or  CONTROLSTATE = 'active'  ) "+sqls1;
		System.out.println("获取需要补偿的合同:"+sql);
        dataList = DBSql.getMaps(sql);
        if  (dataList != null && dataList.size() > 0) {
			 for (RowMap rowMap : dataList) {
				 String strHtbh=rowMap.getString("SPDH"); //审批单号
				 String BINDID=rowMap.getString("BINDID");//流程实例Id
                 //已付累计金额
			     String strJehjSql = DBSql.getString("SELECT NVL(SUM(FKJEHJ), 0) AS FKJEHJ FROM (" +
	                        " SELECT SUM( CASE WHEN M.FKTYPE = '1' THEN M.FKJEHJ ELSE ( - 1 * M.FKJEHJ ) END ) AS FKJEHJ" +
	                        " FROM BO_TJ_YC_FKBX_M M,WFC_PROCESS P" +
	                        " WHERE M.BINDID = P.ID" +
	                        " AND   P.CONTROLSTATE = 'end' AND M.PROCESSDEFID  in ('obj_fd6a8933299e4d4481e7dbd75ed0dadc','obj_6078c19f550143a19e936e40ca95f464')  " +
	                        " AND M.HTDH = '" + strHtbh + "'" +
	                        " GROUP BY M.HTDH" +
	                        " UNION ALL" +
	                        " SELECT SUM( CASE WHEN M.PAYMENT_TYPE = '1' THEN M.TOTAL_PAYMENT ELSE ( - 1 * M.TOTAL_PAYMENT ) END ) AS FKJEHJ" +
	                        " FROM BO_EU_APMGT_DGM M,WFC_PROCESS P" +
	                        " WHERE M.BINDID = P.ID" +
	                        " AND  P.CONTROLSTATE = 'end'  AND M.PROCESSDEFID in ('obj_e51d4f13cde74312abada482104e0c27','obj_865d8b46b8ac483c9c4d7020db7d8e86')" +
	                        " AND M.CONTRACT_NUMBER = '" + strHtbh + "'" +
	                        " GROUP BY M.CONTRACT_NUMBER )");
	              //冲销总额
				     String cxJehjSql = DBSql.getString("SELECT NVL(SUM(BXJEHJ), 0) AS BXJEHJ FROM (" +
		                        " SELECT SUM( CASE WHEN M.YFTYPE = '1' THEN M.BXJEHJ ELSE ( - 1 * M.BXJEHJ ) END ) AS BXJEHJ" +
		                        " FROM BO_TJ_YC_FKBX_M M,WFC_PROCESS P" +
		                        " WHERE M.BINDID = P.ID" +
		                        " AND   P.CONTROLSTATE = 'end' AND M.PROCESSDEFID  in ('obj_fd6a8933299e4d4481e7dbd75ed0dadc','obj_6078c19f550143a19e936e40ca95f464')  " +
		                        " AND M.HTDH = '" + strHtbh + "'" +
		                        " GROUP BY M.HTDH" +
		                        " UNION ALL" +
		                        " SELECT SUM( CASE WHEN M.REIMBURSEMENT_TYPE = '1' THEN M.TOTAL_REIMBURSEMENT ELSE ( - 1 * M.TOTAL_REIMBURSEMENT ) END ) AS BXJEHJ" +
		                        " FROM BO_EU_APMGT_DGM M,WFC_PROCESS P" +
		                        " WHERE M.BINDID = P.ID" +
		                        " AND  P.CONTROLSTATE = 'end'  AND M.PROCESSDEFID in ('obj_e51d4f13cde74312abada482104e0c27','obj_865d8b46b8ac483c9c4d7020db7d8e86')" +
		                        " AND M.CONTRACT_NUMBER = '" + strHtbh + "'" +
		                        " GROUP BY M.CONTRACT_NUMBER )");
			     
			    	 
			    	 System.out.println("UpdateExecutionTrackingPassJob: 补偿开始        审批单号（strHtbh）："+strHtbh+"   BINDID："+BINDID);
			    	
			    	 if(strJehjSql!=null&&!strJehjSql.equals("null")&&!strJehjSql.isEmpty()){
			    		 
			    		 System.out.println("获取需要补偿的合同UpdateExecutionTrackingPassJob_strJehjSql:"+strJehjSql);
			    	 DBSql.update("update  BO_EU_TJHTGLP_SPD  set OCCURRED_AMT='"+strJehjSql+"' where BINDID='"+BINDID+"'");
			    	 //冲销总额
			    	 DBSql.update("update  BO_EU_TJHTGLP_SPD  set INVOICE_AMT='"+cxJehjSql+"' where BINDID='"+BINDID+"'");
			    	 //已付累计金额
			    	 Double OCCURRED_AMT=Double.parseDouble(strJehjSql);
			    	
			    	 //应冲金额
			    	 Double UNINVOICED_AMT=OCCURRED_AMT-OCCURRED_AMT;
			    	 DBSql.update("update  BO_EU_TJHTGLP_SPD  set UNINVOICED_AMT='"+UNINVOICED_AMT+"' where BINDID='"+BINDID+"'");
			    	//资金计划金额
			    	 
			    	 String  CON_AMTSql=DBSql.getString("SELECT ZFPHJ_AMT  from  BO_EU_TJHTGLP_SPD  where BINDID='"+BINDID+"'");
			    	 Double CON_AMT=Double.parseDouble(StringUtil.isNotEmpty(CON_AMTSql)?CON_AMTSql:"0");
			    	 //可用金额
			    	 Double KYYE=CON_AMT-OCCURRED_AMT;
			    	 DBSql.update("update  BO_EU_TJHTGLP_SPD  set KYYE='"+KYYE+"' where BINDID='"+BINDID+"'");
			    	 
			    	 
			         String ETSql = "SELECT CREATEDATE,FKJEHJ,BXJEHJ,DJBH FROM (" +
		                        " SELECT M.CREATEDATE,M.FKJEHJ,M.BXJEHJ,M.DJBH" +
		                        " FROM BO_TJ_YC_FKBX_M M,WFC_PROCESS P" +
		                        " WHERE M.BINDID = P.ID" +
		                        " AND   P.CONTROLSTATE = 'end' AND M.PROCESSDEFID  in ('obj_fd6a8933299e4d4481e7dbd75ed0dadc','obj_6078c19f550143a19e936e40ca95f464')  " +
		                        " AND M.HTDH = '" + strHtbh + "'" +
		                        " " +
		                        " UNION ALL" +
		                        " SELECT  M.CREATEDATE,M.TOTAL_PAYMENT AS FKJEHJ,M.TOTAL_REIMBURSEMENT AS BXJEHJ,M.DOCUMENT_NUMBER AS DJBH" +
		                        " FROM BO_EU_APMGT_DGM M,WFC_PROCESS P" +
		                        " WHERE M.BINDID = P.ID" +
		                        " AND  P.CONTROLSTATE = 'end'  AND M.PROCESSDEFID in ('obj_e51d4f13cde74312abada482104e0c27','obj_865d8b46b8ac483c9c4d7020db7d8e86')" +
		                        " AND M.CONTRACT_NUMBER = '" + strHtbh + "'" +
		                        ")";
			         
			         
			         
			         List<RowMap> dataLists = DBSql.getMaps(ETSql);
			         System.out.println("获取需要补偿的合同UpdateExecutionTrackingPassJob_dataLists:"+dataLists);
			         if  (dataLists != null && dataLists.size() > 0) {
			 			 for (RowMap rowMaps : dataLists) {
			 				   
			 				 System.out.println("获取需要补偿的合同UpdateExecutionTrackingPassJob_DJBH:"+rowMaps.getString("DJBH"));
			 				 BO boZfr = new BO();
			 				    String DJBH=rowMaps.getString("DJBH");
			 				    String DJBHSTATE=DBSql.getString("SELECT  COUNT(*)  from  BO_EU_TJHTGLS_ZFR where DJBH='"+DJBH+"' and BINDID='"+BINDID+"'");
			 				    if(DJBHSTATE.equals("0")){
			                    boZfr.set("DJBH", rowMaps.getString("DJBH"));
			                    boZfr.set("FKJEHJ", rowMaps.getString("FKJEHJ"));
			                    boZfr.set("BXJEHJ", rowMaps.getString("BXJEHJ"));
			                    boZfr.set("FK_DATE", rowMaps.getString("CREATEDATE"));
			                    boZfr.set("STATE", "T");
			                    SDK.getBOAPI().create("BO_EU_TJHTGLS_ZFR", boZfr, BINDID, "admin");
			 				    }
			 			    }
			 			 }
			         
			     }else{
			    	 
			    	 strJehjSql="0";
		    		 System.out.println("获取需要补偿的合同UpdateExecutionTrackingPassJob_strJehjSql:"+strJehjSql);
		    	 DBSql.update("update  BO_EU_TJHTGLP_SPD  set OCCURRED_AMT='"+strJehjSql+"' where BINDID='"+BINDID+"'");
		    	 //冲销总额
		    	 DBSql.update("update  BO_EU_TJHTGLP_SPD  set INVOICE_AMT='"+cxJehjSql+"' where BINDID='"+BINDID+"'");
		    	 //已付累计金额
		    	 Double OCCURRED_AMT=Double.parseDouble(strJehjSql);
		    	
		    	 //应冲金额
		    	 Double UNINVOICED_AMT=OCCURRED_AMT-OCCURRED_AMT;
		    	 DBSql.update("update  BO_EU_TJHTGLP_SPD  set UNINVOICED_AMT='"+UNINVOICED_AMT+"' where BINDID='"+BINDID+"'");
		    	//资金计划金额
		    	 
		    	 String  CON_AMTSql=DBSql.getString("SELECT ZFPHJ_AMT  from  BO_EU_TJHTGLP_SPD  where BINDID='"+BINDID+"'");
		    	 Double CON_AMT=Double.parseDouble(StringUtil.isNotEmpty(CON_AMTSql)?CON_AMTSql:"0");
		    	 //可用金额
		    	 Double KYYE=CON_AMT-OCCURRED_AMT;
		    	 DBSql.update("update  BO_EU_TJHTGLP_SPD  set KYYE='"+KYYE+"' where BINDID='"+BINDID+"'");
		    	 
		    	 
		         String ETSql = "SELECT CREATEDATE,FKJEHJ,BXJEHJ,DJBH FROM (" +
	                        " SELECT M.CREATEDATE,M.FKJEHJ,M.BXJEHJ,M.DJBH" +
	                        " FROM BO_TJ_YC_FKBX_M M,WFC_PROCESS P" +
	                        " WHERE M.BINDID = P.ID" +
	                        " AND   P.CONTROLSTATE = 'end' AND M.PROCESSDEFID  in ('obj_fd6a8933299e4d4481e7dbd75ed0dadc','obj_6078c19f550143a19e936e40ca95f464')  " +
	                        " AND M.HTDH = '" + strHtbh + "'" +
	                        " " +
	                        " UNION ALL" +
	                        " SELECT  M.CREATEDATE,M.TOTAL_PAYMENT AS FKJEHJ,M.TOTAL_REIMBURSEMENT AS BXJEHJ,M.DOCUMENT_NUMBER AS DJBH" +
	                        " FROM BO_EU_APMGT_DGM M,WFC_PROCESS P" +
	                        " WHERE M.BINDID = P.ID" +
	                        " AND  P.CONTROLSTATE = 'end'  AND M.PROCESSDEFID in ('obj_e51d4f13cde74312abada482104e0c27','obj_865d8b46b8ac483c9c4d7020db7d8e86')" +
	                        " AND M.CONTRACT_NUMBER = '" + strHtbh + "'" +
	                        ")";
		         
		         
		         
		         List<RowMap> dataLists = DBSql.getMaps(ETSql);
		         System.out.println("获取需要补偿的合同UpdateExecutionTrackingPassJob_dataLists:"+dataLists);
		         if  (dataLists != null && dataLists.size() > 0) {
		 			 for (RowMap rowMaps : dataLists) {
		 				   
		 				 System.out.println("获取需要补偿的合同UpdateExecutionTrackingPassJob_DJBH:"+rowMaps.getString("DJBH"));
		 				 BO boZfr = new BO();
		 				    String DJBH=rowMaps.getString("DJBH");
		 				    String DJBHSTATE=DBSql.getString("SELECT  COUNT(*)  from  BO_EU_TJHTGLS_ZFR where DJBH='"+DJBH+"' and BINDID='"+BINDID+"'");
		 				    if(DJBHSTATE.equals("0")){
		                    boZfr.set("DJBH", rowMaps.getString("DJBH"));
		                    boZfr.set("FKJEHJ", rowMaps.getString("FKJEHJ"));
		                    boZfr.set("BXJEHJ", rowMaps.getString("BXJEHJ"));
		                    boZfr.set("FK_DATE", rowMaps.getString("CREATEDATE"));
		                    boZfr.set("STATE", "T");
		                    SDK.getBOAPI().create("BO_EU_TJHTGLS_ZFR", boZfr, BINDID, "admin");
		 				    }
		 			    }
		 			 }
		         
		     
			     }
			 }
		}
        System.out.println("UpdateExecutionTrackingPassJob: 四月份开始新的流程补偿结束  ");
	}

}
