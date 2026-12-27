package pl.p20n4kclient.modules;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.SourceDataLine;
import net.minecraft.util.Formatting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity.RemovalReason;
import pl.p20n4kclient.P20n4kClientState;

public final class KillSoundLogic {
   private static final long TRACK_WINDOW_MS = 25000L;
   private static final long DEDUPE_MS = 4500L;
   private static final Map<Integer, TargetTrack> RECENT_TARGETS = new LinkedHashMap();
   private static final Map<String, RecentName> RECENT_NAMES = new LinkedHashMap();
   private static final Map<Integer, Long> TRIGGERED_IDS = new LinkedHashMap();
   private static final Map<String, Long> TRIGGERED_NAMES = new LinkedHashMap();
   private static volatile long lastCombatActionMs = 0L;

   private KillSoundLogic() {
   }

   public static synchronized void clear() {
      RECENT_TARGETS.clear();
      RECENT_NAMES.clear();
      TRIGGERED_IDS.clear();
      TRIGGERED_NAMES.clear();
      lastCombatActionMs = 0L;
   }

   public static void recordCombatAction() {
      lastCombatActionMs = System.currentTimeMillis();
   }

   public static synchronized void recordAttack(net.minecraft.entity.Entity var0) {
      long var1 = System.currentTimeMillis();
      lastCombatActionMs = var1;
      if (var0 instanceof net.minecraft.entity.LivingEntity var3) {
         String var4 = resolveDisplayName(var0);
         float var5 = Math.max(0.0F, var3.getHealth());
         RECENT_TARGETS.put(var0.getId(), new TargetTrack(var0.getId(), var4, var1, var5));
         if (var0 instanceof net.minecraft.entity.player.PlayerEntity && !var4.isBlank()) {
            RECENT_NAMES.put(var4.toLowerCase(Locale.ROOT), new RecentName(var4, var1));
         }

      }
   }

   public static void onClientTick(net.minecraft.client.MinecraftClient var0) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.KILL_SOUND.isEnabled()) {
         if (var0 != null && var0.world != null && var0.player != null) {
            long var1 = System.currentTimeMillis();
            boolean var3 = P20n4kClientState.KILL_SOUND_PLAYERS_ONLY.getValue();
            boolean var4 = P20n4kClientState.KILL_SOUND_ONLY_MY_HITS.getValue();
            synchronized(KillSoundLogic.class) {
               pruneExpired(var1);

               for(net.minecraft.entity.Entity var7 : var0.world.getEntities()) {
                  if (var7 instanceof net.minecraft.entity.LivingEntity) {
                     net.minecraft.entity.LivingEntity var8 = (net.minecraft.entity.LivingEntity)var7;
                     if (var7 != var0.player && (!var3 || var7 instanceof net.minecraft.entity.player.PlayerEntity)) {
                        int var9 = var7.getId();
                        TargetTrack var10 = (TargetTrack)RECENT_TARGETS.get(var9);
                        if (var10 != null) {
                           var10.lastHp = Math.max(0.0F, var8.getHealth());
                        }

                        boolean var11 = var1 - lastCombatActionMs <= 3500L && var7.squaredDistanceTo(var0.player) <= (double)49.0F;
                        boolean var12 = var10 != null || var11;
                        if ((!var4 || var12) && (var4 || var12 || !(var7.squaredDistanceTo(var0.player) > (double)1600.0F)) && (var8.isDead() || !var8.isAlive() || var8.getHealth() <= 0.0F || var8.deathTime > 0)) {
                           triggerKillOnce(var0, var9, resolveDisplayName(var7));
                        }
                     }
                  }
               }

            }
         }
      }
   }

   public static void onDeathStatus(net.minecraft.client.MinecraftClient var0, net.minecraft.entity.Entity var1) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.KILL_SOUND.isEnabled()) {
         if (var0 != null && var0.player != null && var1 instanceof net.minecraft.entity.LivingEntity && var1 != var0.player) {
            if (!P20n4kClientState.KILL_SOUND_PLAYERS_ONLY.getValue() || var1 instanceof net.minecraft.entity.player.PlayerEntity) {
               long var2 = System.currentTimeMillis();
               int var4 = var1.getId();
               String var5 = resolveDisplayName(var1);
               String var6 = var5.toLowerCase(Locale.ROOT);
               synchronized(KillSoundLogic.class) {
                  pruneExpired(var2);
                  boolean var8 = var2 - lastCombatActionMs <= 3500L && var1.squaredDistanceTo(var0.player) <= (double)49.0F;
                  if (!P20n4kClientState.KILL_SOUND_ONLY_MY_HITS.getValue() || RECENT_TARGETS.containsKey(var4) || RECENT_NAMES.containsKey(var6) || var8) {
                     triggerKillOnce(var0, var4, var5);
                  }
               }
            }
         }
      }
   }

   public static void onEntityRemoved(net.minecraft.client.MinecraftClient var0, net.minecraft.entity.Entity var1, net.minecraft.entity.Entity.RemovalReason var2) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.KILL_SOUND.isEnabled()) {
         if (var0 != null && var0.player != null && var1 instanceof net.minecraft.entity.LivingEntity) {
            net.minecraft.entity.LivingEntity var3 = (net.minecraft.entity.LivingEntity)var1;
            if (var1 != var0.player) {
               if (P20n4kClientState.KILL_SOUND_PLAYERS_ONLY.getValue() && !(var1 instanceof net.minecraft.entity.player.PlayerEntity)) {
                  return;
               }

               long var4 = System.currentTimeMillis();
               int var6 = var1.getId();
               String var7 = resolveDisplayName(var1);
               String var8 = var7.toLowerCase(Locale.ROOT);
               synchronized(KillSoundLogic.class) {
                  pruneExpired(var4);
                  TargetTrack var10 = (TargetTrack)RECENT_TARGETS.get(var6);
                  boolean var11 = var10 != null || RECENT_NAMES.containsKey(var8);
                  if (P20n4kClientState.KILL_SOUND_ONLY_MY_HITS.getValue() && !var11) {
                     return;
                  }

                  if (!var11 && var1.squaredDistanceTo(var0.player) > (double)1600.0F) {
                     return;
                  }

                  boolean var12 = var2 == net.minecraft.entity.Entity.RemovalReason.KILLED || var3.isDead() || !var3.isAlive() || var3.getHealth() <= 0.0F || var3.deathTime > 0;
                  boolean var13 = false;
                  if (var10 != null) {
                     long var14 = var4 - var10.lastHitMs;
                     double var16 = var1.squaredDistanceTo(var0.player);
                     if (var1 instanceof net.minecraft.entity.player.PlayerEntity) {
                        var13 = var14 <= 6000L && var16 <= (double)2500.0F && (var14 <= 2000L || var3.hurtTime > 0 || var10.lastHp <= 14.0F);
                     } else {
                        var13 = var14 <= 2500L && var16 <= (double)256.0F && (var3.hurtTime > 0 || var10.lastHp <= 9.0F);
                     }
                  }

                  if (var12 || var13) {
                     triggerKillOnce(var0, var6, var7);
                  }

                  return;
               }
            }
         }

      }
   }

   public static void onChatMessage(net.minecraft.client.MinecraftClient var0, String var1) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.KILL_SOUND.isEnabled() && var1 != null) {
         if (var0 != null && var0.player != null) {
            String var2 = net.minecraft.util.Formatting.strip(var1);
            if (var2 != null && !var2.isBlank()) {
               String var3 = var2.toLowerCase(Locale.ROOT);
               if (!var3.startsWith("✦ wyeliminowano:")) {
                  String var4 = var0.player.getGameProfile().getName().toLowerCase(Locale.ROOT);
                  long var5 = System.currentTimeMillis();
                  synchronized(KillSoundLogic.class) {
                     pruneExpired(var5);
                     if (isSelfDeathMessage(var3, var4)) {
                        DeathClownLogic.onSelfDeathDetected();
                     } else {
                        for(Map.Entry var9 : RECENT_NAMES.entrySet()) {
                           String var10 = (String)var9.getKey();
                           if (var10.length() >= 2 && !var10.equals(var4) && containsToken(var3, var10) && (containsToken(var3, var4) || hasDeathKeyword(var3))) {
                              triggerKillOnce(var0, -1, ((RecentName)var9.getValue()).displayName);
                              return;
                           }
                        }

                        if (hasDirectSelfKillPhrase(var3, var4)) {
                           triggerKillOnce(var0, -1, "Gracz");
                        }

                     }
                  }
               }
            }
         }
      }
   }

   private static boolean isSelfDeathMessage(String var0, String var1) {
      if (!var0.contains("zginąłeś") && !var0.contains("zginales") && !var0.contains("zostałeś zabity") && !var0.contains("zostales zabity") && !var0.contains("zostałeś wyeliminowany") && !var0.contains("zostales wyeliminowany") && !var0.contains("zabił cię") && !var0.contains("zabil cie") && !var0.contains("pokonał cię") && !var0.contains("pokonal cie") && !var0.contains("you died") && !var0.contains("you were killed") && !var0.contains("you were slain")) {
         if (!containsToken(var0, var1)) {
            return false;
         } else {
            return var0.contains(var1 + " zgin") || var0.contains(var1 + " umar") || var0.contains(var1 + " został") || var0.contains(var1 + " zostal") || var0.contains(var1 + " wpad") || var0.contains(var1 + " spad") || var0.contains(var1 + " died") || var0.contains(var1 + " was killed") || var0.contains(var1 + " was slain") || var0.contains(var1 + " fell") || var0.contains("zabił " + var1) || var0.contains("zabil " + var1) || var0.contains("pokonał " + var1) || var0.contains("pokonal " + var1) || var0.contains("killed " + var1) || var0.contains("slain " + var1) || var0.contains("-> " + var1) || var0.contains("⚔ " + var1);
         }
      } else {
         return true;
      }
   }

   private static boolean hasDirectSelfKillPhrase(String var0, String var1) {
      if (!var0.contains("zabiłeś") && !var0.contains("zabiles") && !var0.contains("wyeliminowałeś") && !var0.contains("wyeliminowales") && !var0.contains("pokonałeś") && !var0.contains("pokonales") && !var0.contains("zabito gracza") && !var0.contains("you killed") && !var0.contains("you eliminated") && !var0.contains("you slain")) {
         if (!containsToken(var0, var1)) {
            return false;
         } else {
            return var0.contains("przez " + var1) || var0.contains("by " + var1) || var0.contains(var1 + " zabi") || var0.contains(var1 + " pokona") || var0.contains(var1 + " wyeliminowa") || var0.contains(var1 + " killed") || var0.contains(var1 + " slain") || var0.contains(var1 + " ⚔") || var0.contains(var1 + " ->");
         }
      } else {
         return true;
      }
   }

   public static void playTestSound() {
      playAudioAsync(P20n4kClientState.KILL_SOUND_STYLE.getValue(), P20n4kClientState.KILL_SOUND_VOLUME.getValue());
   }

   private static void triggerKillOnce(net.minecraft.client.MinecraftClient var0, int var1, String var2) {
      long var3 = System.currentTimeMillis();
      String var5 = var2 == null ? "" : var2.trim();
      String var6 = var5.toLowerCase(Locale.ROOT);
      if (var1 < 0 || !TRIGGERED_IDS.containsKey(var1)) {
         if (var6.isEmpty() || !TRIGGERED_NAMES.containsKey(var6)) {
            if (var1 >= 0) {
               TRIGGERED_IDS.put(var1, var3);
               RECENT_TARGETS.remove(var1);
            }

            if (!var6.isEmpty()) {
               TRIGGERED_NAMES.put(var6, var3);
               RECENT_NAMES.remove(var6);
            }

            triggerKillFeedback(var0, var5.isEmpty() ? "Cel" : var5);
         }
      }
   }

   private static void pruneExpired(long var0) {
      Iterator var2 = RECENT_TARGETS.entrySet().iterator();

      while(var2.hasNext()) {
         if (var0 - ((TargetTrack)((Map.Entry)var2.next()).getValue()).lastHitMs > 25000L) {
            var2.remove();
         }
      }

      Iterator var3 = RECENT_NAMES.entrySet().iterator();

      while(var3.hasNext()) {
         if (var0 - ((RecentName)((Map.Entry)var3.next()).getValue()).lastHitMs > 25000L) {
            var3.remove();
         }
      }

      Iterator var4 = TRIGGERED_IDS.entrySet().iterator();

      while(var4.hasNext()) {
         if (var0 - (Long)((Map.Entry)var4.next()).getValue() > 4500L) {
            var4.remove();
         }
      }

      Iterator var5 = TRIGGERED_NAMES.entrySet().iterator();

      while(var5.hasNext()) {
         if (var0 - (Long)((Map.Entry)var5.next()).getValue() > 4500L) {
            var5.remove();
         }
      }

   }

   private static String resolveDisplayName(net.minecraft.entity.Entity var0) {
      if (var0 instanceof net.minecraft.entity.player.PlayerEntity var1) {
         String var2 = var1.getGameProfile().getName();
         if (var2 != null && !var2.isBlank()) {
            return var2;
         }
      }

      return var0.getName().getString();
   }

   private static boolean containsToken(String var0, String var1) {
      for(int var2 = var0.indexOf(var1); var2 >= 0; var2 = var0.indexOf(var1, var2 + 1)) {
         boolean var3 = var2 == 0 || !Character.isLetterOrDigit(var0.charAt(var2 - 1));
         int var4 = var2 + var1.length();
         boolean var5 = var4 >= var0.length() || !Character.isLetterOrDigit(var0.charAt(var4));
         if (var3 && var5) {
            return true;
         }
      }

      return false;
   }

   private static boolean hasDeathKeyword(String var0) {
      return var0.contains("zabi") || var0.contains("pokona") || var0.contains("wyeliminowa") || var0.contains("zgin") || var0.contains("umar") || var0.contains("zgładz") || var0.contains("zgladz") || var0.contains("dostał") || var0.contains("dostal") || var0.contains("killed") || var0.contains("slain") || var0.contains("eliminated") || var0.contains("died") || var0.contains("murdered") || var0.contains("void") || var0.contains("fell");
   }

   private static void triggerKillFeedback(net.minecraft.client.MinecraftClient var0, String var1) {
      playAudioAsync(P20n4kClientState.KILL_SOUND_STYLE.getValue(), P20n4kClientState.KILL_SOUND_VOLUME.getValue());
      if (P20n4kClientState.KILL_SOUND_NOTICE.getValue() && var0.player != null) {
         var0.player.sendMessage(net.minecraft.text.Text.literal("✦ ").formatted(new net.minecraft.util.Formatting[]{net.minecraft.util.Formatting.GOLD, net.minecraft.util.Formatting.BOLD}).append(net.minecraft.text.Text.literal("Wyeliminowano: ").formatted(net.minecraft.util.Formatting.WHITE)).append(net.minecraft.text.Text.literal(var1).formatted(new net.minecraft.util.Formatting[]{net.minecraft.util.Formatting.RED, net.minecraft.util.Formatting.BOLD})), true);
      }

   }

   private static void playAudioAsync(KillSoundStyle var0, float var1) {
      String var2 = var0.getResourcePath();
      float var3 = Math.max(0.05F, Math.min(1.0F, var1));
      Thread var4 = new Thread(() -> {
         try {
            InputStream var2x = KillSoundLogic.class.getResourceAsStream(var2);

            label155: {
               try {
                  if (var2x == null) {
                     break label155;
                  }

                  BufferedInputStream var3x = new BufferedInputStream(var2x);

                  try {
                     AudioInputStream p20in = AudioSystem.getAudioInputStream(var3x);

                     try {
                        AudioFormat var5 = p20in.getFormat();
                        DataLine.Info var6 = new DataLine.Info(SourceDataLine.class, var5);
                        SourceDataLine var7 = (SourceDataLine)AudioSystem.getLine(var6);

                        try {
                           var7.open(var5);
                           var7.start();
                           byte[] var8 = new byte[4096];

                           int var9;
                           for(boolean var10 = var5.getSampleSizeInBits() == 16 && !var5.isBigEndian(); (var9 = p20in.read(var8, 0, var8.length)) != -1; var7.write(var8, 0, var9)) {
                              if (var10 && var3 < 0.99F) {
                                 for(int var11 = 0; var11 + 1 < var9; var11 += 2) {
                                    short var12 = (short)(var8[var11] & 255 | var8[var11 + 1] << 8);
                                    short var13 = (short)Math.round((float)var12 * var3);
                                    var8[var11] = (byte)(var13 & 255);
                                    var8[var11 + 1] = (byte)(var13 >>> 8 & 255);
                                 }
                              }
                           }

                           var7.drain();
                        } catch (Throwable var18) {
                           if (var7 != null) {
                              try {
                                 var7.close();
                              } catch (Throwable var17) {
                                 var18.addSuppressed(var17);
                              }
                           }

                           throw var18;
                        }

                        if (var7 != null) {
                           var7.close();
                        }
                     } catch (Throwable var19) {
                        if (p20in != null) {
                           try {
                              p20in.close();
                           } catch (Throwable var16) {
                              var19.addSuppressed(var16);
                           }
                        }

                        throw var19;
                     }

                     if (p20in != null) {
                        p20in.close();
                     }
                  } catch (Throwable var20) {
                     try {
                        var3x.close();
                     } catch (Throwable var15) {
                        var20.addSuppressed(var15);
                     }

                     throw var20;
                  }

                  var3x.close();
               } catch (Throwable var21) {
                  if (var2x != null) {
                     try {
                        var2x.close();
                     } catch (Throwable var14) {
                        var21.addSuppressed(var14);
                     }
                  }

                  throw var21;
               }

               if (var2x != null) {
                  var2x.close();
               }

               return;
            }

            if (var2x != null) {
               var2x.close();
            }

         } catch (Throwable var22) {
         }
      }, "p20n4k-kill-audio");
      var4.setDaemon(true);
      var4.start();
   }

   public static enum KillSoundStyle {
      PL_VOICE("PL: Wyeliminowano", "/assets/p20n4kclient/sounds/kill_eliminated_pl.wav"),
      EN_VOICE("EN: Eliminated", "/assets/p20n4kclient/sounds/kill_eliminated_en.wav"),
      CYBER_DING("Cyber Dźwięk", "/assets/p20n4kclient/sounds/kill_cyber_ding.wav"),
      CLOWN_LAUGH("Śmiech Clowna", "/assets/p20n4kclient/sounds/breach_clown.wav");

      private final String label;
      private final String resourcePath;

      private KillSoundStyle(String var3, String var4) {
         this.label = var3;
         this.resourcePath = var4;
      }

      public String getLabel() {
         return this.label;
      }

      public String getResourcePath() {
         return this.resourcePath;
      }

      // $FF: synthetic method
      private static KillSoundStyle[] $values() {
         return new KillSoundStyle[]{PL_VOICE, EN_VOICE, CYBER_DING, CLOWN_LAUGH};
      }
   }

   private static record RecentName(String displayName, long lastHitMs) {
   }

   private static final class TargetTrack {
      final int entityId;
      final String name;
      final long lastHitMs;
      float lastHp;

      TargetTrack(int var1, String var2, long var3, float var5) {
         this.entityId = var1;
         this.name = var2;
         this.lastHitMs = var3;
         this.lastHp = var5;
      }
   }
}
