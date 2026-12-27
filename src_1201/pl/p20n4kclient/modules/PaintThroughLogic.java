package pl.p20n4kclient.modules;

import net.minecraft.class_1297;
import net.minecraft.class_1743;
import net.minecraft.class_1792;
import net.minecraft.class_1794;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1810;
import net.minecraft.class_1821;
import net.minecraft.class_1829;
import net.minecraft.class_1839;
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

public final class PaintThroughLogic {
   private PaintThroughLogic() {
   }

   public static boolean isHoldingPaintingMainHand(class_746 var0) {
      return P20n4kClientState.PAINT_THROUGH.isEnabled() && var0 != null && !var0.method_6115() && var0.method_6047().method_31574(class_1802.field_8892);
   }

   public static boolean isHoldingPaintingForUse(class_746 var0) {
      if (P20n4kClientState.PAINT_THROUGH.isEnabled() && var0 != null && !var0.method_6115()) {
         class_1799 var1 = var0.method_6047();
         if (var1.method_31574(class_1802.field_8892)) {
            return true;
         } else {
            class_1799 var2 = var0.method_6079();
            return var2.method_31574(class_1802.field_8892) && canOffhandPaintingOverrideMainHand(var1);
         }
      } else {
         return false;
      }
   }

   private static boolean canOffhandPaintingOverrideMainHand(class_1799 var0) {
      if (var0.method_7960()) {
         return true;
      } else if (var0.method_7976() != class_1839.field_8952) {
         return false;
      } else {
         class_1792 var1 = var0.method_7909();
         return var1 instanceof class_1829 || var1 instanceof class_1743 || var1 instanceof class_1810 || var1 instanceof class_1821 || var1 instanceof class_1794 || var0.method_31574(class_1802.field_8288);
      }
   }

   public static class_3965 raycastBlockForPainting(class_310 var0, float var1, boolean var2) {
      if (!P20n4kClientState.PAINT_THROUGH.isEnabled()) {
         return null;
      } else if (var0 != null && var0.field_1724 != null && var0.field_1687 != null) {
         boolean var10000;
         label47: {
            class_239 var5 = var0.field_1765;
            if (var5 instanceof class_3966) {
               class_3966 var4 = (class_3966)var5;
               if (var4.method_17782() != var0.method_1560()) {
                  var10000 = true;
                  break label47;
               }
            }

            var10000 = false;
         }

         boolean var3 = var10000;
         boolean var13 = P20n4kClientState.PAINT_THROUGH_COBWEBS.getValue();
         if (!var3 && !var13 && !var2) {
            return null;
         } else {
            Object var14 = var0.method_1560();
            if (var14 == null) {
               var14 = var0.field_1724;
            }

            double var6 = var0.field_1761 != null ? (double)var0.field_1761.method_2904() : (double)4.5F;
            class_243 var8 = ((class_1297)var14).method_5836(var1);
            class_243 var9 = ((class_1297)var14).method_5828(var1);
            class_243 var10 = var8.method_1019(var9.method_1021(var6));
            class_3959.class_3960 var11 = var13 ? class_3960.field_17558 : class_3960.field_17559;
            class_3965 var12 = var0.field_1687.method_17742(new class_3959(var8, var10, var11, class_242.field_1348, (class_1297)var14));
            return var12 != null && var12.method_17783() == class_240.field_1332 ? var12 : null;
         }
      } else {
         return null;
      }
   }
}
