package pl.p20n4kclient.mixin;

import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_757;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.p20n4kclient.FastPlaceClientAccess;
import pl.p20n4kclient.modules.BreakThroughPlayersLogic;
import pl.p20n4kclient.modules.CobwebPlacerLogic;
import pl.p20n4kclient.modules.FreecamLogic;
import pl.p20n4kclient.modules.LeverThroughLogic;
import pl.p20n4kclient.modules.PaintThroughLogic;
import pl.p20n4kclient.modules.WaterThroughCobwebLogic;

@Mixin({class_757.class})
public class GameRendererMixin {
   @Shadow
   @Final
   class_310 field_4015;

   @Inject(
      method = {"method_3190(F)V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$ignorePlayerHitboxes(float var1, CallbackInfo var2) {
      LeverThroughLogic.updateCrosshairThroughLever(this.field_4015, var1);
      WaterThroughCobwebLogic.updateCrosshairThroughCobweb(this.field_4015, var1);
      class_3965 var3 = BreakThroughPlayersLogic.raycastBlockThroughPlayer(this.field_4015, var1);
      if (var3 == null && CobwebPlacerLogic.isHoldingCobwebMainHand(this.field_4015.field_1724)) {
         var3 = CobwebPlacerLogic.raycastBlockThroughPlayer(this.field_4015, var1);
      }

      if (var3 == null && PaintThroughLogic.isHoldingPaintingMainHand(this.field_4015.field_1724)) {
         var3 = PaintThroughLogic.raycastBlockForPainting(this.field_4015, var1, false);
      }

      if (var3 != null) {
         this.field_4015.field_1765 = var3;
         this.field_4015.field_1692 = null;
      }

   }

   @Inject(
      method = {"method_3172(Lnet/minecraft/class_4587;Lnet/minecraft/class_4184;F)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void p20n4k$hideHandInFreecam(class_4587 var1, class_4184 var2, float var3, CallbackInfo var4) {
      if (FreecamLogic.isActive()) {
         var4.cancel();
      }

   }

   @Inject(
      method = {"method_3192(FJZ)V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$onRenderEnd(float var1, long var2, boolean var4, CallbackInfo var5) {
      class_310 var7 = this.field_4015;
      if (var7 instanceof FastPlaceClientAccess var6) {
         var6.p20n4k$tryFramePlace();
         var6.p20n4k$tryAutoClickFrame();
      }

   }
}
