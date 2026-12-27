package pl.p20n4kclient.mixin;

import net.minecraft.class_743;
import net.minecraft.class_744;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.p20n4kclient.modules.FreecamLogic;

@Mixin({class_743.class})
public abstract class KeyboardInputMixin extends class_744 {
   @Inject(
      method = {"method_3129(ZF)V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$freezePlayerInputInFreecam(boolean var1, float var2, CallbackInfo var3) {
      if (FreecamLogic.isActive()) {
         this.field_3905 = 0.0F;
         this.field_3907 = 0.0F;
         this.field_3910 = false;
         this.field_3909 = false;
         this.field_3908 = false;
         this.field_3906 = false;
         this.field_3904 = false;
         this.field_3903 = false;
      }

   }
}
