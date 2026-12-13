package org.rexisli.mcbits.common.item;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.rexisli.mcbits.MCBits;

/** 所有信息物品共用堆叠规则和 Tooltip，仅用注册 ID 区分名称与类型。 */
public final class InfoItem extends Item {
    public static final int INFORMATION_BITS = 1;

    private final String descriptionId;

    public InfoItem(String registryName) {
        super(new Properties().stacksTo(64));
        this.descriptionId = "item." + MCBits.MODID + "." + registryName;
    }

    @Override
    public String getDescriptionId() {
        // 原版 getName() 使用此键查找语言文件，物品名称也就是 Tooltip 首行。
        return descriptionId;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        // appendHoverText 只追加名称下方的两行。类型使用同一物品键加 .type 后缀。
        tooltip.add(Component.translatable(descriptionId + ".type"));

        // Item 是全局共享的注册对象，数量来自当前 ItemStack。每次显示时计算总量即可。
        tooltip.add(bitLine(INFORMATION_BITS, stack));
    }

    static Component bitLine(int bits, ItemStack stack) {
        return Component.translatable("tooltip.mcbits.information_bits", bits, (long) bits * stack.getCount());
    }
}
