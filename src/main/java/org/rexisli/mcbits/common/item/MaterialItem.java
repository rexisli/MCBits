package org.rexisli.mcbits.common.item;

import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** 单质的宏观形态。不同形态有独立注册名，因此无需用 NBT 区分。 */
public final class MaterialItem extends Item implements Material {
    public enum Form {
        DUST, INGOT, BLOCK, LIQUID, GAS;

        public String suffix() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    private final ElementCatalog.Element element;
    private final Form form;

    public MaterialItem(ElementCatalog.Element element, Form form) {
        super(new Properties().stacksTo(64));
        this.element = element;
        this.form = form;
    }

    public static final int MB_PER_UNIT = 144;

    public ElementCatalog.Element element() {
        return element;
    }

    public Form form() {
        return form;
    }

    static Component temperatureLine(ElementCatalog.Element element) {
        var data = element.temperatures();
        return Component.translatable("tooltip.mcbits.temperatures", kelvin(data.meltingK()), kelvin(data.boilingK()));
    }

    private static Component kelvin(java.util.OptionalDouble value) {
        if (value.isEmpty()) return Component.translatable("tooltip.mcbits.unknown");
        return Component.literal(java.math.BigDecimal.valueOf(value.getAsDouble()).stripTrailingZeros().toPlainString() + " K");
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        appendMaterialTooltip(this, stack, tooltip);
    }

    static void appendMaterialTooltip(Material material, ItemStack stack, List<Component> tooltip) {
        var element = material.element();
        int units = material.unitsPerItem();
        tooltip.add(temperatureLine(element));
        if (material.form() == Form.LIQUID) {
            tooltip.add(Component.translatable("tooltip.mcbits.liquid_volume", MB_PER_UNIT, material.equivalentMilliBuckets(stack.getCount())));
        }
        tooltip.add(Component.translatable("tooltip.mcbits.material_units", element.symbol(), units, units * stack.getCount()));
    }
}
