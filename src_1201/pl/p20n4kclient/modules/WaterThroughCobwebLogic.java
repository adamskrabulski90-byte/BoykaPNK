package pl.p20n4kclient.modules;

import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2828;
import net.minecraft.class_310;
import net.minecraft.class_3486;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_746;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import pl.p20n4kclient.P20n4kClientState;

public final class WaterThroughCobwebLogic {
   private static final double[] SAMPLE_OFFSETS = new double[]{(double)0.5F, 0.04, 0.96, 0.22, 0.78};
   private static final double[] SAMPLE_OFFSETS_Y = new double[]{0.45, 0.06, 0.84, 0.24, 0.68};

   private WaterThroughCobwebLogic() {
   }

   public static boolean isHoldingEmptyBucket(class_1657 var0) {
      if (var0 == null) {
         return false;
      } else if (var0.method_6047().method_31574(class_1802.field_8550)) {
         return true;
      } else {
         return var0.method_6047().method_7960() && var0.method_6079().method_31574(class_1802.field_8550);
      }
   }

   public static void updateCrosshairThroughCobweb(class_310 var0, float var1) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.WATER_THROUGH_COBWEB.isEnabled()) {
         if (var0 != null && var0.field_1724 != null && var0.field_1687 != null && !var0.field_1724.method_7325()) {
            if (isHoldingEmptyBucket(var0.field_1724)) {
               class_239 var3 = var0.field_1765;
               if (var3 instanceof class_3965) {
                  class_3965 var2 = (class_3965)var3;
                  if (var2.method_17783() == class_240.field_1332 && var0.field_1687.method_8320(var2.method_17777()).method_27852(class_2246.field_10343)) {
                     Object var10 = var0.method_1560() != null ? var0.method_1560() : var0.field_1724;
                     double var4 = var0.field_1761 != null ? (double)var0.field_1761.method_2904() : (double)4.5F;
                     class_243 var6 = ((class_1297)var10).method_5836(var1);
                     class_243 var7 = ((class_1297)var10).method_5828(var1);
                     class_243 var8 = var6.method_1019(var7.method_1021(var4));
                     class_3965 var9 = var0.field_1687.method_17742(new class_3959(var6, var8, class_3960.field_17558, class_242.field_1345, (class_1297)var10));
                     if (var9 != null && var9.method_17783() == class_240.field_1332 && var0.field_1687.method_8316(var9.method_17777()).method_15767(class_3486.field_15517)) {
                        var0.field_1765 = var9;
                        var0.field_1692 = null;
                     }

                     return;
                  }
               }

            }
         }
      }
   }

   public static boolean tryUseEmptyBucketThroughCobweb(class_310 var0) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.WATER_THROUGH_COBWEB.isEnabled()) {
         if (var0 != null && var0.field_1724 != null && var0.field_1687 != null && var0.field_1761 != null) {
            class_746 var1 = var0.field_1724;
            class_1268 var2 = null;
            if (var1.method_6047().method_31574(class_1802.field_8550)) {
               var2 = class_1268.field_5808;
            } else if (var1.method_6047().method_7960() && var1.method_6079().method_31574(class_1802.field_8550)) {
               var2 = class_1268.field_5810;
            }

            if (var2 == null) {
               return false;
            } else {
               double var3 = (double)var0.field_1761.method_2904();
               class_2338 var5 = null;
               class_239 var7 = var0.field_1765;
               if (var7 instanceof class_3965) {
                  class_3965 var6 = (class_3965)var7;
                  if (var6.method_17783() == class_240.field_1332) {
                     if (var0.field_1687.method_8316(var6.method_17777()).method_15767(class_3486.field_15517)) {
                        var5 = var6.method_17777();
                     } else if (var0.field_1687.method_8320(var6.method_17777()).method_27852(class_2246.field_10343)) {
                        class_243 var23 = var1.method_33571();
                        class_243 var8 = var23.method_1019(var1.method_5828(1.0F).method_1021(var3));
                        class_3965 var9 = var0.field_1687.method_17742(new class_3959(var23, var8, class_3960.field_17558, class_242.field_1345, var1));
                        if (var9 != null && var9.method_17783() == class_240.field_1332 && var0.field_1687.method_8316(var9.method_17777()).method_15767(class_3486.field_15517)) {
                           var5 = var9.method_17777();
                        }
                     }
                  }
               }

               if (var5 == null) {
                  return false;
               } else {
                  class_243 var22 = var1.method_33571();
                  class_3965 var24 = var0.field_1687.method_17742(new class_3959(var22, var22.method_1019(var1.method_5828(1.0F).method_1021(var3)), class_3960.field_17559, class_242.field_1345, var1));
                  if (var24 != null && var24.method_17783() == class_240.field_1332 && var24.method_17777().equals(var5)) {
                     return false;
                  } else {
                     class_243 var25 = findUnobstructedWaterPoint(var0, var1, var22, var5, var3);
                     if (var25 == null) {
                        return false;
                     } else {
                        double var26 = var25.field_1352 - var22.field_1352;
                        double var11 = var25.field_1351 - var22.field_1351;
                        double var13 = var25.field_1350 - var22.field_1350;
                        double var15 = Math.sqrt(var26 * var26 + var13 * var13);
                        float var17 = (float)(Math.toDegrees(Math.atan2(var13, var26)) - (double)90.0F);
                        float var18 = (float)(-Math.toDegrees(Math.atan2(var11, var15)));
                        float var19 = var1.method_36454();
                        float var20 = var1.method_36455();
                        var1.method_36456(var17);
                        var1.method_36457(var18);
                        if (var1.field_3944 != null) {
                           var1.field_3944.method_2883(new class_2828.class_2831(var17, var18, var1.method_24828()));
                        }

                        class_1269 var21 = var0.field_1761.method_2919(var1, var2);
                        if (var21.method_23665()) {
                           var1.method_6104(var2);
                        }

                        var1.method_36456(var19);
                        var1.method_36457(var20);
                        if (var1.field_3944 != null) {
                           var1.field_3944.method_2883(new class_2828.class_2831(var19, var20, var1.method_24828()));
                        }

                        return true;
                     }
                  }
               }
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static class_243 findUnobstructedWaterPoint(class_310 var0, class_746 var1, class_243 var2, class_2338 var3, double var4) {
      double var6 = var4 * var4;

      for(double var11 : SAMPLE_OFFSETS) {
         for(double var16 : SAMPLE_OFFSETS_Y) {
            for(double var21 : SAMPLE_OFFSETS) {
               class_243 var23 = new class_243((double)var3.method_10263() + var11, (double)var3.method_10264() + var16, (double)var3.method_10260() + var21);
               if (!(var2.method_1025(var23) > var6)) {
                  class_243 var24 = var23.method_1020(var2).method_1029();
                  class_3965 var25 = var0.field_1687.method_17742(new class_3959(var2, var2.method_1019(var24.method_1021(var4)), class_3960.field_17559, class_242.field_1345, var1));
                  if (var25 != null && var25.method_17783() == class_240.field_1332 && var25.method_17777().equals(var3)) {
                     return var23;
                  }
               }
            }
         }
      }

      return null;
   }
}
