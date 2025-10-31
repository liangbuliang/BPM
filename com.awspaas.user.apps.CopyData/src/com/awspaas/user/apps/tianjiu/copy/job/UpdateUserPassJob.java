package com.awspaas.user.apps.tianjiu.copy.job;

import java.util.List;

import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.actionsoft.bpms.commons.database.RowMap;
import com.actionsoft.bpms.schedule.IJob;
import com.actionsoft.bpms.util.DBSql;

public class UpdateUserPassJob implements IJob {
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		

		
		//开发项目映射表 存放的是从项目中台导出的数据
		String tablenamedy="BO_TJ_KFXMYS";	
		//自有项目映射表 存放的是从项目中台导出的数据
		String tablenamedyzy="BO_TJ_1702286453570";	
		
		//旧版本对公付款明细、对公冲销明细
		String dateFK="BO_TJ_YC_FK_S";	
		String dateBX="BO_TJ_YC_BX_S";	
		//新版本对公付款明细、对公冲销明细
		String dateDGPD="BO_EU_APMGT_DGPD";	
		String dateDGRD="BO_EU_APMGT_DGRD";	
		//新版本员工付款明细、员工冲销明细
		String dateYGPD="BO_EU_APMGT_YGPD";	
		String dateYGRD="BO_EU_APMGT_YGRD";	
		//收款明细
		String dateSK="BO_TJ_YC_SK_S";	
		//应收明细
		String dateYS="BO_TJ_YC_YS_S";
		//业务到款表
		String dataSJ="BO_TJ_XMDKSJ";
	
		String sql="";
		//同步开发项目-BPM单据   CREATEDATE < TO_DATE('2023-12-07', 'YYYY-MM-DD')
		sql="SELECT * from "+tablenamedy+" WHERE BM IN (SELECT DISTINCT BM FROM BO_TJ_KFXMYS where YYWZ='BPM单据' and  BM IS NOT NULL )";
		System.out.println("同步开发项目-BPM单据:"+sql);
        List<RowMap> dataList = DBSql.getMaps(sql);
//		 if  (dataList != null && dataList.size() > 0) {
//			 for (RowMap rowMap : dataList) {
//		
//			//项目编码
//			String BM = rowMap.getString("BM");
//			//项目名称
//			String ZXMBM = rowMap.getString("ZXMBM");
//			String ZXMMC = rowMap.getString("ZXMMC");
//			//更新旧版本对公付款明细、对公冲销明细
//			DBSql.update("UPDATE "+dateFK+" SET XMMC = '" + ZXMMC + "',XMMC_PK='"+ZXMBM+"'  WHERE XMMC_PK = '" + BM + "'  and CREATEDATE < TO_DATE('2023-12-07', 'YYYY-MM-DD')");
//			DBSql.update("UPDATE "+dateBX+" SET XMMC = '" + ZXMMC + "',XMMC_PK='"+ZXMBM+"'  WHERE XMMC_PK = '" + BM + "'  and CREATEDATE < TO_DATE('2023-12-07', 'YYYY-MM-DD')");
//			//收款明细
//			DBSql.update("UPDATE "+dateSK+" SET XMMC = '" + ZXMMC + "',XMMC_PK='"+ZXMBM+"'  WHERE XMMC_PK = '" + BM + "'  and CREATEDATE < TO_DATE('2023-12-07', 'YYYY-MM-DD')");
//			//应收明细  
//			DBSql.update("UPDATE "+dateYS+" SET XMMC = '" + ZXMMC + "',XMMC_PK='"+ZXMBM+"'  WHERE XMMC_PK = '" + BM + "'  and CREATEDATE < TO_DATE('2023-12-07', 'YYYY-MM-DD')");
//			//更新新版本对公付款明细、对公冲销明细
//			DBSql.update("UPDATE "+dateDGPD+" SET ENTRY_NAME = '" + ZXMMC + "',ENTRY_NAME_PK='"+ZXMBM+"'  WHERE ENTRY_NAME_PK = '" + BM + "' and CREATEDATE < TO_DATE('2023-12-07', 'YYYY-MM-DD')");
//			DBSql.update("UPDATE "+dateDGRD+" SET ENTRY_NAME = '" + ZXMMC + "',ENTRY_NAME_PK='"+ZXMBM+"'  WHERE ENTRY_NAME_PK = '" + BM + "' and CREATEDATE < TO_DATE('2023-12-07', 'YYYY-MM-DD')");
//			//更新新版本员工付款明细、员工冲销明细
//			DBSql.update("UPDATE "+dateYGPD+" SET ENTRY_NAME = '" + ZXMMC + "',ENTRY_NAME_PK='"+ZXMBM+"'  WHERE ENTRY_NAME_PK = '" + BM + "' and CREATEDATE < TO_DATE('2023-12-07', 'YYYY-MM-DD')");
//			DBSql.update("UPDATE "+dateYGRD+" SET ENTRY_NAME = '" + ZXMMC + "',ENTRY_NAME_PK='"+ZXMBM+"'  WHERE ENTRY_NAME_PK = '" + BM + "' and CREATEDATE < TO_DATE('2023-12-07', 'YYYY-MM-DD')");
//		  }
//		 }
		//同步开发项目-BPM业务到款
		sql="SELECT * from "+tablenamedy+" WHERE MC IN (SELECT DISTINCT MC FROM BO_TJ_KFXMYS where YYWZ='BPM业务到款' and MC IS NOT NULL)";
		System.out.println("同步开发项目-BPM业务到款:"+sql);
		dataList = DBSql.getMaps(sql);
		 if  (dataList != null && dataList.size() > 0) {
			 for (RowMap rowMap : dataList) {
	
			String MC = rowMap.getString("MC");
			//项目名称
			String ZXMMC = rowMap.getString("ZXMMC");
			//项目编码
			String BM = rowMap.getString("ZXMBM");
			//子项目模式
			String ZXMMS = rowMap.getString("ZXMMS");
			
			//项目归属集团
			String PROJECTOWNERSHIPGROUP = rowMap.getString("PROJECTOWNERSHIPGROUP");
		 	DBSql.update("UPDATE "+dataSJ+" SET PROJECTNAME = '" + MC + "',SUBPROJECTIDNAME='" + ZXMMC + "', SUBPROJECTID='"+BM+"',SUBPROJECTTYPENAME='"+ZXMMS+"', PROJECTOWNERSHIPGROUP='"+PROJECTOWNERSHIPGROUP+"' WHERE XMNM_LV3 = '" + MC + "'");
		 	DBSql.update("UPDATE "+dataSJ+" SET PROJECTNAME = '" + MC + "',SUBPROJECTIDNAME='" + ZXMMC + "', SUBPROJECTID='"+BM+"',SUBPROJECTTYPENAME='"+ZXMMS+"', PROJECTOWNERSHIPGROUP='"+PROJECTOWNERSHIPGROUP+"' WHERE XMNM_LV2 = '" + MC + "'  AND PROJECTNAME IS NULL");
		   System.out.println("AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA:UPDATE "+dataSJ+" SET PROJECTNAME = '" + MC + "',SUBPROJECTIDNAME='" + ZXMMC + "', SUBPROJECTID='"+BM+"',SUBPROJECTTYPENAME='"+ZXMMS+"', PROJECTOWNERSHIPGROUP='"+PROJECTOWNERSHIPGROUP+"' WHERE XMNM_LV2 = '" + MC + "'  AND PROJECTNAME IS NULL");
			  
		  }	
		}
		
		//自有项目-BPM单据
		sql="SELECT * from "+tablenamedyzy+" WHERE BM IN (SELECT DISTINCT BM FROM "+tablenamedyzy+" where  BM IS NOT NULL )";
		System.out.println("自有项目-BPM单据:"+sql);
		dataList = DBSql.getMaps(sql);
		 if  (dataList != null && dataList.size() > 0) {
			 for (RowMap rowMap : dataList) {
			//
			String 	MBM = rowMap.getString("BM");
			//项目编码
			String BM = rowMap.getString("ZBM");
			//项目名称   
			String MC = rowMap.getString("ZMC");
//			//更新旧版本对公付款明细、对公冲销明细
//			DBSql.update("UPDATE "+dateFK+" SET XMMC = '" + MC + "',XMMC_PK='"+BM+"'  WHERE XMMC_PK = '" + MBM + "' and CREATEDATE < TO_DATE('2023-12-07', 'YYYY-MM-DD')");
//			DBSql.update("UPDATE "+dateBX+" SET XMMC = '" + MC + "',XMMC_PK='"+BM+"'  WHERE XMMC_PK = '" + MBM + "' and CREATEDATE < TO_DATE('2023-12-07', 'YYYY-MM-DD')");
//			//收款明细
//			DBSql.update("UPDATE "+dateSK+" SET XMMC = '" + MC + "',XMMC_PK='"+BM+"'  WHERE XMMC_PK = '" + MBM + "' and CREATEDATE < TO_DATE('2023-12-07', 'YYYY-MM-DD')");
//			//应收明细
//			DBSql.update("UPDATE "+dateYS+"  SET XMMC = '" + MC + "',XMMC_PK='"+BM+"'  WHERE XMMC_PK = '" + MBM + "' and CREATEDATE < TO_DATE('2023-12-07', 'YYYY-MM-DD')");
//			//更新新版本对公付款明细、对公冲销明细
//			DBSql.update("UPDATE "+dateDGPD+" SET ENTRY_NAME = '" + MC + "',ENTRY_NAME_PK='"+BM+"'  WHERE ENTRY_NAME_PK = '" + MBM + "' and CREATEDATE < TO_DATE('2023-12-07', 'YYYY-MM-DD')");
//			System.out.println("UpdateUserPassJob_dateDGPD:"+"UPDATE "+dateDGPD+" SET ENTRY_NAME = '" + MC + "',ENTRY_NAME_PK='"+BM+"'  WHERE ENTRY_NAME_PK = '" + MBM + "' and CREATEDATE < TO_DATE('2023-12-07', 'YYYY-MM-DD')");
//			
//			
//			
//			DBSql.update("UPDATE "+dateDGRD+" SET ENTRY_NAME = '" + MC + "',ENTRY_NAME_PK='"+BM+"'  WHERE ENTRY_NAME_PK = '" + MBM + "' and CREATEDATE < TO_DATE('2023-12-07', 'YYYY-MM-DD')");
//			//更新新版本员工付款明细、员工冲销明细
//			DBSql.update("UPDATE "+dateYGPD+" SET ENTRY_NAME = '" + MC + "',ENTRY_NAME_PK='"+BM+"'  WHERE ENTRY_NAME_PK = '" + MBM + "' and CREATEDATE < TO_DATE('2023-12-07', 'YYYY-MM-DD')");
//			DBSql.update("UPDATE "+dateYGRD+" SET ENTRY_NAME = '" + MC + "',ENTRY_NAME_PK='"+BM+"'  WHERE ENTRY_NAME_PK = '" + MBM + "' and CREATEDATE < TO_DATE('2023-12-07', 'YYYY-MM-DD')");
//	
			//自有项目-BPM业务到款
		
			//子项目模式
			String ZXMMS = rowMap.getString("SUBPROJECTTYPENAME");
			//项目归属集团
			String PROJECTOWNERSHIPGROUP = rowMap.getString("PROJECTOWNERSHIPGROUP");
			//项目名称
			String PROJECTNAME = rowMap.getString("PROJECTNAME");
			//项目名称（一级）
			String XMNM_LV1 = rowMap.getString("XMNM_LV1");
			//项目名称（二级）
			String XMNM_LV2 = rowMap.getString("XMNM_LV2");
			//项目名称（三级）
			String XMNM_LV3 = rowMap.getString("XMNM_LV3");
			DBSql.update("UPDATE "+dataSJ+" SET PROJECTNAME = '" + PROJECTNAME + "',PROJECTOWNERSHIPGROUP='"+PROJECTOWNERSHIPGROUP+"',SUBPROJECTIDNAME='" + MC + "', SUBPROJECTID='"+BM+"',SUBPROJECTTYPENAME='"+ZXMMS+"'  WHERE XMNM_LV1 = '" + XMNM_LV1 + "' and XMNM_LV2='"+XMNM_LV2+"' and XMNM_LV3='"+XMNM_LV3+"' and  XMMC='"+PROJECTNAME+"'");
		 }	
		}
	
	}
}