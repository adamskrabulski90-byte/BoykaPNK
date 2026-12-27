package pl.p20n4kclient.modules;

import net.minecraft.class_1747;
import net.minecraft.class_1755;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1805;
import net.minecraft.class_239;
import net.minecraft.class_2401;
import net.minecraft.class_3965;
import net.minecraft.class_5634;
import net.minecraft.class_638;
import net.minecraft.class_746;
import net.minecraft.class_239.class_240;
import pl.p20n4kclient.P20n4kClientState;

public final class FastPlaceLogic {
   private FastPlaceLogic() {
   }

   public static boolean isExcludedBucket(class_1799 var0) {
      if (var0.method_7960()) {
         return false;
      } else {
         class_1792 var1 = var0.method_7909();
         return var1 instanceof class_1755 || var1 instanceof class_5634 || var1 instanceof class_1805 || var0.method_31574(class_1802.field_8705) || var0.method_31574(class_1802.field_8187) || var0.method_31574(class_1802.field_8550);
      }
   }

   private static boolean isRegularBlock(class_1799 var0) {
      return !var0.method_7960() && !isExcludedBucket(var0) && !var0.method_31574(class_1802.field_8865) ? var0.method_7909() instanceof class_1747 : false;
   }

   public static boolean isLeverContext(class_746 var0, class_638 var1, class_239 var2) {
      return isTargetLever(var1, var2) || isHoldingLever(var0);
   }

   public static boolean shouldFastPlace(class_746 var0, class_638 var1, class_239 var2) {
      if (var0 != null && !var0.method_6115()) {
         class_1799 var3 = var0.method_6047();
         if (isExcludedBucket(var3)) {
            return false;
         } else if (isTargetLever(var1, var2)) {
            return P20n4kClientState.FAST_PLACE_LEVERS.getValue();
         } else if (isHoldingLever(var0)) {
            return P20n4kClientState.FAST_PLACE_LEVERS.getValue();
         } else if (isRegularBlock(var3)) {
            return P20n4kClientState.FAST_PLACE_BLOCKS.getValue();
         } else {
            class_1799 var4 = var0.method_6079();
            if (isExcludedBucket(var4)) {
               return false;
            } else {
               return var3.method_7960() && isRegularBlock(var4) && P20n4kClientState.FAST_PLACE_BLOCKS.getValue();
            }
         }
      } else {
         return false;
      }
   }

   public static boolean isHoldingLever(class_746 var0) {
      if (var0 == null) {
         return false;
      } else {
         class_1799 var1 = var0.method_6047();
         return !var1.method_7960() ? var1.method_31574(class_1802.field_8865) : var0.method_6079().method_31574(class_1802.field_8865);
      }
   }

   public static boolean isTargetLever(class_638 var0, class_239 var1) {
      if (var0 != null && var1 instanceof class_3965 var2) {
         return var2.method_17783() != class_240.field_1332 ? false : var0.method_8320(var2.method_17777()).method_26204() instanceof class_2401;
      } else {
         return false;
      }
   }
}
