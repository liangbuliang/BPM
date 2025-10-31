package com.awspaas.user.apps.tianjiu.copy.at;

import com.actionsoft.bpms.commons.at.AbstExpression;
import com.actionsoft.bpms.commons.at.ExpressionContext;
import com.actionsoft.exception.AWSExpressionException;
import com.actionsoft.sdk.local.SDK;

public class getSByUID  extends AbstExpression {

	
	
	public String getDescription() {
		return "获取当前办理人可以知会的范围";
	}

	public String getProvider() {
		return "梁雪冬";
	}

	public String getVersion() {
		return "1.0";
	}
	public getSByUID(ExpressionContext atContext, String expressionValue) {
		super(atContext, expressionValue);
		// TODO Auto-generated constructor stub
	}
   
	@Override
	public String execute(String arg0) throws AWSExpressionException {
		// TODO Auto-generated method stub
		String strSpr = "";
		// 部门全路径
		String OPERATOR_DEPARTMENT = getParameter(arg0, 1);
	    System.out.println("com.awspaas.user.apps.tianjiu.copy.at.OPERATOR_DEPARTMENT："+OPERATOR_DEPARTMENT);
	     if(OPERATOR_DEPARTMENT.indexOf("企服总部")>-1||OPERATOR_DEPARTMENT.indexOf("平台集团")>-1||OPERATOR_DEPARTMENT.indexOf("网科集团")>-1){
	    	 strSpr=SDK.getRuleAPI().executeAtScript("@sqlSet(SELECT ID from  ORGDEPARTMENT WHERE PARENTDEPARTMENTID='0' AND EXT5='0',|)");   
	  	}else{
	  		 strSpr=SDK.getRuleAPI().executeAtScript("@sqlSet(SELECT ID from  ORGDEPARTMENT WHERE PARENTDEPARTMENTID='0' AND EXT5='1',|)");   
	  	}
	  	
	    System.out.println("com.awspaas.user.apps.tianjiu.copy.at.getSByUID："+strSpr);  
		return strSpr;
	}
	


}
