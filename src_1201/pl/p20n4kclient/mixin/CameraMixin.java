package pl.p20n4kclient.mixin;

import net.minecraft.class_1297;
import net.minecraft.class_1922;
import net.minecraft.class_243;
import net.minecraft.class_4184;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.p20n4kclient.modules.FreecamLogic;

@Mixin({class_4184.class})
public abstract class CameraMixin {
   @Shadow
   private boolean field_18719;

   @Shadow
   protected abstract void method_19325(float var1, float var2);

   @Shadow
   protected abstract void method_19327(double var1, double var3, double var5);

   @Inject(
      method = {"method_19321(Lnet/minecraft/class_1922;Lnet/minecraft/class_1297;ZZF)V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$applyFreecamCamera(class_1922 var1, class_1297 var2, boolean var3, boolean var4, float var5, CallbackInfo var6) {
      if (FreecamLogic.isActive()) {
         this.field_18719 = FreecamLogic.shouldRenderSelf();
         this.method_19325(FreecamLogic.getLerpedYaw(var5), FreecamLogic.getLerpedPitch(var5));
         class_243 var7 = FreecamLogic.getLerpedPos(var5);
         this.method_19327(var7.field_1352, var7.field_1351, var7.field_1350);
      }

   }
}
