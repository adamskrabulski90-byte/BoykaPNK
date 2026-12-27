package pl.p20n4kclient.modules;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2269;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_2343;
import net.minecraft.class_2349;
import net.minecraft.class_2350;
import net.minecraft.class_2401;
import net.minecraft.class_243;
import net.minecraft.class_2533;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3486;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_638;
import net.minecraft.class_742;
import net.minecraft.class_746;
import net.minecraft.class_2350.class_2353;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import pl.p20n4kclient.KoparkaClientAccess;
import pl.p20n4kclient.P20n4kClientState;

public final class KoparkaLeverLogic {
   private static final long SELF_WATER_PREDICTION_TTL_MS = 2000L;
   private static final long SELF_WATER_PROXIMITY_WINDOW_MS = 650L;
   private static final long PENDING_TARGET_TTL_MS = 350L;
   private static final long HANDLED_COOLDOWN_MS = 500L;
   private static final double BUCKET_RAYCAST_REACH = (double)5.0F;
   private static final Map<class_2338, Long> SELF_WATER_EXPIRATIONS = new HashMap();
   private static final Set<class_2338> KNOWN_SELF_WATER_SOURCES = new HashSet();
   private static final Map<class_2338, Long> PENDING_TARGETS = new HashMap();
   private static final Map<class_2338, Long> RECENTLY_HANDLED = new HashMap();
   private static class_638 lastWorld;
   private static long lastSelfWaterUseMs;
   private static class_2338 lastSelfWaterTarget;
   private static int pendingRestoreSlot = -1;

   private KoparkaLeverLogic() {
   }

   public static void clearPending() {
      PENDING_TARGETS.clear();
      RECENTLY_HANDLED.clear();
      pendingRestoreSlot = -1;
   }

   public static boolean isStillWaterSource(class_2680 var0) {
      return var0 != null && var0.method_27852(class_2246.field_10382) && var0.method_26227().method_15767(class_3486.field_15517) && var0.method_26227().method_15771();
   }

   public static void onClientTick(class_310 var0) {
      if (var0.field_1687 != lastWorld) {
         lastWorld = var0.field_1687;
         reset();
      }

      if (pendingRestoreSlot >= 0 && var0.field_1724 != null && var0.field_1761 != null) {
         if (var0.field_1724.method_31548().field_7545 != pendingRestoreSlot) {
            var0.field_1724.method_31548().field_7545 = pendingRestoreSlot;
            ((KoparkaClientAccess)var0.field_1761).p20n4k$syncSelectedSlot();
         }

         pendingRestoreSlot = -1;
      }

      if (var0.field_1687 != null && P20n4kClientState.KOPARKA_LEVER.isEnabled() && !PENDING_TARGETS.isEmpty()) {
         long var1 = System.currentTimeMillis();
         pruneExpired(var1);
         Iterator var3 = PENDING_TARGETS.entrySet().iterator();

         while(var3.hasNext()) {
            class_2338 var4 = (class_2338)((Map.Entry)var3.next()).getKey();
            if (!isStillWaterSource(var0.field_1687.method_8320(var4))) {
               var3.remove();
            } else if (tryPlaceCobweb(var0, var0.field_1687, var4, var1)) {
               var3.remove();
               break;
            }
         }

      }
   }

   public static void recordSelfWaterUse(class_746 var0, class_638 var1, class_3965 var2) {
      if (var0 != null && var1 != null) {
         long var3 = System.currentTimeMillis();
         lastSelfWaterUseMs = var3;
         if (var2 != null && var2.method_17783() == class_240.field_1332) {
            markSelfWaterCandidate(var2, var3);
         }

         class_3965 var5 = raycastBucket(var0, var1, class_242.field_1348);
         if (var5.method_17783() == class_240.field_1332) {
            markSelfWaterCandidate(var5, var3);
         }

      }
   }

   public static void recordSelfBucketPickup(class_746 var0, class_638 var1) {
      if (var0 != null && var1 != null) {
         class_3965 var2 = raycastBucket(var0, var1, class_242.field_1345);
         if (var2.method_17783() == class_240.field_1332) {
            class_2338 var3 = var2.method_17777();
            KNOWN_SELF_WATER_SOURCES.remove(var3);
            SELF_WATER_EXPIRATIONS.remove(var3);
         }

      }
   }

   public static void markClientPredictedWater(class_2338 var0) {
      class_2338 var1 = var0.method_10062();
      long var2 = System.currentTimeMillis();
      lastSelfWaterUseMs = var2;
      lastSelfWaterTarget = var1;
      KNOWN_SELF_WATER_SOURCES.add(var1);
      SELF_WATER_EXPIRATIONS.put(var1, var2 + 2000L);
   }

   public static void onBlockNoLongerStillWater(class_2338 var0) {
      long var1 = System.currentTimeMillis();
      KNOWN_SELF_WATER_SOURCES.remove(var0);
      PENDING_TARGETS.remove(var0);
      RECENTLY_HANDLED.remove(var0);
      if (var1 - lastSelfWaterUseMs > 250L) {
         SELF_WATER_EXPIRATIONS.remove(var0);
      }

   }

   public static void onServerWaterSourcePlaced(class_638 var0, class_2338 var1) {
      if (var0 != null && isStillWaterSource(var0.method_8320(var1))) {
         long var2 = System.currentTimeMillis();
         pruneExpired(var2);
         if (!isSelfWater(var0, var1, var2)) {
            WaterStealerLogic.onEnemyWaterPlaced(var0, var1);
            if (P20n4kClientState.KOPARKA_LEVER.isEnabled()) {
               class_310 var4 = class_310.method_1551();
               if (!tryPlaceCobweb(var4, var0, var1, var2)) {
                  PENDING_TARGETS.put(var1.method_10062(), var2 + 350L);
               }

            }
         }
      }
   }

   public static boolean isOwnWaterSource(class_638 var0, class_2338 var1) {
      return var0 != null && var1 != null ? isSelfWater(var0, var1, System.currentTimeMillis()) : false;
   }

   private static void markSelfWaterCandidate(class_3965 var0, long var1) {
      class_2338 var3 = var0.method_17777().method_10062();
      class_2338 var4 = var3.method_10093(var0.method_17780()).method_10062();
      SELF_WATER_EXPIRATIONS.put(var3, var1 + 2000L);
      SELF_WATER_EXPIRATIONS.put(var4, var1 + 2000L);
      lastSelfWaterTarget = var4;
   }

   private static class_3965 raycastBucket(class_746 var0, class_638 var1, class_3959.class_242 var2) {
      class_243 var3 = var0.method_33571();
      class_243 var4 = var0.method_5828(1.0F);
      class_243 var5 = var3.method_1019(var4.method_1021((double)5.0F));
      return var1.method_17742(new class_3959(var3, var5, class_3960.field_17559, var2, var0));
   }

   private static boolean isSelfWater(class_638 var0, class_2338 var1, long var2) {
      if (KNOWN_SELF_WATER_SOURCES.contains(var1)) {
         return true;
      } else {
         Long var4 = (Long)SELF_WATER_EXPIRATIONS.remove(var1);
         if (var4 != null && var4 >= var2) {
            KNOWN_SELF_WATER_SOURCES.add(var1.method_10062());
            return true;
         } else if (var2 - lastSelfWaterUseMs <= 650L && lastSelfWaterTarget != null && var1.method_10262(lastSelfWaterTarget) <= (double)2.25F) {
            KNOWN_SELF_WATER_SOURCES.add(var1.method_10062());
            return true;
         } else {
            int var5 = 0;
            boolean var6 = false;

            for(class_2350 var8 : class_2353.field_11062) {
               class_2338 var9 = var1.method_10093(var8);
               if (isStillWaterSource(var0.method_8320(var9))) {
                  ++var5;
                  if (KNOWN_SELF_WATER_SOURCES.contains(var9)) {
                     var6 = true;
                  }
               }
            }

            if (var5 >= 2 && var6) {
               KNOWN_SELF_WATER_SOURCES.add(var1.method_10062());
               return true;
            } else {
               return false;
            }
         }
      }
   }

   private static boolean tryPlaceCobweb(class_310 var0, class_638 var1, class_2338 var2, long var3) {
      if (P20n4kClientState.KOPARKA_LEVER.isEnabled() && var0.field_1724 != null && var0.field_1761 != null && var0.field_1755 == null) {
         class_746 var5 = var0.field_1724;
         if (!var5.method_7325() && !var5.method_29504() && !var5.method_6115()) {
            if (!isStillWaterSource(var1.method_8320(var2))) {
               return false;
            } else {
               if (P20n4kClientState.FRIENDS.isEnabled() && P20n4kClientState.FRIENDS_PROTECT.getValue()) {
                  class_243 var6 = class_243.method_24953(var2);
                  class_742 var7 = null;
                  double var8 = (double)30.25F;

                  for(class_742 var11 : var1.method_18456()) {
                     if (var11 != var5 && !var11.method_31481() && !var11.method_29504() && !var11.method_7325()) {
                        double var12 = var11.method_5707(var6);
                        if (var12 <= var8) {
                           var8 = var12;
                           var7 = var11;
                        }
                     }
                  }

                  if (var7 != null && FriendManager.shouldProtect(var7)) {
                     return false;
                  }
               }

               Long var14 = (Long)RECENTLY_HANDLED.get(var2);
               if (var14 != null && var14 >= var3) {
                  return true;
               } else {
                  int var15 = -1;
                  class_1268 var16;
                  if (var5.method_6079().method_31574(class_1802.field_8786)) {
                     var16 = class_1268.field_5810;
                  } else if (var5.method_6047().method_31574(class_1802.field_8786)) {
                     var16 = class_1268.field_5808;
                  } else {
                     var15 = findCobwebHotbarSlot(var5);
                     if (var15 < 0) {
                        return false;
                     }

                     var16 = class_1268.field_5808;
                  }

                  class_3965 var9 = findSupportHit(var5, var1, var2, var0.field_1761.method_2904());
                  if (var9 == null) {
                     return false;
                  } else {
                     int var17 = var5.method_31548().field_7545;
                     boolean var18 = var15 >= 0 && var15 != var17;
                     if (var18) {
                        var5.method_31548().field_7545 = var15;
                        ((KoparkaClientAccess)var0.field_1761).p20n4k$syncSelectedSlot();
                     }

                     FluidTakenAlertLogic.markPendingFluid(var1, var2);
                     class_1269 var19 = var0.field_1761.method_2896(var5, var16, var9);
                     if (var19.method_23666()) {
                        var5.method_6104(var16);
                     }

                     if (var18) {
                        pendingRestoreSlot = var17;
                     }

                     if (var19.method_23665()) {
                        RECENTLY_HANDLED.put(var2.method_10062(), var3 + 500L);
                        return true;
                     } else {
                        return false;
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

   private static int findCobwebHotbarSlot(class_746 var0) {
      for(int var1 = 0; var1 < 9; ++var1) {
         if (var0.method_31548().method_5438(var1).method_31574(class_1802.field_8786)) {
            return var1;
         }
      }

      return -1;
   }

   private static class_3965 findSupportHit(class_746 var0, class_638 var1, class_2338 var2, float var3) {
      class_243 var4 = var0.method_33571();
      double var5 = (double)var3 * (double)var3;
      class_3965 var7 = null;
      double var8 = Double.NEGATIVE_INFINITY;

      for(class_2350 var13 : class_2350.values()) {
         class_2338 var14 = var2.method_10093(var13);
         class_2680 var15 = var1.method_8320(var14);
         if (!var15.method_26215() && var15.method_26227().method_15769() && !var15.method_45474() && !var15.method_26220(var1, var14).method_1110()) {
            class_2350 var16 = var13.method_10153();
            class_243 var17 = class_243.method_24953(var14).method_1031((double)var16.method_10148() * (double)0.5F, (double)var16.method_10164() * (double)0.5F, (double)var16.method_10165() * (double)0.5F);
            double var18 = var4.method_1025(var17);
            if (!(var18 > var5)) {
               double var20 = -var18;
               class_243 var22 = var4.method_1020(var17);
               if (var22.method_1026(class_243.method_24954(var16.method_10163())) > (double)0.0F) {
                  var20 += (double)1000.0F;
               }

               if (!isInteractiveBlock(var15.method_26204())) {
                  var20 += (double)200.0F;
               }

               if (var13 == class_2350.field_11033) {
                  var20 += (double)50.0F;
               }

               if (var20 > var8) {
                  var8 = var20;
                  var7 = new class_3965(var17, var16, var14, false);
               }
            }
         }
      }

      return var7;
   }

   private static boolean isInteractiveBlock(class_2248 var0) {
      return var0 instanceof class_2343 || var0 instanceof class_2323 || var0 instanceof class_2533 || var0 instanceof class_2349 || var0 instanceof class_2401 || var0 instanceof class_2269;
   }

   private static void pruneExpired(long var0) {
      SELF_WATER_EXPIRATIONS.entrySet().removeIf((var2) -> (Long)var2.getValue() < var0);
      PENDING_TARGETS.entrySet().removeIf((var2) -> (Long)var2.getValue() < var0);
      RECENTLY_HANDLED.entrySet().removeIf((var2) -> (Long)var2.getValue() < var0);
   }

   private static void reset() {
      SELF_WATER_EXPIRATIONS.clear();
      KNOWN_SELF_WATER_SOURCES.clear();
      PENDING_TARGETS.clear();
      RECENTLY_HANDLED.clear();
      lastSelfWaterUseMs = 0L;
      lastSelfWaterTarget = null;
      pendingRestoreSlot = -1;
   }
}
