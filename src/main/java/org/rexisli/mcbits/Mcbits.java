package org.rexisli.mcbits;

import org.rexisli.mcbits.config.ModCommonConfig;
import org.rexisli.mcbits.info.InfoTable;
import org.rexisli.mcbits.info.InfoValidation;
import org.rexisli.mcbits.registry.ModCreativeTabs;
import org.rexisli.mcbits.registry.ModItems;
import org.rexisli.mcbits.registry.ModRecipes;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegisterEvent;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

@Mod(MCBits.MODID)
public class MCBits {

    public static final String MODID = "mcbits";

    /** 全局日志器。 */
    public static final Logger LOGGER = LogUtils.getLogger();

    public MCBits() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        // 注册所有注册表
        ModItems.register(modBus);
        ModRecipes.register(modBus);
        ModCreativeTabs.register(modBus);

        // 图标配置(config/mcbits-common.toml)
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ModCommonConfig.SPEC);

        // 数据表在注册完成后再加载
        modBus.addListener(this::onRegister);

        // 数据包重载时刷新数据表,支持 /reload
        MinecraftForge.EVENT_BUS.addListener(this::onAddReloadListener);
        MinecraftForge.EVENT_BUS.addListener(this::onServerAboutToStart);
    }

    private void onRegister(final RegisterEvent event) {
        LOGGER.info("[MCBits] 注册完成,开始装载信息数据表");
    }

    private void onAddReloadListener(final AddReloadListenerEvent event) {
        event.addListener(InfoTable.INSTANCE);
    }

    private void onServerAboutToStart(final ServerAboutToStartEvent event) {
        InfoTable.INSTANCE.ensureLoaded();
        // 启动自检:bit 公式、118 元素相态表、块倍率
        InfoValidation.runAll();
    }
}
