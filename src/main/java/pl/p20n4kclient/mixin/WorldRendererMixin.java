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
      method = {"render(Lnet/minecraft/client/util/ObjectAllocator;Lnet/minecraft/client/render/RenderTickCounter;ZLnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/GameRenderer;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V"},
      at = {@At("HEAD")}
   )
   private void p20n4k$captureProjectionMatrices(net.minecraft.client.util.ObjectAllocator p20a, net.minecraft.client.render.RenderTickCounter p20tc, boolean var5, net.minecraft.client.render.Camera var6, net.minecraft.client.render.GameRenderer var7, Matrix4f p20pos, Matrix4f var9, CallbackInfo var10) {
      ProjectionHelper.capture(p20pos, var9, var6.getPos());
   }

   @Inject(
      method = {"render(Lnet/minecraft/client/util/ObjectAllocator;Lnet/minecraft/client/render/RenderTickCounter;ZLnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/GameRenderer;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V"},
      at = {@At("RETURN")}
   )
   private void p20n4k$renderCombatVisuals(net.minecraft.client.util.ObjectAllocator p20a, net.minecraft.client.render.RenderTickCounter p20tc, boolean var5, net.minecraft.client.render.Camera var6, net.minecraft.client.render.GameRenderer var7, Matrix4f p20pos, Matrix4f var9, CallbackInfo var10) {
      CombatVisualsLogic.renderWorld(net.minecraft.client.MinecraftClient.getInstance(), ProjectionHelper.getModelView(), ProjectionHelper.getCameraPos(), p20tc.getTickDelta(false));
      TrapDetectorLogic.renderWorld(net.minecraft.client.MinecraftClient.getInstance(), ProjectionHelper.getModelView(), ProjectionHelper.getCameraPos(), p20tc.getTickDelta(false));
      ArmorDuraLogic.renderWorld(net.minecraft.client.MinecraftClient.getInstance(), ProjectionHelper.getModelView(), ProjectionHelper.getCameraPos(), p20tc.getTickDelta(false));
      KillAnimationLogic.renderWorld(net.minecraft.client.MinecraftClient.getInstance(), ProjectionHelper.getModelView(), ProjectionHelper.getCameraPos(), p20tc.getTickDelta(false));
      DuelWinLogic.renderWorld(net.minecraft.client.MinecraftClient.getInstance(), ProjectionHelper.getModelView(), ProjectionHelper.getCameraPos(), p20tc.getTickDelta(false));
   }
}
