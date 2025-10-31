package com.awspaas.user.apps.tianjiu.copy.at;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.commons.at.AbstExpression;
import com.actionsoft.bpms.commons.at.ExpressionContext;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.exception.AWSExpressionException;
import com.actionsoft.sdk.local.SDK;


public class getReciverByRole  extends AbstExpression {

	
	
	public String getDescription() {
		return "根据当前部门全路径获取上市非上市的报表查询权限";
	}

	public String getProvider() {
		return "梁雪冬";
	}

	public String getVersion() {
		return "1.0";
	}
	public getReciverByRole(ExpressionContext atContext, String expressionValue) {
		super(atContext, expressionValue);
		// TODO Auto-generated constructor stub
	}
   
	@Override
	public String execute(String arg0) throws AWSExpressionException {
		// TODO Auto-generated method stub
		String strSpr = "";
		// 角色（1：财务官、2：项目PMO 3：总裁）
		String strRole = getParameter(arg0, 1);
		System.out.println("getReciverByRole_strRole:"+strRole);
		// 项目编码
		String strPrjoCd = getParameter(arg0, 2);
		
		String strDeptSql = "select  PRJ.PROJECTOWNERSHIPSUBGROUPID  from BO_EU_PROJECT PRJ left join BO_EU_SUBPROJECT SUB on PRJ.PROJECTID=SUB.PROJECTID where  SUB.SUBPROJECTID='" + strPrjoCd + "'";
	    String strDeptId = DBSql.getString(strDeptSql);
		
		BO boXzdwgz = SDK.getBOAPI().query("BO_TJ_REVIEWER_XZ").addQuery("XZDW_PK=", strDeptId).detail();
		// 财务官
		if ("1".equals(strRole)) {
			strSpr = boXzdwgz.getString("CWBP");
		}
		// 项目PMO
		if ("2".equals(strRole)) {
			strSpr = boXzdwgz.getString("XMPMO");
		}
		// 子集团总裁
	   if ("3".equals(strRole)) {
			strSpr = boXzdwgz.getString("ZJTZC");
		}
	   
	   System.out.println("getReciverByRole_strSpr:"+strSpr);
		return strSpr;
	}
	


}
