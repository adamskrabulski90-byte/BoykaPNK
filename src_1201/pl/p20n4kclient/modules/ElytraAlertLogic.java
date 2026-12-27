package pl.p20n4kclient.modules;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.class_124;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_2561;
import net.minecraft.class_310;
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

   public static void onClientTick(class_310 var0) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.ELYTRA_ALERT.isEnabled()) {
         if (var0 != null && var0.field_1687 != null && var0.field_1724 != null) {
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

               for(class_1657 var11 : var0.field_1687.method_18456()) {
                  if (var11 != var0.field_1724 && !var11.method_31481() && (!var7 || !FriendManager.isFriend((class_1297)var11)) && var11.method_6128()) {
                     double var12 = var11.method_5858(var0.field_1724);
                     if (!(var12 > var5)) {
                        UUID var14 = var11.method_5667();
                        if (!LAST_ALERT_BY_PLAYER.containsKey(var14)) {
                           LAST_ALERT_BY_PLAYER.put(var14, var1);
                           if (P20n4kClientState.ELYTRA_ALERT_VOICE.getValue() && var1 - lastVoiceMs >= 4000L) {
                              lastVoiceMs = var1;
                              P20n4kAudioUtil.playResourceAsync("/assets/p20n4kclient/sounds/elytra_alert_pl.wav", 0.92F);
                           }

                           if (P20n4kClientState.ELYTRA_ALERT_NOTICE.getValue()) {
                              int var15 = (int)Math.round(Math.sqrt(var12));
                              String var16 = var11.method_7334().getName();
                              var0.field_1724.method_7353(class_2561.method_43470("✈ UWAGA: ").method_27695(new class_124[]{class_124.field_1075, class_124.field_1067}).method_10852(class_2561.method_43470("Możliwa wlota! (" + var16 + " • " + var15 + "m)").method_27692(class_124.field_1068)), true);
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
