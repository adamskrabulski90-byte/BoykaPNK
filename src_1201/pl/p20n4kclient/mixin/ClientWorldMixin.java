package pl.p20n4kclient.mixin;

import net.minecraft.class_1297;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_638;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.p20n4kclient.modules.FluidTakenAlertLogic;
import pl.p20n4kclient.modules.KillAnimationLogic;
import pl.p20n4kclient.modules.KillSoundLogic;
import pl.p20n4kclient.modules.KoparkaLeverLogic;

@Mixin({class_638.class})
public abstract class ClientWorldMixin {
   @Unique
   private boolean p20n4k$becameStillWater;

   @Inject(
      method = {"method_30092(Lnet/minecraft/class_2338;Lnet/minecraft/class_2680;II)Z"},
      at = {@At("HEAD")}
   )
   private void p20n4k$onClientPredictedSetBlockState(class_2338 var1, class_2680 var2, int var3, int var4, CallbackInfoReturnable<Boolean> var5) {
      class_638 var6 = (class_638)this;
      class_2680 var7 = var6.method_8320(var1);
      boolean var8 = KoparkaLeverLogic.isStillWaterSource(var7);
      boolean var9 = KoparkaLeverLogic.isStillWaterSource(var2);
      boolean var10 = FluidTakenAlertLogic.isStillLavaSource(var7);
      boolean var11 = FluidTakenAlertLogic.isStillLavaSource(var2);
      if (var8 && !var9) {
         FluidTakenAlertLogic.onServerFluidRemoved(var6, var1, true, false);
      } else if (var10 && !var11) {
         FluidTakenAlertLogic.onServerFluidRemoved(var6, var1, false, true);
      }

      if (var9) {
         KoparkaLeverLogic.markClientPredictedWater(var1);
      }

   }

   @Inject(
      method = {"method_41928(Lnet/minecraft/class_2338;Lnet/minecraft/class_2680;I)V"},
      at = {@At("HEAD")}
   )
   private void p20n4k$beforeHandleBlockUpdate(class_2338 var1, class_2680 var2, int var3, CallbackInfo var4) {
      class_638 var5 = (class_638)this;
      class_2680 var6 = var5.method_8320(var1);
      boolean var7 = KoparkaLeverLogic.isStillWaterSource(var6);
      boolean var8 = KoparkaLeverLogic.isStillWaterSource(var2);
      boolean var9 = FluidTakenAlertLogic.isStillLavaSource(var6);
      boolean var10 = FluidTakenAlertLogic.isStillLavaSource(var2);
      this.p20n4k$becameStillWater = !var7 && var8;
      if (var7 && !var8) {
         FluidTakenAlertLogic.onServerFluidRemoved(var5, var1, true, false);
         KoparkaLeverLogic.onBlockNoLongerStillWater(var1);
      } else if (var9 && !var10) {
         FluidTakenAlertLogic.onServerFluidRemoved(var5, var1, false, true);
      }

   }

   @Inject(
      method = {"method_41928(Lnet/minecraft/class_2338;Lnet/minecraft/class_2680;I)V"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_1937;method_30092(Lnet/minecraft/class_2338;Lnet/minecraft/class_2680;II)Z",
   shift = Shift.AFTER
)}
   )
   private void p20n4k$afterServerSetBlockState(class_2338 var1, class_2680 var2, int var3, CallbackInfo var4) {
      if (this.p20n4k$becameStillWater) {
         this.p20n4k$becameStillWater = false;
         KoparkaLeverLogic.onServerWaterSourcePlaced((class_638)this, var1);
      }

   }

   @Inject(
      method = {"method_41928(Lnet/minecraft/class_2338;Lnet/minecraft/class_2680;I)V"},
      at = {@At("RETURN")}
   )
   private void p20n4k$resetFlag(class_2338 var1, class_2680 var2, int var3, CallbackInfo var4) {
      this.p20n4k$becameStillWater = false;
   }

   @Inject(
      method = {"method_2945(ILnet/minecraft/class_1297$class_5529;)V"},
      at = {@At("HEAD")}
   )
   private void p20n4k$onRemoveEntity(int var1, class_1297.class_5529 var2, CallbackInfo var3) {
      class_638 var4 = (class_638)this;
      class_1297 var5 = var4.method_8469(var1);
      if (var5 != null) {
         KillSoundLogic.onEntityRemoved(class_310.method_1551(), var5, var2);
         KillAnimationLogic.onEntityRemoved(class_310.method_1551(), var5, var2);
      }

   }
}
