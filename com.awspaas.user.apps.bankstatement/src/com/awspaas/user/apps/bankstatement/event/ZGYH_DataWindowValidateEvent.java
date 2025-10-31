package com.awspaas.user.apps.bankstatement.event;
import java.util.Map;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.dw.exec.event.ideimport.DataWindowValidateImport;
import com.actionsoft.bpms.server.UserContext;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.exception.BPMNError;

/**
 * 视图加载前的触发器
 *
 * @return 格式化好的sql语句 说明： 1.必须实现类 com.actionsoft.bpms.dw.design.event.DataWindowBeforeLoadEventInterface 2.此示例实现的是 : admin用户不能查看此视图
 */
public class ZGYH_DataWindowValidateEvent extends DataWindowValidateImport  {
 

	/**
	 * 导入前校验事件
	 * 
	 * @param me 用户上下文
	 * @param bo 导入的一行数据
	 * @param boName 导入的表
	 * @param errorMsg 错误信息存放，key 错误字段value 错误信息
	* @param type 导入类型，add 新增 update 更新
	 * @return 修改好的bo 返回null代表忽略该条数据
	 * 说明： 1.必须继承类 com.actionsoft.bpms.dw.exec.event.ideimport.DataWindowValidateImport 
	 *
	 */
	   public String getDescription() {
	        return "银行流水数据导入校验事件";
	    }

	    public String getProvider() {
	        return "梁雪冬";
	    }

	    public String getVersion() {
	        return "1.0";
	    }

    @Override
    public BO excute(UserContext me, BO bo, String boName, Map<String, String> errorMsg, String type,
                     Map<String, Object> extendParams) {    
		  String BFZH=bo.getString("BFZH");
		  String BFHM=bo.getString("BFHM");
		  String TRADEAMOUNT=bo.getString("TRADEAMOUNT");
		  if(TRADEAMOUNT.indexOf("-")!=-1){
			  BFHM=bo.getString("BFHM");
			  BFZH=bo.getString("BFZH");
		  }else{
			  BFZH=bo.getString("DFZH");
			  BFHM=bo.getString("DFHM"); 
			  
		  }
		  int BFZHSql=Integer.valueOf(DBSql.getString("select count(*)  from  BO_TJ_TJFRDW_DA  where ACCTNO = '"+BFZH+"'"));
		  int BFHMSql=Integer.valueOf(DBSql.getString("select count(*)  from  BO_TJ_TJFRDW_DA  where DEPARTMENTNAME = '"+BFHM+"'"));
		  int PPMSql=Integer.valueOf(DBSql.getString("select count(*)  from  BO_TJ_TJFRDW_DA  where DEPARTMENTNAME = '"+BFHM+"' and ACCTNO = '"+BFZH+"'"));
		  String BFSXDM=bo.getString("BFSXDM");
		  int BFSXDMSql=Integer.valueOf(DBSql.getString("select count(*)  from  BO_TJ_TJFRDW_DA  where UNIFIED_CD = '"+BFSXDM+"' and ACCTNO = '"+BFZH+"'"));
		  int BFSXDMSql1=Integer.valueOf(DBSql.getString("select count(*)  from  BO_TJ_TJFRDW_DA  where UNIFIED_CD = '"+BFSXDM+"'"));
		  
		  
		  System.out.println("GSYH_DataWindowValidateEvent:"+BFZHSql);
		  System.out.println("GSYH_DataWindowValidateEvent:"+BFHMSql);
		  if (BFZHSql==0) {
		      errorMsg.put("BFZH", "本方账户有误！");
//		      throw new BPMNError("本方账户："+BFZH+"，有误！");
		    }
		  if (BFSXDMSql1==0) {
			  errorMsg.put("BFSXDM", "本方统一社会信用代码有误！");
//		      throw new BPMNError("本方账户："+BFZH+"，有误！");
		  }
		  if (BFSXDMSql==0) {
			  errorMsg.put("BFSXDM", "“本方账户”与“本方户名”匹配有误！");
//		      throw new BPMNError("本方账户："+BFZH+"，有误！");
		  }
//		  if (BFHMSql==0) {
//			  errorMsg.put("BFHM", "本方户名有误！");
//			  System.out.println("GSYH_DataWindowValidateEvent:本方户名有误！"+BFHMSql);
////			  throw new BPMNError("本方户名："+BFHM+"，有误！");
//		  }
//		  if (PPMSql==0) {
//			  errorMsg.put("BFZH", "本方户名："+BFHM+"与本方账户："+BFZH+"不匹配");
//			  System.out.println("GSYH_DataWindowValidateEvent:本方户名有误！"+BFHMSql);
////			  throw new BPMNError("本方户名："+BFHM+"与本方账户："+BFZH+"不匹配");
//		  }
		   
		    return bo;
		  }

		}