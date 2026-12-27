package pl.p20n4kclient.mixin;

import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_2561;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_897;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.p20n4kclient.P20n4kClientState;

@Mixin({class_897.class})
public class EntityRendererMixin<T extends class_1297> {
   @Inject(
      method = {"method_3926(Lnet/minecraft/class_1297;Lnet/minecraft/class_2561;Lnet/minecraft/class_4587;Lnet/minecraft/class_4597;I)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void p20n4k$hideVanillaPlayerLabels(T var1, class_2561 var2, class_4587 var3, class_4597 var4, int var5, CallbackInfo var6) {
      if (P20n4kClientState.NAME_TAGS.isEnabled() && var1 instanceof class_1657) {
         var6.cancel();
      }

   }
}
