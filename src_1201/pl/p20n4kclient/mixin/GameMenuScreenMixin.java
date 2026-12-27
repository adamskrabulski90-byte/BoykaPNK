package pl.p20n4kclient.mixin;

import net.minecraft.class_2561;
import net.minecraft.class_4185;
import net.minecraft.class_433;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.p20n4kclient.P20n4kClientState;
import pl.p20n4kclient.ui.P20n4kActivationScreen;
import pl.p20n4kclient.ui.P20n4kClientScreen;

@Mixin({class_433.class})
public abstract class GameMenuScreenMixin extends class_437 {
   protected GameMenuScreenMixin(class_2561 var1) {
      super(var1);
   }

   @Inject(
      method = {"method_20543()V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$addClientMenuButton(CallbackInfo var1) {
      this.method_37063(class_4185.method_46430(class_2561.method_43470("p20n4k client"), (var1x) -> {
         if (this.field_22787 != null) {
            this.field_22787.method_1507((class_437)(P20n4kClientState.isActivated() ? new P20n4kClientScreen(this) : new P20n4kActivationScreen()));
         }

      }).method_46434(10, 10, 104, 20).method_46431());
   }
}
