package pl.p20n4kclient.modules;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.class_124;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_287;
import net.minecraft.class_310;
import org.joml.Matrix4f;
import pl.p20n4kclient.P20n4kClientState;

public final class ArmorDuraLogic {
   private static final class_1304[] ARMOR_SLOTS;
   private static final Map<String, Integer> TRIGGERED_LEVEL;
   private static long lastVoiceMs;

   private ArmorDuraLogic() {
   }

   public static synchronized void clear() {
      TRIGGERED_LEVEL.clear();
      lastVoiceMs = 0L;
   }

   public static void onClientTick(class_310 var0) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.ARMOR_DURA_ALERT.isEnabled()) {
         if (var0 != null && var0.field_1687 != null && var0.field_1724 != null) {
            int var1 = Math.round(P20n4kClientState.ARMOR_DURA_WARN.getValue());
            int var2 = Math.min(var1, Math.round(P20n4kClientState.ARMOR_DURA_CRIT.getValue()));
            double var3 = Math.pow((double)P20n4kClientState.ARMOR_DURA_RANGE.getValue(), (double)2.0F);
            boolean var5 = P20n4kClientState.ARMOR_DURA_IGNORE_FRIENDS.getValue();
            long var6 = System.currentTimeMillis();
            synchronized(ArmorDuraLogic.class) {
               for(class_1657 var10 : var0.field_1687.method_18456()) {
                  if (var10 != var0.field_1724 && !var10.method_31481() && (!var5 || !FriendManager.isFriend((class_1297)var10)) && !(var10.method_5858(var0.field_1724) > var3)) {
                     UUID var11 = var10.method_5667();
                     String var12 = var10.method_7334().getName();

                     for(int var13 = 0; var13 < ARMOR_SLOTS.length; ++var13) {
                        class_1304 var14 = ARMOR_SLOTS[var13];
                        class_1799 var15 = var10.method_6118(var14);
                        String var10000 = var11.toString();
                        String var16 = var10000 + ":" + var13;
                        if (!var15.method_7960() && var15.method_7963()) {
                           int var17 = Math.max(0, var15.method_7936() - var15.method_7919());
                           int var18 = var17 <= var2 ? 2 : (var17 <= var1 ? 1 : 0);
                           int var19 = (Integer)TRIGGERED_LEVEL.getOrDefault(var16, 0);
                           if (var18 == 0) {
                              if (var17 > var1 + 15) {
                                 TRIGGERED_LEVEL.remove(var16);
                              }
                           } else if (var18 > var19) {
                              TRIGGERED_LEVEL.put(var16, var18);
                              if (P20n4kClientState.ARMOR_DURA_VOICE.getValue() && var6 - lastVoiceMs >= 1600L) {
                                 lastVoiceMs = var6;
                                 P20n4kAudioUtil.playResourceAsync(getVoicePath(var13, var18 == 2), P20n4kClientState.ARMOR_DURA_VOLUME.getValue());
                              }

                              if (P20n4kClientState.ARMOR_DURA_NOTICE.getValue()) {
                                 String var20 = getPartLabel(var13);
                                 var0.field_1724.method_7353(class_2561.method_43470("⛨ " + var12 + ": ").method_27695(new class_124[]{var18 == 2 ? class_124.field_1061 : class_124.field_1065, class_124.field_1067}).method_10852(class_2561.method_43470(var20 + " ma " + var17 + " dura!").method_27695(new class_124[]{class_124.field_1068, class_124.field_1067})), true);
                              }
                           }
                        } else {
                           TRIGGERED_LEVEL.remove(var16);
                        }
                     }
                  }
               }

            }
         }
      }
   }

   public static boolean isLowDuraArmor(class_1657 var0, class_1304 var1) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.ARMOR_DURA_ALERT.isEnabled() && P20n4kClientState.ARMOR_DURA_RED_HIGHLIGHT.getValue()) {
         class_310 var2 = class_310.method_1551();
         if (var2 != null && var2.field_1724 != null && var0 != null && var0 != var2.field_1724) {
            if (P20n4kClientState.ARMOR_DURA_IGNORE_FRIENDS.getValue() && FriendManager.isFriend((class_1297)var0)) {
               return false;
            } else {
               class_1799 var3 = var0.method_6118(var1);
               if (!var3.method_7960() && var3.method_7963()) {
                  int var4 = Math.round(P20n4kClientState.ARMOR_DURA_WARN.getValue());
                  int var5 = Math.max(0, var3.method_7936() - var3.method_7919());
                  return var5 <= var4;
               } else {
                  return false;
               }
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void renderWorld(class_310 var0, Matrix4f var1, class_243 var2, float var3) {
   }

   private static String getVoicePath(int var0, boolean var1) {
      String var10000;
      switch (var0) {
         case 0 -> var10000 = var1 ? "/assets/p20n4kclient/sounds/dura_helm_crit_pl.wav" : "/assets/p20n4kclient/sounds/dura_helm_warn_pl.wav";
         case 1 -> var10000 = var1 ? "/assets/p20n4kclient/sounds/dura_chest_crit_pl.wav" : "/assets/p20n4kclient/sounds/dura_chest_warn_pl.wav";
         case 2 -> var10000 = var1 ? "/assets/p20n4kclient/sounds/dura_legs_crit_pl.wav" : "/assets/p20n4kclient/sounds/dura_legs_warn_pl.wav";
         default -> var10000 = var1 ? "/assets/p20n4kclient/sounds/dura_boots_crit_pl.wav" : "/assets/p20n4kclient/sounds/dura_boots_warn_pl.wav";
      }

      return var10000;
   }

   private static String getPartLabel(int var0) {
      String var10000;
      switch (var0) {
         case 0 -> var10000 = "Bania";
         case 1 -> var10000 = "Klata";
         case 2 -> var10000 = "Spodnie";
         default -> var10000 = "Buty";
      }

      return var10000;
   }

   private static void drawFilledBox(class_287 var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10, float var11) {
      quad(var0, var1, var2, var3, var4, var5, var3, var4, var5, var3, var7, var2, var3, var7, var8, var9, var10, var11);
      quad(var0, var1, var2, var6, var7, var5, var6, var7, var5, var6, var4, var2, var6, var4, var8, var9, var10, var11);
      quad(var0, var1, var2, var3, var4, var2, var6, var4, var5, var6, var4, var5, var3, var4, var8, var9, var10, var11);
      quad(var0, var1, var5, var3, var7, var5, var6, var7, var2, var6, var7, var2, var3, var7, var8, var9, var10, var11);
      quad(var0, var1, var2, var3, var7, var2, var6, var7, var2, var6, var4, var2, var3, var4, var8, var9, var10, var11);
      quad(var0, var1, var5, var3, var4, var5, var6, var4, var5, var6, var7, var5, var3, var7, var8, var9, var10, var11);
   }

   private static void quad(class_287 var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10, float var11, float var12, float var13, float var14, float var15, float var16, float var17) {
      var0.method_22918(var1, var2, var3, var4).method_22915(var14, var15, var16, var17).method_1344();
      var0.method_22918(var1, var5, var6, var7).method_22915(var14, var15, var16, var17).method_1344();
      var0.method_22918(var1, var8, var9, var10).method_22915(var14, var15, var16, var17).method_1344();
      var0.method_22918(var1, var11, var12, var13).method_22915(var14, var15, var16, var17).method_1344();
   }

   static {
      ARMOR_SLOTS = new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166};
      TRIGGERED_LEVEL = new HashMap();
      lastVoiceMs = 0L;
   }
}
