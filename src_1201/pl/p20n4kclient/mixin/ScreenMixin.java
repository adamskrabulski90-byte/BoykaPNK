package pl.p20n4kclient.mixin;

import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.p20n4kclient.modules.DeathClownLogic;
import pl.p20n4kclient.ui.P20n4kBackgroundRenderer;

@Mixin({class_437.class})
public abstract class ScreenMixin {
   @Shadow
   public int field_22789;
   @Shadow
   public int field_22790;

   @Inject(
      method = {"method_25434(Lnet/minecraft/class_332;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void p20n4k$customMenuBackground(class_332 var1, CallbackInfo var2) {
      P20n4kBackgroundRenderer.renderMenuBackground(var1, this.field_22789, this.field_22790, false);
      var2.cancel();
   }

   @Inject(
      method = {"method_25394(Lnet/minecraft/class_332;IIF)V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$renderDeathOverlayOnScreen(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      DeathClownLogic.renderOverlay(var1, class_310.method_1551());
   }
}
