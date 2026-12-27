package pl.p20n4kclient.modules;

import java.awt.Desktop;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.util.Formatting;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.util.InputUtil.Type;
import org.lwjgl.glfw.GLFW;
import pl.p20n4kclient.KoparkaClientAccess;
import pl.p20n4kclient.P20n4kClientMod;
import pl.p20n4kclient.P20n4kClientState;

public final class AhkScriptLogic {
   private static final String SCRIPT_FILE_NAME = "p20n4k-ahk.txt";
   private static final Pattern HOTKEY_LINE = Pattern.compile("^(?:[$*~!^+<>]+)?([A-Za-z0-9_]+)::\\s*(.*)$");
   private static final Pattern SEND_SLOT_PATTERN = Pattern.compile("^(?:sendevent|send)\\s*\\(\\s*[\"']\\{?([1-9])\\}?[\"']\\s*\\)", 2);
   private static final Pattern SLOT_PATTERN = Pattern.compile("^slot\\s*\\(\\s*([1-9])\\s*\\)", 2);
   private static final Pattern WHILE_GETKEY_PATTERN = Pattern.compile("^while\\s+getkeystate\\s*\\(\\s*[\"']([^\"']+)[\"'](?:\\s*,\\s*[\"'][^\"']*[\"'])?\\s*\\)", 2);
   private static final Pattern CLICK_PATTERN = Pattern.compile("^click\\s*\\(([^)]*)\\)", 2);
   private static final Pattern SLEEP_PATTERN = Pattern.compile("^sleep\\s*\\(\\s*(\\d+(?:\\.\\d+)?)\\s*\\)", 2);
   private static final Pattern CPS_PATTERN = Pattern.compile("^cps\\s*\\(\\s*(\\d+(?:\\.\\d+)?)\\s*\\)", 2);
   private static final String DEFAULT_SCRIPT = "; p20n4k client — Skrypty w stylu AutoHotkey v2\n; Zapisz plik (Ctrl+S) w Notatniku, a skrypt przeładuje się sam w Minecraftcie!\n; Obsługiwane polecenia:\n;   $*3::              -> bind klawisza (1-9, A-Z, F1-F12, R, G, X, M4, M5)\n;   SendEvent(\"{3}\")   -> zmiana na slot 3 (lub Slot(3))\n;   while GetKeyState(\"3\", \"P\") -> powtarza dopóki trzymasz klawisz\n;   Click() / Click(\"Left\") / Click(\"Right\") -> kliknięcie LPM / PPM\n;   Sleep(45)          -> odstęp w milisekundach (45 ms ≈ 22 CPS)\n\n#HotIf WinActive(\"Minecraft\")\n\n$*3::\n{\n    SendEvent(\"{3}\")\n\n    while GetKeyState(\"3\", \"P\")\n    {\n        Click()\n        Sleep(45)\n    }\n}\n\n#HotIf\n";
   private static List<ScriptRule> activeRules = Collections.emptyList();
   private static FileTime lastLoadedModified;
   private static long lastFilePollMs;
   private static String lastStatusMessage = "Nie załadowano jeszcze skryptu";

   private AhkScriptLogic() {
   }

   public static Path getScriptPath() {
      net.minecraft.client.MinecraftClient var0 = net.minecraft.client.MinecraftClient.getInstance();
      Path var1 = var0 != null ? var0.runDirectory.toPath() : Path.of(".");
      return var1.resolve("config").resolve("p20n4k-ahk.txt");
   }

   public static String getStatusSummary() {
      return lastStatusMessage;
   }

   public static void reset() {
      for(ScriptRule var1 : activeRules) {
         var1.wasDown = false;
         var1.nextLoopAtNanos = 0L;
      }

   }

   public static void ensureScriptExists() {
      Path var0 = getScriptPath();

      try {
         Files.createDirectories(var0.getParent());
         if (!Files.exists(var0, new LinkOption[0])) {
            Files.writeString(var0, "; p20n4k client — Skrypty w stylu AutoHotkey v2\n; Zapisz plik (Ctrl+S) w Notatniku, a skrypt przeładuje się sam w Minecraftcie!\n; Obsługiwane polecenia:\n;   $*3::              -> bind klawisza (1-9, A-Z, F1-F12, R, G, X, M4, M5)\n;   SendEvent(\"{3}\")   -> zmiana na slot 3 (lub Slot(3))\n;   while GetKeyState(\"3\", \"P\") -> powtarza dopóki trzymasz klawisz\n;   Click() / Click(\"Left\") / Click(\"Right\") -> kliknięcie LPM / PPM\n;   Sleep(45)          -> odstęp w milisekundach (45 ms ≈ 22 CPS)\n\n#HotIf WinActive(\"Minecraft\")\n\n$*3::\n{\n    SendEvent(\"{3}\")\n\n    while GetKeyState(\"3\", \"P\")\n    {\n        Click()\n        Sleep(45)\n    }\n}\n\n#HotIf\n", StandardCharsets.UTF_8);
         }
      } catch (IOException var2) {
         P20n4kClientMod.LOGGER.warn("Failed to create default AHK script file.", var2);
      }

   }

   public static void openInNotepad() {
      ensureScriptExists();
      reloadFromDisk(true);
      Path var0 = getScriptPath();
      boolean var1 = false;
      String var2 = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
      if (var2.contains("win")) {
         try {
            (new ProcessBuilder(new String[]{"notepad.exe", var0.toAbsolutePath().toString()})).start();
            var1 = true;
         } catch (IOException var5) {
            P20n4kClientMod.LOGGER.warn("Failed to launch notepad.exe.", var5);
         }
      }

      if (!var1 && Desktop.isDesktopSupported()) {
         try {
            Desktop.getDesktop().open(var0.toFile());
            var1 = true;
         } catch (Exception var4) {
            P20n4kClientMod.LOGGER.warn("Failed to open AHK script via Desktop.", var4);
         }
      }

      net.minecraft.client.MinecraftClient var3 = net.minecraft.client.MinecraftClient.getInstance();
      if (var3 != null && var3.player != null) {
         var3.player.sendMessage(net.minecraft.text.Text.literal("p20n4k » ").formatted(net.minecraft.util.Formatting.LIGHT_PURPLE).append(net.minecraft.text.Text.literal(var1 ? "Otwarto skrypt w Notatniku: " + String.valueOf(var0.getFileName()) : "Edytuj plik: " + String.valueOf(var0.toAbsolutePath())).formatted(net.minecraft.util.Formatting.AQUA)), false);
      }

   }

   public static void reloadFromDisk(boolean var0) {
      ensureScriptExists();
      Path var1 = getScriptPath();

      try {
         String var2 = Files.readString(var1, StandardCharsets.UTF_8);
         lastLoadedModified = Files.getLastModifiedTime(var1);
         activeRules = parseScript(var2);
         lastStatusMessage = "Załadowano reguł: " + activeRules.size() + " (p20n4k-ahk.txt)";
      } catch (IOException var3) {
         lastStatusMessage = "Błąd odczytu skryptu";
         P20n4kClientMod.LOGGER.warn("Failed to read AHK script file.", var3);
      }

      if (var0) {
         net.minecraft.client.MinecraftClient var4 = net.minecraft.client.MinecraftClient.getInstance();
         if (var4 != null && var4.player != null) {
            var4.player.sendMessage(net.minecraft.text.Text.literal("p20n4k » ").formatted(net.minecraft.util.Formatting.LIGHT_PURPLE).append(net.minecraft.text.Text.literal(lastStatusMessage).formatted(net.minecraft.util.Formatting.GREEN)), true);
         }
      }

   }

   public static FrameClickCounts pollFrame(net.minecraft.client.MinecraftClient var0) {
      if (P20n4kClientState.AHK_SCRIPTS.isEnabled() && var0 != null && var0.player != null && var0.world != null) {
         if (P20n4kClientState.AHK_IN_GAME_ONLY.getValue() && var0.currentScreen != null) {
            reset();
            return AhkScriptLogic.FrameClickCounts.NONE;
         } else if (!var0.player.isDead() && !var0.player.isSpectator()) {
            long var1 = System.currentTimeMillis();
            if (var1 - lastFilePollMs >= 1000L) {
               lastFilePollMs = var1;
               checkAutoReload();
            }

            if (activeRules.isEmpty()) {
               return AhkScriptLogic.FrameClickCounts.NONE;
            } else {
               long var3 = System.nanoTime();
               int var5 = 0;
               int var6 = 0;

               for(ScriptRule var8 : activeRules) {
                  boolean var9 = isKeyDown(var0, var8.triggerKey);
                  if (var9 && !var8.wasDown) {
                     for(ScriptStep var11 : var8.onceSteps) {
                        if (var11.type == AhkScriptLogic.ActionType.SLOT) {
                           switchSlot(var0, var11.slotIndex);
                        } else if (var11.type == AhkScriptLogic.ActionType.LEFT_CLICK) {
                           ++var5;
                        } else if (var11.type == AhkScriptLogic.ActionType.RIGHT_CLICK) {
                           ++var6;
                        }
                     }

                     var8.nextLoopAtNanos = var3;
                  }

                  var8.wasDown = var9;
                  if (!var8.loopSteps.isEmpty()) {
                     boolean var16 = isKeyDown(var0, var8.holdConditionKey);
                     if (!var16) {
                        var8.nextLoopAtNanos = 0L;
                     } else {
                        if (var8.nextLoopAtNanos == 0L || var3 - var8.nextLoopAtNanos > 250000000L) {
                           var8.nextLoopAtNanos = var3;
                        }

                        long var17 = Math.max(10000000L, var8.loopSleepMs * 1000000L);

                        for(int var13 = 0; var3 >= var8.nextLoopAtNanos && var13 < 3; var8.nextLoopAtNanos += var17) {
                           for(ScriptStep var15 : var8.loopSteps) {
                              if (var15.type == AhkScriptLogic.ActionType.SLOT) {
                                 switchSlot(var0, var15.slotIndex);
                              } else if (var15.type == AhkScriptLogic.ActionType.LEFT_CLICK) {
                                 ++var5;
                              } else if (var15.type == AhkScriptLogic.ActionType.RIGHT_CLICK) {
                                 ++var6;
                              }
                           }

                           ++var13;
                        }
                     }
                  }
               }

               return new FrameClickCounts(Math.min(4, var5), Math.min(4, var6));
            }
         } else {
            reset();
            return AhkScriptLogic.FrameClickCounts.NONE;
         }
      } else {
         reset();
         return AhkScriptLogic.FrameClickCounts.NONE;
      }
   }

   private static void checkAutoReload() {
      Path var0 = getScriptPath();

      try {
         if (!Files.exists(var0, new LinkOption[0])) {
            return;
         }

         FileTime var1 = Files.getLastModifiedTime(var0);
         if (lastLoadedModified == null || !var1.equals(lastLoadedModified)) {
            reloadFromDisk(false);
         }
      } catch (IOException var2) {
      }

   }

   private static void switchSlot(net.minecraft.client.MinecraftClient var0, int var1) {
      if (var0.player != null && var1 >= 0 && var1 < 9) {
         if (var0.player.getInventory().selectedSlot != var1) {
            var0.player.getInventory().selectedSlot = var1;
            net.minecraft.client.network.ClientPlayerInteractionManager var3 = var0.interactionManager;
            if (var3 instanceof KoparkaClientAccess) {
               KoparkaClientAccess var2 = (KoparkaClientAccess)var3;
               var2.p20n4k$syncSelectedSlot();
            }
         }

      }
   }

   private static List<ScriptRule> parseScript(String var0) {
      ArrayList var1 = new ArrayList();
      String[] var2 = var0.split("\\r?\\n");
      ScriptRule var3 = null;
      int var4 = 0;
      boolean var5 = false;
      int var6 = 0;

      for(String var10 : var2) {
         String var11 = stripComment(var10).trim();
         if (!var11.isEmpty() && !var11.startsWith("#")) {
            if (var3 == null) {
               Matcher var12 = HOTKEY_LINE.matcher(var11);
               if (var12.matches()) {
                  net.minecraft.client.util.InputUtil.Key var13 = parseKeyName(var12.group(1));
                  if (var13 != null && var13 != net.minecraft.client.util.InputUtil.UNKNOWN_KEY) {
                     var3 = new ScriptRule(var13);
                     var4 = 0;
                     var5 = false;
                     var6 = 0;
                     String var14 = var12.group(2).trim();
                     if (!var14.isEmpty()) {
                        if (var14.startsWith("{")) {
                           var4 += countBraces(var14);
                        } else {
                           parseStatement(var14, var3, false);
                           var1.add(var3);
                           var3 = null;
                        }
                     }
                  }
               }
            } else if (var11.equals("{")) {
               if (var5 && var6 == 0) {
                  var6 = 1;
               } else {
                  ++var4;
               }
            } else if (var11.equals("}")) {
               if (var5 && var6 > 0) {
                  --var6;
                  if (var6 == 0) {
                     var5 = false;
                  }
               } else if (var4 > 0) {
                  --var4;
                  if (var4 == 0) {
                     var1.add(var3);
                     var3 = null;
                     var5 = false;
                  }
               }
            } else {
               Matcher var15 = WHILE_GETKEY_PATTERN.matcher(var11);
               if (var15.find()) {
                  net.minecraft.client.util.InputUtil.Key var16 = parseKeyName(var15.group(1));
                  if (var16 != null && var16 != net.minecraft.client.util.InputUtil.UNKNOWN_KEY) {
                     var3.holdConditionKey = var16;
                  }

                  var5 = true;
                  var6 = var11.contains("{") ? 1 : 0;
               } else if (!var11.equalsIgnoreCase("return") && !var11.equals("}")) {
                  int var17 = countBraces(var11);
                  String var18 = var11.replace("{", "").replace("}", "").trim();
                  if (!var18.isEmpty()) {
                     parseStatement(var18, var3, var5);
                  }

                  if (var5) {
                     var6 += var17;
                     if (var6 <= 0) {
                        var6 = 0;
                        var5 = false;
                     }
                  } else {
                     var4 += var17;
                     if (var4 <= 0 && !var11.isEmpty() && var17 < 0) {
                        var1.add(var3);
                        var3 = null;
                     }
                  }
               } else if (var4 == 0 && !var5) {
                  var1.add(var3);
                  var3 = null;
               }
            }
         }
      }

      if (var3 != null) {
         var1.add(var3);
      }

      return var1;
   }

   private static void parseStatement(String var0, ScriptRule var1, boolean var2) {
      List var3 = var2 ? var1.loopSteps : var1.onceSteps;
      Matcher var4 = SEND_SLOT_PATTERN.matcher(var0);
      if (var4.matches()) {
         int var11 = Integer.parseInt(var4.group(1)) - 1;
         var3.add(new ScriptStep(AhkScriptLogic.ActionType.SLOT, var11));
      } else {
         Matcher var5 = SLOT_PATTERN.matcher(var0);
         if (var5.matches()) {
            int var12 = Integer.parseInt(var5.group(1)) - 1;
            var3.add(new ScriptStep(AhkScriptLogic.ActionType.SLOT, var12));
         } else {
            Matcher var6 = CLICK_PATTERN.matcher(var0);
            if (!var6.matches()) {
               Matcher var13 = SLEEP_PATTERN.matcher(var0);
               if (var13.matches()) {
                  double var14 = Double.parseDouble(var13.group(1));
                  var1.loopSleepMs = Math.max(10L, Math.round(var14));
               } else {
                  Matcher var8 = CPS_PATTERN.matcher(var0);
                  if (var8.matches()) {
                     double var9 = Math.max((double)1.0F, Math.min((double)40.0F, Double.parseDouble(var8.group(1))));
                     var1.loopSleepMs = Math.max(10L, Math.round((double)1000.0F / var9));
                  }

               }
            } else {
               String var7 = var6.group(1).toLowerCase(Locale.ROOT);
               if (!var7.contains("right") && !var7.contains("ppm") && !var7.contains("r")) {
                  var3.add(new ScriptStep(AhkScriptLogic.ActionType.LEFT_CLICK, -1));
               } else {
                  var3.add(new ScriptStep(AhkScriptLogic.ActionType.RIGHT_CLICK, -1));
               }

            }
         }
      }
   }

   private static int countBraces(String var0) {
      int var1 = 0;

      for(int var2 = 0; var2 < var0.length(); ++var2) {
         char var3 = var0.charAt(var2);
         if (var3 == '{') {
            ++var1;
         } else if (var3 == '}') {
            --var1;
         }
      }

      return var1;
   }

   private static String stripComment(String var0) {
      boolean var1 = false;
      char var2 = 0;

      for(int var3 = 0; var3 < var0.length(); ++var3) {
         char var4 = var0.charAt(var3);
         if ((var4 == '"' || var4 == '\'') && (var3 == 0 || var0.charAt(var3 - 1) != '\\')) {
            if (!var1) {
               var1 = true;
               var2 = var4;
            } else if (var2 == var4) {
               var1 = false;
            }
         } else if (!var1 && var4 == ';') {
            return var0.substring(0, var3);
         }
      }

      return var0;
   }

   private static net.minecraft.client.util.InputUtil.Key parseKeyName(String var0) {
      if (var0 == null) {
         return net.minecraft.client.util.InputUtil.UNKNOWN_KEY;
      } else {
         String var1 = var0.trim().toUpperCase(Locale.ROOT);
         if (var1.length() == 1) {
            char var2 = var1.charAt(0);
            if (var2 >= '0' && var2 <= '9') {
               return net.minecraft.client.util.InputUtil.Type.KEYSYM.createFromCode(48 + (var2 - 48));
            }

            if (var2 >= 'A' && var2 <= 'Z') {
               return net.minecraft.client.util.InputUtil.Type.KEYSYM.createFromCode(65 + (var2 - 65));
            }
         }

         net.minecraft.client.util.InputUtil.Key var10000;
         switch (var1) {
            case "LBUTTON":
            case "MOUSE1":
            case "M1":
               var10000 = net.minecraft.client.util.InputUtil.Type.MOUSE.createFromCode(0);
               break;
            case "RBUTTON":
            case "MOUSE2":
            case "M2":
               var10000 = net.minecraft.client.util.InputUtil.Type.MOUSE.createFromCode(1);
               break;
            case "MBUTTON":
            case "MOUSE3":
            case "M3":
               var10000 = net.minecraft.client.util.InputUtil.Type.MOUSE.createFromCode(2);
               break;
            case "XBUTTON1":
            case "MOUSE4":
            case "M4":
               var10000 = net.minecraft.client.util.InputUtil.Type.MOUSE.createFromCode(3);
               break;
            case "XBUTTON2":
            case "MOUSE5":
            case "M5":
               var10000 = net.minecraft.client.util.InputUtil.Type.MOUSE.createFromCode(4);
               break;
            case "SPACE":
               var10000 = net.minecraft.client.util.InputUtil.Type.KEYSYM.createFromCode(32);
               break;
            case "LSHIFT":
            case "SHIFT":
               var10000 = net.minecraft.client.util.InputUtil.Type.KEYSYM.createFromCode(340);
               break;
            case "LCONTROL":
            case "LCTRL":
            case "CTRL":
               var10000 = net.minecraft.client.util.InputUtil.Type.KEYSYM.createFromCode(341);
               break;
            case "LALT":
            case "ALT":
               var10000 = net.minecraft.client.util.InputUtil.Type.KEYSYM.createFromCode(342);
               break;
            case "TAB":
               var10000 = net.minecraft.client.util.InputUtil.Type.KEYSYM.createFromCode(258);
               break;
            case "CAPSLOCK":
               var10000 = net.minecraft.client.util.InputUtil.Type.KEYSYM.createFromCode(280);
               break;
            case "F1":
            case "F2":
            case "F3":
            case "F4":
            case "F5":
            case "F6":
            case "F7":
            case "F8":
            case "F9":
            case "F10":
            case "F11":
            case "F12":
               int var4 = Integer.parseInt(var1.substring(1));
               var10000 = net.minecraft.client.util.InputUtil.Type.KEYSYM.createFromCode(290 + (var4 - 1));
               break;
            default:
               var10000 = net.minecraft.client.util.InputUtil.UNKNOWN_KEY;
         }

         return var10000;
      }
   }

   private static boolean isKeyDown(net.minecraft.client.MinecraftClient var0, net.minecraft.client.util.InputUtil.Key var1) {
      if (var0 != null && var0.getWindow() != null && var1 != null && var1 != net.minecraft.client.util.InputUtil.UNKNOWN_KEY) {
         long var2 = var0.getWindow().getHandle();
         if (var1.getCategory() == net.minecraft.client.util.InputUtil.Type.KEYSYM) {
            return net.minecraft.client.util.InputUtil.isKeyPressed(var2, var1.getCode());
         } else if (var1.getCategory() == net.minecraft.client.util.InputUtil.Type.MOUSE) {
            return GLFW.glfwGetMouseButton(var2, var1.getCode()) == 1;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static enum ActionType {
      SLOT,
      LEFT_CLICK,
      RIGHT_CLICK;

      // $FF: synthetic method
      private static ActionType[] $values() {
         return new ActionType[]{SLOT, LEFT_CLICK, RIGHT_CLICK};
      }
   }

   public static record FrameClickCounts(int leftClicks, int rightClicks) {
      public static final FrameClickCounts NONE = new FrameClickCounts(0, 0);
   }

   private static final class ScriptRule {
      final net.minecraft.client.util.InputUtil.Key triggerKey;
      final List<ScriptStep> onceSteps = new ArrayList();
      final List<ScriptStep> loopSteps = new ArrayList();
      net.minecraft.client.util.InputUtil.Key holdConditionKey;
      long loopSleepMs = 45L;
      boolean wasDown;
      long nextLoopAtNanos;

      ScriptRule(net.minecraft.client.util.InputUtil.Key var1) {
         this.triggerKey = var1;
         this.holdConditionKey = var1;
      }
   }

   private static record ScriptStep(ActionType type, int slotIndex) {
   }
}
