package com.awspaas.user.apps.tianjiu.copy.Plugin;

import java.util.ArrayList;
import java.util.List;

import com.actionsoft.apps.listener.PluginListener;
import com.actionsoft.apps.resource.AppContext;
import com.actionsoft.apps.resource.plugin.profile.AWSPluginProfile;
import com.actionsoft.apps.resource.plugin.profile.AtFormulaPluginProfile;
import com.awspaas.user.apps.tianjiu.copy.at.getReciverByRole;
import com.awspaas.user.apps.tianjiu.copy.at.getSByUID;
import com.awspaas.user.apps.tianjiu.copy.at.getShangshiByCC;
import com.awspaas.user.apps.tianjiu.copy.at.getShangshiBySSJT;
import com.awspaas.user.apps.tianjiu.copy.at.getShangshiByUID;

public class fyglPlugin implements PluginListener {

    @Override
    public List<AWSPluginProfile> register(AppContext arg0) {
        List<AWSPluginProfile> lsFy = new ArrayList<>();

        lsFy.add(new AtFormulaPluginProfile("财务中台规则公式", "@getShangshiByUID(@departmentPathName(),str,str)", getShangshiByUID.class.getName(),
                "收款单位判断", "获取当前登录可以查询收款单位数据权限"));
        lsFy.add(new AtFormulaPluginProfile("财务中台规则公式", "@getShangshiBySSJT(@departmentPathName(),str)", getShangshiBySSJT.class.getName(),
        		"归属集团判断", "获取当前登录可以查询收款单位数据权限"));
        lsFy.add(new AtFormulaPluginProfile("财务中台规则公式", "@getReciverByRole(@departmentPathName(),str)", getReciverByRole.class.getName(),
        		"角色编码和项目编码", "获取审批人根据角色编码和项目编码"));
        lsFy.add(new AtFormulaPluginProfile("财务中台规则公式", "@getSByUID(@departmentPathName())", getSByUID.class.getName(),
        		"归属集团判断", "获取当前登录可以查询所属集团"));
        lsFy.add(new AtFormulaPluginProfile("财务中台规则公式", "@getShangshiByCC(@departmentPathName(),str)", getShangshiByCC.class.getName(),
        		"出差应用归属集团判断", "获取当前登录可以查询出差所属集团"));

        return lsFy;
    }

}
