package com.tojoy.apps.fygl1.conutroller;


import com.actionsoft.bpms.commons.mvc.view.ResponseObject;
import com.actionsoft.bpms.server.bind.annotation.Controller;
import com.actionsoft.bpms.server.bind.annotation.Mapping;
import com.actionsoft.bpms.util.DBSql;

@Controller
public class DataToQXController {


    /*DEPARTMENTNAME  部门名称
     * HSDW_SHORT_NM       单位简称
     * HSDW_SHORT_CD       单位简码   
     * */
    @Mapping("com.awspaas.user.apps.gblc.GetDa_LIST")
    public String getDaList(String DEPARTMENTNAME, String HSDW_SHORT_NM, String HSDW_SHORT_CD) {
        ResponseObject ro = ResponseObject.newOkResponse();
        
        String sql="select COUNT(*) from  BO_TJ_TJFRDW_DA where  HSDW_SHORT_NM='"+HSDW_SHORT_NM+"'";
        
        String sql1="select COUNT(*) from  BO_TJ_TJFRDW_DA where HSDW_SHORT_CD='"+HSDW_SHORT_CD+"'";
        
        String count=DBSql.getString(sql);
        String count1=DBSql.getString(sql1);
        
        System.err.println("com.awspaas.user.apps.gblc.GetDa_LIST_sql:"+sql);
        if(count.equals("0")&&count1.equals("0")){
        	
        	  ro.put("res", "T");
        }else{
        	
        	  ro.put("res", "F");
        }
        
         
     
        return ro.toString();
    }

    
    
    /*DEPARTMENTNAME  部门名称
     * HSDW_SHORT_NM       单位简称
     * HSDW_SHORT_CD       单位简码   
     * */
    @Mapping("com.awspaas.user.apps.gblc.GetDa_LIST1111")
    public String getDaList1(String DEPARTMENTNAME, String HSDW_SHORT_NM, String HSDW_SHORT_CD) {
        ResponseObject ro = ResponseObject.newOkResponse();
        
        String sql="select COUNT(*) from  BO_TJ_TJFRDW_DA where  HSDW_SHORT_NM='"+HSDW_SHORT_NM+"'";
        
        String sql1="select COUNT(*) from  BO_TJ_TJFRDW_DA where HSDW_SHORT_CD='"+HSDW_SHORT_CD+"'";
        
        String count=DBSql.getString(sql);
        String count1=DBSql.getString(sql1);
        
        System.err.println("com.awspaas.user.apps.gblc.GetDa_LIST_sql:"+sql);
        if(count.equals("0")&&count1.equals("0")){
        	
        	  ro.put("res", "1111");
        }else{
        	
        	  ro.put("res", "22222");
        }
        
         
     
        return ro.toString();
    }

}
