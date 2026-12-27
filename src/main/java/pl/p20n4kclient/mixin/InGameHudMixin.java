package pl.p20n4kclient.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.DrawContext;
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

@Mixin({net.minecraft.client.gui.hud.InGameHud.class})
public class InGameHudMixin {
   @Shadow
   @Final
   private net.minecraft.client.MinecraftClient client;

   @Inject(
      method = {"render(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V"},
      at = {@At("HEAD")}
   )
   private void p20n4k$renderWorldOverlays(net.minecraft.client.gui.DrawContext var1, net.minecraft.client.render.RenderTickCounter p20tc, CallbackInfo var3) {
      float var2 = p20tc.getTickDelta(false);
      if (this.client != null && !this.client.options.hudHidden && !(this.client.currentScreen instanceof P20n4kHudEditorScreen)) {
         TracersRenderer.render(var1, this.client, var2);
         NameTagsRenderer.render(var1, this.client, var2);
         TrapDetectorLogic.renderOverlay(var1, this.client, var2);
      }
   }

   @Inject(
      method = {"render(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$onRenderHud(net.minecraft.client.gui.DrawContext var1, net.minecraft.client.render.RenderTickCounter p20tc, CallbackInfo var3) {
      float var2 = p20tc.getTickDelta(false);
      P20n4kHudRenderer.render(var1, var2);
      if (this.client != null && this.client.currentScreen == null) {
         ServerJoinLogic.renderOverlay(var1, this.client);
         DeathClownLogic.renderOverlay(var1, this.client);
         DuelWinLogic.renderOverlay(var1, this.client);
      }

   }
}
