package com.tojoy.apps.fygl1.event;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.bpmn.engine.core.delegate.ProcessExecutionContext;
import com.actionsoft.bpms.bpmn.engine.listener.InterruptListener;
import com.actionsoft.bpms.bpmn.engine.listener.InterruptListenerInterface;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.exception.BPMNError;

public class SkFormCompleteValidate extends InterruptListener
  implements InterruptListenerInterface
{
  public String getDescription()
  {
    return "经办人提交时，法人单位表单办理前校验";
  }

  public String getProvider()
  {
    return "梁雪冬";
  }

  public String getVersion()
  {
    return "1.0";
  }

  public boolean execute(ProcessExecutionContext ctx) throws Exception {
    BO boFkbx = ctx.getBO("BO_TJ_YC_SKYS_M");
    //经办人部门全路径 
    String OPERATOR_DEPARTMENT = boFkbx.getString("JBRBM");
    //付款单位pk
    String PAYMENT_UNIT_PK = boFkbx.getString("SKDW_PK");
    String BINDID = ctx.getProcessDef().getId();
    
    String sqljy="select count(*) from BO_TJ_TJFRDW_DA  where  UNIFIED_CD='"+PAYMENT_UNIT_PK+"' "; 
   
    if(OPERATOR_DEPARTMENT.indexOf("企服总部")>-1||OPERATOR_DEPARTMENT.indexOf("平台集团")>-1||OPERATOR_DEPARTMENT.indexOf("网科集团")>-1){
    	sqljy=sqljy+" and UNIFIED_CD in (select UNIFIED_CD  from  BO_TJ_TJFRDW_DA  where JTNM ='企服总部' or JTNM ='平台集团'  or JTNM ='网科集团'  or JTNM ='开发集团' or JTNM ='孵化集团' )";
	}else{
		sqljy=sqljy+" and UNIFIED_CD in (select UNIFIED_CD  from  BO_TJ_TJFRDW_DA  where JTNM <>'企服总部' and JTNM <>'平台集团'  and JTNM <>'网科集团' and  JTNM <>'开发集团' and JTNM <>'孵化集团'  )";
	}
	
    String  sate=DBSql.getString(sqljy);
    if(sate.equals("0")){
    	throw new BPMNError("当前经办人无该法人单位使用权限！");	
    }
    
    String BO_TJ_YC_YS_S=DBSql.getString("select count(*) from BO_TJ_YC_YS_S  where  BINDID='"+boFkbx.getString("BINDID")+"' "); 
    if(BO_TJ_YC_YS_S.equals("0")){
    	throw new BPMNError("请填写应收明细！");	
    }
    
    return true;
  }
}