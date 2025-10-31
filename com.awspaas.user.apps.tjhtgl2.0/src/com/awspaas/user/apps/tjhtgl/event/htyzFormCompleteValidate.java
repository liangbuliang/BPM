  package com.awspaas.user.apps.tjhtgl.event;

import java.math.BigDecimal;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.bpmn.engine.core.delegate.ProcessExecutionContext;
import com.actionsoft.bpms.bpmn.engine.listener.InterruptListener;
import com.actionsoft.bpms.bpmn.engine.listener.InterruptListenerInterface;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.bpms.util.UtilString;
import com.actionsoft.exception.BPMNError;
import com.actionsoft.sdk.local.SDK;

public class htyzFormCompleteValidate extends InterruptListener implements InterruptListenerInterface {
    @Override
    public String getDescription() {
        return "经办人提交时进行流程表单办理前校验";
    }

    @Override
    public String getProvider() {
        return "梁雪冬";
    }

    @Override
    public String getVersion() {
        return "2.0";
    }

    public boolean execute(ProcessExecutionContext ctx) throws Exception {
        BO boHtzb = ctx.getBO("BO_EU_TJHTGLP_SPD");
        
//        String strBindId = ctx.getProcessInstance().getId();
//        //经办人部门全路径 
//        String OPERATOR_DEPARTMENT = boHtzb.getString("RESP_DEPT");
//       
//        //付款单位pk
//        String dictSql = "select PAYEE_PK from BO_EU_TJHTGLS_ZFP where bindid='"+strBindId+"'";
//        List<RowMap> dictRowMaps = DBSql.getMaps(dictSql);
//        if  (dictRowMaps != null && dictRowMaps.size() > 0) {
//        for (RowMap boData : dictRowMaps) {
//        String	PAYMENT_UNIT_PK=boData.getString("PAYEE_PK");
//        String sqljy="select count(*) from BO_TJ_TJFRDW_DA  where  UNIFIED_CD='"+PAYMENT_UNIT_PK+"' "; 
//       // 6136e7c5-d76e-474f-8d50-d67e482b2a7d 7e004371-dbf1-4129-a685-140d50924720   17de9839-fb56-4b8a-adab-4620b0ceef44
//        
//        if(OPERATOR_DEPARTMENT.indexOf("6136e7c5-d76e-474f-8d50-d67e482b2a7d")>-1||OPERATOR_DEPARTMENT.indexOf("7e004371-dbf1-4129-a685-140d50924720")>-1||OPERATOR_DEPARTMENT.indexOf("17de9839-fb56-4b8a-adab-4620b0ceef44")>-1){
//        	sqljy=sqljy+" and UNIFIED_CD in (select UNIFIED_CD  from  BO_TJ_TJFRDW_DA  where JTNM ='企服总部' or JTNM ='平台集团'  or JTNM ='网科集团'  or JTNM ='开发集团' or JTNM ='孵化集团' )";
//    	}else{
//    		sqljy=sqljy+" and UNIFIED_CD in (select UNIFIED_CD  from  BO_TJ_TJFRDW_DA  where JTNM <>'企服总部' and JTNM <>'平台集团'  and JTNM <>'网科集团' and  JTNM <>'开发集团' and JTNM <>'孵化集团'  )";
//    	}
//        
//        String  sate=DBSql.getString(sqljy);
//        if(sate.equals("0")){
//        	throw new BPMNError("当前经办人无该法人单位使用权限！");	
//        }
//      }
//    } 
      //获取bindId 
        String bindId = ctx.getProcessInstance().getId();
        String strHtamt = "";
        BigDecimal bdZero = new BigDecimal("0.00");
        //合同金额CON_AMT
        if (UtilString.isEmpty(boHtzb.get("CON_AMT"))) {
            strHtamt = "0";
        } else {
            strHtamt = boHtzb.getString("CON_AMT");
        }
        //单据分类
        String CON_TYPE_NM = boHtzb.getString("CON_TYPE_NM");
        //审核单位PK
        String REV_COMP_PK = boHtzb.getString("REV_COMP_PK");
        //资金计划无合同
        String SFFHTJH = boHtzb.getString("SFFHTJH");
        BigDecimal bdHtamt = new BigDecimal(strHtamt);
        
        //如果不是开口合同并且合同名称不为空
        if ("0".equals(boHtzb.get("IS_KAIKOU")) && !UtilString.isEmpty(boHtzb.get("CON_NM"))&& CON_TYPE_NM.indexOf("保密")==-1) {
            //如果金额为0
        	if (bdHtamt.compareTo(bdZero) == 0) {
                throw new BPMNError("jbrNode01", "合同金额未录入，请确认并补录合同金额！");
            }
            String strZfphjamt = "";
            //如果支付总额为空置换为0
            if (UtilString.isEmpty(boHtzb.get("ZFPHJ_AMT"))) {
                strZfphjamt = "0";
            } else {
                strZfphjamt = boHtzb.getString("ZFPHJ_AMT");
            }
            BigDecimal bdZfphjamt = new BigDecimal(strZfphjamt);
            //当单据分类不等于收入合同资金计划时校验合同金额与支付金额
            if (bdZfphjamt.compareTo(bdHtamt) != 0&&CON_TYPE_NM.indexOf("收款业务")==-1&&CON_TYPE_NM.indexOf("开发项目类")==-1&&!SFFHTJH.equals("是")) {
                throw new BPMNError("jbrNode01", "资金计划的支付总额不等于合同金额，请确认并订正资金计划！");
            }
        }
        
     
        
        //获取合同信息子表
        BO enterpriseBo1 = SDK.getBOAPI().query("BO_EU_TJHTGLS_QSF").bindId(bindId).detail();
        String NumenterpriseBo1=DBSql.getString("select  count(*)  from BO_EU_TJHTGLS_QSF where bindid='"+bindId+"'");
        //获取资金计划
        BO enterpriseBo2 = SDK.getBOAPI().query("BO_EU_TJHTGLS_ZFP").bindId(bindId).detail();
        BO enterpriseBo3 = SDK.getBOAPI().query("BO_EU_TJHTGLS_SKP").bindId(bindId).detail();
        //合同名称
        String CON_NM = boHtzb.getString("CON_NM");
        //合同文本
        String ORIG_FILE = boHtzb.getString("ORIG_FILE");
        //审核单位
        String REV_COMP = boHtzb.getString("REV_COMP");
        System.out.println("CON_NM:"+CON_NM+CON_NM.isEmpty()+"  ORIG_FILE:"+ORIG_FILE+ORIG_FILE.isEmpty()+" enterpriseBo1:"+enterpriseBo1+" enterpriseBo2:"+enterpriseBo2+" enterpriseBo3:"+enterpriseBo3);
        if(enterpriseBo3==null&&enterpriseBo2==null){
        	if(enterpriseBo1==null||CON_NM.isEmpty()||ORIG_FILE.isEmpty()){
            throw new BPMNError("jbrNode03", "合同信息或资金计划未填写！");
        	}

        }
        if (!UtilString.isEmpty(boHtzb.get("CON_NM"))&&enterpriseBo1!=null) {
        	String hySql=DBSql.getString("select count(*)  from  BO_EU_TJHTGLS_QSF  where CUST_CODE = '"+REV_COMP_PK+"'");
            if(hySql.equals("0")){
            	 throw new BPMNError("jbrNode05", "履约方缺少业务单位！");
            }
        }
        
        System.out.println("com.awspaas.user.apps.tjhtgl.event.jbrNodeFormCompleteValidate_enterpriseBo3:"+enterpriseBo3+" CON_NM:"+CON_NM+" ORIG_FILE:"+ORIG_FILE+" NumenterpriseBo1:"+NumenterpriseBo1);
        if(enterpriseBo3!=null||!CON_NM.isEmpty()||!ORIG_FILE.isEmpty()){
        	
        	if(NumenterpriseBo1.equals("1")||NumenterpriseBo1.equals("0")){
            throw new BPMNError("jbrNode04", "缺少履约方！");
        	}else{
        	 String REV_COMP_sql=DBSql.getString("select  count(*)  from BO_EU_TJHTGLS_QSF where bindid='"+bindId+"' and CUST_NM='"+REV_COMP+"'");	
        	  	
        	   if(REV_COMP_sql.equals("0")&&!CON_TYPE_NM.equals("联营模板协议")){
        	  		throw new BPMNError("jbrNode04", "签署方漏填业务单元单位。！");
        	  	}
        	  
        	}
        }

        
        if (UtilString.isEmpty(boHtzb.get("CON_CATEGORY"))
                || UtilString.isEmpty(boHtzb.get("REV_COMP_PK"))
                || UtilString.isEmpty(boHtzb.get("REV_COMP_JC"))
                || UtilString.isEmpty(boHtzb.get("REV_COMP_JCID"))
                || UtilString.isEmpty(boHtzb.get("RESP_DEPT"))) {
            throw new BPMNError("jbrNode02", "合同和支付审批单的流程驱动用字段为空，请使用谷歌或者edge浏览器，或联系管理员确认！");
        }
      
        return true;
    }
}
