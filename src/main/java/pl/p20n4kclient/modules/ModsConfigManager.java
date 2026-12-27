package pl.p20n4kclient.modules;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.util.Util;
import net.minecraft.client.MinecraftClient;
import pl.p20n4kclient.P20n4kConfig;

public final class ModsConfigManager {
   private ModsConfigManager() {
   }

   public static Path getConfigsDir() {
      net.minecraft.client.MinecraftClient var0 = net.minecraft.client.MinecraftClient.getInstance();
      Path var1 = var0 != null ? var0.runDirectory.toPath() : Path.of(".");
      Path var2 = var1.resolve("config").resolve("p20n4k-configs");

      try {
         Files.createDirectories(var2);
      } catch (IOException var4) {
      }

      return var2;
   }

   public static Path getModsDir() {
      net.minecraft.client.MinecraftClient var0 = net.minecraft.client.MinecraftClient.getInstance();
      Path var1 = var0 != null ? var0.runDirectory.toPath() : Path.of(".");
      Path var2 = var1.resolve("mods");

      try {
         Files.createDirectories(var2);
      } catch (IOException var4) {
      }

      return var2;
   }

   public static List<String> listConfigs() {
      ArrayList var0 = new ArrayList();
      Path var1 = getConfigsDir();

      try {
         Stream<Path> var2 = Files.list(var1);

         try {
            Stream var10000 = var2.filter((var0x) -> Files.isRegularFile(var0x, new LinkOption[0])).map((var0x) -> var0x.getFileName().toString()).filter((var0x) -> var0x.endsWith(".json")).sorted(String.CASE_INSENSITIVE_ORDER);
            Objects.requireNonNull(var0);
            var10000.forEach(var0::add);
         } catch (Throwable var6) {
            if (var2 != null) {
               try {
                  var2.close();
               } catch (Throwable var5) {
                  var6.addSuppressed(var5);
               }
            }

            throw var6;
         }

         if (var2 != null) {
            var2.close();
         }
      } catch (IOException var7) {
      }

      return var0;
   }

   public static boolean saveConfigProfile(String var0) {
      String var1 = sanitizeName(var0);
      if (var1.isEmpty()) {
         long var10000 = System.currentTimeMillis();
         var1 = "config-" + var10000 / 1000L;
      }

      if (!var1.endsWith(".json")) {
         var1 = var1 + ".json";
      }

      P20n4kConfig.save();
      Path var2 = getMainConfigPath();
      Path var3 = getConfigsDir().resolve(var1);

      try {
         if (Files.exists(var2, new LinkOption[0])) {
            Files.writeString(var3, Files.readString(var2, StandardCharsets.UTF_8), StandardCharsets.UTF_8);
            return true;
         }
      } catch (IOException var5) {
      }

      return false;
   }

   public static boolean loadConfigProfile(String var0) {
      if (var0 != null && !var0.isBlank()) {
         Path var1 = getConfigsDir().resolve(var0);
         Path var2 = getMainConfigPath();

         try {
            if (Files.exists(var1, new LinkOption[0])) {
               Files.createDirectories(var2.getParent());
               Files.writeString(var2, Files.readString(var1, StandardCharsets.UTF_8), StandardCharsets.UTF_8);
               P20n4kConfig.load();
               return true;
            }
         } catch (IOException var4) {
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean deleteConfigProfile(String var0) {
      if (var0 != null && !var0.isBlank()) {
         try {
            return Files.deleteIfExists(getConfigsDir().resolve(var0));
         } catch (IOException var2) {
            return false;
         }
      } else {
         return false;
      }
   }

   public static List<ModEntry> listMods() {
      ArrayList var0 = new ArrayList();
      Path var1 = getModsDir();

      try {
         Stream<Path> var2 = Files.list(var1);

         try {
            var2.filter((var0x) -> Files.isRegularFile(var0x, new LinkOption[0])).forEach((var1x) -> {
               String p20name = var1x.getFileName().toString();
               if (p20name.endsWith(".jar")) {
                  var0.add(new ModEntry(p20name, true));
               } else if (p20name.endsWith(".jar.disabled")) {
                  var0.add(new ModEntry(p20name, false));
               }

            });
         } catch (Throwable var6) {
            if (var2 != null) {
               try {
                  var2.close();
               } catch (Throwable var5) {
                  var6.addSuppressed(var5);
               }
            }

            throw var6;
         }

         if (var2 != null) {
            var2.close();
         }
      } catch (IOException var7) {
      }

      var0.sort(Comparator.comparing(ModEntry::fileName, String.CASE_INSENSITIVE_ORDER));
      return var0;
   }

   public static boolean toggleMod(ModEntry var0) {
      if (var0 == null) {
         return false;
      } else {
         Path var1 = getModsDir();
         Path var2 = var1.resolve(var0.fileName());
         String var3 = var0.enabled() ? var0.fileName() + ".disabled" : var0.fileName().substring(0, var0.fileName().length() - ".disabled".length());
         Path var4 = var1.resolve(var3);

         try {
            Files.move(var2, var4);
            return true;
         } catch (IOException var6) {
            return false;
         }
      }
   }

   public static void openConfigsFolder() {
      net.minecraft.util.Util.getOperatingSystem().open(getConfigsDir().toFile());
   }

   public static void openModsFolder() {
      net.minecraft.util.Util.getOperatingSystem().open(getModsDir().toFile());
   }

   private static Path getMainConfigPath() {
      net.minecraft.client.MinecraftClient var0 = net.minecraft.client.MinecraftClient.getInstance();
      Path var1 = var0 != null ? var0.runDirectory.toPath() : Path.of(".");
      return var1.resolve("config").resolve("p20n4k-client.json");
   }

   private static String sanitizeName(String var0) {
      return var0 == null ? "" : var0.trim().replaceAll("[^a-zA-Z0-9._-]", "_");
   }

   public static record ModEntry(String fileName, boolean enabled) {
      public String displayName() {
         String var1 = this.fileName;
         if (var1.endsWith(".disabled")) {
            var1 = var1.substring(0, var1.length() - ".disabled".length());
         }

         if (var1.endsWith(".jar")) {
            var1 = var1.substring(0, var1.length() - ".jar".length());
         }

         return var1;
      }
   }
}
