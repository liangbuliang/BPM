package com.awspaas.user.apps.tianjiu.copy.at;

import com.actionsoft.bpms.commons.at.AbstExpression;
import com.actionsoft.bpms.commons.at.ExpressionContext;
import com.actionsoft.exception.AWSExpressionException;

public class getShangshiByCC  extends AbstExpression {

	
	
	public String getDescription() {
		return "根据当前部门全路径获取出差上市非上市的报表查询权限";
	}

	public String getProvider() {
		return "梁雪冬";
	}

	public String getVersion() {
		return "1.0";
	}
	public getShangshiByCC(ExpressionContext atContext, String expressionValue) {
		super(atContext, expressionValue);
		// TODO Auto-generated constructor stub
	}
   
	@Override
	public String execute(String arg0) throws AWSExpressionException {
		// TODO Auto-generated method stub
		String dept = getParameter(arg0, 1); //部门
		String fkdw = getParameter(arg0, 2); //部门标识
		String sql="";
		System.out.println("com.awspaas.user.apps.tianjiu.copy.at.getShangshiByUID_dept:"+dept);
		if(!dept.isEmpty()){
			if(dept.indexOf("企服总部")>-1||dept.indexOf("平台集团")>-1||dept.indexOf("网科集团")>-1||dept.indexOf("天九共享平台投资集团有限公司")>-1||dept.indexOf("天九共享网络科技集团有限公司")>-1||dept.indexOf("天九共享智慧企业服务有限责任公司")>-1){
				sql=fkdw+" in ('企服总部','平台集团','网科集团','开发集团','孵化集团','天九共享平台投资集团有限公司','天九共享网络科技集团有限公司','天九共享智慧企业服务有限责任公司')";
			}else{
				sql=fkdw+" not in ('企服总部','平台集团','网科集团','开发集团','孵化集团','天九共享平台投资集团有限公司','天九共享网络科技集团有限公司','天九共享智慧企业服务有限责任公司'  )";
			}
		}
		System.out.println("com.awspaas.user.apps.tianjiu.copy.at.getShangshiByCC:"+sql);
		
		return sql;
	}
}
