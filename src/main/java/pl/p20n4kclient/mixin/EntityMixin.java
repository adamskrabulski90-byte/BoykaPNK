package pl.p20n4kclient.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.p20n4kclient.modules.FreecamLogic;
import pl.p20n4kclient.modules.NoPushLogic;

@Mixin({net.minecraft.entity.Entity.class})
public class EntityMixin {
   @Inject(
      method = {"pushAwayFrom(Lnet/minecraft/entity/Entity;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void p20n4k$onPushAwayFrom(net.minecraft.entity.Entity var1, CallbackInfo var2) {
      if (NoPushLogic.shouldCancelEntityPush((net.minecraft.entity.Entity)(Object)this)) {
         var2.cancel();
      }

   }

   @Inject(
      method = {"isPushedByFluids()Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void p20n4k$onIsPushedByFluids(CallbackInfoReturnable<Boolean> var1) {
      if (NoPushLogic.shouldCancelFluidPush((net.minecraft.entity.Entity)(Object)this)) {
         var1.setReturnValue(false);
      }

   }

   @Inject(
      method = {"changeLookDirection(DD)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void p20n4k$onChangeLookDirection(double var1, double var3, CallbackInfo var5) {
      net.minecraft.client.MinecraftClient var6 = net.minecraft.client.MinecraftClient.getInstance();
      if (FreecamLogic.isActive() && var6 != null && (Object)this == var6.player) {
         FreecamLogic.handleMouseLook(var1, var3);
         var5.cancel();
      }

   }
}
