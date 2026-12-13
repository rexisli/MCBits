package org.rexisli.mcbits.common.item;

import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import org.rexisli.mcbits.MCBits;

/** 同种元素只注册一次。Z 由注册项决定，而同位素的质量数 A 属于各自的 ItemStack。 */
public final class ElementItem extends Item {
    private final ElementCatalog.Element element;

    public ElementItem(ElementCatalog.Element element) {
        super(new Properties().stacksTo(64));
        this.element = element;
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, CompoundTag capabilityData) {
        // Forge 在创建物品堆时调用此钩子，包括没有指定 NBT 的 /give。
        // getOrCreateTag 内部通过 setTag 触发下方校验。这里只初始化普通 NBT，不附加能力。
        stack.getOrCreateTag();
        return null;
    }

    @Override
    public void verifyTagAfterLoad(CompoundTag tag) {
        // 读档、setTag 或命令给出局部数据时，只从 A（或单独给出的 N）推导其他字段。
        // 原地更新自己的键，保留自定义名称、附魔等不相关的 NBT。
        int z = element.z();
        int a = massNumber(tag);
        tag.putString("tier", "element");
        tag.putInt("Z", z);
        tag.putInt("N", a - z);
        tag.putInt("A", a);
        tag.putInt("bit", bits(a));
        tag.putInt("color", element.color());

        ListTag composition = new ListTag();
        addPart(composition, "proton", z);
        addPart(composition, "neutron", a - z);
        addPart(composition, "l_e", z);
        addPart(composition, "nuc", 1);
        addPart(composition, "em", 1);
        tag.put("composition", composition);
    }

    private int massNumber(CompoundTag tag) {
        if (tag == null) return element.defaultA();
        long a = element.defaultA();
        if (tag.contains("A", Tag.TAG_ANY_NUMERIC)) {
            a = tag.getLong("A");
        } else if (tag.contains("N", Tag.TAG_ANY_NUMERIC)) {
            a = tag.getLong("N") + element.z();
        }
        // 防止中子数为负或计算后超出 NBT int 的范围。
        int maxA = (Integer.MAX_VALUE - element.z() - 2) / NucleonItem.BITS;
        return a >= element.z() && a <= maxA ? (int) a : element.defaultA();
    }

    private int bits(int a) {
        // 中性原子含 A 个核子、Z 个电子，以及核力、电磁束缚各一份。
        return a * NucleonItem.BITS + (element.z() + 2) * InfoItem.INFORMATION_BITS;
    }

    private static void addPart(ListTag list, String id, int count) {
        CompoundTag part = new CompoundTag();
        part.putString("id", MCBits.MODID + ":" + id);
        part.putInt("count", count);
        list.add(part);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        int a = massNumber(stack.getTag());
        tooltip.add(Component.translatable("tooltip.mcbits.isotope", element.symbol(), a, element.z(), a - element.z()));
        tooltip.add(InfoItem.bitLine(bits(a), stack));
        tooltip.add(MaterialItem.temperatureLine(element));
    }
}
