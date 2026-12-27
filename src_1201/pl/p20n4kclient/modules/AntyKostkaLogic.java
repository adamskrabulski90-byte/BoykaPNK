package pl.p20n4kclient.modules;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.class_124;
import net.minecraft.class_1713;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_746;
import net.minecraft.class_7923;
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

   public static synchronized void saveCurrentLayout(class_310 var0) {
      if (var0 != null && var0.field_1724 != null) {
         SAVED_LAYOUT.clear();
         class_746 var1 = var0.field_1724;

         for(int var2 = 0; var2 < 36; ++var2) {
            class_1799 var3 = var1.method_31548().method_5438(var2);
            if (!var3.method_7960()) {
               SAVED_LAYOUT.put(var2, class_7923.field_41178.method_10221(var3.method_7909()).toString());
            }
         }

         class_1799 var4 = var1.method_6079();
         if (!var4.method_7960()) {
            SAVED_LAYOUT.put(40, class_7923.field_41178.method_10221(var4.method_7909()).toString());
         }

         P20n4kConfig.save();
         var1.method_7353(class_2561.method_43470("Anty-Kostka » ").method_27695(new class_124[]{class_124.field_1076, class_124.field_1067}).method_10852(class_2561.method_43470("Zapisano układ EQ (" + SAVED_LAYOUT.size() + " slotów)!").method_27692(class_124.field_1060)), true);
      }
   }

   public static synchronized void startSort(class_310 var0) {
      if (var0 != null && var0.field_1724 != null) {
         if (SAVED_LAYOUT.isEmpty()) {
            var0.field_1724.method_7353(class_2561.method_43470("Anty-Kostka » ").method_27695(new class_124[]{class_124.field_1076, class_124.field_1067}).method_10852(class_2561.method_43470("Brak zapisanego układu! Najpierw zapisz EQ.").method_27692(class_124.field_1061)), true);
         } else {
            PENDING_SWAPS.clear();
            tickDelayCounter = 0;
            class_1792[] var1 = new class_1792[41];

            for(int var2 = 0; var2 < 36; ++var2) {
               var1[var2] = var0.field_1724.method_31548().method_5438(var2).method_7909();
            }

            var1[40] = var0.field_1724.method_6079().method_7909();

            for(Map.Entry var3 : SAVED_LAYOUT.entrySet()) {
               int var4 = (Integer)var3.getKey();
               if (var4 >= 0 && var4 <= 40 && (var4 < 36 || var4 >= 40)) {
                  class_2960 var5 = class_2960.method_12829((String)var3.getValue());
                  if (var5 != null && class_7923.field_41178.method_10250(var5)) {
                     class_1792 var6 = (class_1792)class_7923.field_41178.method_10223(var5);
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
                           class_1792 var11 = var1[var4];
                           var1[var4] = var1[var7];
                           var1[var7] = var11;
                        }
                     }
                  }
               }
            }

            if (PENDING_SWAPS.isEmpty()) {
               var0.field_1724.method_7353(class_2561.method_43470("Anty-Kostka » ").method_27695(new class_124[]{class_124.field_1076, class_124.field_1067}).method_10852(class_2561.method_43470("EQ jest już ułożone!").method_27692(class_124.field_1075)), true);
            } else {
               var0.field_1724.method_7353(class_2561.method_43470("Anty-Kostka » ").method_27695(new class_124[]{class_124.field_1076, class_124.field_1067}).method_10852(class_2561.method_43470("Układanie EQ (" + PENDING_SWAPS.size() + " zamian)...").method_27692(class_124.field_1054)), true);
            }

         }
      }
   }

   public static synchronized void onClientTick(class_310 var0) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.ANTY_KOSTKA.isEnabled()) {
         if (var0 != null && var0.field_1724 != null && var0.field_1761 != null && !PENDING_SWAPS.isEmpty()) {
            if (var0.field_1755 == null) {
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

   private static void executeSwap(class_310 var0, int var1, int var2) {
      if (var0.field_1724 != null && var0.field_1761 != null) {
         int var3 = var0.field_1724.field_7498.field_7763;
         if (var2 == 40) {
            var0.field_1761.method_2906(var3, toContainerSlot(var1), 40, class_1713.field_7791, var0.field_1724);
         } else if (var1 == 40) {
            var0.field_1761.method_2906(var3, toContainerSlot(var2), 40, class_1713.field_7791, var0.field_1724);
         } else if (var2 >= 0 && var2 < 9) {
            var0.field_1761.method_2906(var3, toContainerSlot(var1), var2, class_1713.field_7791, var0.field_1724);
         } else if (var1 >= 0 && var1 < 9) {
            var0.field_1761.method_2906(var3, toContainerSlot(var2), var1, class_1713.field_7791, var0.field_1724);
         } else {
            int var4 = toContainerSlot(var1);
            int var5 = toContainerSlot(var2);
            var0.field_1761.method_2906(var3, var4, 0, class_1713.field_7790, var0.field_1724);
            var0.field_1761.method_2906(var3, var5, 0, class_1713.field_7790, var0.field_1724);
            var0.field_1761.method_2906(var3, var4, 0, class_1713.field_7790, var0.field_1724);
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
