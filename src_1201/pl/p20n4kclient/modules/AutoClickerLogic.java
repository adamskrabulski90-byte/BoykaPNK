package pl.p20n4kclient.modules;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_3675;
import net.minecraft.class_636;
import net.minecraft.class_746;
import net.minecraft.class_3675.class_307;
import org.lwjgl.glfw.GLFW;
import pl.p20n4kclient.KoparkaClientAccess;
import pl.p20n4kclient.P20n4kClientState;
import pl.p20n4kclient.mixin.KeyBindingAccessor;

public final class AutoClickerLogic {
   private static boolean wasActive;
   private static int previousSlot = -1;
   private static boolean switchedSlot;
   private static long nextClickAtNanos;

   private AutoClickerLogic() {
   }

   public static void reset() {
      class_310 var0 = class_310.method_1551();
      endSession(var0);
   }

   public static boolean isHoldMode() {
      return P20n4kClientState.AUTO_CLICKER_TRIGGER.getValue() == AutoClickerLogic.AutoClickTriggerMode.HOLD;
   }

   public static boolean isTriggeredNow(class_310 var0) {
      if (P20n4kClientState.AUTO_CLICKER.isEnabled() && var0 != null && var0.field_1724 != null && var0.field_1687 != null) {
         if (var0.field_1755 != null) {
            return false;
         } else {
            class_746 var1 = var0.field_1724;
            if (!var1.method_29504() && !var1.method_7325()) {
               return !isHoldMode() ? true : isBindingDown(var0, P20n4kClientState.AUTO_CLICKER.getKeyBinding());
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   public static void onClientTick(class_310 var0) {
      if (!isTriggeredNow(var0)) {
         if (wasActive) {
            endSession(var0);
         }

      } else {
         beginOrMaintainSession(var0, System.nanoTime());
      }
   }

   public static int pollClicksForFrame(class_310 var0) {
      if (!isTriggeredNow(var0)) {
         if (wasActive) {
            endSession(var0);
         }

         return 0;
      } else {
         long var1 = System.nanoTime();
         beginOrMaintainSession(var0, var1);
         if (var1 - nextClickAtNanos > 250000000L) {
            nextClickAtNanos = var1;
         }

         int var3 = P20n4kClientState.AUTO_CLICKER_ANTI_KICK.getValue() ? 1 : 3;

         int var4;
         for(var4 = 0; var1 >= nextClickAtNanos && var4 < var3; nextClickAtNanos += computeIntervalNanos()) {
            ++var4;
         }

         if (P20n4kClientState.AUTO_CLICKER_ANTI_KICK.getValue() && var1 >= nextClickAtNanos) {
            nextClickAtNanos = var1 + computeIntervalNanos();
         }

         return var4;
      }
   }

   private static void beginOrMaintainSession(class_310 var0, long var1) {
      if (!wasActive) {
         wasActive = true;
         previousSlot = var0.field_1724.method_31548().field_7545;
         switchedSlot = false;
         nextClickAtNanos = var1;
      }

      ensureTargetSlot(var0);
   }

   private static void endSession(class_310 var0) {
      restorePreviousSlot(var0);
      wasActive = false;
      previousSlot = -1;
      switchedSlot = false;
      nextClickAtNanos = 0L;
   }

   private static long computeIntervalNanos() {
      double var0 = Math.max((double)1.0F, (double)P20n4kClientState.AUTO_CLICKER_CPS.getValue());
      double var2 = Math.max((double)0.0F, (double)P20n4kClientState.AUTO_CLICKER_JITTER.getValue());
      double var4 = var0;
      if (var2 > 0.05) {
         double var6 = (ThreadLocalRandom.current().nextDouble() * (double)2.0F - (double)1.0F) * var2;
         var4 = Math.max((double)1.0F, Math.min((double)40.0F, var0 + var6));
      }

      if (P20n4kClientState.AUTO_CLICKER_ANTI_KICK.getValue()) {
         var4 = Math.min((double)24.0F, var4);
      }

      return Math.max(16500000L, Math.round((double)1.0E9F / var4));
   }

   private static void ensureTargetSlot(class_310 var0) {
      if (var0 != null && var0.field_1724 != null) {
         int var1 = resolveTargetSlot(var0);
         if (var1 >= 0 && var1 < 9) {
            if (var0.field_1724.method_31548().field_7545 != var1) {
               var0.field_1724.method_31548().field_7545 = var1;
               switchedSlot = true;
               class_636 var3 = var0.field_1761;
               if (var3 instanceof KoparkaClientAccess) {
                  KoparkaClientAccess var2 = (KoparkaClientAccess)var3;
                  var2.p20n4k$syncSelectedSlot();
               }
            }

         }
      }
   }

   private static void restorePreviousSlot(class_310 var0) {
      if (switchedSlot && P20n4kClientState.AUTO_CLICKER_RESTORE_SLOT.getValue()) {
         if (var0 != null && var0.field_1724 != null && previousSlot >= 0 && previousSlot < 9) {
            if (var0.field_1724.method_31548().field_7545 != previousSlot) {
               var0.field_1724.method_31548().field_7545 = previousSlot;
               class_636 var2 = var0.field_1761;
               if (var2 instanceof KoparkaClientAccess) {
                  KoparkaClientAccess var1 = (KoparkaClientAccess)var2;
                  var1.p20n4k$syncSelectedSlot();
               }
            }

         }
      }
   }

   public static int resolveTargetSlot(class_310 var0) {
      AutoClickSlot var1 = P20n4kClientState.AUTO_CLICKER_SLOT.getValue();
      if (var1 == AutoClickerLogic.AutoClickSlot.CURRENT) {
         return -1;
      } else {
         return var1 != AutoClickerLogic.AutoClickSlot.AUTO ? var1.getSlotIndex() : findHotbarSlotForBinding(var0, P20n4kClientState.AUTO_CLICKER.getKeyBinding());
      }
   }

   public static int findHotbarSlotForBinding(class_310 var0, class_304 var1) {
      if (var1 != null && !var1.method_1415()) {
         class_3675.class_306 var2 = ((KeyBindingAccessor)var1).p20n4k$getBoundKey();
         if (var2 != null && var2 != class_3675.field_16237) {
            if (var2.method_1442() == class_307.field_1668) {
               int var3 = var2.method_1444();
               if (var3 >= 49 && var3 <= 57) {
                  return var3 - 49;
               }

               if (var3 >= 321 && var3 <= 329) {
                  return var3 - 321;
               }
            }

            if (var0 != null && var0.field_1690 != null && var0.field_1690.field_1852 != null) {
               for(int var5 = 0; var5 < Math.min(9, var0.field_1690.field_1852.length); ++var5) {
                  class_3675.class_306 var4 = ((KeyBindingAccessor)var0.field_1690.field_1852[var5]).p20n4k$getBoundKey();
                  if (var2.equals(var4)) {
                     return var5;
                  }
               }
            }

            return -1;
         } else {
            return -1;
         }
      } else {
         return -1;
      }
   }

   public static boolean isBindingDown(class_310 var0, class_304 var1) {
      if (var0 != null && var0.method_22683() != null && var1 != null && !var1.method_1415()) {
         class_3675.class_306 var2 = ((KeyBindingAccessor)var1).p20n4k$getBoundKey();
         if (var2 != null && var2 != class_3675.field_16237) {
            long var3 = var0.method_22683().method_4490();
            if (var2.method_1442() == class_307.field_1668) {
               return class_3675.method_15987(var3, var2.method_1444());
            } else if (var2.method_1442() == class_307.field_1672) {
               return GLFW.glfwGetMouseButton(var3, var2.method_1444()) == 1;
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static enum AutoClickMouseButton {
      LEFT("Lewy (LPM)"),
      RIGHT("Prawy (PPM)"),
      BOTH("Oba (LPM + PPM)");

      private final String label;

      private AutoClickMouseButton(String var3) {
         this.label = var3;
      }

      public String getLabel() {
         return this.label;
      }

      // $FF: synthetic method
      private static AutoClickMouseButton[] $values() {
         return new AutoClickMouseButton[]{LEFT, RIGHT, BOTH};
      }
   }

   public static enum AutoClickSlot {
      AUTO("Auto (klawisz 1-9)", -2),
      CURRENT("Obecny slot", -1),
      SLOT_1("Slot 1", 0),
      SLOT_2("Slot 2", 1),
      SLOT_3("Slot 3", 2),
      SLOT_4("Slot 4", 3),
      SLOT_5("Slot 5", 4),
      SLOT_6("Slot 6", 5),
      SLOT_7("Slot 7", 6),
      SLOT_8("Slot 8", 7),
      SLOT_9("Slot 9", 8);

      private final String label;
      private final int slotIndex;

      private AutoClickSlot(String var3, int var4) {
         this.label = var3;
         this.slotIndex = var4;
      }

      public String getLabel() {
         return this.label;
      }

      public int getSlotIndex() {
         return this.slotIndex;
      }

      // $FF: synthetic method
      private static AutoClickSlot[] $values() {
         return new AutoClickSlot[]{AUTO, CURRENT, SLOT_1, SLOT_2, SLOT_3, SLOT_4, SLOT_5, SLOT_6, SLOT_7, SLOT_8, SLOT_9};
      }
   }

   public static enum AutoClickTriggerMode {
      HOLD("Trzymaj bind"),
      TOGGLE("Przełącz (ON/OFF)");

      private final String label;

      private AutoClickTriggerMode(String var3) {
         this.label = var3;
      }

      public String getLabel() {
         return this.label;
      }

      // $FF: synthetic method
      private static AutoClickTriggerMode[] $values() {
         return new AutoClickTriggerMode[]{HOLD, TOGGLE};
      }
   }
}
