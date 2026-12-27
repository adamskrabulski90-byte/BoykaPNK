package pl.p20n4kclient.modules;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1530;
import net.minecraft.class_1802;
import net.minecraft.class_2248;
import net.minecraft.class_2269;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_2343;
import net.minecraft.class_2349;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2401;
import net.minecraft.class_243;
import net.minecraft.class_2533;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_3965;
import net.minecraft.class_636;
import net.minecraft.class_638;
import net.minecraft.class_742;
import net.minecraft.class_746;
import net.minecraft.class_2350.class_2353;
import pl.p20n4kclient.KoparkaClientAccess;
import pl.p20n4kclient.P20n4kClientState;

public final class AutoPaintLogic {
   private static final long SERVER_SYNC_COOLDOWN_MS = 250L;
   private static final Map<String, Long> RECENTLY_SENT = new HashMap();
   private static int tickCooldown;
   private static int rotationIndex;
   private static int pendingRestoreSlot = -1;

   private AutoPaintLogic() {
   }

   public static void reset() {
      tickCooldown = 0;
      rotationIndex = 0;
      pendingRestoreSlot = -1;
      RECENTLY_SENT.clear();
   }

   public static void onClientTick(class_310 var0) {
      if (var0 != null && var0.field_1724 != null && var0.field_1687 != null && var0.field_1761 != null) {
         class_746 var1 = var0.field_1724;
         if (!P20n4kClientState.AUTO_PAINT.isEnabled()) {
            tickCooldown = 0;
            flushPendingRestore(var0, var1);
         } else if (var0.field_1755 != null) {
            flushPendingRestore(var0, var1);
         } else if (!var1.method_7325() && !var1.method_29504() && !var1.method_6115()) {
            if (tickCooldown > 0) {
               --tickCooldown;
               flushPendingRestore(var0, var1);
            } else {
               int var2 = -1;
               class_1268 var3;
               if (var1.method_6079().method_31574(class_1802.field_8892)) {
                  var3 = class_1268.field_5810;
               } else if (var1.method_6047().method_31574(class_1802.field_8892)) {
                  var3 = class_1268.field_5808;
               } else {
                  if (!P20n4kClientState.AUTO_PAINT_SWAP.getValue()) {
                     return;
                  }

                  var2 = findPaintingHotbarSlot(var1);
                  if (var2 < 0) {
                     return;
                  }

                  var3 = class_1268.field_5808;
               }

               double var4 = (double)P20n4kClientState.AUTO_PAINT_RANGE.getValue();
               class_742 var6 = findClosestOpponent(var0.field_1687, var1, var4);
               if (var6 != null) {
                  long var7 = System.currentTimeMillis();
                  RECENTLY_SENT.entrySet().removeIf((var2x) -> (Long)var2x.getValue() < var7);
                  float var9 = var0.field_1761.method_2904();
                  List var10 = collectCandidates(var0.field_1687, var1, var6, var9, var7);
                  if (!var10.isEmpty()) {
                     PaintCandidate var11 = (PaintCandidate)var10.get(Math.floorMod(rotationIndex, var10.size()));
                     ++rotationIndex;
                     int var12 = pendingRestoreSlot >= 0 ? pendingRestoreSlot : var1.method_31548().field_7545;
                     boolean var13 = var2 >= 0 && var2 != var1.method_31548().field_7545;
                     if (var13) {
                        var1.method_31548().field_7545 = var2;
                        ((KoparkaClientAccess)var0.field_1761).p20n4k$syncSelectedSlot();
                     }

                     if (P20n4kClientState.AUTO_PAINT_ROTATE.getValue()) {
                        applyLocalLook(var1, var11.hit.method_17784());
                     }

                     class_1269 var14 = var0.field_1761.method_2896(var1, var3, var11.hit);
                     if (var14.method_23666()) {
                        var1.method_6104(var3);
                     }

                     if (var13 && P20n4kClientState.AUTO_PAINT_RESTORE_SLOT.getValue()) {
                        pendingRestoreSlot = var12;
                     } else if (!P20n4kClientState.AUTO_PAINT_RESTORE_SLOT.getValue()) {
                        pendingRestoreSlot = -1;
                     }

                     if (var14.method_23665()) {
                        RECENTLY_SENT.put(var11.key, var7 + 250L);
                        int var15 = Math.round(P20n4kClientState.AUTO_PAINT_DELAY.getValue());
                        tickCooldown = Math.max(1, var15);
                     }

                  }
               }
            }
         } else {
            flushPendingRestore(var0, var1);
         }
      } else {
         pendingRestoreSlot = -1;
      }
   }

   private static void flushPendingRestore(class_310 var0, class_746 var1) {
      if (pendingRestoreSlot >= 0 && pendingRestoreSlot < 9) {
         if (var1.method_31548().field_7545 != pendingRestoreSlot) {
            var1.method_31548().field_7545 = pendingRestoreSlot;
            class_636 var3 = var0.field_1761;
            if (var3 instanceof KoparkaClientAccess) {
               KoparkaClientAccess var2 = (KoparkaClientAccess)var3;
               var2.p20n4k$syncSelectedSlot();
            }
         }

         pendingRestoreSlot = -1;
      } else {
         pendingRestoreSlot = -1;
      }
   }

   private static void applyLocalLook(class_746 var0, class_243 var1) {
      class_243 var2 = var0.method_33571();
      double var3 = var1.field_1352 - var2.field_1352;
      double var5 = var1.field_1351 - var2.field_1351;
      double var7 = var1.field_1350 - var2.field_1350;
      double var9 = Math.sqrt(var3 * var3 + var7 * var7);
      float var11 = (float)(class_3532.method_15349(var7, var3) * (double)(180F / (float)Math.PI)) - 90.0F;
      float var12 = (float)(-(class_3532.method_15349(var5, var9) * (double)(180F / (float)Math.PI)));
      var0.method_36456(var11);
      var0.method_36457(class_3532.method_15363(var12, -90.0F, 90.0F));
   }

   private static class_742 findClosestOpponent(class_638 var0, class_746 var1, double var2) {
      double var4 = var2 * var2;
      class_243 var6 = var1.method_33571();
      class_742 var7 = null;
      double var8 = var4;

      for(class_742 var11 : var0.method_18456()) {
         if (var11 != var1 && !var11.method_31481() && !var11.method_29504() && !var11.method_7325() && !FriendManager.shouldProtect(var11)) {
            double var12 = var11.method_19538().method_1025(var6);
            if (var12 <= var8) {
               var8 = var12;
               var7 = var11;
            }
         }
      }

      return var7;
   }

   private static List<PaintCandidate> collectCandidates(class_638 var0, class_746 var1, class_742 var2, float var3, long var4) {
      ArrayList var6 = new ArrayList();
      class_2338 var7 = var2.method_24515();
      class_2338 var8 = var7.method_10084();
      AutoPaintTargetMode var9 = P20n4kClientState.AUTO_PAINT_MODE.getValue();
      if (var9 == AutoPaintLogic.AutoPaintTargetMode.TOP || var9 == AutoPaintLogic.AutoPaintTargetMode.BOTH) {
         addCellCandidates(var0, var1, var8, var3, var4, var6);
      }

      if (var9 == AutoPaintLogic.AutoPaintTargetMode.BOTTOM || var9 == AutoPaintLogic.AutoPaintTargetMode.BOTH) {
         addCellCandidates(var0, var1, var7, var3, var4, var6);
      }

      return var6;
   }

   private static void addCellCandidates(class_638 var0, class_746 var1, class_2338 var2, float var3, long var4, List<PaintCandidate> var6) {
      if (!P20n4kClientState.AUTO_PAINT_NO_SELF.getValue() || !var1.method_5829().method_1011(1.0E-7).method_994(new class_238(var2))) {
         class_2680 var7 = var0.method_8320(var2);
         if (var7.method_26220(var0, var2).method_1110()) {
            if (!hasDecorationInCell(var0, var2)) {
               class_243 var8 = var1.method_33571();
               double var9 = (double)var3 * (double)var3;
               boolean var11 = P20n4kClientState.AUTO_PAINT_SPAM.getValue();

               for(class_2350 var13 : class_2353.field_11062) {
                  class_2338 var14 = var2.method_10093(var13);
                  class_2680 var15 = var0.method_8320(var14);
                  if (var15.method_51367() && (var1.method_21823() || !isInteractiveBlock(var15.method_26204()))) {
                     class_2350 var16 = var13.method_10153();
                     class_243 var17 = class_243.method_24953(var14).method_1031((double)var16.method_10148() * (double)0.5F, (double)0.0F, (double)var16.method_10165() * (double)0.5F);
                     if (!(var8.method_1020(var17).method_1026(class_243.method_24954(var16.method_10163())) <= (double)0.0F) && !(var8.method_1025(var17) > var9)) {
                        long var10000 = var2.method_10063();
                        String var18 = var10000 + ":" + var16.method_10146();
                        Long var19 = (Long)RECENTLY_SENT.get(var18);
                        if (var19 == null || var19 < var4) {
                           var6.add(new PaintCandidate(var18, new class_3965(var17, var16, var14, false)));
                           if (!var11) {
                              break;
                           }
                        }
                     }
                  }
               }

            }
         }
      }
   }

   private static boolean hasDecorationInCell(class_638 var0, class_2338 var1) {
      class_238 var2 = (new class_238(var1)).method_1011(0.05);
      List var3 = var0.method_8390(class_1530.class, var2, (var0x) -> !var0x.method_31481());
      return !var3.isEmpty();
   }

   private static boolean isInteractiveBlock(class_2248 var0) {
      return var0 instanceof class_2343 || var0 instanceof class_2323 || var0 instanceof class_2533 || var0 instanceof class_2349 || var0 instanceof class_2401 || var0 instanceof class_2269;
   }

   private static int findPaintingHotbarSlot(class_746 var0) {
      for(int var1 = 0; var1 < 9; ++var1) {
         if (var0.method_31548().method_5438(var1).method_31574(class_1802.field_8892)) {
            return var1;
         }
      }

      return -1;
   }

   public static enum AutoPaintTargetMode {
      BOTH("Dół + Góra"),
      BOTTOM("Tylko dół"),
      TOP("Tylko góra");

      private final String label;

      private AutoPaintTargetMode(String var3) {
         this.label = var3;
      }

      public String getLabel() {
         return this.label;
      }

      // $FF: synthetic method
      private static AutoPaintTargetMode[] $values() {
         return new AutoPaintTargetMode[]{BOTH, BOTTOM, TOP};
      }
   }

   private static record PaintCandidate(String key, class_3965 hit) {
   }
}
