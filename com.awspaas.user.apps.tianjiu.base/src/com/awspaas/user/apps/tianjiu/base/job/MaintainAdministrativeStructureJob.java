package com.awspaas.user.apps.tianjiu.base.job;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.commons.database.RowMap;
import com.actionsoft.bpms.schedule.IJob;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.bpms.util.UtilString;
import com.actionsoft.sdk.local.SDK;
import com.actionsoft.sdk.local.api.LogAPI;
import com.actionsoft.sdk.local.api.ORGAPI;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.awspaas.user.apps.tianjiu.base.po.orgDept;
import com.awspaas.user.apps.tianjiu.base.po.orgUser;
import com.awspaas.user.apps.tianjiu.base.util.tianjiuBaseConst;
import okhttp3.*;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;

public class MaintainAdministrativeStructureJob implements IJob {
    static SimpleDateFormat df3 = new SimpleDateFormat("yyyy-MM-dd 02:20:00");

    /**
     * 通过时间戳方式增量获取组织信息接口数据
     *
     * @return 组织信息数据JSON串
     * @throws IOException
     * @author ZZD
     * @date 2021-8-18下午03:35:02
     */
    public static List<orgDept> getTimeMethodAddCompanyInfoData(String beginDate, String endDate) throws IOException {
        List<orgDept> jsonAllList = new ArrayList<orgDept>();
        int i = 1;
        boolean bLoop = true;
        while (bLoop) {
            OkHttpClient client = new OkHttpClient();
            MediaType mediaType = MediaType.parse("application/json");
            RequestBody body = RequestBody.create(mediaType,
                    "{\r\n\t\"StartTime\": \"" + beginDate + "\",\r\n\t\"StopTime\": \"" + endDate
                            + "\",\t\r\n\t\"PageIndex\": " + i + ",\r\n\t\"PageSize\": 300\r\n}");
            Request request = new Request.Builder().url("https://tjsso.tjos.com:8091/idmQuery/queryOrgInfo").post(body)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Authorization", "Basic aWRtdXNlcjoqJjI4MmpAMzQ=").addHeader("cache-control", "no-cache")
                    .addHeader("Postman-Token", "fd6635c8-8537-4334-a360-b8600dedf9ea").build();
            Response response = client.newCall(request).execute();
            String jsonData = response.body().string().toString();
            JSONObject jsoOrgData = JSONObject.parseObject(jsonData);
            String code = jsoOrgData.getString("Code"); // 返回状态码
            String total = jsoOrgData.getString("Total"); // 组织总数量
            if ("200".equals(code)) {
                if ("0".equals(total)) {
                    bLoop = false;
                } else {
                    JSONArray jaOrgData = JSON.parseArray(JSON.toJSONString(jsoOrgData.get("Data")));
                    List<orgDept> lsJsonData = JSON.parseArray(jaOrgData.toString(), orgDept.class);
                    for (int j = 0; j < lsJsonData.size(); j++) {
                        orgDept orgdept = new orgDept();
                        orgdept = lsJsonData.get(j);
                        jsonAllList.add(orgdept);
                    }
                }
            }
            i++;
        }
        return jsonAllList;
    }

    /**
     * 通过时间戳方式增量获取账号信息接口
     *
     * @param beginDate
     * @param endDate
     * @return
     * @throws IOException
     * @author ZZD
     * @date 2021-8-23下午02:18:15
     */
    public static List<orgUser> getTimeMethodAddUserInfoData(String beginDate, String endDate) throws IOException {
        List<orgUser> jsonUserAllList = new ArrayList<orgUser>();
        int i = 1;
        boolean bLoop = true;
        while (bLoop) {
            OkHttpClient client = new OkHttpClient();
            MediaType mediaType = MediaType.parse("application/json");
            RequestBody body = RequestBody.create(mediaType,
                    "{\r\n\t\"ClientID\": \"YHBPM\",\r\n\t\"StartTime\": \"" + beginDate + "\","
                            + "\r\n\t\"StopTime\": \"" + endDate + "\",\t\r\n\t\"PageIndex\": " + i
                            + ",\r\n\t\"PageSize\": 300\r\n\t\r\n}");
            Request request = new Request.Builder().url("https://tjsso.tjos.com:8091/idmQuery/queryUserAccountInfo")
                    .post(body).addHeader("Content-Type", "application/json")
                    .addHeader("Authorization", "Basic aWRtdXNlcjoqJjI4MmpAMzQ=").addHeader("cache-control", "no-cache")
                    .addHeader("Postman-Token", "f68abea3-4f0d-4693-be81-70d068e30047").build();
            Response response = client.newCall(request).execute();
            String jsonData = response.body().string().toString();
            JSONObject jsoUserData = JSONObject.parseObject(jsonData);
            
            System.out.println("com.awspaas.user.apps.tianjiu.base.job.MaintainAdministrativeStructureJob.getTimeMethodAddUserInfoData:"+jsoUserData.toString());
            String code = jsoUserData.getString("Code"); // 返回状态码
            String total = jsoUserData.getString("Total"); // 组织总数量
            if ("200".equals(code)) {
                JSONArray jaUserData = JSON.parseArray(JSON.toJSONString(jsoUserData.get("Data")));
                if ("0".equals(total)) {
                    bLoop = false;
                } else {
                    List<orgUser> lsJsonData = JSON.parseArray(jaUserData.toString(), orgUser.class);
                    for (int j = 0; j < lsJsonData.size(); j++) {
                        orgUser orguser = new orgUser();
                        orguser = lsJsonData.get(j);
                        jsonUserAllList.add(orguser);
                    }
                }
            }
            i++;
        }
        return jsonUserAllList;
    }

    @Override
    public void execute(JobExecutionContext arg0) throws JobExecutionException {
        SimpleDateFormat df1 = new SimpleDateFormat("yyyy-MM-dd 00:00:00");
        SimpleDateFormat df2 = new SimpleDateFormat("yyyy-MM-dd 02:20:00");
        String beginDate = "";
        String endDate = "";

        String sql_date = "select BEGIN_DATE,END_DATE FROM BO_EU_START";
        Map<String, Object> map_date = DBSql.getMap(sql_date, new Object[]{});

        if (map_date != null) {
            // 手工执行
            beginDate = (String) map_date.get("BEGIN_DATE");
            endDate = (String) map_date.get("END_DATE");
        } else {
            // 系统定时执行
            Calendar nowDate = Calendar.getInstance();
            Date nDate = nowDate.getTime(); // 当天日期

            endDate = df2.format(nDate);

            nowDate.add(Calendar.DATE, -2);
            Date bDate = nowDate.getTime(); // 前7天日期
            beginDate = df1.format(bDate);
        }

        try {
            System.err.println("行政架构人员数据同步服务========开始");
            System.err.println("同步开始时间:" + beginDate);
            System.err.println("同步结束时间:" + endDate);
            /** 1.执行ORG定时任务 **/
            executeSystemOrgJob(beginDate, endDate);
            /** 2.添加人员信息 **/
            executeSystemUserInfoJob(beginDate, endDate);
            /** 3.同步组织架构负责人 **/
			//executeDeptLeadInfoJob();
            System.err.println("行政架构人员数据同步服务========结束");
        } catch (Exception e) {
            LogAPI.getLogger(this.getClass()).error("行政架构人员数据同步服务异常", e);
        }
    }

    /**
     * add OrgInfo
     *
     * @param beginDate
     * @param endDate
     * @throws IOException
     * @author ZZD
     * @date 2021-8-23下午04:51:20
     */
    private void executeSystemOrgJob(String beginDate, String endDate) throws IOException {
        ORGAPI orgApi = SDK.getORGAPI(); // 组织接口API
        List<orgDept> orgJson = null; // 获取组织信息
        // 1.先执行通过时间窗方式增量获取组织信息接口数据
        orgJson = getTimeMethodAddCompanyInfoData(beginDate, endDate);
        if (UtilString.isEmpty(orgJson)) {
            return;
        }
        for (orgDept objDept : orgJson) {
            String strLv = "0";
            if (!UtilString.isEmpty(objDept.getDept_level())) {
                strLv = objDept.getDept_level();
            }
            int iLv = Integer.parseInt(strLv);
            if (iLv == 3 && tianjiuBaseConst.COMPANYNO_TOJOY.equals(objDept.parentId)) {
                String strJtSql = "SELECT ID,EXT1,DEPARTMENTNAME,CLOSED FROM ORGDEPARTMENT WHERE PARENTDEPARTMENTID='0' AND COMPANYID='"
                        + tianjiuBaseConst.COMPANYID_TOJOY + "' AND DEPARTMENTNO='" + objDept.getId() + "'";
                RowMap rmCkData = DBSql.getMap(strJtSql, new Object[]{});

                String strCheckStaus = objDept.getStatus();
                String DEPARTMENTNAME = objDept.getName(); // 部门名称
                String strFzr = objDept.getPrincipal(); // 负责人
                String updateTime = objDept.getUpdateTime(); // 更新时间
                if (UtilString.isNotEmpty(strFzr)) {
                    strFzr = strFzr.substring(0, 8);
                }
                if (rmCkData != null) {
                    String strJtid = rmCkData.getString("ID");
                    String strJtPid = rmCkData.getString("EXT1");
                    String strJtNm = rmCkData.getString("DEPARTMENTNAME");
                    String strJtZt = rmCkData.getString("CLOSED");
                    if ("1".equals(strCheckStaus)) {
                        if ("1".equals(strJtZt)) {
                            orgApi.activeDepartment(strJtid);
                        }
                        if (strJtPid.equals(objDept.getParentId())) {
                            if (!DEPARTMENTNAME.equals(strJtNm)) {
                                orgApi.updateDepartment(strJtid, DEPARTMENTNAME, "NOUPDATE", "NOUPDATE",
                                        tianjiuBaseConst.COMPANYNO_TOJOY, strFzr, "3", "", "NOUPDATE", "0",
                                        "NOUPDATE", "NOUPDATE", updateTime);
                            }
                        } else {
                            String strQySql = "select ID from ORGDEPARTMENT WHERE DEPARTMENTNO='" + objDept.getParentId()
                                    + "'";
                            String strTargetId = DBSql.getString(strQySql);
                            orgApi.moveDepartmentToDepartment(strJtid, strTargetId);
                            orgApi.updateDepartment(strJtid, DEPARTMENTNAME, "NOUPDATE", "NOUPDATE",
                                    objDept.getParentId(), strFzr, "3", "", "NOUPDATE", "0",
                                    "NOUPDATE", "NOUPDATE", updateTime);
                        }
                    } else {
                        // 活跃变注销
                        if ("0".equals(strJtZt)) {
                            orgApi.closeDepartment(strJtid);
                        }
                    }
                } else {
                    if ("1".equals(strCheckStaus)) {
                        orgApi.createDepartment(tianjiuBaseConst.COMPANYID_TOJOY, DEPARTMENTNAME, objDept.getId(), "",
                                "0", tianjiuBaseConst.COMPANYNO_TOJOY, strFzr, "3", "", "", "0", "",
                                updateTime, "");
                    }
                }
            }
        }
        addDeptData(orgJson, 3);
    }

    /**
     * add child step
     *
     * @param jsonList
     * @param childList
     * @author ZZD
     * @date 2021-8-23上午11:55:00
     */
    private void addDeptData(List<orgDept> lsJkData, int iLv) {
        ORGAPI orgApi = SDK.getORGAPI(); // 组织接口API
        iLv = iLv + 1;
        for (orgDept objDept : lsJkData) {
            int iTmpLv = Integer.parseInt(objDept.getDept_level());
            String strTmpPid = objDept.getParentId();
            if (iLv == iTmpLv) {
                String strInDepPno = objDept.getParentId(); // 人力架构的上级部门ID
                String strInDepPnoSql = "select ID from ORGDEPARTMENT where COMPANYID='"
                        + tianjiuBaseConst.COMPANYID_TOJOY + "' and DEPARTMENTNO='" + strInDepPno + "'";
                String strBpmPid = DBSql.getString(strInDepPnoSql); // BPM架构的上级部门 ID
                String strInDepNo = objDept.getId();  // 人力架构的部门 ID
                // 人力同步的部门在BPM是否已经存在的校验
                String strCkSql = "select ID,EXT1,DEPARTMENTNAME,CLOSED from ORGDEPARTMENT where COMPANYID='"
                        + tianjiuBaseConst.COMPANYID_TOJOY + "' and DEPARTMENTNO='" + strInDepNo + "'";
                RowMap rmCkData = DBSql.getMap(strCkSql, new Object[]{});

                String strCheckStaus = objDept.getStatus(); // 人力架构的部门状态
                String DEPARTMENTNAME = objDept.getName(); // 部门名称
                String strFzr = objDept.getPrincipal(); // 负责人
                String updateTime = objDept.getUpdateTime(); // 更新时间
                if (rmCkData != null) {
                    String strCkId = rmCkData.getString("ID"); // BPM架构的部门ID
                    String strCkPid = rmCkData.getString("EXT1"); // BPM保存的更新前的人力架构的上级部门ID
                    String strCkDepNm = rmCkData.getString("DEPARTMENTNAME"); // BPM架构的部门名称
                    String strCkDepZt = rmCkData.getString("CLOSED"); // BPM架构的部门状态
                    // 人力系统的部门状态为激活态
                    if ("1".equals(strCheckStaus)) {
                        // 从注销状态激活
                        if ("1".equals(strCkDepZt)) {
                            orgApi.activeDepartment(strCkId);
                        }
                        // 此部门的上级部门ID是否相等
                        if (strCkPid.equals(strInDepPno)) {
                            // 上级部门ID相等更新部门信息
                            if (!DEPARTMENTNAME.equals(strCkDepNm)) {
                                orgApi.updateDepartment(strCkId, DEPARTMENTNAME, "NOUPDATE", "NOUPDATE",
                                        "NOUPDATE", strFzr, String.valueOf(iLv), "", "NOUPDATE", "NOUPDATE",
                                        "NOUPDATE", "NOUPDATE", updateTime);
                            }
                        } else {
                            // 上级部门ID不等、迁移到新的部门下并更新部门信息
                            orgApi.moveDepartmentToDepartment(strCkId, strBpmPid);
                            orgApi.updateDepartment(strCkId, DEPARTMENTNAME, "NOUPDATE", "NOUPDATE",
                                    objDept.getParentId(), strFzr, String.valueOf(iLv), "", "NOUPDATE", "NOUPDATE",
                                    "NOUPDATE", "NOUPDATE", updateTime);
                        }
                    } else {
                        // 注销部门
                        if ("0".equals(strCkDepZt)) {
                            orgApi.closeDepartment(strCkId);
                        }
                    }
                } else {
                    // 新建部门信息
                    if ("1".equals(strCheckStaus)) {
                        orgApi.createDepartment(tianjiuBaseConst.COMPANYID_TOJOY, DEPARTMENTNAME, strInDepNo, "",
                                strBpmPid, strInDepPno, strFzr, String.valueOf(iLv), "", "", "0", "",
                                updateTime, "");
                    }
                }
            }
        }
        if (lsJkData.size() > 0 && iLv < 13) {
            addDeptData(lsJkData, iLv);
        }
    }

    /**
     * add UserInfo
     *
     * @param beginDate
     * @param endDate
     * @throws IOException
     * @author ZZD
     * @date 2021-8-23下午04:49:55
     */
    public void executeSystemUserInfoJob(String beginDate, String endDate) throws IOException {
        List<orgUser> orgUserJson = null; // 获取组织信息
        ORGAPI orgApi = SDK.getORGAPI(); // 组织接口API
        String defaultPassword = DBSql.getString("SELECT DEFAULT_PASSWORD FROM DEFAULT_PASSWORD");
        // 1.先执行通过时间窗方式增量获取组织信息接口数据

        orgUserJson = getTimeMethodAddUserInfoData(beginDate, endDate);
        if (UtilString.isEmpty(orgUserJson)) {
            return;
        }
        for (orgUser orgUser : orgUserJson) {
            try {
                String Sql_2 = "SELECT USERID,CLOSED FROM ORGUSER WHERE USERID='" + orgUser.getAccountNo() + "'";
                RowMap rmUserData = DBSql.getMap(Sql_2, new Object[]{});
                if (rmUserData != null) {
                    String strUid = rmUserData.getString("USERID");
                    String strClosed = rmUserData.getString("CLOSED");
                    if ("1".equals(orgUser.getPsn_status())) {
                        String Sql_3 = "SELECT ID FROM ORGDEPARTMENT WHERE DEPARTMENTNO='" + orgUser.getPk_dept() + "'";
                        String departmentId = DBSql.getString(Sql_3);
                        if (UtilString.isNotEmpty(departmentId)) {
                            Map<String, Object> mapUser = new HashMap<String, Object>();
                            mapUser.put("departmentId", departmentId);
                            mapUser.put("email", orgUser.getEmail());
                            mapUser.put("ext1", orgUser.getPk_psndoc());
                            mapUser.put("ext2", orgUser.getPk_dept());
                            mapUser.put("ext3", orgUser.getWeChatId());
                            mapUser.put("ext4", orgUser.getCarId());
                            mapUser.put("ext5", orgUser.getBankCardNumber());
                            //mapUser.put("mobile", orgUser.getMobile());
                            mapUser.put("userName", orgUser.getAccountName());
                            mapUser.put("userNo", orgUser.getNewWorkNo());
                            // 更新用户
                            orgApi.updateUser(strUid, mapUser);
                        }
                        orgApi.disabledUser(strUid);
                    } else {
                        String Sql_3 = "SELECT ID FROM ORGDEPARTMENT WHERE DEPARTMENTNO='" + orgUser.getPk_dept() + "'";
                        String departmentId = DBSql.getString(Sql_3);
                        if (UtilString.isNotEmpty(departmentId)) {
                            Map<String, Object> mapUser = new HashMap<String, Object>();
                            mapUser.put("departmentId", departmentId);
                            mapUser.put("email", orgUser.getEmail());
                            mapUser.put("ext1", orgUser.getPk_psndoc());
                            mapUser.put("ext2", orgUser.getPk_dept());
                            mapUser.put("ext3", orgUser.getWeChatId());
                            mapUser.put("ext4", orgUser.getCarId());
                            mapUser.put("ext5", orgUser.getBankCardNumber());
                            //mapUser.put("mobile", orgUser.getMobile());
                            mapUser.put("userName", orgUser.getAccountName());
                            mapUser.put("userNo", orgUser.getNewWorkNo());
                            // 更新用户
                            orgApi.updateUser(strUid, mapUser);
                        }
                        if ("1".equals(strClosed)) {
                            orgApi.activateUser(strUid);
                        }
                    }
                } else {
                    String Sql_3 = "SELECT ID FROM ORGDEPARTMENT WHERE DEPARTMENTNO='" + orgUser.getPk_dept() + "'";
                    String departmentId = DBSql.getString(Sql_3);
                    if (UtilString.isNotEmpty(departmentId)) {
                        if ("0".equals(orgUser.getPsn_status())) {
                            orgApi.createUser(departmentId, orgUser.getAccountNo(), orgUser.getAccountName(),
                                    tianjiuBaseConst.ROLE_EMPLOYEE, orgUser.getNewWorkNo(), defaultPassword, false,
                                    orgUser.getEmail(), "", "", "", "", "", "", "",
                                    orgUser.getPk_psndoc(), orgUser.getPk_dept(), orgUser.getWeChatId(),
                                    orgUser.getCarId(), orgUser.getBankCardNumber(), "");
                            // 员工收款账户表BO_TJ_YGSKZHMX
//                            BO ygskzhmx = new BO();
//                            ygskzhmx.set("ZHBH", orgUser.getNewWorkNo()); // 账户编号
//                            ygskzhmx.set("ZHMC", orgUser.getAccountName()); // 账户名称
//                            ygskzhmx.set("ZHZJH", orgUser.getCarId()); // 账户证件号
//                            ygskzhmx.set("YHKH", orgUser.getBankCardNumber()); // 银行卡号
//                            SDK.getBOAPI().createDataBO("BO_TJ_YGSKZHMX", ygskzhmx, null);
                        }
                    }
                }
            } catch (Exception e) {
                LogAPI.getLogger(this.getClass()).error("调用4A系统的增量获取账号信息接口异常", e);
            }
        }
    }

    /**
     * 同步直属领导和单位负责人数据
     *
     * @author 张志东
     */
    private void executeDeptLeadInfoJob() {
        Map<String, Object> mapData = new HashMap<String, Object>();
        String strOrgSql = "select ID,DEPARTMENTNO,EXT2,EXT3,CLOSED from ORGDEPARTMENT " + " where COMPANYID='"
                + tianjiuBaseConst.COMPANYID_TOJOY + "' AND PARENTDEPARTMENTID!='0' and EXT2 IS NOT NULL ORDER BY EXT3";
        List<RowMap> lsData = DBSql.getMaps(strOrgSql, mapData);
        for (RowMap rmData : lsData) {
            String strDepId = rmData.getString("ID"); // 部门ID
            String strDepNo = rmData.getString("DEPARTMENTNO"); // 部门编号
            String strLeadGh = rmData.getString("EXT2"); // 负责人工号
            String strDepLv = rmData.getString("EXT3"); // 部门层级
            if (UtilString.isNotEmpty(strLeadGh)) {
                // 单位负责人数据同步
                if ("4".equals(strDepLv)) {
                    syncDwfzr(strDepId, strLeadGh);
                } else {
                    // 直属领导数据同步
                    syncZjLead(strDepId, strDepNo, strLeadGh);
                }
            }
        }
    }

    /**
     * 同步单位负责人
     *
     * @param depId
     * @param depNo
     * @param leadGh
     * @author 张志东
     */
    private void syncZjLead(String depId, String depNo, String leadGh) {
        String strSyncSql = "select OD.DEPARTMENTNO AS DEPARTMENTNO,OU.USERID AS USERID from ORGUSER OU,ORGDEPARTMENT OD "
                + " where OU.DEPARTMENTID=OD.ID and OU.USERNO='" + leadGh + "'";
        Map<String, Object> mapGhData = new HashMap<String, Object>();
        mapGhData = DBSql.getMap(strSyncSql, new Object[]{});
        if (null != mapGhData) {
            String strGhDepNo = mapGhData.get("DEPARTMENTNO").toString();
            String strGhUserId = mapGhData.get("USERID").toString();
            if (depNo.equals(strGhDepNo)) {
                // 该部门的现管理者获取
                String strXzLeadSql = "select USERID from ORGUSER where DEPARTMENTID='" + depId + "' and ISMANAGER='1'";
                String strXzLead = DBSql.getString(strXzLeadSql);
                if (UtilString.isNotEmpty(strXzLead)) {
                    if (!strXzLead.equals(strGhUserId)) {
                    	//取消原部门管理者身份
                        SDK.getORGAPI().cancelDepartmentManager(depId, strXzLead);
                        //任命现部门管理者身份
                        SDK.getORGAPI().assertDepartmentManager(depId, strGhUserId);
                    }
                } else {
                	 //任命现部门管理者身份
                    SDK.getORGAPI().assertDepartmentManager(depId, strGhUserId);
                }
            } else {
                String strXzLeadSql = "select ID,USERID from ORGUSERMAP where DEPARTMENTID='" + depId
                        + "' and ISMANAGER='1'";
                Map<String, Object> mapXzlead = new HashMap<String, Object>();
                mapXzlead = DBSql.getMap(strXzLeadSql, new Object[]{});
                if (null != mapXzlead) {
                    String strXzLeadId = mapXzlead.get("ID").toString();
                    SDK.getORGAPI().removeUserMap(strXzLeadId);
                    SDK.getORGAPI().createUserMap(strGhUserId, depId, "03debcc2-ec3a-44bf-a733-6863ad29c5f5", true,
                            false);
                } else {
                    SDK.getORGAPI().createUserMap(strGhUserId, depId, "03debcc2-ec3a-44bf-a733-6863ad29c5f5", true,
                            false);
                }
            }
        }
    }

    /**
     * 同步单位负责人
     *
     * @param depId
     * @param leadGh
     * @author 张志东
     */
    private void syncDwfzr(String depId, String leadGh) {
        String strSyncSql = "select USERID from ORGUSER where USERNO='" + leadGh + "'";
        String strGhUserId = DBSql.getString(strSyncSql);
        if (UtilString.isNotEmpty(strGhUserId)) {
            String strXzDwfzSql = "select ID,USERID from ORGUSERMAP where DEPARTMENTID='" + depId
                    + "' and ROLEID='ab2d12cd-6f5d-4e66-8cce-5bdfc4c1c94c'";
            Map<String, Object> mapXzDwfzr = new HashMap<String, Object>();
            mapXzDwfzr = DBSql.getMap(strXzDwfzSql, new Object[]{});
            if (null != mapXzDwfzr) {
                String strXzDwfzId = mapXzDwfzr.get("ID").toString();
                String strXzDwfzr = mapXzDwfzr.get("USERID").toString();
                if (!strXzDwfzr.equals(strGhUserId)) {
                    SDK.getORGAPI().removeUserMap(strXzDwfzId);
                    SDK.getORGAPI().createUserMap(strGhUserId, depId, "ab2d12cd-6f5d-4e66-8cce-5bdfc4c1c94c", true,
                            false);
                }
            } else {
                SDK.getORGAPI().createUserMap(strGhUserId, depId, "ab2d12cd-6f5d-4e66-8cce-5bdfc4c1c94c", true, false);
            }
        }
    }
}
