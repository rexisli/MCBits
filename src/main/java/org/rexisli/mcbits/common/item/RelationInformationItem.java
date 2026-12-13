package org.rexisli.mcbits.common.item;

import java.util.List;

/** 关系本身也是一份信息，复用 InfoItem 的 1 bit 规则，无需逐个创建子类。 */
public final class RelationInformationItem {
    public static final List<String> ALL = List.of(
            "color", "weak", "em", "grav", "conf", "chiral", "nuc", "res",
            "cov", "ion", "met", "hb", "vdw", "coord",
            "cooper", "bec", "sf", "mag", "sc",
            "swap", "tele", "deco", "meas"
    );

    private RelationInformationItem() {
    }
}
