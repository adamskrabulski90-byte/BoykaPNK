package pl.p20n4kclient.mixin;

import net.minecraft.class_1297;
import net.minecraft.class_2663;
import net.minecraft.class_2678;
import net.minecraft.class_2749;
import net.minecraft.class_310;
import net.minecraft.class_5892;
import net.minecraft.class_5894;
import net.minecraft.class_5903;
import net.minecraft.class_5904;
import net.minecraft.class_634;
import net.minecraft.class_7439;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.p20n4kclient.modules.AutoTotemLogic;
import pl.p20n4kclient.modules.DeathClownLogic;
import pl.p20n4kclient.modules.KillAnimationLogic;
import pl.p20n4kclient.modules.KillSoundLogic;
import pl.p20n4kclient.modules.ServerJoinLogic;

@Mixin({class_634.class})
public class ClientPlayNetworkHandlerMixin {
   @Inject(
      method = {"method_11120(Lnet/minecraft/class_2678;)V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$onGameJoin(class_2678 var1, CallbackInfo var2) {
      class_310 var3 = class_310.method_1551();
      if (var3 != null && var3.method_18854()) {
         ServerJoinLogic.onGameJoin(var3);
      }

   }

   @Inject(
      method = {"method_11148(Lnet/minecraft/class_2663;)V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$onEntityStatus(class_2663 var1, CallbackInfo var2) {
      class_310 var3 = class_310.method_1551();
      if (var3 != null && var3.method_18854() && var3.field_1687 != null) {
         if (var1.method_11470() == 3) {
            class_1297 var4 = var1.method_11469(var3.field_1687);
            if (var4 == var3.field_1724) {
               DeathClownLogic.onSelfDeathDetected();
            } else if (var4 != null) {
               KillSoundLogic.onDeathStatus(var3, var4);
               KillAnimationLogic.onDeathStatus(var3, var4);
            }
         } else if (var1.method_11470() == 35) {
            class_1297 var5 = var1.method_11469(var3.field_1687);
            if (var5 == var3.field_1724) {
               AutoTotemLogic.onSelfTotemPop(var3);
            }
         }

      }
   }

   @Inject(
      method = {"method_11122(Lnet/minecraft/class_2749;)V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$onHealthUpdate(class_2749 var1, CallbackInfo var2) {
      class_310 var3 = class_310.method_1551();
      if (var3 != null && var3.method_18854() && var1 != null && var1.method_11833() <= 0.0F) {
         DeathClownLogic.onSelfDeathDetected();
      }

   }

   @Inject(
      method = {"method_34075(Lnet/minecraft/class_5892;)V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$onDeathMessage(class_5892 var1, CallbackInfo var2) {
      class_310 var3 = class_310.method_1551();
      if (var3 != null && var3.method_18854()) {
         DeathClownLogic.onSelfDeathDetected();
      }

   }

   @Inject(
      method = {"method_43596(Lnet/minecraft/class_7439;)V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$onGameMessage(class_7439 var1, CallbackInfo var2) {
      class_310 var3 = class_310.method_1551();
      if (var3 != null && var3.method_18854() && var1 != null && var1.comp_763() != null) {
         KillSoundLogic.onChatMessage(var3, var1.comp_763().getString());
      }
   }

   @Inject(
      method = {"method_34076(Lnet/minecraft/class_5894;)V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$onOverlayMessage(class_5894 var1, CallbackInfo var2) {
      class_310 var3 = class_310.method_1551();
      if (var3 != null && var3.method_18854() && var1 != null && var1.method_34155() != null) {
         KillSoundLogic.onChatMessage(var3, var1.method_34155().getString());
      }
   }

   @Inject(
      method = {"method_34083(Lnet/minecraft/class_5904;)V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$onTitle(class_5904 var1, CallbackInfo var2) {
      class_310 var3 = class_310.method_1551();
      if (var3 != null && var3.method_18854() && var1 != null && var1.method_34192() != null) {
         KillSoundLogic.onChatMessage(var3, var1.method_34192().getString());
      }
   }

   @Inject(
      method = {"method_34082(Lnet/minecraft/class_5903;)V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$onSubtitle(class_5903 var1, CallbackInfo var2) {
      class_310 var3 = class_310.method_1551();
      if (var3 != null && var3.method_18854() && var1 != null && var1.method_34190() != null) {
         KillSoundLogic.onChatMessage(var3, var1.method_34190().getString());
      }
   }
}
