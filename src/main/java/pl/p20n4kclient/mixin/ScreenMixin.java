package pl.p20n4kclient.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.p20n4kclient.modules.DeathClownLogic;
import pl.p20n4kclient.ui.P20n4kBackgroundRenderer;

@Mixin({net.minecraft.client.gui.screen.Screen.class})
public abstract class ScreenMixin {
   @Shadow
   public int width;
   @Shadow
   public int height;

   @Inject(
      method = {"renderBackground(Lnet/minecraft/client/gui/DrawContext;IIF)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void p20n4k$customMenuBackground(net.minecraft.client.gui.DrawContext var1, int p20x, int p20y, float p20d, CallbackInfo var2) {
      if (net.minecraft.client.MinecraftClient.getInstance().world != null) return;
      P20n4kBackgroundRenderer.renderMenuBackground(var1, this.width, this.height, false);
      var2.cancel();
   }

   @Inject(
      method = {"render(Lnet/minecraft/client/gui/DrawContext;IIF)V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$renderDeathOverlayOnScreen(net.minecraft.client.gui.DrawContext var1, int var2, int var3, float var4, CallbackInfo var5) {
      DeathClownLogic.renderOverlay(var1, net.minecraft.client.MinecraftClient.getInstance());
   }
}
