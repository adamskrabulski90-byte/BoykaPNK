package pl.p20n4kclient.mixin;

import net.minecraft.class_310;
import net.minecraft.class_329;
import net.minecraft.class_332;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.p20n4kclient.modules.DeathClownLogic;
import pl.p20n4kclient.modules.DuelWinLogic;
import pl.p20n4kclient.modules.NameTagsRenderer;
import pl.p20n4kclient.modules.ServerJoinLogic;
import pl.p20n4kclient.modules.TracersRenderer;
import pl.p20n4kclient.modules.TrapDetectorLogic;
import pl.p20n4kclient.ui.P20n4kHudEditorScreen;
import pl.p20n4kclient.ui.P20n4kHudRenderer;

@Mixin({class_329.class})
public class InGameHudMixin {
   @Shadow
   @Final
   private class_310 field_2035;

   @Inject(
      method = {"method_1753(Lnet/minecraft/class_332;F)V"},
      at = {@At("HEAD")}
   )
   private void p20n4k$renderWorldOverlays(class_332 var1, float var2, CallbackInfo var3) {
      if (this.field_2035 != null && !this.field_2035.field_1690.field_1842 && !(this.field_2035.field_1755 instanceof P20n4kHudEditorScreen)) {
         TracersRenderer.render(var1, this.field_2035, var2);
         NameTagsRenderer.render(var1, this.field_2035, var2);
         TrapDetectorLogic.renderOverlay(var1, this.field_2035, var2);
      }
   }

   @Inject(
      method = {"method_1753(Lnet/minecraft/class_332;F)V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$onRenderHud(class_332 var1, float var2, CallbackInfo var3) {
      P20n4kHudRenderer.render(var1, var2);
      if (this.field_2035 != null && this.field_2035.field_1755 == null) {
         ServerJoinLogic.renderOverlay(var1, this.field_2035);
         DeathClownLogic.renderOverlay(var1, this.field_2035);
         DuelWinLogic.renderOverlay(var1, this.field_2035);
      }

   }
}
