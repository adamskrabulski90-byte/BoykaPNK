package pl.p20n4kclient.mixin;

import net.minecraft.class_2561;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_442;
import net.minecraft.class_766;
import net.minecraft.class_8020;
import net.minecraft.class_8519;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.p20n4kclient.P20n4kClientState;
import pl.p20n4kclient.ui.P20n4kActivationScreen;
import pl.p20n4kclient.ui.P20n4kBackgroundRenderer;
import pl.p20n4kclient.ui.P20n4kClientScreen;

@Mixin({class_442.class})
public abstract class TitleScreenMixin extends class_437 {
   protected TitleScreenMixin(class_2561 var1) {
      super(var1);
   }

   @Inject(
      method = {"method_25426()V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void p20n4k$requireActivationOnInit(CallbackInfo var1) {
      if (!P20n4kClientState.isActivated() && this.field_22787 != null) {
         this.field_22787.method_1507(new P20n4kActivationScreen());
         var1.cancel();
      }

   }

   @Inject(
      method = {"method_25426()V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$addTitleClientButton(CallbackInfo var1) {
      this.method_37063(class_4185.method_46430(class_2561.method_43470("p20n4k client"), (var1x) -> {
         if (this.field_22787 != null) {
            this.field_22787.method_1507(new P20n4kClientScreen(this));
         }

      }).method_46434(10, 10, 104, 20).method_46431());
   }

   @Inject(
      method = {"method_25394(Lnet/minecraft/class_332;IIF)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void p20n4k$requireActivationOnRender(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (!P20n4kClientState.isActivated() && this.field_22787 != null) {
         this.field_22787.method_1507(new P20n4kActivationScreen());
         var5.cancel();
      }

   }

   @Redirect(
      method = {"method_25394(Lnet/minecraft/class_332;IIF)V"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_766;method_3317(FF)V"
),
      require = 0
   )
   private void p20n4k$skipVanillaPanorama(class_766 var1, float var2, float var3) {
   }

   @Redirect(
      method = {"method_25394(Lnet/minecraft/class_332;IIF)V"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_8020;method_48209(Lnet/minecraft/class_332;IF)V"
),
      require = 0
   )
   private void p20n4k$replaceVanillaLogo(class_8020 var1, class_332 var2, int var3, float var4) {
      P20n4kBackgroundRenderer.renderMenuBackground(var2, this.field_22789, this.field_22790, true);
   }

   @Redirect(
      method = {"method_25394(Lnet/minecraft/class_332;IIF)V"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_8519;method_51453(Lnet/minecraft/class_332;ILnet/minecraft/class_327;I)V"
),
      require = 0
   )
   private void p20n4k$hideVanillaSplash(class_8519 var1, class_332 var2, int var3, class_327 var4, int var5) {
   }
}
