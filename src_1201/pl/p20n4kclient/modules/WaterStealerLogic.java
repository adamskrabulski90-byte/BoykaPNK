package pl.p20n4kclient.modules;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1713;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2828;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_638;
import net.minecraft.class_746;
import pl.p20n4kclient.KoparkaClientAccess;
import pl.p20n4kclient.P20n4kClientState;

public final class WaterStealerLogic {
   private static final Map<class_2338, Long> COOLDOWNS = new HashMap();

   private WaterStealerLogic() {
   }

   public static synchronized void clear() {
      COOLDOWNS.clear();
   }

   public static void onEnemyWaterPlaced(class_638 var0, class_2338 var1) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.WATER_STEALER.isEnabled()) {
         class_310 var2 = class_310.method_1551();
         if (var2 != null && var2.field_1724 != null && var2.field_1761 != null && var0 != null) {
            if (var2.field_1755 == null) {
               tryPickupWaterAt(var2, var0, var1);
            }
         }
      }
   }

   public static void onClientTick(class_310 var0) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.WATER_STEALER.isEnabled()) {
         if (var0 != null && var0.field_1687 != null && var0.field_1724 != null && var0.field_1761 != null) {
            if (var0.field_1755 == null) {
               long var1 = System.currentTimeMillis();
               synchronized(WaterStealerLogic.class) {
                  Iterator var4 = COOLDOWNS.entrySet().iterator();

                  while(var4.hasNext()) {
                     if (var1 - (Long)((Map.Entry)var4.next()).getValue() > 450L) {
                        var4.remove();
                     }
                  }
               }

               if (hasEmptyBucketReady(var0.field_1724)) {
                  double var23 = (double)P20n4kClientState.WATER_STEALER_RANGE.getValue();
                  double var5 = var23 * var23;
                  class_243 var7 = var0.field_1724.method_33571();
                  class_2338 var8 = class_2338.method_49638(var7);
                  int var9 = (int)Math.ceil(var23);
                  class_2338 var10 = null;
                  double var11 = Double.MAX_VALUE;
                  class_2338.class_2339 var13 = new class_2338.class_2339();

                  for(int var14 = -var9; var14 <= var9; ++var14) {
                     for(int var15 = -var9; var15 <= var9; ++var15) {
                        for(int var16 = -var9; var16 <= var9; ++var16) {
                           var13.method_10103(var8.method_10263() + var14, var8.method_10264() + var15, var8.method_10260() + var16);
                           double var17 = var7.method_1028((double)var13.method_10263() + (double)0.5F, (double)var13.method_10264() + (double)0.5F, (double)var13.method_10260() + (double)0.5F);
                           if (!(var17 > var5) && !(var17 >= var11) && KoparkaLeverLogic.isStillWaterSource(var0.field_1687.method_8320(var13)) && !KoparkaLeverLogic.isOwnWaterSource(var0.field_1687, var13)) {
                              synchronized(WaterStealerLogic.class) {
                                 if (COOLDOWNS.containsKey(var13)) {
                                    continue;
                                 }
                              }

                              var11 = var17;
                              var10 = var13.method_10062();
                           }
                        }
                     }
                  }

                  if (var10 != null) {
                     tryPickupWaterAt(var0, var0.field_1687, var10);
                  }

               }
            }
         }
      }
   }

   private static boolean hasEmptyBucketReady(class_746 var0) {
      if (!var0.method_6047().method_31574(class_1802.field_8550) && !var0.method_6079().method_31574(class_1802.field_8550)) {
         if (!P20n4kClientState.WATER_STEALER_AUTO_SWAP.getValue()) {
            return false;
         } else {
            for(int var1 = 0; var1 < 36; ++var1) {
               if (var0.method_31548().method_5438(var1).method_31574(class_1802.field_8550)) {
                  return true;
               }
            }

            return false;
         }
      } else {
         return true;
      }
   }

   private static void tryPickupWaterAt(class_310 var0, class_638 var1, class_2338 var2) {
      class_746 var3 = var0.field_1724;
      if (var3 != null && var0.field_1761 != null) {
         if (KoparkaLeverLogic.isStillWaterSource(var1.method_8320(var2))) {
            if (!KoparkaLeverLogic.isOwnWaterSource(var1, var2)) {
               double var4 = (double)P20n4kClientState.WATER_STEALER_RANGE.getValue();
               class_243 var6 = var3.method_33571();
               if (!(var6.method_1028((double)var2.method_10263() + (double)0.5F, (double)var2.method_10264() + (double)0.5F, (double)var2.method_10260() + (double)0.5F) > var4 * var4)) {
                  synchronized(WaterStealerLogic.class) {
                     if (COOLDOWNS.containsKey(var2)) {
                        return;
                     }

                     COOLDOWNS.put(var2.method_10062(), System.currentTimeMillis());
                  }

                  class_1268 var26 = null;
                  int var8 = var3.method_31548().field_7545;
                  int var9 = -1;
                  int var10 = -1;
                  if (var3.method_6047().method_31574(class_1802.field_8550)) {
                     var26 = class_1268.field_5808;
                  } else if (var3.method_6079().method_31574(class_1802.field_8550)) {
                     var26 = class_1268.field_5810;
                  } else if (P20n4kClientState.WATER_STEALER_AUTO_SWAP.getValue()) {
                     for(int var11 = 0; var11 < 9; ++var11) {
                        if (var3.method_31548().method_5438(var11).method_31574(class_1802.field_8550)) {
                           var9 = var11;
                           var3.method_31548().field_7545 = var11;
                           ((KoparkaClientAccess)var0.field_1761).p20n4k$syncSelectedSlot();
                           var26 = class_1268.field_5808;
                           break;
                        }
                     }

                     if (var26 == null) {
                        for(int var27 = 9; var27 < 36; ++var27) {
                           if (var3.method_31548().method_5438(var27).method_31574(class_1802.field_8550)) {
                              var10 = var27;
                              int var12 = var3.field_7498.field_7763;
                              var0.field_1761.method_2906(var12, var27, var8, class_1713.field_7791, var3);
                              var26 = class_1268.field_5808;
                              break;
                           }
                        }
                     }
                  }

                  if (var26 != null) {
                     double var28 = (double)var2.method_10263() + (double)0.5F - var6.field_1352;
                     double var13 = (double)var2.method_10264() + (double)0.5F - var6.field_1351;
                     double var15 = (double)var2.method_10260() + (double)0.5F - var6.field_1350;
                     double var17 = Math.sqrt(var28 * var28 + var15 * var15);
                     float var19 = (float)(Math.toDegrees(Math.atan2(var15, var28)) - (double)90.0F);
                     float var20 = (float)(-Math.toDegrees(Math.atan2(var13, var17)));
                     float var21 = var3.method_36454();
                     float var22 = var3.method_36455();
                     var3.method_36456(var19);
                     var3.method_36457(var20);
                     if (var3.field_3944 != null) {
                        var3.field_3944.method_2883(new class_2828.class_2831(var19, var20, var3.method_24828()));
                     }

                     class_1269 var23 = var0.field_1761.method_2919(var3, var26);
                     if (!var23.method_23665()) {
                        class_3965 var24 = new class_3965(class_243.method_24953(var2), class_2350.field_11036, var2.method_10062(), false);
                        var23 = var0.field_1761.method_2896(var3, var26, var24);
                     }

                     if (var23.method_23665()) {
                        FluidTakenAlertLogic.markPendingFluid(var1, var2);
                        var3.method_6104(var26);
                     }

                     var3.method_36456(var21);
                     var3.method_36457(var22);
                     if (var3.field_3944 != null) {
                        var3.field_3944.method_2883(new class_2828.class_2831(var21, var22, var3.method_24828()));
                     }

                     if (var10 >= 9) {
                        int var29 = var3.field_7498.field_7763;
                        var0.field_1761.method_2906(var29, var10, var8, class_1713.field_7791, var3);
                     } else if (var9 >= 0 && var8 != var9) {
                        var3.method_31548().field_7545 = var8;
                        ((KoparkaClientAccess)var0.field_1761).p20n4k$syncSelectedSlot();
                     }

                  }
               }
            }
         }
      }
   }
}
