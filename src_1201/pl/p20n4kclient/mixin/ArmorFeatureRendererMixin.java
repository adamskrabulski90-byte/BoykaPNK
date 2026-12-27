package pl.p20n4kclient.mixin;

import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_572;
import net.minecraft.class_970;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import pl.p20n4kclient.modules.ArmorDuraLogic;

@Mixin({class_970.class})
public class ArmorFeatureRendererMixin<T extends class_1309, M extends class_572<T>, A extends class_572<T>> {
   @Unique
   private boolean p20n4k$redArmorActive;

   @Inject(
      method = {"method_4169(Lnet/minecraft/class_4587;Lnet/minecraft/class_4597;Lnet/minecraft/class_1309;Lnet/minecraft/class_1304;ILnet/minecraft/class_572;)V"},
      at = {@At("HEAD")}
   )
   private void p20n4k$checkLowDura(class_4587 var1, class_4597 var2, T var3, class_1304 var4, int var5, A var6, CallbackInfo var7) {
      boolean var10001;
      label12: {
         if (var3 instanceof class_1657 var8) {
            if (ArmorDuraLogic.isLowDuraArmor(var8, var4)) {
               var10001 = true;
               break label12;
            }
         }

         var10001 = false;
      }

      this.p20n4k$redArmorActive = var10001;
   }

   @ModifyArgs(
      method = {"method_4169(Lnet/minecraft/class_4587;Lnet/minecraft/class_4597;Lnet/minecraft/class_1309;Lnet/minecraft/class_1304;ILnet/minecraft/class_572;)V"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_970;method_23192(Lnet/minecraft/class_4587;Lnet/minecraft/class_4597;ILnet/minecraft/class_1738;Lnet/minecraft/class_572;ZFFFLjava/lang/String;)V"
)
   )
   private void p20n4k$tintLowDuraArmor(Args var1) {
      if (this.p20n4k$redArmorActive) {
         var1.set(2, 15728880);
         var1.set(6, 1.0F);
         var1.set(7, 0.12F);
         var1.set(8, 0.12F);
      }

   }
}
