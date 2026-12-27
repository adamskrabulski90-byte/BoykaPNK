package pl.p20n4kclient.mixin;

import net.minecraft.class_1297;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.p20n4kclient.modules.NoPushLogic;

@Mixin({class_746.class})
public class ClientPlayerEntityMixin {
   @Inject(
      method = {"method_30673(DD)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void p20n4k$onPushOutOfBlocks(double var1, double var3, CallbackInfo var5) {
      if (NoPushLogic.shouldCancelBlockPush((class_1297)this)) {
         var5.cancel();
      }

   }
}
