package pl.p20n4kclient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import pl.p20n4kclient.modules.AntyKostkaLogic;
import pl.p20n4kclient.modules.FriendManager;
import pl.p20n4kclient.settings.BooleanSetting;
import pl.p20n4kclient.settings.EnumSetting;
import pl.p20n4kclient.settings.FloatSetting;
import pl.p20n4kclient.settings.ModuleSetting;
import pl.p20n4kclient.ui.FontStyle;
import pl.p20n4kclient.ui.HudTheme;

public final class P20n4kConfig {
   private static final Gson GSON = (new GsonBuilder()).setPrettyPrinting().create();
   private static final String FILE_NAME = "p20n4k-client.json";

   private P20n4kConfig() {
   }

   private static Path getConfigPath() {
      net.minecraft.client.MinecraftClient var0 = net.minecraft.client.MinecraftClient.getInstance();
      Path var1 = var0 != null ? var0.runDirectory.toPath() : Path.of(".");
      return var1.resolve("config").resolve("p20n4k-client.json");
   }

   public static void load() {
      Path var0 = getConfigPath();
      if (!Files.exists(var0, new LinkOption[0])) {
         save();
      } else {
         try {
            BufferedReader var1 = Files.newBufferedReader(var0, StandardCharsets.UTF_8);

            label180: {
               try {
                  ConfigData var2 = (ConfigData)GSON.fromJson(var1, ConfigData.class);
                  if (var2 == null) {
                     break label180;
                  }

                  if (var2.modules != null) {
                     for(ClientModule var4 : P20n4kClientState.getModules()) {
                        Boolean var5 = (Boolean)var2.modules.get(var4.getId());
                        if (var5 != null) {
                           if (var4 == P20n4kClientState.FREECAM) {
                              var4.setEnabled(false);
                           } else {
                              var4.setEnabled(var5);
                           }
                        }
                     }
                  }

                  if (var2.moduleSettings != null) {
                     for(ClientModule var15 : P20n4kClientState.getModules()) {
                        Map var16 = (Map)var2.moduleSettings.get(var15.getId());
                        if (var16 != null) {
                           for(ModuleSetting var7 : var15.getSettings()) {
                              String var8 = (String)var16.get(var7.getId());
                              if (var8 != null) {
                                 applySettingValue(var7, var8);
                              }
                           }
                        }
                     }
                  }

                  P20n4kClientState.hudEnabled = var2.hudEnabled;
                  P20n4kClientState.showWatermark = var2.showWatermark;
                  P20n4kClientState.showArrayList = var2.showArrayList;
                  P20n4kClientState.showDisabledInHud = var2.showDisabledInHud;
                  P20n4kClientState.showSocialsOnHud = var2.showSocialsOnHud;
                  P20n4kClientState.showStatsOnHud = var2.showStatsOnHud;
                  P20n4kClientState.actionBarNotifications = var2.actionBarNotifications;
                  if (var2.watermarkX != null) {
                     P20n4kClientState.watermarkX = clamp01(var2.watermarkX);
                  }

                  if (var2.watermarkY != null) {
                     P20n4kClientState.watermarkY = clamp01(var2.watermarkY);
                  }

                  if (var2.arrayListX != null) {
                     P20n4kClientState.arrayListX = clamp01(var2.arrayListX);
                  }

                  if (var2.arrayListY != null) {
                     P20n4kClientState.arrayListY = clamp01(var2.arrayListY);
                  }

                  if (var2.spotifyX != null) {
                     P20n4kClientState.spotifyX = clamp01(var2.spotifyX);
                  }

                  if (var2.spotifyY != null) {
                     P20n4kClientState.spotifyY = clamp01(var2.spotifyY);
                  }

                  if (var2.hudScale != null) {
                     P20n4kClientState.HUD_SCALE.setValue(var2.hudScale);
                  }

                  P20n4kActivationLogic.restoreState(var2.activationLockoutUntilMs, var2.activationWrongAttempts);
                  FriendManager.setFriends(var2.friends);
                  AntyKostkaLogic.setSavedLayout(var2.antyKostkaLayout);
                  P20n4kClientState.rememberActivation = var2.rememberActivation;
                  if (var2.rememberActivation && P20n4kActivationLogic.isValidMachineToken(var2.activationHash)) {
                     P20n4kClientState.setActivated(true);
                  } else {
                     P20n4kClientState.setActivated(false);
                  }

                  if (var2.selfDescription != null && !var2.selfDescription.isBlank()) {
                     P20n4kClientState.selfDescription = var2.selfDescription;
                  }

                  if (var2.hudTheme != null) {
                     try {
                        P20n4kClientState.hudTheme = HudTheme.valueOf(var2.hudTheme);
                     } catch (IllegalArgumentException var11) {
                     }
                  }

                  if (var2.fontStyle != null) {
                     try {
                        P20n4kClientState.fontStyle = FontStyle.valueOf(var2.fontStyle);
                     } catch (IllegalArgumentException var10) {
                     }
                  }
               } catch (Throwable var12) {
                  if (var1 != null) {
                     try {
                        ((Reader)var1).close();
                     } catch (Throwable var9) {
                        var12.addSuppressed(var9);
                     }
                  }

                  throw var12;
               }

               if (var1 != null) {
                  ((Reader)var1).close();
               }

               return;
            }

            if (var1 != null) {
               ((Reader)var1).close();
            }

         } catch (Exception var13) {
            P20n4kClientMod.LOGGER.warn("Failed to load p20n4k client config, using defaults.", var13);
         }
      }
   }

   public static void save() {
      Path var0 = getConfigPath();

      try {
         Files.createDirectories(var0.getParent());
         ConfigData var1 = new ConfigData();
         var1.modules = new LinkedHashMap();
         var1.moduleSettings = new LinkedHashMap();

         for(ClientModule var3 : P20n4kClientState.getModules()) {
            var1.modules.put(var3.getId(), var3.isRawEnabled());
            if (var3.hasSettings()) {
               LinkedHashMap var4 = new LinkedHashMap();

               for(ModuleSetting var6 : var3.getSettings()) {
                  var4.put(var6.getId(), serializeSettingValue(var6));
               }

               var1.moduleSettings.put(var3.getId(), var4);
            }
         }

         var1.hudEnabled = P20n4kClientState.hudEnabled;
         var1.showWatermark = P20n4kClientState.showWatermark;
         var1.showArrayList = P20n4kClientState.showArrayList;
         var1.showDisabledInHud = P20n4kClientState.showDisabledInHud;
         var1.showSocialsOnHud = P20n4kClientState.showSocialsOnHud;
         var1.showStatsOnHud = P20n4kClientState.showStatsOnHud;
         var1.actionBarNotifications = P20n4kClientState.actionBarNotifications;
         var1.hudTheme = P20n4kClientState.hudTheme.name();
         var1.fontStyle = P20n4kClientState.fontStyle.name();
         var1.selfDescription = P20n4kClientState.selfDescription;
         var1.watermarkX = P20n4kClientState.watermarkX;
         var1.watermarkY = P20n4kClientState.watermarkY;
         var1.arrayListX = P20n4kClientState.arrayListX;
         var1.arrayListY = P20n4kClientState.arrayListY;
         var1.spotifyX = P20n4kClientState.spotifyX;
         var1.spotifyY = P20n4kClientState.spotifyY;
         var1.hudScale = P20n4kClientState.HUD_SCALE.getValue();
         var1.rememberActivation = P20n4kClientState.rememberActivation;
         var1.activationHash = P20n4kClientState.rememberActivation && P20n4kClientState.isActivated() ? P20n4kActivationLogic.computeMachineToken() : null;
         var1.activationLockoutUntilMs = P20n4kActivationLogic.getLockoutUntilMs();
         var1.activationWrongAttempts = P20n4kActivationLogic.getWrongAttempts();
         var1.friends = FriendManager.getFriends();
         var1.antyKostkaLayout = AntyKostkaLogic.getSavedLayout();
         BufferedWriter var10 = Files.newBufferedWriter(var0, StandardCharsets.UTF_8);

         try {
            GSON.toJson(var1, var10);
         } catch (Throwable var8) {
            if (var10 != null) {
               try {
                  ((Writer)var10).close();
               } catch (Throwable var7) {
                  var8.addSuppressed(var7);
               }
            }

            throw var8;
         }

         if (var10 != null) {
            ((Writer)var10).close();
         }
      } catch (IOException var9) {
         P20n4kClientMod.LOGGER.warn("Failed to save p20n4k client config.", var9);
      }

   }

   private static void applySettingValue(ModuleSetting var0, String var1) {
      if (var0 instanceof BooleanSetting var2) {
         var2.setValue(Boolean.parseBoolean(var1));
      } else if (var0 instanceof FloatSetting var3) {
         try {
            var3.setValue(Float.parseFloat(var1));
         } catch (NumberFormatException var6) {
         }
      } else if (var0 instanceof EnumSetting var4) {
         var4.setByName(var1);
      }

   }

   private static String serializeSettingValue(ModuleSetting var0) {
      if (var0 instanceof BooleanSetting var3) {
         return Boolean.toString(var3.getValue());
      } else if (var0 instanceof FloatSetting var2) {
         return Float.toString(var2.getValue());
      } else if (var0 instanceof EnumSetting var1) {
         return var1.getValue().name();
      } else {
         return "";
      }
   }

   private static float clamp01(float var0) {
      return Math.max(0.0F, Math.min(1.0F, var0));
   }

   private static final class ConfigData {
      Map<String, Boolean> modules;
      Map<String, Map<String, String>> moduleSettings;
      boolean hudEnabled = true;
      boolean showWatermark = true;
      boolean showArrayList = true;
      boolean showDisabledInHud = false;
      boolean showSocialsOnHud = true;
      boolean showStatsOnHud = true;
      boolean actionBarNotifications = true;
      String hudTheme;
      String fontStyle;
      String selfDescription;
      Float watermarkX;
      Float watermarkY;
      Float arrayListX;
      Float arrayListY;
      Float spotifyX;
      Float spotifyY;
      Float hudScale;
      boolean rememberActivation;
      String activationHash;
      long activationLockoutUntilMs;
      int activationWrongAttempts;
      List<String> friends;
      Map<Integer, String> antyKostkaLayout;

      private ConfigData() {
         this.hudTheme = HudTheme.NEON_CYBER.name();
         this.fontStyle = FontStyle.SMOOTH.name();
         this.selfDescription = "p20n4k client 1.20.1 — autorski klient PvP by p20n4k. Cobweb, Auto Lever, FastPlace, FastBreak, NameTags, Tracers i Freecam.";
         this.watermarkX = 0.01F;
         this.watermarkY = 0.02F;
         this.arrayListX = 0.99F;
         this.arrayListY = 0.02F;
         this.spotifyX = 0.01F;
         this.spotifyY = 0.22F;
         this.hudScale = 1.0F;
         this.rememberActivation = false;
         this.activationLockoutUntilMs = 0L;
         this.activationWrongAttempts = 0;
      }
   }
}
