package pl.p20n4kclient.modules;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.class_124;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3486;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_638;
import net.minecraft.class_746;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import pl.p20n4kclient.P20n4kClientState;

public final class FluidTakenAlertLogic {
   private static final String WATER_VOICE = "/assets/p20n4kclient/sounds/water_taken_pl.wav";
   private static final String LAVA_VOICE = "/assets/p20n4kclient/sounds/lava_taken_pl.wav";
   private static final long PENDING_TTL_MS = 900L;
   private static final long ALERT_COOLDOWN_MS = 450L;
   private static final Map<class_2338, PendingFluid> PENDING = new HashMap();
   private static volatile long lastInteractMs = 0L;
   private static volatile class_2338 lastInteractPos = null;
   private static volatile long lastVoiceMs = 0L;

   private FluidTakenAlertLogic() {
   }

   public static synchronized void clear() {
      PENDING.clear();
      lastInteractMs = 0L;
      lastInteractPos = null;
      lastVoiceMs = 0L;
   }

   public static boolean isStillWaterSource(class_2680 var0) {
      return var0 != null && var0.method_27852(class_2246.field_10382) && var0.method_26227().method_15767(class_3486.field_15517) && var0.method_26227().method_15771();
   }

   public static boolean isStillLavaSource(class_2680 var0) {
      return var0 != null && var0.method_27852(class_2246.field_10164) && var0.method_26227().method_15767(class_3486.field_15518) && var0.method_26227().method_15771();
   }

   public static synchronized void markPendingFluid(class_638 var0, class_2338 var1) {
      if (var0 != null && var1 != null) {
         long var2 = System.currentTimeMillis();
         lastInteractMs = var2;
         lastInteractPos = var1.method_10062();
         class_2680 var4 = var0.method_8320(var1);
         if (isStillWaterSource(var4)) {
            PENDING.put(var1.method_10062(), new PendingFluid(false, var2 + 900L));
         } else if (isStillLavaSource(var4)) {
            PENDING.put(var1.method_10062(), new PendingFluid(true, var2 + 900L));
         }

      }
   }

   public static synchronized void recordBlockInteract(class_746 var0, class_638 var1, class_3965 var2) {
      if (var0 != null && var1 != null) {
         long var3 = System.currentTimeMillis();
         lastInteractMs = var3;
         if (var2 != null && var2.method_17783() == class_240.field_1332) {
            class_2338 var5 = var2.method_17777();
            class_2338 var6 = var5.method_10093(var2.method_17780());
            lastInteractPos = var6.method_10062();
            markPendingFluid(var1, var5);
            markPendingFluid(var1, var6);
         }

      }
   }

   public static synchronized void recordBucketItemUse(class_746 var0, class_638 var1) {
      if (var0 != null && var1 != null) {
         long var2 = System.currentTimeMillis();
         lastInteractMs = var2;
         class_243 var4 = var0.method_33571();
         class_243 var5 = var0.method_5828(1.0F);
         class_3965 var6 = var1.method_17742(new class_3959(var4, var4.method_1019(var5.method_1021((double)5.0F)), class_3960.field_17559, class_242.field_1345, var0));
         if (var6.method_17783() == class_240.field_1332) {
            lastInteractPos = var6.method_17777().method_10062();
            markPendingFluid(var1, var6.method_17777());
         }

      }
   }

   public static synchronized void onServerFluidRemoved(class_638 var0, class_2338 var1, boolean var2, boolean var3) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.FLUID_TAKEN_ALERT.isEnabled()) {
         if (var2 || var3) {
            class_310 var4 = class_310.method_1551();
            if (var4 != null && var4.field_1724 != null && var0 != null && var1 != null) {
               long var5 = System.currentTimeMillis();
               pruneExpired(var5);
               PendingFluid var7 = (PendingFluid)PENDING.remove(var1);
               if (var7 != null) {
                  boolean var8 = var7.isLava;
                  if (var8 || !P20n4kClientState.FLUID_TAKEN_IGNORE_SELF.getValue() || !KoparkaLeverLogic.isOwnWaterSource(var0, var1)) {
                     if (var5 - lastVoiceMs >= 450L) {
                        lastVoiceMs = var5;
                        if (P20n4kClientState.FLUID_TAKEN_VOICE.getValue()) {
                           P20n4kAudioUtil.playResourceAsync(var8 ? "/assets/p20n4kclient/sounds/lava_taken_pl.wav" : "/assets/p20n4kclient/sounds/water_taken_pl.wav", P20n4kClientState.FLUID_TAKEN_VOLUME.getValue());
                        }

                        if (P20n4kClientState.FLUID_TAKEN_NOTICE.getValue()) {
                           var4.field_1724.method_7353(class_2561.method_43470(var8 ? "\ud83d\udd25 " : "\ud83d\udca7 ").method_27695(new class_124[]{var8 ? class_124.field_1065 : class_124.field_1075, class_124.field_1067}).method_10852(class_2561.method_43470(var8 ? "Zabrałeś lawę!" : "Zabrałeś wodę!").method_27695(new class_124[]{class_124.field_1068, class_124.field_1067})), true);
                        }

                     }
                  }
               }
            }
         }
      }
   }

   private static void pruneExpired(long var0) {
      Iterator var2 = PENDING.entrySet().iterator();

      while(var2.hasNext()) {
         if (var0 > ((PendingFluid)((Map.Entry)var2.next()).getValue()).expiresAtMs) {
            var2.remove();
         }
      }

   }

   private static record PendingFluid(boolean isLava, long expiresAtMs) {
   }
}
