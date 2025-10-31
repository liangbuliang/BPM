package com.awspaas.user.apps.bankstatement.event;
import com.actionsoft.bpms.dw.design.event.DataWindowBeforeLoadEventInterface;
import com.actionsoft.bpms.dw.design.event.DataWindowFormatSQLEventInterface;
import com.actionsoft.bpms.dw.exec.component.DataView;
import com.actionsoft.bpms.dw.exec.component.model.awsdw.ExecDataViewModel;
import com.actionsoft.bpms.server.UserContext;


/**
 * 视图加载前的触发器
 *
 * @return 格式化好的sql语句 说明： 1.必须实现类 com.actionsoft.bpms.dw.design.event.DataWindowBeforeLoadEventInterface 2.此示例实现的是 : admin用户不能查看此视图
 */
public class YHLS_DataWindowValidateEvent implements DataWindowFormatSQLEventInterface  {
 
	/**
	 * 格式化SQL语句的触发器
	 * 
	 * @param me 用户上下文
	 * @param view dw视图对象
	 * @param sql sql语句
	 * @return 格式化好的sql语句 
	 * 说明:1.必须实现类 com.actionsoft.bpms.dw.design.event.DataWindowFormatSQLEventInterface 
	 *     2.示例说明:只有admin用户能够查询所有数据,其他用户只能查看自己创建的信息
	 */
	   public String getDescription() {
	        return "银行流水数据排序事件";
	    }

	    public String getProvider() {
	        return "梁雪冬";
	    }

	    public String getVersion() {
	        return "1.0";
	    }

  


	    public String formatSQL(UserContext me, DataView view, String sql) {

	        return "select * from  ("+sql+") order by PXXH ASC";
	      }

		}