package pl.p20n4kclient.mixin;

import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1747;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1934;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2680;
import net.minecraft.class_2846;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_636;
import net.minecraft.class_638;
import net.minecraft.class_7204;
import net.minecraft.class_746;
import net.minecraft.class_2846.class_2847;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.p20n4kclient.KoparkaClientAccess;
import pl.p20n4kclient.P20n4kClientState;
import pl.p20n4kclient.modules.BackKnockLogic;
import pl.p20n4kclient.modules.CombatVisualsLogic;
import pl.p20n4kclient.modules.FastBreakLogic;
import pl.p20n4kclient.modules.FluidTakenAlertLogic;
import pl.p20n4kclient.modules.KillAnimationLogic;
import pl.p20n4kclient.modules.KillSoundLogic;
import pl.p20n4kclient.modules.KoparkaLeverLogic;
import pl.p20n4kclient.modules.NoSelfCobwebLogic;

@Mixin({class_636.class})
public abstract class ClientPlayerInteractionManagerMixin implements KoparkaClientAccess {
   @Shadow
   @Final
   private class_310 field_3712;
   @Shadow
   private class_1934 field_3719;
   @Shadow
   private float field_3715;
   @Shadow
   private int field_3716;
   @Shadow
   private boolean field_3717;

   @Shadow
   public abstract boolean method_2899(class_2338 var1);

   @Shadow
   protected abstract void method_41931(class_638 var1, class_7204 var2);

   @Invoker("method_2911")
   public abstract void p20n4k$syncSelectedSlot();

   @Inject(
      method = {"method_2910(Lnet/minecraft/class_2338;Lnet/minecraft/class_2350;)Z"},
      at = {@At("TAIL")}
   )
   private void p20n4k$onAttackBlockInstant(class_2338 var1, class_2350 var2, CallbackInfoReturnable<Boolean> var3) {
      if (FastBreakLogic.isActive(this.field_3712) && !this.field_3719.method_8386() && this.field_3712.field_1687 != null && this.field_3712.field_1724 != null) {
         if (P20n4kClientState.FAST_BREAK_MODE.getValue() == FastBreakLogic.FastBreakMode.INSTANT) {
            class_2680 var4 = this.field_3712.field_1687.method_8320(var1);
            if (!var4.method_26215() && !(var4.method_26214(this.field_3712.field_1687, var1) < 0.0F)) {
               if (this.field_3717 && this.field_3716 <= 0) {
                  this.method_2899(var1);
                  this.method_41931(this.field_3712.field_1687, (var2x) -> new class_2846(class_2847.field_12973, var1, var2, var2x));
                  this.field_3715 = 0.0F;
                  this.field_3717 = false;
                  this.field_3716 = Math.max(2, FastBreakLogic.clampCooldown(5));
               }

            }
         }
      }
   }

   @Inject(
      method = {"method_2902(Lnet/minecraft/class_2338;Lnet/minecraft/class_2350;)Z"},
      at = {@At("HEAD")}
   )
   private void p20n4k$onUpdateBlockBreakingProgress(class_2338 var1, class_2350 var2, CallbackInfoReturnable<Boolean> var3) {
      if (FastBreakLogic.isActive(this.field_3712)) {
         this.field_3716 = FastBreakLogic.clampCooldown(this.field_3716);
         if (this.field_3716 <= 0 && !this.field_3719.method_8386()) {
            this.field_3715 = FastBreakLogic.adjustBreakingProgress(this.field_3712, var1, this.field_3715);
         }

      }
   }

   @Inject(
      method = {"method_2896(Lnet/minecraft/class_746;Lnet/minecraft/class_1268;Lnet/minecraft/class_3965;)Lnet/minecraft/class_1269;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void p20n4k$onInteractBlock(class_746 var1, class_1268 var2, class_3965 var3, CallbackInfoReturnable<class_1269> var4) {
      if (this.field_3719 != class_1934.field_9219 && this.field_3712.field_1687 != null && NoSelfCobwebLogic.shouldBlockCobwebPlacement(var1, var2, var3)) {
         var4.setReturnValue(class_1269.field_5814);
      } else {
         if (var1 == this.field_3712.field_1724 && this.field_3712.field_1687 != null) {
            class_1799 var5 = var1.method_5998(var2);
            if (var5.method_7909() instanceof class_1747 || var5.method_31574(class_1802.field_8550)) {
               FluidTakenAlertLogic.recordBlockInteract(var1, this.field_3712.field_1687, var3);
            }

            if (var5.method_31574(class_1802.field_8705)) {
               KoparkaLeverLogic.recordSelfWaterUse(var1, this.field_3712.field_1687, var3);
            } else if (var5.method_31574(class_1802.field_8550)) {
               KoparkaLeverLogic.recordSelfBucketPickup(var1, this.field_3712.field_1687);
            }
         }

      }
   }

   @Inject(
      method = {"method_2919(Lnet/minecraft/class_1657;Lnet/minecraft/class_1268;)Lnet/minecraft/class_1269;"},
      at = {@At("HEAD")}
   )
   private void p20n4k$onInteractItem(class_1657 var1, class_1268 var2, CallbackInfoReturnable<class_1269> var3) {
      if (var1 == this.field_3712.field_1724 && this.field_3712.field_1687 != null) {
         KillSoundLogic.recordCombatAction();
         class_1799 var4 = var1.method_5998(var2);
         if (var4.method_31574(class_1802.field_8705)) {
            KoparkaLeverLogic.recordSelfWaterUse(this.field_3712.field_1724, this.field_3712.field_1687, (class_3965)null);
         } else if (var4.method_31574(class_1802.field_8550)) {
            FluidTakenAlertLogic.recordBucketItemUse(this.field_3712.field_1724, this.field_3712.field_1687);
            KoparkaLeverLogic.recordSelfBucketPickup(this.field_3712.field_1724, this.field_3712.field_1687);
         }
      }

   }

   @Inject(
      method = {"method_2918(Lnet/minecraft/class_1657;Lnet/minecraft/class_1297;)V"},
      at = {@At("HEAD")}
   )
   private void p20n4k$onAttackEntity(class_1657 var1, class_1297 var2, CallbackInfo var3) {
      if (var1 == this.field_3712.field_1724) {
         CombatVisualsLogic.recordHit(var2);
         KillSoundLogic.recordAttack(var2);
         KillAnimationLogic.recordAttack(var2);
      }

      BackKnockLogic.onBeforeAttack(this.field_3712, var1, var2);
   }
}
