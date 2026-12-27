package pl.p20n4kclient.modules;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.util.Formatting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.MinecraftClient;
import org.joml.Matrix4f;
import pl.p20n4kclient.P20n4kClientState;

public final class ArmorDuraLogic {
   private static final net.minecraft.entity.EquipmentSlot[] ARMOR_SLOTS;
   private static final Map<String, Integer> TRIGGERED_LEVEL;
   private static long lastVoiceMs;

   private ArmorDuraLogic() {
   }

   public static synchronized void clear() {
      TRIGGERED_LEVEL.clear();
      lastVoiceMs = 0L;
   }

   public static void onClientTick(net.minecraft.client.MinecraftClient var0) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.ARMOR_DURA_ALERT.isEnabled()) {
         if (var0 != null && var0.world != null && var0.player != null) {
            int var1 = Math.round(P20n4kClientState.ARMOR_DURA_WARN.getValue());
            int var2 = Math.min(var1, Math.round(P20n4kClientState.ARMOR_DURA_CRIT.getValue()));
            double var3 = Math.pow((double)P20n4kClientState.ARMOR_DURA_RANGE.getValue(), (double)2.0F);
            boolean var5 = P20n4kClientState.ARMOR_DURA_IGNORE_FRIENDS.getValue();
            long var6 = System.currentTimeMillis();
            synchronized(ArmorDuraLogic.class) {
               for(net.minecraft.entity.player.PlayerEntity var10 : var0.world.getPlayers()) {
                  if (var10 != var0.player && !var10.isRemoved() && (!var5 || !FriendManager.isFriend((net.minecraft.entity.Entity)var10)) && !(var10.squaredDistanceTo(var0.player) > var3)) {
                     UUID var11 = var10.getUuid();
                     String var12 = var10.getGameProfile().getName();

                     for(int var13 = 0; var13 < ARMOR_SLOTS.length; ++var13) {
                        net.minecraft.entity.EquipmentSlot var14 = ARMOR_SLOTS[var13];
                        net.minecraft.item.ItemStack var15 = var10.getEquippedStack(var14);
                        String var10000 = var11.toString();
                        String var16 = var10000 + ":" + var13;
                        if (!var15.isEmpty() && var15.isDamageable()) {
                           int var17 = Math.max(0, var15.getMaxDamage() - var15.getDamage());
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
                                 var0.player.sendMessage(net.minecraft.text.Text.literal("⛨ " + var12 + ": ").formatted(new net.minecraft.util.Formatting[]{var18 == 2 ? net.minecraft.util.Formatting.RED : net.minecraft.util.Formatting.GOLD, net.minecraft.util.Formatting.BOLD}).append(net.minecraft.text.Text.literal(var20 + " ma " + var17 + " dura!").formatted(new net.minecraft.util.Formatting[]{net.minecraft.util.Formatting.WHITE, net.minecraft.util.Formatting.BOLD})), true);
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

   public static boolean isLowDuraArmor(net.minecraft.entity.player.PlayerEntity var0, net.minecraft.entity.EquipmentSlot var1) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.ARMOR_DURA_ALERT.isEnabled() && P20n4kClientState.ARMOR_DURA_RED_HIGHLIGHT.getValue()) {
         net.minecraft.client.MinecraftClient var2 = net.minecraft.client.MinecraftClient.getInstance();
         if (var2 != null && var2.player != null && var0 != null && var0 != var2.player) {
            if (P20n4kClientState.ARMOR_DURA_IGNORE_FRIENDS.getValue() && FriendManager.isFriend((net.minecraft.entity.Entity)var0)) {
               return false;
            } else {
               net.minecraft.item.ItemStack var3 = var0.getEquippedStack(var1);
               if (!var3.isEmpty() && var3.isDamageable()) {
                  int var4 = Math.round(P20n4kClientState.ARMOR_DURA_WARN.getValue());
                  int var5 = Math.max(0, var3.getMaxDamage() - var3.getDamage());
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

   public static void renderWorld(net.minecraft.client.MinecraftClient var0, Matrix4f var1, net.minecraft.util.math.Vec3d var2, float var3) {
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

   private static void drawFilledBox(net.minecraft.client.render.BufferBuilder var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10, float var11) {
      quad(var0, var1, var2, var3, var4, var5, var3, var4, var5, var3, var7, var2, var3, var7, var8, var9, var10, var11);
      quad(var0, var1, var2, var6, var7, var5, var6, var7, var5, var6, var4, var2, var6, var4, var8, var9, var10, var11);
      quad(var0, var1, var2, var3, var4, var2, var6, var4, var5, var6, var4, var5, var3, var4, var8, var9, var10, var11);
      quad(var0, var1, var5, var3, var7, var5, var6, var7, var2, var6, var7, var2, var3, var7, var8, var9, var10, var11);
      quad(var0, var1, var2, var3, var7, var2, var6, var7, var2, var6, var4, var2, var3, var4, var8, var9, var10, var11);
      quad(var0, var1, var5, var3, var4, var5, var6, var4, var5, var6, var7, var5, var3, var7, var8, var9, var10, var11);
   }

   private static void quad(net.minecraft.client.render.BufferBuilder var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10, float var11, float var12, float var13, float var14, float var15, float var16, float var17) {
      var0.vertex(var1, var2, var3, var4).color(var14, var15, var16, var17);
      var0.vertex(var1, var5, var6, var7).color(var14, var15, var16, var17);
      var0.vertex(var1, var8, var9, var10).color(var14, var15, var16, var17);
      var0.vertex(var1, var11, var12, var13).color(var14, var15, var16, var17);
   }

   static {
      ARMOR_SLOTS = new net.minecraft.entity.EquipmentSlot[]{net.minecraft.entity.EquipmentSlot.HEAD, net.minecraft.entity.EquipmentSlot.CHEST, net.minecraft.entity.EquipmentSlot.LEGS, net.minecraft.entity.EquipmentSlot.FEET};
      TRIGGERED_LEVEL = new HashMap();
      lastVoiceMs = 0L;
   }
}
