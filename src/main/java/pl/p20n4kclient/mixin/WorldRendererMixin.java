package pl.p20n4kclient.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.LightmapTextureManager;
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

@Mixin({net.minecraft.client.render.WorldRenderer.class})
public class WorldRendererMixin {
   @Inject(
      method = {"render(Lnet/minecraft/client/util/math/MatrixStack;FJZLnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/GameRenderer;Lnet/minecraft/client/render/LightmapTextureManager;Lorg/joml/Matrix4f;)V"},
      at = {@At("HEAD")}
   )
   private void p20n4k$captureProjectionMatrices(net.minecraft.client.util.math.MatrixStack var1, float var2, long var3, boolean var5, net.minecraft.client.render.Camera var6, net.minecraft.client.render.GameRenderer var7, net.minecraft.client.render.LightmapTextureManager var8, Matrix4f var9, CallbackInfo var10) {
      ProjectionHelper.capture(var1.peek().getPositionMatrix(), var9, var6.getPos());
   }

   @Inject(
      method = {"render(Lnet/minecraft/client/util/math/MatrixStack;FJZLnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/GameRenderer;Lnet/minecraft/client/render/LightmapTextureManager;Lorg/joml/Matrix4f;)V"},
      at = {@At("RETURN")}
   )
   private void p20n4k$renderCombatVisuals(net.minecraft.client.util.math.MatrixStack var1, float var2, long var3, boolean var5, net.minecraft.client.render.Camera var6, net.minecraft.client.render.GameRenderer var7, net.minecraft.client.render.LightmapTextureManager var8, Matrix4f var9, CallbackInfo var10) {
      CombatVisualsLogic.renderWorld(net.minecraft.client.MinecraftClient.getInstance(), ProjectionHelper.getModelView(), ProjectionHelper.getCameraPos(), var2);
      TrapDetectorLogic.renderWorld(net.minecraft.client.MinecraftClient.getInstance(), ProjectionHelper.getModelView(), ProjectionHelper.getCameraPos(), var2);
      ArmorDuraLogic.renderWorld(net.minecraft.client.MinecraftClient.getInstance(), ProjectionHelper.getModelView(), ProjectionHelper.getCameraPos(), var2);
      KillAnimationLogic.renderWorld(net.minecraft.client.MinecraftClient.getInstance(), ProjectionHelper.getModelView(), ProjectionHelper.getCameraPos(), var2);
      DuelWinLogic.renderWorld(net.minecraft.client.MinecraftClient.getInstance(), ProjectionHelper.getModelView(), ProjectionHelper.getCameraPos(), var2);
   }
}
