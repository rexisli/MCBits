package org.rexisli.mcbits.common.item;

import java.util.List;

/** 这里列出物品的注册 ID 和创造标签顺序，显示文案由语言文件提供。 */
public final class ParticleInformationItem {
    // 注册 ID 同时用于查找物品模型和翻译键。已有世界也用它识别物品，改名需要迁移。
    public static final String INFORMATION_BIT = "bit";
    public static final List<String> ALL = List.of(
            // 始源信息，也是创造标签的图标。
            INFORMATION_BIT,
            // 夸克及反夸克。
            "q_u",
            "q_d",
            "q_c",
            "q_s",
            "q_t",
            "q_b",
            "q_u_bar",
            "q_d_bar",
            "q_c_bar",
            "q_s_bar",
            "q_t_bar",
            "q_b_bar",
            // 轻子及反轻子。
            "l_e",
            "l_mu",
            "l_tau",
            "nu_e",
            "nu_mu",
            "nu_tau",
            "l_e_bar",
            "l_mu_bar",
            "l_tau_bar",
            "nu_e_bar",
            "nu_mu_bar",
            "nu_tau_bar",
            // 规范玻色子、希格斯玻色子和引力子。
            "gamma",
            "gluon",
            "w_plus",
            "w_minus",
            "z",
            "higgs",
            "graviton"
    );

    private ParticleInformationItem() {
    }
}
