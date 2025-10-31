package com.tojoy.apps.fundingplan.Plugin;

import java.util.ArrayList;
import java.util.List;

import com.actionsoft.apps.listener.PluginListener;
import com.actionsoft.apps.resource.AppContext;
import com.actionsoft.apps.resource.plugin.profile.AWSPluginProfile;

public class tjhtglPlugin implements PluginListener {
    public List<AWSPluginProfile> register(AppContext appContext) {
        List<AWSPluginProfile> lsTjhtgl = new ArrayList<>();
//        lsTjhtgl.add(new AtFormulaPluginProfile("天九合同管理AT公式", "@getHtblgzForNode(*str)",
//                getHtblgzForNode.class.getName(), "获取审批节点经过标识", "获取配置的合同办理审批规则并返回是否经过当前审批节点的标识"));
        return lsTjhtgl;
    }
}
