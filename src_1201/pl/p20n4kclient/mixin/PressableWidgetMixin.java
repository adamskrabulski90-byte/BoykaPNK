package pl.p20n4kclient.mixin;

import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_344;
import net.minecraft.class_4185;
import net.minecraft.class_4264;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.p20n4kclient.P20n4kClientState;
import pl.p20n4kclient.ui.HudTheme;
import pl.p20n4kclient.ui.P20n4kRenderUtil;

@Mixin({class_4264.class})
public abstract class PressableWidgetMixin extends class_339 {
   protected PressableWidgetMixin(int var1, int var2, int var3, int var4, class_2561 var5) {
      super(var1, var2, var3, var4, var5);
   }

   @Inject(
      method = {"method_48579(Lnet/minecraft/class_332;IIF)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void p20n4k$renderStyledButton(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (this instanceof class_4185 && !(this instanceof class_344)) {
         class_310 var7 = class_310.method_1551();
         if (var7 != null && var7.field_1772 != null) {
            HudTheme var8 = P20n4kClientState.hudTheme;
            boolean var9 = this.method_49606() || this.method_25370();
            int var10;
            int var11;
            int var12;
            if (!this.field_22763) {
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

            P20n4kRenderUtil.fillRoundedRect(var1, (float)this.method_46426(), (float)this.method_46427(), (float)this.field_22758, (float)this.field_22759, 6.0F, var10);
            P20n4kRenderUtil.drawRoundedBorder(var1, (float)this.method_46426(), (float)this.method_46427(), (float)this.field_22758, (float)this.field_22759, 6.0F, 1.0F, var11);
            if (this.field_22763 && var9) {
               P20n4kRenderUtil.fillRoundedRectGradientH(var1, (float)this.method_46426() + 6.0F, (float)(this.method_46427() + this.field_22759) - 2.0F, Math.max(4.0F, (float)this.field_22758 - 12.0F), 1.5F, 0.75F, var8.getPrimaryColor(), var8.getSecondaryColor());
            }

            String var13 = this.method_25369().getString();
            float var14 = (float)this.method_46427() + ((float)this.field_22759 - 8.0F) * 0.5F + 0.5F;
            P20n4kRenderUtil.drawCenteredText(var1, var7.field_1772, var13, (float)this.method_46426() + (float)this.field_22758 * 0.5F, var14, 0.95F, var12, false);
            var5.cancel();
         }
      }
   }
}
