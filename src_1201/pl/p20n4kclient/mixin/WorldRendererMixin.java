package pl.p20n4kclient.mixin;

import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_757;
import net.minecraft.class_761;
import net.minecraft.class_765;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.p20n4kclient.modules.ArmorDuraLogic;
import pl.p20n4kclient.modules.CombatVisualsLogic;
import pl.p20n4kclient.modules.DuelWinLogic;
import pl.p20n4kclient.modules.KillAnimationLogic;
import pl.p20n4kclient.modules.TrapDetectorLogic;
import pl.p20n4kclient.ui.ProjectionHelper;

@Mixin({class_761.class})
public class WorldRendererMixin {
   @Inject(
      method = {"method_22710(Lnet/minecraft/class_4587;FJZLnet/minecraft/class_4184;Lnet/minecraft/class_757;Lnet/minecraft/class_765;Lorg/joml/Matrix4f;)V"},
      at = {@At("HEAD")}
   )
   private void p20n4k$captureProjectionMatrices(class_4587 var1, float var2, long var3, boolean var5, class_4184 var6, class_757 var7, class_765 var8, Matrix4f var9, CallbackInfo var10) {
      ProjectionHelper.capture(var1.method_23760().method_23761(), var9, var6.method_19326());
   }

   @Inject(
      method = {"method_22710(Lnet/minecraft/class_4587;FJZLnet/minecraft/class_4184;Lnet/minecraft/class_757;Lnet/minecraft/class_765;Lorg/joml/Matrix4f;)V"},
      at = {@At("RETURN")}
   )
   private void p20n4k$renderCombatVisuals(class_4587 var1, float var2, long var3, boolean var5, class_4184 var6, class_757 var7, class_765 var8, Matrix4f var9, CallbackInfo var10) {
      CombatVisualsLogic.renderWorld(class_310.method_1551(), ProjectionHelper.getModelView(), ProjectionHelper.getCameraPos(), var2);
      TrapDetectorLogic.renderWorld(class_310.method_1551(), ProjectionHelper.getModelView(), ProjectionHelper.getCameraPos(), var2);
      ArmorDuraLogic.renderWorld(class_310.method_1551(), ProjectionHelper.getModelView(), ProjectionHelper.getCameraPos(), var2);
      KillAnimationLogic.renderWorld(class_310.method_1551(), ProjectionHelper.getModelView(), ProjectionHelper.getCameraPos(), var2);
      DuelWinLogic.renderWorld(class_310.method_1551(), ProjectionHelper.getModelView(), ProjectionHelper.getCameraPos(), var2);
   }
}
