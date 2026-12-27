package pl.p20n4kclient.modules;

import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1743;
import net.minecraft.class_1792;
import net.minecraft.class_1794;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1810;
import net.minecraft.class_1821;
import net.minecraft.class_1829;
import net.minecraft.class_1839;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_746;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import pl.p20n4kclient.P20n4kClientState;

public final class CobwebPlacerLogic {
   private CobwebPlacerLogic() {
   }

   public static boolean isHoldingCobwebMainHand(class_746 var0) {
      return P20n4kClientState.COBWEB_PLACER.isEnabled() && var0 != null && !var0.method_6115() && var0.method_6047().method_31574(class_1802.field_8786);
   }

   public static boolean isHoldingCobwebForUse(class_746 var0) {
      if (P20n4kClientState.COBWEB_PLACER.isEnabled() && var0 != null && !var0.method_6115()) {
         class_1799 var1 = var0.method_6047();
         if (var1.method_31574(class_1802.field_8786)) {
            return true;
         } else {
            class_1799 var2 = var0.method_6079();
            return var2.method_31574(class_1802.field_8786) && canOffhandCobwebOverrideMainHand(var1);
         }
      } else {
         return false;
      }
   }

   private static boolean canOffhandCobwebOverrideMainHand(class_1799 var0) {
      if (var0.method_7960()) {
         return true;
      } else if (var0.method_7976() != class_1839.field_8952) {
         return false;
      } else {
         class_1792 var1 = var0.method_7909();
         return var1 instanceof class_1829 || var1 instanceof class_1743 || var1 instanceof class_1810 || var1 instanceof class_1821 || var1 instanceof class_1794 || var0.method_31574(class_1802.field_8288);
      }
   }

   public static class_3965 raycastBlockThroughPlayer(class_310 var0, float var1) {
      if (!P20n4kClientState.COBWEB_PLACER.isEnabled()) {
         return null;
      } else if (var0 != null && var0.field_1724 != null && var0.field_1687 != null) {
         Object var2 = var0.method_1560();
         if (var2 == null) {
            var2 = var0.field_1724;
         }

         boolean var3;
         boolean var10000;
         label61: {
            var3 = P20n4kClientState.COBWEB_PLACER_THROUGH_COBWEBS.getValue();
            class_239 var6 = var0.field_1765;
            if (var6 instanceof class_3966) {
               class_3966 var5 = (class_3966)var6;
               if (var5.method_17782() instanceof class_1657 && var5.method_17782() != var2) {
                  var10000 = true;
                  break label61;
               }
            }

            var10000 = false;
         }

         boolean var4;
         label55: {
            var4 = var10000;
            if (var3) {
               class_239 var7 = var0.field_1765;
               if (var7 instanceof class_3965) {
                  class_3965 var15 = (class_3965)var7;
                  if (var0.field_1687.method_8320(var15.method_17777()).method_27852(class_2246.field_10343)) {
                     var10000 = true;
                     break label55;
                  }
               }
            }

            var10000 = false;
         }

         boolean var14 = var10000;
         if (!var4 && !var14) {
            return null;
         } else {
            double var16 = var0.field_1761 != null ? (double)var0.field_1761.method_2904() : (double)4.5F;
            class_243 var8 = ((class_1297)var2).method_5836(var1);
            class_243 var9 = ((class_1297)var2).method_5828(var1);
            class_243 var10 = var8.method_1019(var9.method_1021(var16));
            class_3959.class_3960 var11 = var3 ? class_3960.field_17558 : class_3960.field_17559;
            class_3965 var12 = var0.field_1687.method_17742(new class_3959(var8, var10, var11, class_242.field_1348, (class_1297)var2));
            if (canPlaceAtHit(var0, var12)) {
               return var12;
            } else {
               if (var3) {
                  class_3965 var13 = var0.field_1687.method_17742(new class_3959(var8, var10, class_3960.field_17559, class_242.field_1348, (class_1297)var2));
                  if (canPlaceAtHit(var0, var13)) {
                     return var13;
                  }
               }

               return null;
            }
         }
      } else {
         return null;
      }
   }

   private static boolean canPlaceAtHit(class_310 var0, class_3965 var1) {
      if (var1 != null && var1.method_17783() == class_240.field_1332 && var0.field_1687 != null) {
         class_2338 var2 = var1.method_17777();
         if (var0.field_1687.method_8320(var2).method_45474()) {
            return true;
         } else {
            class_2338 var3 = var2.method_10093(var1.method_17780());
            return var0.field_1687.method_8320(var3).method_45474();
         }
      } else {
         return false;
      }
   }
}
