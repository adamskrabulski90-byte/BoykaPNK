package pl.p20n4kclient.modules;

import net.minecraft.class_1713;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import net.minecraft.class_746;
import pl.p20n4kclient.P20n4kClientState;

public final class AutoTotemLogic {
   private static class_1792 savedOffhandItem = null;
   private static boolean totemSwappedByUs = false;
   private static long suppressEquipUntilMs = 0L;
   private static long lastSwapMs = 0L;

   private AutoTotemLogic() {
   }

   public static synchronized void reset() {
      savedOffhandItem = null;
      totemSwappedByUs = false;
      suppressEquipUntilMs = 0L;
      lastSwapMs = 0L;
   }

   public static synchronized void onSelfTotemPop(class_310 var0) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.AUTO_TOTEM.isEnabled()) {
         if (var0 != null && var0.field_1724 != null && var0.field_1761 != null) {
            if (totemSwappedByUs && P20n4kClientState.AUTO_TOTEM_RESTORE.getValue() && savedOffhandItem != null) {
               class_1792 var1 = savedOffhandItem;
               savedOffhandItem = null;
               totemSwappedByUs = false;
               suppressEquipUntilMs = System.currentTimeMillis() + 1800L;
               restoreItemToOffhand(var0, var1);
            } else {
               totemSwappedByUs = false;
            }

         }
      }
   }

   public static synchronized void onClientTick(class_310 var0) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.AUTO_TOTEM.isEnabled()) {
         if (var0 != null && var0.field_1724 != null && var0.field_1761 != null && var0.field_1687 != null) {
            if (var0.field_1755 == null) {
               long var1 = System.currentTimeMillis();
               if (var1 - lastSwapMs >= 120L) {
                  class_746 var3 = var0.field_1724;
                  float var4 = P20n4kClientState.AUTO_TOTEM_HEALTH.getValue();
                  float var5 = var3.method_6032() + (P20n4kClientState.AUTO_TOTEM_INCLUDE_ABSORPTION.getValue() ? var3.method_6067() : 0.0F);
                  class_1799 var6 = var3.method_6079();
                  if (var5 <= var4) {
                     if (var1 < suppressEquipUntilMs) {
                        return;
                     }

                     if (!var6.method_31574(class_1802.field_8288)) {
                        int var7 = findItemSlot(var3, class_1802.field_8288);
                        if (var7 >= 0) {
                           if (savedOffhandItem == null && !var6.method_7960()) {
                              savedOffhandItem = var6.method_7909();
                           }

                           swapInventorySlotWithOffhand(var0, var7);
                           totemSwappedByUs = true;
                           lastSwapMs = var1;
                        }
                     }
                  } else if (totemSwappedByUs && P20n4kClientState.AUTO_TOTEM_RESTORE.getValue() && var5 > var4 + 1.0F) {
                     class_1792 var8 = savedOffhandItem;
                     savedOffhandItem = null;
                     totemSwappedByUs = false;
                     if (var8 != null && !var6.method_31574(var8)) {
                        restoreItemToOffhand(var0, var8);
                        lastSwapMs = var1;
                     }
                  }

               }
            }
         }
      }
   }

   private static void restoreItemToOffhand(class_310 var0, class_1792 var1) {
      class_746 var2 = var0.field_1724;
      if (var2 != null && var1 != null) {
         if (!var2.method_6079().method_31574(var1)) {
            int var3 = findItemSlot(var2, var1);
            if (var3 >= 0) {
               swapInventorySlotWithOffhand(var0, var3);
            }

         }
      }
   }

   private static int findItemSlot(class_746 var0, class_1792 var1) {
      for(int var2 = 0; var2 < 36; ++var2) {
         class_1799 var3 = var0.method_31548().method_5438(var2);
         if (!var3.method_7960() && var3.method_31574(var1)) {
            return var2;
         }
      }

      return -1;
   }

   private static void swapInventorySlotWithOffhand(class_310 var0, int var1) {
      if (var0.field_1724 != null && var0.field_1761 != null) {
         int var2 = var1 < 9 ? 36 + var1 : var1;
         int var3 = var0.field_1724.field_7498.field_7763;
         var0.field_1761.method_2906(var3, var2, 40, class_1713.field_7791, var0.field_1724);
      }
   }
}
