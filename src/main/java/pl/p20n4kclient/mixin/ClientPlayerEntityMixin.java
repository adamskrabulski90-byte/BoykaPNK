package pl.p20n4kclient.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.p20n4kclient.modules.NoPushLogic;

@Mixin({net.minecraft.client.network.ClientPlayerEntity.class})
public class ClientPlayerEntityMixin {
   @Inject(
      method = {"pushOutOfBlocks(DD)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void p20n4k$onPushOutOfBlocks(double var1, double var3, CallbackInfo var5) {
      if (NoPushLogic.shouldCancelBlockPush((net.minecraft.entity.Entity)(Object)this)) {
         var5.cancel();
      }

   }
}
