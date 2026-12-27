package pl.p20n4kclient.modules;

import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import pl.p20n4kclient.P20n4kClientState;

public final class AutoTotemLogic {
   private static net.minecraft.item.Item savedOffhandItem = null;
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

   public static synchronized void onSelfTotemPop(net.minecraft.client.MinecraftClient var0) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.AUTO_TOTEM.isEnabled()) {
         if (var0 != null && var0.player != null && var0.interactionManager != null) {
            if (totemSwappedByUs && P20n4kClientState.AUTO_TOTEM_RESTORE.getValue() && savedOffhandItem != null) {
               net.minecraft.item.Item var1 = savedOffhandItem;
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

   public static synchronized void onClientTick(net.minecraft.client.MinecraftClient var0) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.AUTO_TOTEM.isEnabled()) {
         if (var0 != null && var0.player != null && var0.interactionManager != null && var0.world != null) {
            if (var0.currentScreen == null) {
               long var1 = System.currentTimeMillis();
               if (var1 - lastSwapMs >= 120L) {
                  net.minecraft.client.network.ClientPlayerEntity var3 = var0.player;
                  float var4 = P20n4kClientState.AUTO_TOTEM_HEALTH.getValue();
                  float var5 = var3.getHealth() + (P20n4kClientState.AUTO_TOTEM_INCLUDE_ABSORPTION.getValue() ? var3.getAbsorptionAmount() : 0.0F);
                  net.minecraft.item.ItemStack var6 = var3.getOffHandStack();
                  if (var5 <= var4) {
                     if (var1 < suppressEquipUntilMs) {
                        return;
                     }

                     if (!var6.isOf(net.minecraft.item.Items.TOTEM_OF_UNDYING)) {
                        int var7 = findItemSlot(var3, net.minecraft.item.Items.TOTEM_OF_UNDYING);
                        if (var7 >= 0) {
                           if (savedOffhandItem == null && !var6.isEmpty()) {
                              savedOffhandItem = var6.getItem();
                           }

                           swapInventorySlotWithOffhand(var0, var7);
                           totemSwappedByUs = true;
                           lastSwapMs = var1;
                        }
                     }
                  } else if (totemSwappedByUs && P20n4kClientState.AUTO_TOTEM_RESTORE.getValue() && var5 > var4 + 1.0F) {
                     net.minecraft.item.Item var8 = savedOffhandItem;
                     savedOffhandItem = null;
                     totemSwappedByUs = false;
                     if (var8 != null && !var6.isOf(var8)) {
                        restoreItemToOffhand(var0, var8);
                        lastSwapMs = var1;
                     }
                  }

               }
            }
         }
      }
   }

   private static void restoreItemToOffhand(net.minecraft.client.MinecraftClient var0, net.minecraft.item.Item var1) {
      net.minecraft.client.network.ClientPlayerEntity var2 = var0.player;
      if (var2 != null && var1 != null) {
         if (!var2.getOffHandStack().isOf(var1)) {
            int var3 = findItemSlot(var2, var1);
            if (var3 >= 0) {
               swapInventorySlotWithOffhand(var0, var3);
            }

         }
      }
   }

   private static int findItemSlot(net.minecraft.client.network.ClientPlayerEntity var0, net.minecraft.item.Item var1) {
      for(int var2 = 0; var2 < 36; ++var2) {
         net.minecraft.item.ItemStack var3 = var0.getInventory().getStack(var2);
         if (!var3.isEmpty() && var3.isOf(var1)) {
            return var2;
         }
      }

      return -1;
   }

   private static void swapInventorySlotWithOffhand(net.minecraft.client.MinecraftClient var0, int var1) {
      if (var0.player != null && var0.interactionManager != null) {
         int var2 = var1 < 9 ? 36 + var1 : var1;
         int var3 = var0.player.playerScreenHandler.syncId;
         var0.interactionManager.clickSlot(var3, var2, 40, net.minecraft.screen.slot.SlotActionType.SWAP, var0.player);
      }
   }
}
