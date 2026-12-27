package pl.p20n4kclient.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.GameRenderer;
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

@Mixin({net.minecraft.client.render.GameRenderer.class})
public class GameRendererMixin {
   @Shadow
   @Final
   net.minecraft.client.MinecraftClient client;

   @Inject(
      method = {"updateCrosshairTarget(F)V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$ignorePlayerHitboxes(float var1, CallbackInfo var2) {
      LeverThroughLogic.updateCrosshairThroughLever(this.client, var1);
      WaterThroughCobwebLogic.updateCrosshairThroughCobweb(this.client, var1);
      net.minecraft.util.hit.BlockHitResult var3 = BreakThroughPlayersLogic.raycastBlockThroughPlayer(this.client, var1);
      if (var3 == null && CobwebPlacerLogic.isHoldingCobwebMainHand(this.client.player)) {
         var3 = CobwebPlacerLogic.raycastBlockThroughPlayer(this.client, var1);
      }

      if (var3 == null && PaintThroughLogic.isHoldingPaintingMainHand(this.client.player)) {
         var3 = PaintThroughLogic.raycastBlockForPainting(this.client, var1, false);
      }

      if (var3 != null) {
         this.client.crosshairTarget = var3;
         this.client.targetedEntity = null;
      }

   }

   @Inject(
      method = {"renderHand(Lnet/minecraft/client/render/Camera;FLorg/joml/Matrix4f;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void p20n4k$hideHandInFreecam(net.minecraft.client.render.Camera var2, float var3, org.joml.Matrix4f p20m, CallbackInfo var4) {
      if (FreecamLogic.isActive()) {
         var4.cancel();
      }

   }

   @Inject(
      method = {"render(Lnet/minecraft/client/render/RenderTickCounter;Z)V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$onRenderEnd(net.minecraft.client.render.RenderTickCounter var1, boolean var4, CallbackInfo var5) {
      net.minecraft.client.MinecraftClient var7 = this.client;
      if (var7 instanceof FastPlaceClientAccess var6) {
         var6.p20n4k$tryFramePlace();
         var6.p20n4k$tryAutoClickFrame();
      }

   }
}
