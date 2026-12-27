package pl.p20n4kclient.modules;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.class_124;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1297;
import net.minecraft.class_1684;
import net.minecraft.class_1747;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_746;
import pl.p20n4kclient.KoparkaClientAccess;
import pl.p20n4kclient.P20n4kClientState;

public final class AntiDuelowkaLogic {
   private static final Map<Integer, Long> HANDLED_PEARLS = new HashMap();
   private static long lastNoticeMs = 0L;

   private AntiDuelowkaLogic() {
   }

   public static synchronized void clear() {
      HANDLED_PEARLS.clear();
      lastNoticeMs = 0L;
   }

   public static void onClientTick(class_310 var0) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.ANTI_DUELOWKA.isEnabled()) {
         if (var0 != null && var0.field_1687 != null && var0.field_1724 != null) {
            long var1 = System.currentTimeMillis();
            synchronized(AntiDuelowkaLogic.class) {
               Iterator var4 = HANDLED_PEARLS.entrySet().iterator();

               while(var4.hasNext()) {
                  if (var1 - (Long)((Map.Entry)var4.next()).getValue() > 4000L) {
                     var4.remove();
                  }
               }
            }

            class_746 var36 = var0.field_1724;
            class_243 var37 = var36.method_19538().method_1031((double)0.0F, (double)var36.method_17682() * (double)0.5F, (double)0.0F);
            class_2338 var5 = var36.method_24515();

            for(class_1297 var7 : var0.field_1687.method_18112()) {
               if (var7 instanceof class_1684) {
                  class_1684 var8 = (class_1684)var7;
                  if (var8.method_24921() != var36) {
                     double var9 = var8.method_5858(var36);
                     if (!(var9 > (double)144.0F)) {
                        class_243 var11 = var8.method_18798();
                        if (!(var11.method_1027() < 0.02)) {
                           class_243 var12 = var8.method_19538();
                           class_243 var13 = var37.method_1020(var12);
                           double var14 = var13.method_1026(var11);
                           if (!(var14 <= (double)0.0F)) {
                              double var16 = Math.min((double)8.0F, var14 / var11.method_1027());
                              class_243 var18 = var12.method_1019(var11.method_1021(var16));
                              double var19 = var18.method_1025(var37);
                              if (!(var19 > (double)2.25F)) {
                                 boolean var21;
                                 synchronized(AntiDuelowkaLogic.class) {
                                    var21 = HANDLED_PEARLS.containsKey(var8.method_5628());
                                 }

                                 if (P20n4kClientState.ANTI_DUELOWKA_BODY_BLOCK.getValue()) {
                                    class_243 var38 = new class_243(var12.field_1352 - var36.method_23317(), (double)0.0F, var12.field_1350 - var36.method_23321());
                                    if (var38.method_1027() > 0.01) {
                                       class_243 var23 = var38.method_1029();
                                       double var24 = (double)var5.method_10263() + (double)0.5F + var23.field_1352 * 0.18;
                                       double var26 = (double)var5.method_10260() + (double)0.5F + var23.field_1350 * 0.18;
                                       double var28 = Math.max(-0.08, Math.min(0.08, var24 - var36.method_23317()));
                                       double var30 = Math.max(-0.08, Math.min(0.08, var26 - var36.method_23321()));
                                       var36.method_18800(var36.method_18798().field_1352 * (double)0.5F + var28, var36.method_18798().field_1351, var36.method_18798().field_1350 * (double)0.5F + var30);
                                    }
                                 }

                                 if (!var21) {
                                    synchronized(AntiDuelowkaLogic.class) {
                                       HANDLED_PEARLS.put(var8.method_5628(), var1);
                                    }

                                    if (P20n4kClientState.ANTI_DUELOWKA_BLOCK.getValue()) {
                                       tryPlaceInterceptor(var0, var36, var5, var12);
                                    }

                                    if (P20n4kClientState.ANTI_DUELOWKA_NOTICE.getValue() && var1 - lastNoticeMs >= 1200L) {
                                       lastNoticeMs = var1;
                                       var36.method_7353(class_2561.method_43470("⛨ Anty-Duelówka: ").method_27695(new class_124[]{class_124.field_1076, class_124.field_1067}).method_10852(class_2561.method_43470("Zablokowano wrogą perłę!").method_27692(class_124.field_1068)), true);
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }

         }
      }
   }

   private static void tryPlaceInterceptor(class_310 var0, class_746 var1, class_2338 var2, class_243 var3) {
      if (var0.field_1687 != null && var0.field_1761 != null) {
         int var4 = findBlockingSlot(var1);
         if (var4 >= 0) {
            class_2350 var5 = class_2350.method_10147((float)(var3.field_1352 - ((double)var2.method_10263() + (double)0.5F)), 0.0F, (float)(var3.field_1350 - ((double)var2.method_10260() + (double)0.5F)));
            class_2338 var6 = var2.method_10093(var5);
            if (!var0.field_1687.method_8320(var6).method_45474()) {
               var6 = var2;
               if (!var0.field_1687.method_8320(var2).method_45474()) {
                  return;
               }
            }

            int var7 = var1.method_31548().field_7545;
            if (var4 != var7) {
               var1.method_31548().field_7545 = var4;
               ((KoparkaClientAccess)var0.field_1761).p20n4k$syncSelectedSlot();
            }

            class_2338 var8 = var6.method_10074();
            class_2350 var9 = class_2350.field_11036;
            if (var0.field_1687.method_8320(var8).method_26215()) {
               var8 = var2;
               var9 = var5;
            }

            class_3965 var10 = new class_3965(class_243.method_24953(var8), var9, var8, false);
            class_1269 var11 = var0.field_1761.method_2896(var1, class_1268.field_5808, var10);
            if (var11.method_23665()) {
               var1.method_6104(class_1268.field_5808);
            }

            if (var4 != var7) {
               var1.method_31548().field_7545 = var7;
               ((KoparkaClientAccess)var0.field_1761).p20n4k$syncSelectedSlot();
            }

         }
      }
   }

   private static int findBlockingSlot(class_746 var0) {
      int var1 = -1;
      int var2 = -1;

      for(int var3 = 0; var3 < 9; ++var3) {
         class_1799 var4 = var0.method_31548().method_5438(var3);
         if (!var4.method_7960()) {
            if (var4.method_31574(class_1802.field_8786)) {
               var1 = var3;
               break;
            }

            if (var2 < 0 && var4.method_7909() instanceof class_1747) {
               var2 = var3;
            }
         }
      }

      return var1 >= 0 ? var1 : var2;
   }
}
