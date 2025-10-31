package com.tojoy.apps.fundingplan.event;

import java.util.Calendar;

import com.actionsoft.bpms.bpmn.engine.core.delegate.ProcessExecutionContext;
import com.actionsoft.bpms.bpmn.engine.listener.ExecuteListener;
import com.actionsoft.bpms.bpmn.engine.listener.ExecuteListenerInterface;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.sdk.local.SDK;
import com.tojoy.apps.fundingplan.util.publicBaseUtil;

public class zxtbSaveAfterComplete extends ExecuteListener implements ExecuteListenerInterface {
    @Override
    public String getDescription() {
        return "业务线执行计算表单中数据";
    }

    @Override
    public String getProvider() {
        return "梁雪冬";
    }

    @Override
    public String getVersion() {
        return "1.0";
    }

    public void execute(ProcessExecutionContext ctx) throws Exception {
    	//获取bindId 
        String bindId = ctx.getProcessInstance().getId();
        
        //业务线提报明细
        String YWXTB=DBSql.getString("select  COUNT(*) from  BO_EU_YWXTB_Z where  bindid='"+bindId+"'");
        String yf=mounthP();
        String SZLX =DBSql.getString(" select  SZLX  from  BO_EU_YWXTB_M  where  bindid='"+bindId+"'");
        
        if(YWXTB.equals("0")){
            String  BindId=DBSql.getString("select bindid  from  BO_EU_TBFJMB where JTTBMB='1' ORDER BY CREATEDATE DESC ");
            SDK.getBOAPI().query("BO_EU_TBMBMX").bindId(BindId).copyTo("BO_EU_YWXTB_Z", bindId).exec();
            
            
            DBSql.update("update   BO_EU_YWXTB_Z z  set "+yf+"=( select sum(JE)  from  BO_EU_ZJYWTB_S s where z.bindid=s.bindid  and  s.ZBMC=z.ZBMC  and  z.bindid='"+bindId+"' )     where  z.bindid='"+bindId+"' ");
            publicBaseUtil.saveAfterZX(bindId,"BO_EU_YWXTB_Z");
            
        }else{
        	DBSql.update("update BO_EU_YWXTB_Z set  ONE='"+0+"',TWO='"+0+"',THREE='"+0+"',FOUR='"+0+"',FIVE='"+0+"',SIX='"+0+"',SEVEN='"+0+"',EIGHT='"+0+"',NINE='"+0+"',TEN='"+0+"',ELEVEN='"+0+"',TWELVE='"+0+"' where  BINDID='"+bindId+"'");
        	DBSql.update("update   BO_EU_YWXTB_Z z  set "+yf+"=( select sum(JE)  from  BO_EU_ZJYWTB_S s where z.bindid=s.bindid  and  s.ZBMC=z.ZBMC  and  z.bindid='"+bindId+"' )     where  z.bindid='"+bindId+"' ");
        	publicBaseUtil.saveAfterZX(bindId,"BO_EU_YWXTB_Z");

        
        }    
        
        DBSql.update("update  BO_EU_YWXTB_M  set LCZT='1'  where  bindid='"+bindId+"'");
     
    }
	//需要回写的月份
	public static String mounthP(){
		  
		Calendar cal = Calendar.getInstance();
		int month = cal.get(Calendar.MONTH) + 2; // Calendar.MONTH返回的值是从0开始计数的，所以需要加1
		System.out.println(month);
		String  Lname="";
		if(month==1){
			Lname="ONE";
		}
		
		if(month==2){
			Lname="TWO";
		}
		
		if(month==3){
			Lname="THREE";
		}
		
		if(month==4){
			Lname="FOUR";
		}
		
		if(month==5){
			Lname="FIVE";
		}
		
		if(month==6){
			Lname="SIX";
		}
		
		if(month==7){
			Lname="SEVEN";
		}
		
		if(month==8){
			Lname="EIGHT";
		}
		
		if(month==9){
			Lname="NINE";
		}
		
		if(month==10){
			Lname="TEN";
		}
		if(month==11){
			Lname="ELEVEN";
		}
		if(month==12){
			Lname="TWELVE";
		}
		
		return Lname;
	}
    
}
