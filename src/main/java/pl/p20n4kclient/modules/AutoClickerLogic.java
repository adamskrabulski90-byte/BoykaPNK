package pl.p20n4kclient.modules;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.InputUtil.Type;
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
      net.minecraft.client.MinecraftClient var0 = net.minecraft.client.MinecraftClient.getInstance();
      endSession(var0);
   }

   public static boolean isHoldMode() {
      return P20n4kClientState.AUTO_CLICKER_TRIGGER.getValue() == AutoClickerLogic.AutoClickTriggerMode.HOLD;
   }

   public static boolean isTriggeredNow(net.minecraft.client.MinecraftClient var0) {
      if (P20n4kClientState.AUTO_CLICKER.isEnabled() && var0 != null && var0.player != null && var0.world != null) {
         if (var0.currentScreen != null) {
            return false;
         } else {
            net.minecraft.client.network.ClientPlayerEntity var1 = var0.player;
            if (!var1.isDead() && !var1.isSpectator()) {
               return !isHoldMode() ? true : isBindingDown(var0, P20n4kClientState.AUTO_CLICKER.getKeyBinding());
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   public static void onClientTick(net.minecraft.client.MinecraftClient var0) {
      if (!isTriggeredNow(var0)) {
         if (wasActive) {
            endSession(var0);
         }

      } else {
         beginOrMaintainSession(var0, System.nanoTime());
      }
   }

   public static int pollClicksForFrame(net.minecraft.client.MinecraftClient var0) {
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

   private static void beginOrMaintainSession(net.minecraft.client.MinecraftClient var0, long var1) {
      if (!wasActive) {
         wasActive = true;
         previousSlot = var0.player.getInventory().selectedSlot;
         switchedSlot = false;
         nextClickAtNanos = var1;
      }

      ensureTargetSlot(var0);
   }

   private static void endSession(net.minecraft.client.MinecraftClient var0) {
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

   private static void ensureTargetSlot(net.minecraft.client.MinecraftClient var0) {
      if (var0 != null && var0.player != null) {
         int var1 = resolveTargetSlot(var0);
         if (var1 >= 0 && var1 < 9) {
            if (var0.player.getInventory().selectedSlot != var1) {
               var0.player.getInventory().selectedSlot = var1;
               switchedSlot = true;
               net.minecraft.client.network.ClientPlayerInteractionManager var3 = var0.interactionManager;
               if (var3 instanceof KoparkaClientAccess) {
                  KoparkaClientAccess var2 = (KoparkaClientAccess)var3;
                  var2.p20n4k$syncSelectedSlot();
               }
            }

         }
      }
   }

   private static void restorePreviousSlot(net.minecraft.client.MinecraftClient var0) {
      if (switchedSlot && P20n4kClientState.AUTO_CLICKER_RESTORE_SLOT.getValue()) {
         if (var0 != null && var0.player != null && previousSlot >= 0 && previousSlot < 9) {
            if (var0.player.getInventory().selectedSlot != previousSlot) {
               var0.player.getInventory().selectedSlot = previousSlot;
               net.minecraft.client.network.ClientPlayerInteractionManager var2 = var0.interactionManager;
               if (var2 instanceof KoparkaClientAccess) {
                  KoparkaClientAccess var1 = (KoparkaClientAccess)var2;
                  var1.p20n4k$syncSelectedSlot();
               }
            }

         }
      }
   }

   public static int resolveTargetSlot(net.minecraft.client.MinecraftClient var0) {
      AutoClickSlot var1 = P20n4kClientState.AUTO_CLICKER_SLOT.getValue();
      if (var1 == AutoClickerLogic.AutoClickSlot.CURRENT) {
         return -1;
      } else {
         return var1 != AutoClickerLogic.AutoClickSlot.AUTO ? var1.getSlotIndex() : findHotbarSlotForBinding(var0, P20n4kClientState.AUTO_CLICKER.getKeyBinding());
      }
   }

   public static int findHotbarSlotForBinding(net.minecraft.client.MinecraftClient var0, net.minecraft.client.option.KeyBinding var1) {
      if (var1 != null && !var1.isUnbound()) {
         net.minecraft.client.util.InputUtil.Key var2 = ((KeyBindingAccessor)var1).p20n4k$getBoundKey();
         if (var2 != null && var2 != net.minecraft.client.util.InputUtil.UNKNOWN_KEY) {
            if (var2.getCategory() == net.minecraft.client.util.InputUtil.Type.KEYSYM) {
               int var3 = var2.getCode();
               if (var3 >= 49 && var3 <= 57) {
                  return var3 - 49;
               }

               if (var3 >= 321 && var3 <= 329) {
                  return var3 - 321;
               }
            }

            if (var0 != null && var0.options != null && var0.options.hotbarKeys != null) {
               for(int var5 = 0; var5 < Math.min(9, var0.options.hotbarKeys.length); ++var5) {
                  net.minecraft.client.util.InputUtil.Key var4 = ((KeyBindingAccessor)var0.options.hotbarKeys[var5]).p20n4k$getBoundKey();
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

   public static boolean isBindingDown(net.minecraft.client.MinecraftClient var0, net.minecraft.client.option.KeyBinding var1) {
      if (var0 != null && var0.getWindow() != null && var1 != null && !var1.isUnbound()) {
         net.minecraft.client.util.InputUtil.Key var2 = ((KeyBindingAccessor)var1).p20n4k$getBoundKey();
         if (var2 != null && var2 != net.minecraft.client.util.InputUtil.UNKNOWN_KEY) {
            long var3 = var0.getWindow().getHandle();
            if (var2.getCategory() == net.minecraft.client.util.InputUtil.Type.KEYSYM) {
               return net.minecraft.client.util.InputUtil.isKeyPressed(var3, var2.getCode());
            } else if (var2.getCategory() == net.minecraft.client.util.InputUtil.Type.MOUSE) {
               return GLFW.glfwGetMouseButton(var3, var2.getCode()) == 1;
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
