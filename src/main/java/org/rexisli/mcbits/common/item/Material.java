package org.rexisli.mcbits.common.item;

/** 普通材料和可放置的方块物品共用同一套单位换算。 */
public interface Material {
    ElementCatalog.Element element();
    MaterialItem.Form form();

    default int unitsPerItem() {
        return form() == MaterialItem.Form.BLOCK ? 9 : 1;
    }

    /** 熔化后的等效体积。实际已装载液体的物品仅有 LIQUID 形态。 */
    default int equivalentMilliBuckets(int count) {
        if (count < 0) throw new IllegalArgumentException("Negative material count");
        return Math.multiplyExact(count, unitsPerItem() * MaterialItem.MB_PER_UNIT);
    }
}
