package pl.p20n4kclient.modules;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Formatting;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.registry.Registries;
import pl.p20n4kclient.P20n4kClientState;
import pl.p20n4kclient.P20n4kConfig;

public final class AntyKostkaLogic {
   private static final Map<Integer, String> SAVED_LAYOUT = new LinkedHashMap();
   private static final List<SwapOp> PENDING_SWAPS = new ArrayList();
   private static int tickDelayCounter = 0;

   private AntyKostkaLogic() {
   }

   public static synchronized void reset() {
      PENDING_SWAPS.clear();
      tickDelayCounter = 0;
   }

   public static synchronized Map<Integer, String> getSavedLayout() {
      return new LinkedHashMap(SAVED_LAYOUT);
   }

   public static synchronized void setSavedLayout(Map<Integer, String> var0) {
      SAVED_LAYOUT.clear();
      if (var0 != null) {
         SAVED_LAYOUT.putAll(var0);
      }

   }

   public static synchronized void saveCurrentLayout(net.minecraft.client.MinecraftClient var0) {
      if (var0 != null && var0.player != null) {
         SAVED_LAYOUT.clear();
         net.minecraft.client.network.ClientPlayerEntity var1 = var0.player;

         for(int var2 = 0; var2 < 36; ++var2) {
            net.minecraft.item.ItemStack var3 = var1.getInventory().getStack(var2);
            if (!var3.isEmpty()) {
               SAVED_LAYOUT.put(var2, net.minecraft.registry.Registries.ITEM.getId(var3.getItem()).toString());
            }
         }

         net.minecraft.item.ItemStack var4 = var1.getOffHandStack();
         if (!var4.isEmpty()) {
            SAVED_LAYOUT.put(40, net.minecraft.registry.Registries.ITEM.getId(var4.getItem()).toString());
         }

         P20n4kConfig.save();
         var1.sendMessage(net.minecraft.text.Text.literal("Anty-Kostka » ").formatted(new net.minecraft.util.Formatting[]{net.minecraft.util.Formatting.LIGHT_PURPLE, net.minecraft.util.Formatting.BOLD}).append(net.minecraft.text.Text.literal("Zapisano układ EQ (" + SAVED_LAYOUT.size() + " slotów)!").formatted(net.minecraft.util.Formatting.GREEN)), true);
      }
   }

   public static synchronized void startSort(net.minecraft.client.MinecraftClient var0) {
      if (var0 != null && var0.player != null) {
         if (SAVED_LAYOUT.isEmpty()) {
            var0.player.sendMessage(net.minecraft.text.Text.literal("Anty-Kostka » ").formatted(new net.minecraft.util.Formatting[]{net.minecraft.util.Formatting.LIGHT_PURPLE, net.minecraft.util.Formatting.BOLD}).append(net.minecraft.text.Text.literal("Brak zapisanego układu! Najpierw zapisz EQ.").formatted(net.minecraft.util.Formatting.RED)), true);
         } else {
            PENDING_SWAPS.clear();
            tickDelayCounter = 0;
            net.minecraft.item.Item[] var1 = new net.minecraft.item.Item[41];

            for(int var2 = 0; var2 < 36; ++var2) {
               var1[var2] = var0.player.getInventory().getStack(var2).getItem();
            }

            var1[40] = var0.player.getOffHandStack().getItem();

            for(Map.Entry var3 : SAVED_LAYOUT.entrySet()) {
               int var4 = (Integer)var3.getKey();
               if (var4 >= 0 && var4 <= 40 && (var4 < 36 || var4 >= 40)) {
                  net.minecraft.util.Identifier var5 = net.minecraft.util.Identifier.tryParse((String)var3.getValue());
                  if (var5 != null && net.minecraft.registry.Registries.ITEM.containsId(var5)) {
                     net.minecraft.item.Item var6 = net.minecraft.registry.Registries.ITEM.get(var5);
                     if (var1[var4] != var6) {
                        int var7 = -1;

                        for(int var8 = 0; var8 <= 40; ++var8) {
                           if ((var8 < 36 || var8 >= 40) && var8 != var4 && var1[var8] == var6) {
                              String var9 = (String)SAVED_LAYOUT.get(var8);
                              if (var9 == null || !var9.equals(var3.getValue())) {
                                 var7 = var8;
                                 break;
                              }
                           }
                        }

                        if (var7 >= 0) {
                           PENDING_SWAPS.add(new SwapOp(var7, var4));
                           net.minecraft.item.Item var11 = var1[var4];
                           var1[var4] = var1[var7];
                           var1[var7] = var11;
                        }
                     }
                  }
               }
            }

            if (PENDING_SWAPS.isEmpty()) {
               var0.player.sendMessage(net.minecraft.text.Text.literal("Anty-Kostka » ").formatted(new net.minecraft.util.Formatting[]{net.minecraft.util.Formatting.LIGHT_PURPLE, net.minecraft.util.Formatting.BOLD}).append(net.minecraft.text.Text.literal("EQ jest już ułożone!").formatted(net.minecraft.util.Formatting.AQUA)), true);
            } else {
               var0.player.sendMessage(net.minecraft.text.Text.literal("Anty-Kostka » ").formatted(new net.minecraft.util.Formatting[]{net.minecraft.util.Formatting.LIGHT_PURPLE, net.minecraft.util.Formatting.BOLD}).append(net.minecraft.text.Text.literal("Układanie EQ (" + PENDING_SWAPS.size() + " zamian)...").formatted(net.minecraft.util.Formatting.YELLOW)), true);
            }

         }
      }
   }

   public static synchronized void onClientTick(net.minecraft.client.MinecraftClient var0) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.ANTY_KOSTKA.isEnabled()) {
         if (var0 != null && var0.player != null && var0.interactionManager != null && !PENDING_SWAPS.isEmpty()) {
            if (var0.currentScreen == null) {
               int var1 = Math.max(0, Math.round(P20n4kClientState.ANTY_KOSTKA_DELAY.getValue()));
               if (tickDelayCounter > 0) {
                  --tickDelayCounter;
               } else {
                  int var2 = var1 == 0 ? 4 : 1;

                  for(int var3 = 0; var3 < var2 && !PENDING_SWAPS.isEmpty(); ++var3) {
                     SwapOp var4 = (SwapOp)PENDING_SWAPS.remove(0);
                     executeSwap(var0, var4.fromSlot, var4.toSlot);
                  }

                  tickDelayCounter = var1;
               }
            }
         }
      }
   }

   private static void executeSwap(net.minecraft.client.MinecraftClient var0, int var1, int var2) {
      if (var0.player != null && var0.interactionManager != null) {
         int var3 = var0.player.playerScreenHandler.syncId;
         if (var2 == 40) {
            var0.interactionManager.clickSlot(var3, toContainerSlot(var1), 40, net.minecraft.screen.slot.SlotActionType.SWAP, var0.player);
         } else if (var1 == 40) {
            var0.interactionManager.clickSlot(var3, toContainerSlot(var2), 40, net.minecraft.screen.slot.SlotActionType.SWAP, var0.player);
         } else if (var2 >= 0 && var2 < 9) {
            var0.interactionManager.clickSlot(var3, toContainerSlot(var1), var2, net.minecraft.screen.slot.SlotActionType.SWAP, var0.player);
         } else if (var1 >= 0 && var1 < 9) {
            var0.interactionManager.clickSlot(var3, toContainerSlot(var2), var1, net.minecraft.screen.slot.SlotActionType.SWAP, var0.player);
         } else {
            int var4 = toContainerSlot(var1);
            int var5 = toContainerSlot(var2);
            var0.interactionManager.clickSlot(var3, var4, 0, net.minecraft.screen.slot.SlotActionType.PICKUP, var0.player);
            var0.interactionManager.clickSlot(var3, var5, 0, net.minecraft.screen.slot.SlotActionType.PICKUP, var0.player);
            var0.interactionManager.clickSlot(var3, var4, 0, net.minecraft.screen.slot.SlotActionType.PICKUP, var0.player);
         }
      }
   }

   private static int toContainerSlot(int var0) {
      if (var0 == 40) {
         return 45;
      } else {
         return var0 < 9 ? 36 + var0 : var0;
      }
   }

   private static record SwapOp(int fromSlot, int toSlot) {
   }
}
