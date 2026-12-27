package pl.p20n4kclient.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.p20n4kclient.modules.FreecamLogic;

@Mixin({net.minecraft.client.render.Camera.class})
public abstract class CameraMixin {
   @Shadow
   private boolean thirdPerson;

   @Shadow
   protected abstract void setRotation(float var1, float var2);

   @Shadow
   protected abstract void setPos(double var1, double var3, double var5);

   @Inject(
      method = {"update(Lnet/minecraft/world/BlockView;Lnet/minecraft/entity/Entity;ZZF)V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$applyFreecamCamera(net.minecraft.world.BlockView var1, net.minecraft.entity.Entity var2, boolean var3, boolean var4, float var5, CallbackInfo var6) {
      if (FreecamLogic.isActive()) {
         this.thirdPerson = FreecamLogic.shouldRenderSelf();
         this.setRotation(FreecamLogic.getLerpedYaw(var5), FreecamLogic.getLerpedPitch(var5));
         net.minecraft.util.math.Vec3d var7 = FreecamLogic.getLerpedPos(var5);
         this.setPos(var7.x, var7.y, var7.z);
      }

   }
}
