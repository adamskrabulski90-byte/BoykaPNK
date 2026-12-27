package pl.p20n4kclient.mixin;

import net.minecraft.text.Text;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.RotatingCubeMapRenderer;
import net.minecraft.client.gui.LogoDrawer;
import net.minecraft.client.gui.screen.SplashTextRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.p20n4kclient.P20n4kClientState;
import pl.p20n4kclient.ui.P20n4kActivationScreen;
import pl.p20n4kclient.ui.P20n4kBackgroundRenderer;
import pl.p20n4kclient.ui.P20n4kClientScreen;

@Mixin({net.minecraft.client.gui.screen.TitleScreen.class})
public abstract class TitleScreenMixin extends net.minecraft.client.gui.screen.Screen {
   protected TitleScreenMixin(net.minecraft.text.Text var1) {
      super(var1);
   }

   @Inject(
      method = {"init()V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void p20n4k$requireActivationOnInit(CallbackInfo var1) {
      if (!P20n4kClientState.isActivated() && this.client != null) {
         this.client.setScreen(new P20n4kActivationScreen());
         var1.cancel();
      }

   }

   @Inject(
      method = {"init()V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$addTitleClientButton(CallbackInfo var1) {
      this.addDrawableChild(net.minecraft.client.gui.widget.ButtonWidget.builder(net.minecraft.text.Text.literal("p20n4k client"), (var1x) -> {
         if (this.client != null) {
            this.client.setScreen(new P20n4kClientScreen(this));
         }

      }).dimensions(10, 10, 104, 20).build());
   }

   @Inject(
      method = {"render(Lnet/minecraft/client/gui/DrawContext;IIF)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void p20n4k$requireActivationOnRender(net.minecraft.client.gui.DrawContext var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (!P20n4kClientState.isActivated() && this.client != null) {
         this.client.setScreen(new P20n4kActivationScreen());
         var5.cancel();
      }

   }

   @Redirect(
      method = {"render(Lnet/minecraft/client/gui/DrawContext;IIF)V"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/gui/RotatingCubeMapRenderer;render(FF)V"
),
      require = 0
   )
   private void p20n4k$skipVanillaPanorama(net.minecraft.client.gui.RotatingCubeMapRenderer var1, float var2, float var3) {
   }

   @Redirect(
      method = {"render(Lnet/minecraft/client/gui/DrawContext;IIF)V"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/gui/LogoDrawer;draw(Lnet/minecraft/client/gui/DrawContext;IF)V"
),
      require = 0
   )
   private void p20n4k$replaceVanillaLogo(net.minecraft.client.gui.LogoDrawer var1, net.minecraft.client.gui.DrawContext var2, int var3, float var4) {
      P20n4kBackgroundRenderer.renderMenuBackground(var2, this.width, this.height, true);
   }

   @Redirect(
      method = {"render(Lnet/minecraft/client/gui/DrawContext;IIF)V"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/gui/screen/SplashTextRenderer;render(Lnet/minecraft/client/gui/DrawContext;ILnet/minecraft/client/font/TextRenderer;I)V"
),
      require = 0
   )
   private void p20n4k$hideVanillaSplash(net.minecraft.client.gui.screen.SplashTextRenderer var1, net.minecraft.client.gui.DrawContext var2, int var3, net.minecraft.client.font.TextRenderer var4, int var5) {
   }
}
