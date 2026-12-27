package pl.p20n4kclient.mixin;

import net.minecraft.class_1297;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.p20n4kclient.modules.FreecamLogic;
import pl.p20n4kclient.modules.NoPushLogic;

@Mixin({class_1297.class})
public class EntityMixin {
   @Inject(
      method = {"method_5697(Lnet/minecraft/class_1297;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void p20n4k$onPushAwayFrom(class_1297 var1, CallbackInfo var2) {
      if (NoPushLogic.shouldCancelEntityPush((class_1297)this)) {
         var2.cancel();
      }

   }

   @Inject(
      method = {"method_5675()Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void p20n4k$onIsPushedByFluids(CallbackInfoReturnable<Boolean> var1) {
      if (NoPushLogic.shouldCancelFluidPush((class_1297)this)) {
         var1.setReturnValue(false);
      }

   }

   @Inject(
      method = {"method_5872(DD)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void p20n4k$onChangeLookDirection(double var1, double var3, CallbackInfo var5) {
      class_310 var6 = class_310.method_1551();
      if (FreecamLogic.isActive() && var6 != null && this == var6.field_1724) {
         FreecamLogic.handleMouseLook(var1, var3);
         var5.cancel();
      }

   }
}
