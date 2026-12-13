package org.rexisli.mcbits.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.rexisli.mcbits.common.world.Horizon;

@Mod.EventBusSubscriber(modid="mcbits", value=Dist.CLIENT)
public final class HorizonView {
    private static final ResourceLocation SKY = ResourceLocation.fromNamespaceAndPath("mcbits", "textures/environment/overworld.png");
    private static boolean inside;
    private static int age;

    @SubscribeEvent
    public static void tick(net.minecraftforge.event.TickEvent.ClientTickEvent e) {
        if (e.phase != net.minecraftforge.event.TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        inside = mc.level != null && mc.level.dimension() == Horizon.KEY && mc.player != null;
        if (!inside) age = 0;
        else if (mc.screen == null && !mc.isPaused() && age < 90) age++;
    }

    private static float smooth(float t) {
        t = Mth.clamp(t, 0, 1);
        return t*t*(3-2*t);
    }

    @SubscribeEvent
    public static void eyes(RenderGuiEvent.Post e) {
        if (!inside || age >= 38) return;
        int w = e.getWindow().getGuiScaledWidth(), h = e.getWindow().getGuiScaledHeight();
        float open = smooth((age + e.getPartialTick()-4)/33f);
        for (int x=0; x<w; x+=3) {
            float d = 2f*x/w-1;
            int lid = Math.round((1-open)*(h*.5f+6+open*d*d*h*.32f));
            e.getGuiGraphics().fill(x,0,x+3,lid,0xff030509);
            e.getGuiGraphics().fill(x,h-lid,x+3,h,0xff030509);
        }
    }

    public static float rise(float partial) {
        return inside ? 1-smooth((age+partial-22)/64f) : 0;
    }

    @SubscribeEvent
    public static void look(ViewportEvent.ComputeCameraAngles e) {
        if (!inside || age >= 90 || !Minecraft.getInstance().options.getCameraType().isFirstPerson()) return;
        float t = rise((float)e.getPartialTick());
        e.setPitch(e.getPitch()-28*t);
        e.setRoll(e.getRoll()+9*t*t);
    }

    @SubscribeEvent
    public static void sky(RenderLevelStageEvent e) {
        if (e.getStage()!=RenderLevelStageEvent.Stage.AFTER_SKY) return;
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || level.dimension()!=Horizon.KEY) return;
        PoseStack pose = e.getPoseStack();
        pose.pushPose();
        // 初始朝向为南（+Z），远景中心在地平线上方 30 度。
        pose.mulPose(Axis.YP.rotationDegrees(180));
        pose.mulPose(Axis.XP.rotationDegrees(30));
        var m = pose.last().pose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        try {
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderTexture(0, SKY);
            RenderSystem.setShaderColor(1,1,1,.90f);
            BufferBuilder b = Tesselator.getInstance().getBuilder();
            b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            b.vertex(m,-39,39,-60).uv(0,0).endVertex();
            b.vertex(m,39,39,-60).uv(1,0).endVertex();
            b.vertex(m,39,-39,-60).uv(1,1).endVertex();
            b.vertex(m,-39,-39,-60).uv(0,1).endVertex();
            BufferUploader.drawWithShader(b.end());
        } finally {
            RenderSystem.setShaderColor(1,1,1,1);
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
            pose.popPose();
        }
    }
}
