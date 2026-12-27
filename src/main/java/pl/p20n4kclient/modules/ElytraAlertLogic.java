package pl.p20n4kclient.modules;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.util.Formatting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import pl.p20n4kclient.P20n4kClientState;

public final class ElytraAlertLogic {
   private static final String VOICE_PATH = "/assets/p20n4kclient/sounds/elytra_alert_pl.wav";
   private static final long PLAYER_COOLDOWN_MS = 10000L;
   private static final Map<UUID, Long> LAST_ALERT_BY_PLAYER = new HashMap();
   private static long lastVoiceMs = 0L;

   private ElytraAlertLogic() {
   }

   public static synchronized void clear() {
      LAST_ALERT_BY_PLAYER.clear();
      lastVoiceMs = 0L;
   }

   public static void onClientTick(net.minecraft.client.MinecraftClient var0) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.ELYTRA_ALERT.isEnabled()) {
         if (var0 != null && var0.world != null && var0.player != null) {
            long var1 = System.currentTimeMillis();
            double var3 = (double)P20n4kClientState.ELYTRA_ALERT_RADIUS.getValue();
            double var5 = var3 * var3;
            boolean var7 = P20n4kClientState.ELYTRA_ALERT_IGNORE_FRIENDS.getValue();
            synchronized(ElytraAlertLogic.class) {
               Iterator var9 = LAST_ALERT_BY_PLAYER.entrySet().iterator();

               while(var9.hasNext()) {
                  if (var1 - (Long)((Map.Entry)var9.next()).getValue() > 10000L) {
                     var9.remove();
                  }
               }

               for(net.minecraft.entity.player.PlayerEntity var11 : var0.world.getPlayers()) {
                  if (var11 != var0.player && !var11.isRemoved() && (!var7 || !FriendManager.isFriend((net.minecraft.entity.Entity)var11)) && var11.isGliding()) {
                     double var12 = var11.squaredDistanceTo(var0.player);
                     if (!(var12 > var5)) {
                        UUID var14 = var11.getUuid();
                        if (!LAST_ALERT_BY_PLAYER.containsKey(var14)) {
                           LAST_ALERT_BY_PLAYER.put(var14, var1);
                           if (P20n4kClientState.ELYTRA_ALERT_VOICE.getValue() && var1 - lastVoiceMs >= 4000L) {
                              lastVoiceMs = var1;
                              P20n4kAudioUtil.playResourceAsync("/assets/p20n4kclient/sounds/elytra_alert_pl.wav", 0.92F);
                           }

                           if (P20n4kClientState.ELYTRA_ALERT_NOTICE.getValue()) {
                              int var15 = (int)Math.round(Math.sqrt(var12));
                              String var16 = var11.getGameProfile().getName();
                              var0.player.sendMessage(net.minecraft.text.Text.literal("✈ UWAGA: ").formatted(new net.minecraft.util.Formatting[]{net.minecraft.util.Formatting.AQUA, net.minecraft.util.Formatting.BOLD}).append(net.minecraft.text.Text.literal("Możliwa wlota! (" + var16 + " • " + var15 + "m)").formatted(net.minecraft.util.Formatting.WHITE)), true);
                           }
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
