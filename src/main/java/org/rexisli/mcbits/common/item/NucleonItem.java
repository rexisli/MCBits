package org.rexisli.mcbits.common.item;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** 核子只有两种固定构成，不需要把相同的数据重复写进每个物品堆。 */
public final class NucleonItem extends Item {
    // 三个夸克和一份色单态纠缠各占 1 bit。
    public static final int BITS = (3 + 1) * InfoItem.INFORMATION_BITS;
    private final int up;
    private final int down;

    public NucleonItem(int up, int down) {
        super(new Properties().stacksTo(64));
        if (up + down != 3 || up < 1 || down < 1) {
            throw new IllegalArgumentException("Expected uud or udd");
        }
        this.up = up;
        this.down = down;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.mcbits.nucleon",
                Component.translatable("item.mcbits.q_u"), up,
                Component.translatable("item.mcbits.q_d"), down,
                Component.translatable("item.mcbits.color")));
        tooltip.add(InfoItem.bitLine(BITS, stack));
    }
}
