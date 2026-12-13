package org.rexisli.mcbits.mixin;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import org.rexisli.mcbits.client.HorizonView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
abstract class HorizonCamera {
    @Shadow protected abstract void setPosition(double x, double y, double z);

    // 只动本帧相机，不改变服务端坐标或玩家碰撞箱。
    @Inject(method="setup", at=@At("TAIL"))
    private void mcbits$rise(BlockGetter level, Entity entity, boolean detached, boolean reverse, float partial, CallbackInfo ci) {
        float t = HorizonView.rise(partial);
        if (detached || t <= 0 || entity.getPose() != net.minecraft.world.entity.Pose.STANDING) return;
        var pos = ((Camera)(Object)this).getPosition();
        setPosition(pos.x, pos.y - t * Math.min(1.26, entity.getEyeHeight() * .78), pos.z);
    }
}
