package org.rexisli.mcbits;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.rexisli.mcbits.common.init.ModItem;

@Mod(MCBits.MODID)
public class MCBits {

    public static final String MODID = "mcbits";

    public MCBits(FMLJavaModLoadingContext context) {
        ModItem.register(context.getModEventBus());
    }
}
