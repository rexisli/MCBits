package org.rexisli.mcbits.common.init;

import java.util.Arrays;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.rexisli.mcbits.common.item.MaterialBlockItem;
import java.util.List;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import org.rexisli.mcbits.common.item.MaterialItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.rexisli.mcbits.MCBits;
import org.rexisli.mcbits.common.item.ElementCatalog;
import org.rexisli.mcbits.common.item.ElementItem;
import org.rexisli.mcbits.common.item.InfoItem;
import org.rexisli.mcbits.common.item.NucleonItem;
import org.rexisli.mcbits.common.item.RelationInformationItem;
import org.rexisli.mcbits.common.item.ParticleInformationItem;

public final class ModItem {
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MCBits.MODID);
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MCBits.MODID);

    // register 先保存构造方法，Forge 到物品注册阶段才调用它创建 InfoItem。
    // RegistryObject 是延迟句柄，只有物品注册完成后才能调用 get()。
    public static final List<RegistryObject<InfoItem>> PARTICLE_ITEMS = ParticleInformationItem.ALL.stream()
            .map(id -> ITEMS.register(id, () -> new InfoItem(id)))
            .toList();

    public static final List<RegistryObject<InfoItem>> RELATION_ITEMS = RelationInformationItem.ALL.stream()
            .map(id -> ITEMS.register(id, () -> new InfoItem(id)))
            .toList();

    // 两个参数依次为上夸克数、下夸克数；色单态纠缠固定为一份。
    public static final RegistryObject<NucleonItem> PROTON = ITEMS.register("proton", () -> new NucleonItem(2, 1));
    public static final RegistryObject<NucleonItem> NEUTRON = ITEMS.register("neutron", () -> new NucleonItem(1, 2));
    public static final List<RegistryObject<ElementItem>> ELEMENTS = ElementCatalog.ALL.stream()
            .map(element -> ITEMS.register(element.id(), () -> new ElementItem(element)))
            .toList();

    // 外层按原子序数排列，内层按枚举顺序列出该元素的全部形态。
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MCBits.MODID);

    // 世界中的 Block 与背包中的 BlockItem 分属两个注册表，可以共用同一个 ID。
    private static RegistryObject<Item> registerMaterial(ElementCatalog.Element element, MaterialItem.Form form) {
        String id = element.name() + "_" + form.suffix();
        if (form == MaterialItem.Form.BLOCK) {
            RegistryObject<Block> block = BLOCKS.register(id, () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)
                    .destroyTime(BlockHardness.forElement(element.name()))));
            return ITEMS.register(id, () -> new MaterialBlockItem(block.get(), element));
        }
        return ITEMS.register(id, () -> new MaterialItem(element, form));
    }

    public static final List<RegistryObject<Item>> MATERIALS = ElementCatalog.ALL.stream()
            .flatMap(element -> Arrays.stream(MaterialItem.Form.values()).map(form ->
                    registerMaterial(element, form)))
            .toList();

    private static final RegistryObject<InfoItem> INFORMATION_BIT = PARTICLE_ITEMS.stream()
            .filter(item -> item.getId().getPath().equals(ParticleInformationItem.INFORMATION_BIT))
            .findFirst()
            .orElseThrow();

    // 图标和物品内容用回调延后读取。这样创建标签时无需提前取出物品实例。
    public static final RegistryObject<CreativeModeTab> PARTICLES_TAB = TABS.register("particles", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.mcbits.particles"))
                    .icon(() -> new ItemStack(INFORMATION_BIT.get()))
                    .displayItems((parameters, output) -> {
                        PARTICLE_ITEMS.forEach(item -> output.accept(item.get()));
                        RELATION_ITEMS.forEach(item -> output.accept(item.get()));
                    })
                    .build());

    public static final RegistryObject<CreativeModeTab> MATTER_TAB = TABS.register("matter", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.mcbits.matter"))
                    .icon(() -> new ItemStack(PROTON.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(PROTON.get());
                        output.accept(NEUTRON.get());
                        ELEMENTS.forEach(item -> output.accept(item.get()));
                        MATERIALS.forEach(item -> output.accept(item.get()));
                    })
                    .build());

    private ModItem() {
    }

    public static void register(IEventBus modBus) {
        // 将延迟注册器挂到模组事件总线，由 Forge 按注册表处理对应事件。
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        TABS.register(modBus);
        modBus.addListener(ModItem::hideVanillaDuplicates);
    }

    private static void hideVanillaDuplicates(BuildCreativeModeTabContentsEvent event) {
        // 原版搜索栏汇总各创造标签的可搜索条目。只移除重复锭和块的展示条目，
        // 不注销原物品，因此既有世界、配方、战利品和 /give 都仍可使用原版 ID。
        for (Item duplicate : List.of(Items.IRON_INGOT, Items.GOLD_INGOT, Items.COPPER_INGOT,
                Items.IRON_BLOCK, Items.GOLD_BLOCK, Items.COPPER_BLOCK)) {
            event.getEntries().remove(new ItemStack(duplicate));
        }
    }
}
