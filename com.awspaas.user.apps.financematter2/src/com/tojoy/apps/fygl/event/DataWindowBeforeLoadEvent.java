package com.tojoy.apps.fygl.event;
import java.util.Calendar;

import com.actionsoft.bpms.dw.design.event.DataWindowBeforeLoadEventInterface;
import com.actionsoft.bpms.dw.exec.component.DataView;
import com.actionsoft.bpms.server.UserContext;
import com.actionsoft.bpms.util.DBSql;

/**
 * 视图加载前的触发器
 *
 * @return 格式化好的sql语句 说明： 1.必须实现类 com.actionsoft.bpms.dw.design.event.DataWindowBeforeLoadEventInterface 2.此示例实现的是 : admin用户不能查看此视图
 */
public class DataWindowBeforeLoadEvent implements DataWindowBeforeLoadEventInterface {
  public boolean excute(UserContext me, DataView view) {
    DBSql.update("UPDATE  BO_EU_TRAVEL_SUBSIDY A  SET SPSJ=(SELECT UPDATEDATE  FROM  BO_EU_TRAVEL_REPORTED B  WHERE A.BINDID=B.BINDID )");
    return true;
  }
}