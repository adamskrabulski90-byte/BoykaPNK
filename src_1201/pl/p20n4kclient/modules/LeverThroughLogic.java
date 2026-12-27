package pl.p20n4kclient.modules;

import net.minecraft.class_1297;
import net.minecraft.class_1675;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1829;
import net.minecraft.class_2246;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import pl.p20n4kclient.P20n4kClientState;

public final class LeverThroughLogic {
   private LeverThroughLogic() {
   }

   public static void updateCrosshairThroughLever(class_310 var0, float var1) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.LEVER_THROUGH.isEnabled()) {
         if (var0 != null && var0.field_1724 != null && var0.field_1687 != null && !var0.field_1724.method_7325()) {
            class_239 var3 = var0.field_1765;
            if (var3 instanceof class_3965) {
               class_3965 var2 = (class_3965)var3;
               if (var2.method_17783() == class_240.field_1332 && var0.field_1687.method_8320(var2.method_17777()).method_27852(class_2246.field_10363)) {
                  class_1297 var19 = var0.method_1560();
                  Object var4 = var19 != null ? var19 : var0.field_1724;
                  double var5 = var0.field_1761 != null ? (double)var0.field_1761.method_2904() : (double)4.5F;
                  double var7 = var0.field_1761 != null && var0.field_1761.method_2926() ? (double)6.0F : Math.min(var5, (double)3.0F);
                  class_243 var9 = ((class_1297)var4).method_5836(var1);
                  class_243 var10 = ((class_1297)var4).method_5828(var1);
                  class_243 var11 = var9.method_1019(var10.method_1021(var5));
                  class_3965 var12 = var0.field_1687.method_17742(new class_3959(var9, var11, class_3960.field_17558, class_242.field_1348, (class_1297)var4));
                  double var13 = var7;
                  if (var12 != null && var12.method_17783() == class_240.field_1332) {
                     var13 = Math.min(var7, var12.method_17784().method_1022(var9));
                  }

                  class_243 var15 = var9.method_1019(var10.method_1021(var13));
                  class_238 var16 = ((class_1297)var4).method_5829().method_18804(var10.method_1021(var13)).method_1014((double)1.0F);
                  class_3966 var17 = class_1675.method_18075((class_1297)var4, var9, var15, var16, (var1x) -> !var1x.method_7325() && var1x.method_5863() && var1x != var4, var13 * var13);
                  if (var17 != null) {
                     var0.field_1765 = var17;
                     var0.field_1692 = var17.method_17782();
                     return;
                  }

                  class_1799 var18 = var0.field_1724.method_6047();
                  if (!(var18.method_7909() instanceof class_1829) && !var18.method_31574(class_1802.field_8865)) {
                     var0.field_1765 = var12;
                     var0.field_1692 = null;
                     return;
                  }

                  return;
               }
            }

         }
      }
   }
}
