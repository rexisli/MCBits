package org.rexisli.mcbits.common.init;

/** 单质莫氏硬度参考 https://periodictable.com/Properties/A/MohsHardness.al.html ，碳采用石墨，部分数据为换算值。 */
final class BlockHardness {
    private BlockHardness() {}

    static float forElement(String name) {
        float mohs = switch (name) {
            case "caesium" -> 0.2F;
            case "rubidium" -> 0.3F;
            case "potassium" -> 0.4F;
            case "carbon", "sodium" -> 0.5F;
            case "lithium" -> 0.6F;
            case "indium", "thallium" -> 1.2F;
            case "neodymium" -> 1.23F;
            case "barium" -> 1.25F;
            case "praseodymium" -> 1.41F;
            case "samarium" -> 1.44F;
            case "lead", "strontium", "tin", "gallium" -> 1.5F;
            case "holmium" -> 1.65F;
            case "calcium" -> 1.75F;
            case "thulium" -> 1.77F;
            case "dysprosium" -> 1.8F;
            case "erbium" -> 1.97F;
            case "cadmium", "selenium", "sulfur" -> 2F;
            case "bismuth", "tellurium" -> 2.25F;
            case "terbium" -> 2.33F;
            case "lanthanum", "magnesium", "silver", "cerium", "zinc", "gold" -> 2.5F;
            case "lutetium" -> 2.6F;
            case "aluminium" -> 2.75F;
            case "antimony", "copper", "thorium" -> 3F;
            case "europium" -> 3.07F;
            case "arsenic", "platinum" -> 3.5F;
            case "iron", "nickel" -> 4F;
            case "palladium" -> 4.75F;
            case "cobalt", "zirconium" -> 5F;
            case "gadolinium" -> 5.13F;
            case "hafnium", "beryllium", "molybdenum" -> 5.5F;
            case "rhodium", "manganese", "niobium", "titanium", "uranium", "germanium" -> 6F;
            case "iridium", "ruthenium", "silicon", "tantalum" -> 6.5F;
            case "rhenium", "osmium", "vanadium" -> 7F;
            case "tungsten" -> 7.5F;
            case "chromium" -> 8.5F;
            case "boron" -> 9.3F;
            default -> 4F; // 缺少数据时沿用铁块的采掘时间。
        };
        // 莫氏硬度描述划痕，不能直接换算采掘时间。以铁为锚点，压缩游戏内差异。
        return 5F + (mohs - 4F) * 0.25F;
    }
}
