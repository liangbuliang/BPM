package com.awspaas.user.apps.tianjiu.copy.at;

import com.actionsoft.bpms.commons.at.AbstExpression;
import com.actionsoft.bpms.commons.at.ExpressionContext;
import com.actionsoft.exception.AWSExpressionException;

public class getShangshiByUID  extends AbstExpression {

	
	
	public String getDescription() {
		return "根据当前部门全路径获取上市非上市的报表查询权限";
	}

	public String getProvider() {
		return "梁雪冬";
	}

	public String getVersion() {
		return "1.0";
	}
	public getShangshiByUID(ExpressionContext atContext, String expressionValue) {
		super(atContext, expressionValue);
		// TODO Auto-generated constructor stub
	}
   
	@Override
	public String execute(String arg0) throws AWSExpressionException {
		// TODO Auto-generated method stub
		String dept = getParameter(arg0, 1); //部门
		String fkdw = getParameter(arg0, 2); //付款单位标识
		String UNIFIED = getParameter(arg0, 3); //UNIFIED_CD： 按照法人单位查询  DEPARTMENTNAME ： 按照法人单位查询   like :判断包含
		String sql="";
		System.out.println("com.awspaas.user.apps.tianjiu.copy.at.getShangshiByUID_dept:"+dept);
		
		if(UNIFIED.equals("like")){
			if(dept.indexOf("企服总部")>-1||dept.indexOf("平台集团")>-1||dept.indexOf("网科集团")>-1){
				sql=fkdw+" like '%企服总部%' or "+fkdw+" like '%平台集团%'  or "+fkdw+" like '%网科集团%'  or "+fkdw+" like '%开发集团%' or "+fkdw+" like '%孵化集团%' )";
			}else{
				sql=fkdw+" like '%天九总部%' or "+fkdw+" like '%通航集团%'  or "+fkdw+" like '%康老板健康科技集团%'  or "+fkdw+" like '%国际集团%' or "+fkdw+" like '%通航城市公司团%' or "+fkdw+" like '%特医公司%' or "+fkdw+" like '%锦上%' )";
			}
		}else{
		if(!dept.isEmpty()){
			if(dept.indexOf("企服总部")>-1||dept.indexOf("平台集团")>-1||dept.indexOf("网科集团")>-1){
				sql=fkdw+" in (select "+UNIFIED+"  from  BO_TJ_TJFRDW_DA  where JTNM ='企服总部' or JTNM ='平台集团'  or JTNM ='网科集团'  or JTNM ='开发集团' or JTNM ='孵化集团' )";
			}else{
				sql=fkdw+" in (select "+UNIFIED+"  from  BO_TJ_TJFRDW_DA  where JTNM <>'企服总部' and JTNM <>'平台集团'  and JTNM <>'网科集团' and  JTNM <>'开发集团' and JTNM <>'孵化集团'  )";
			}
		 }
		}	
		System.out.println("com.awspaas.user.apps.tianjiu.copy.at.getShangshiByUID_sql:"+sql);
		
		return sql;
	}
}
