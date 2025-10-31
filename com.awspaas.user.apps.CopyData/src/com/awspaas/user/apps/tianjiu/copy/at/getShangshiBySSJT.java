package com.awspaas.user.apps.tianjiu.copy.at;

import com.actionsoft.bpms.commons.at.AbstExpression;
import com.actionsoft.bpms.commons.at.ExpressionContext;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.exception.AWSExpressionException;

public class getShangshiBySSJT  extends AbstExpression {

	
	
	public String getDescription() {
		return "根据所属单位获取报表查询权限";
	}

	public String getProvider() {
		return "梁雪冬";
	}

	public String getVersion() {
		return "1.0";
	}
	public getShangshiBySSJT(ExpressionContext atContext, String expressionValue) {
		super(atContext, expressionValue);
		// TODO Auto-generated constructor stub
	}
   
	@Override
	public String execute(String arg0) throws AWSExpressionException {
		// TODO Auto-generated method stub
		String dept = getParameter(arg0, 1); //部门
				
		String fkdw = getParameter(arg0, 2); //所属3团标识
		String sql="";
		System.out.println("com.awspaas.user.apps.tianjiu.copy.at.getShangshiBySSJT_dept:"+dept);
		if(!dept.isEmpty()){
			if(dept.indexOf("企服总部")>-1||dept.indexOf("平台集团")>-1||dept.indexOf("网科集团")>-1){
				//sql=fkdw+"='7e004371-dbf1-4129-a685-140d50924720' or "+fkdw+" ='17de9839-fb56-4b8a-adab-4620b0ceef44'  or "+fkdw+ " ='6136e7c5-d76e-474f-8d50-d67e482b2a7d' ";
				sql=fkdw+"  in ('7e004371-dbf1-4129-a685-140d50924720','17de9839-fb56-4b8a-adab-4620b0ceef44','6136e7c5-d76e-474f-8d50-d67e482b2a7d')";
			}else{
				sql=fkdw+" <>'7e004371-dbf1-4129-a685-140d50924720' and "+fkdw+" <>'17de9839-fb56-4b8a-adab-4620b0ceef44'  and "+fkdw+" <>'6136e7c5-d76e-474f-8d50-d67e482b2a7d'";
			}
			
			
		}
		System.out.println("com.awspaas.user.apps.tianjiu.copy.at.getShangshiBySSJT:"+sql);
		
		return sql;
	}
	


}
