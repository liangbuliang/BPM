package com.awspaas.user.apps.tianjiu.copy.job;

import java.util.List;

import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.actionsoft.bpms.commons.database.RowMap;
import com.actionsoft.bpms.schedule.IJob;
import com.actionsoft.bpms.util.DBSql;

public class SumZFPHJAMTPassJob implements IJob {
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		

		
	
		String sql="";
		//获取合同申请单信息
		sql="SELECT * from BO_TJ_HTSQJL";
		System.out.println("获取合同申请单信息:"+sql);
        List<RowMap> dataList = DBSql.getMaps(sql);

		 if  (dataList != null && dataList.size() > 0) {
			 for (RowMap rowMap : dataList) {
	
			String bindid = rowMap.getString("BINDID");
			String ZFPHJ_AMT=DBSql.getString("select  sum(FK_AMT)  from BO_TJ_FK_PLAN where bindid='"+bindid+"'");
			  if(ZFPHJ_AMT==null){
				  ZFPHJ_AMT="0";
			  }
			//项目名称
			String  sqlch ="update  BO_TJ_HTSQJL SET ZFPHJ_AMT='"+ZFPHJ_AMT+"' where bindid='"+bindid+"'";
			DBSql.update(sqlch);
		  
		}
		

		}
	
	}
}