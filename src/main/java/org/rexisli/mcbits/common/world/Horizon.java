package org.rexisli.mcbits.common.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.*;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid="mcbits")
public final class Horizon {
    public static final ResourceKey<Level> KEY = ResourceKey.create(Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath("mcbits", "first_horizon"));

    // 仅首次加入时改变起点，重登保留原位置，睡床后由原版处理重生。
    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && !p.getTags().contains("mcbits.horizon") && p.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME)) == 0)
            arrive(p);
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && p.getTags().contains("mcbits.horizon")
                && p.level().dimension() == Level.OVERWORLD && p.getRespawnPosition() == null) arrive(p);
    }

    private static void arrive(ServerPlayer p) {
        var level = p.serverLevel().getServer().getLevel(KEY);
        if (level == null) return;
        int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, 0, 0);
        if (y < 71) y = 71;
        p.addTag("mcbits.horizon");
        p.setRespawnPosition(KEY, new BlockPos(0,y,0), 0, true, false);
        p.teleportTo(level, .5, y, .5, 0, 0);
    }

    @SubscribeEvent
    public static void travel(EntityTravelToDimensionEvent event) {
        var target = event.getDimension();
        if (target == Level.NETHER || target == Level.END || (event.getEntity().level().dimension() == KEY
                && target != KEY && event.getEntity() instanceof ServerPlayer p && !p.isCreative() && !p.isSpectator()))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void portal(BlockEvent.PortalSpawnEvent event) { event.setCanceled(true); }

    // 提前否决常规刷怪位置，避免仅靠初始化事件漏过部分生成路径。
    @SubscribeEvent
    public static void checkSpawn(MobSpawnEvent.PositionCheck event) {
        if (event.getLevel().getLevel().dimension() == KEY && (event.getSpawnType() == MobSpawnType.NATURAL
                || event.getSpawnType() == MobSpawnType.CHUNK_GENERATION)) {
            event.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
        }
    }

    @SubscribeEvent
    public static void spawn(MobSpawnEvent.FinalizeSpawn event) {
        if (event.getLevel().getLevel().dimension() != KEY) return;
        switch (event.getSpawnType()) {
            case NATURAL, CHUNK_GENERATION, PATROL, EVENT, REINFORCEMENT, JOCKEY, STRUCTURE -> event.setSpawnCancelled(true);
            default -> { }
        }
    }

    private static boolean fantasy(EntityType<?> type) {
        var id = ForgeRegistries.ENTITY_TYPES.getKey(type);
        if (id == null || !id.getNamespace().equals("minecraft")) return false;
        return switch (id.getPath()) {
            case "spider", "cave_spider", "silverfish" -> false;
            case "ender_dragon", "wither", "ghast", "shulker", "zombie_horse", "skeleton_horse", "strider", "vex" -> true;
            default -> type.getCategory() == MobCategory.MONSTER;
        };
    }

    @SubscribeEvent
    public static void join(EntityJoinLevelEvent event) {
        if (fantasy(event.getEntity().getType())) event.setCanceled(true);
    }

    @Mod.EventBusSubscriber(modid="mcbits", bus=Mod.EventBusSubscriber.Bus.MOD)
    public static class Eggs {
        @SubscribeEvent
        public static void hide(BuildCreativeModeTabContentsEvent event) {
            for (var egg : SpawnEggItem.eggs())
                if (fantasy(egg.getType(null))) event.getEntries().remove(egg.getDefaultInstance());
        }
    }
}
