package pl.p20n4kclient.mixin;

import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.TexturedButtonWidget;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.PressableWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.p20n4kclient.P20n4kClientState;
import pl.p20n4kclient.ui.HudTheme;
import pl.p20n4kclient.ui.P20n4kRenderUtil;

@Mixin({net.minecraft.client.gui.widget.PressableWidget.class})
public abstract class PressableWidgetMixin extends net.minecraft.client.gui.widget.ClickableWidget {
   protected PressableWidgetMixin(int var1, int var2, int var3, int var4, net.minecraft.text.Text var5) {
      super(var1, var2, var3, var4, var5);
   }

   @Inject(
      method = {"renderWidget(Lnet/minecraft/client/gui/DrawContext;IIF)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void p20n4k$renderStyledButton(net.minecraft.client.gui.DrawContext var1, int var2, int var3, float var4, CallbackInfo var5) {
      if ((Object)this instanceof net.minecraft.client.gui.widget.ButtonWidget && !((Object)this instanceof net.minecraft.client.gui.widget.TexturedButtonWidget)) {
         net.minecraft.client.MinecraftClient var7 = net.minecraft.client.MinecraftClient.getInstance();
         if (var7 != null && var7.textRenderer != null) {
            HudTheme var8 = P20n4kClientState.hudTheme;
            boolean var9 = this.isHovered() || this.isFocused();
            int var10;
            int var11;
            int var12;
            if (!this.active) {
               var10 = -15855333;
               var11 = -14472901;
               var12 = -9734517;
            } else if (var9) {
               var10 = P20n4kRenderUtil.lerpColor(-14933192, var8.getPrimaryColor(), 0.28F);
               var11 = var8.getSecondaryColor();
               var12 = -1;
            } else {
               var10 = -15460056;
               var11 = P20n4kRenderUtil.lerpColor(-13945778, var8.getPrimaryColor(), 0.45F);
               var12 = -1511687;
            }

            P20n4kRenderUtil.fillRoundedRect(var1, (float)this.getX(), (float)this.getY(), (float)this.width, (float)this.height, 6.0F, var10);
            P20n4kRenderUtil.drawRoundedBorder(var1, (float)this.getX(), (float)this.getY(), (float)this.width, (float)this.height, 6.0F, 1.0F, var11);
            if (this.active && var9) {
               P20n4kRenderUtil.fillRoundedRectGradientH(var1, (float)this.getX() + 6.0F, (float)(this.getY() + this.height) - 2.0F, Math.max(4.0F, (float)this.width - 12.0F), 1.5F, 0.75F, var8.getPrimaryColor(), var8.getSecondaryColor());
            }

            String var13 = this.getMessage().getString();
            float var14 = (float)this.getY() + ((float)this.height - 8.0F) * 0.5F + 0.5F;
            P20n4kRenderUtil.drawCenteredText(var1, var7.textRenderer, var13, (float)this.getX() + (float)this.width * 0.5F, var14, 0.95F, var12, false);
            var5.cancel();
         }
      }
   }
}
