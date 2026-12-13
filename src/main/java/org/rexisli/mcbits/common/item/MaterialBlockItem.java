package org.rexisli.mcbits.common.item;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** 原版 BlockItem 负责放置、消耗和创造模式选取。 */
public final class MaterialBlockItem extends BlockItem implements Material {
    private final ElementCatalog.Element element;

    public MaterialBlockItem(Block block, ElementCatalog.Element element) {
        super(block, new Properties().stacksTo(64));
        this.element = element;
    }

    @Override
    public ElementCatalog.Element element() {
        return element;
    }

    @Override
    public MaterialItem.Form form() {
        return MaterialItem.Form.BLOCK;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        MaterialItem.appendMaterialTooltip(this, stack, tooltip);
    }
}
