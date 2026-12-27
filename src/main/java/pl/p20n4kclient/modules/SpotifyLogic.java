package pl.p20n4kclient.modules;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import net.minecraft.util.Util;
import pl.p20n4kclient.P20n4kClientState;

public final class SpotifyLogic {
   private static volatile SpotifySnapshot snapshot;
   private static volatile long lastSyncWallMs;
   private static volatile boolean pollerRunning;
   private static volatile Process workerProcess;
   private static volatile int generation;

   private SpotifyLogic() {
   }

   public static SpotifySnapshot getSnapshot() {
      return snapshot;
   }

   public static long getLastSyncWallMs() {
      return lastSyncWallMs;
   }

   public static String getConnectionStatusLabel() {
      SpotifySnapshot var0 = snapshot;
      if (!var0.connected()) {
         return "Oczekiwanie na Spotify...";
      } else if (var0.title().isBlank()) {
         return "Połączono (pauza)";
      } else {
         String var10000 = var0.playing() ? "Gra: " : "Pauza: ";
         return var10000 + var0.title();
      }
   }

   public static void onClientTick() {
      boolean var0 = P20n4kClientState.SPOTIFY_HUD.isRawEnabled();
      if (var0 && !pollerRunning) {
         startPoller();
      } else if (!var0 && pollerRunning) {
         stopPoller();
      }

   }

   public static synchronized void reconnect() {
      stopPoller();
      snapshot = SpotifyLogic.SpotifySnapshot.DISCONNECTED;
      startPoller();
   }

   public static void openSpotify() {
      try {
         net.minecraft.util.Util.getOperatingSystem().open("spotify:");
      } catch (Throwable var1) {
         net.minecraft.util.Util.getOperatingSystem().open("https://open.spotify.com");
      }

   }

   public static synchronized void startPoller() {
      if (!pollerRunning) {
         pollerRunning = true;
         int var0 = ++generation;
         Thread var1 = new Thread(() -> runPollLoop(var0), "p20n4k-spotify-poller");
         var1.setDaemon(true);
         var1.start();
      }
   }

   public static synchronized void stopPoller() {
      pollerRunning = false;
      ++generation;
      Process var0 = workerProcess;
      workerProcess = null;
      if (var0 != null) {
         try {
            var0.destroyForcibly();
         } catch (Throwable var2) {
         }
      }

   }

   private static void runPollLoop(int var0) {
      while(true) {
         if (pollerRunning && generation == var0) {
            Process var1 = null;

            try {
               boolean var2 = P20n4kClientState.SPOTIFY_SOURCE.getValue() == SpotifyLogic.SpotifySource.ALL_MEDIA;
               String var3 = buildPowerShellScript(var2);
               String var4 = Base64.getEncoder().encodeToString(var3.getBytes(StandardCharsets.UTF_16LE));
               ProcessBuilder var5 = new ProcessBuilder(new String[]{"powershell.exe", "-NoProfile", "-NonInteractive", "-ExecutionPolicy", "Bypass", "-EncodedCommand", var4});
               var5.redirectErrorStream(true);
               var1 = var5.start();
               workerProcess = var1;

               try {
                  var1.getOutputStream().close();
               } catch (Throwable var23) {
               }

               BufferedReader var6 = new BufferedReader(new InputStreamReader(var1.getInputStream(), StandardCharsets.UTF_8));

               try {
                  boolean var8 = var2;

                  String var7;
                  while(pollerRunning && generation == var0 && (var7 = var6.readLine()) != null) {
                     boolean var9 = P20n4kClientState.SPOTIFY_SOURCE.getValue() == SpotifyLogic.SpotifySource.ALL_MEDIA;
                     if (var9 != var8) {
                        break;
                     }

                     parseLine(var7);
                  }
               } catch (Throwable var24) {
                  try {
                     var6.close();
                  } catch (Throwable var22) {
                     var24.addSuppressed(var22);
                  }

                  throw var24;
               }

               var6.close();
            } catch (Throwable var25) {
            } finally {
               if (var1 != null) {
                  try {
                     var1.destroyForcibly();
                  } catch (Throwable var21) {
                  }
               }

               if (workerProcess == var1) {
                  workerProcess = null;
               }

            }

            if (!pollerRunning || generation != var0) {
               continue;
            }

            try {
               Thread.sleep(1500L);
               continue;
            } catch (InterruptedException var27) {
            }
         }

         return;
      }
   }

   private static void parseLine(String var0) {
      if (var0.startsWith("P20S\t")) {
         String[] var1 = var0.split("\t", -1);
         if (var1.length >= 7) {
            String var2 = var1[1].trim();
            String var3 = var1[2].trim();
            String var4 = var1[3].trim();
            long var5 = parseLongSafe(var1[4]);
            long var7 = parseLongSafe(var1[5]);
            String var9 = var1[6].trim();
            if ("NONE".equalsIgnoreCase(var2)) {
               snapshot = SpotifyLogic.SpotifySnapshot.DISCONNECTED;
               lastSyncWallMs = System.currentTimeMillis();
            } else {
               boolean var10 = "PLAYING".equalsIgnoreCase(var2);
               snapshot = new SpotifySnapshot(true, var10, var3, var4, var5, var7, var9);
               lastSyncWallMs = System.currentTimeMillis();
            }
         }
      }
   }

   private static long parseLongSafe(String var0) {
      try {
         return Math.max(0L, Long.parseLong(var0.trim()));
      } catch (NumberFormatException var2) {
         return 0L;
      }
   }

   private static String buildPowerShellScript(boolean var0) {
      return "$ProgressPreference = 'SilentlyContinue'\ntry { [Console]::OutputEncoding = [System.Text.Encoding]::UTF8 } catch {}\n$allowAll = %s\n$smtcReady = $false\n$mgr = $null\n$asTaskGeneric = $null\ntry {\n    Add-Type -AssemblyName System.Runtime.WindowsRuntime\n    foreach ($m in [System.WindowsRuntimeSystemExtensions].GetMethods()) {\n        if ($m.Name -eq 'AsTask' -and $m.GetParameters().Count -eq 1 -and $m.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation`1') {\n            $asTaskGeneric = $m; break\n        }\n    }\n    [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager, Windows.Media.Control, ContentType=WindowsRuntime] | Out-Null\n    $smtcReady = $true\n} catch {}\nfunction AwaitWinRt($op, $type) {\n    if ($op -eq $null) { return $null }\n    $m = $asTaskGeneric.MakeGenericMethod($type)\n    $t = $m.Invoke($null, @($op))\n    if ($t -ne $null -and $t.Wait(1500)) { return $t.Result }\n    return $null\n}\nwhile ($true) {\n    $emitted = $false\n    if ($smtcReady) {\n        try {\n            if ($mgr -eq $null) {\n                $mgr = AwaitWinRt ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager]::RequestAsync()) ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager])\n            }\n            if ($mgr -ne $null) {\n                $sessions = $mgr.GetSessions()\n                $chosen = $null\n                foreach ($s in $sessions) {\n                    $aid = [string]$s.SourceAppUserModelId\n                    if ($aid -match 'Spotify') { $chosen = $s; break }\n                }\n                if ($chosen -eq $null -and $allowAll) {\n                    $chosen = $mgr.GetCurrentSession()\n                    if ($chosen -eq $null -and $sessions.Count -gt 0) { $chosen = $sessions[0] }\n                }\n                if ($chosen -ne $null) {\n                    $props = AwaitWinRt ($chosen.TryGetMediaPropertiesAsync()) ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionMediaProperties])\n                    $pb = $chosen.GetPlaybackInfo()\n                    $tl = $chosen.GetTimelineProperties()\n                    $title = ([string]$props.Title) -replace \"[\\r\\n\\t]+\",\" \"\n                    $artist = ([string]$props.Artist) -replace \"[\\r\\n\\t]+\",\" \"\n                    $stStr = [string]$pb.PlaybackStatus\n                    $st = if ($stStr -eq 'Playing') { \"PLAYING\" } else { \"PAUSED\" }\n                    $pos = [long][Math]::Max(0, $tl.Position.TotalMilliseconds)\n                    $dur = [long][Math]::Max(0, $tl.EndTime.TotalMilliseconds)\n                    $appName = ([string]$chosen.SourceAppUserModelId) -replace \"[\\r\\n\\t]+\",\" \"\n                    if ($title -ne \"\" -or $artist -ne \"\") {\n                        Write-Output (\"P20S`t$st`t$artist`t$title`t$pos`t$dur`t$appName\")\n                        $emitted = $true\n                    }\n                }\n            }\n        } catch { $mgr = $null }\n    }\n    if (-not $emitted) {\n        $foundWin = $false\n        try {\n            foreach ($sp in [System.Diagnostics.Process]::GetProcessesByName(\"Spotify\")) {\n                $wt = ([string]$sp.MainWindowTitle) -replace \"[\\r\\n\\t]+\",\" \"\n                if ($wt -ne \"\") {\n                    $foundWin = $true\n                    if ($wt -eq \"Spotify\" -or $wt -eq \"Spotify Free\" -or $wt -eq \"Spotify Premium\") {\n                        Write-Output \"P20S`tPAUSED`t`tWstrzymano`t0`t0`tSpotify\"\n                    } elseif ($wt -match \"^(.*?)\\s-\\s(.+)$\") {\n                        $ar = $Matches[1].Trim()\n                        $ti = $Matches[2].Trim()\n                        Write-Output (\"P20S`tPLAYING`t$ar`t$ti`t0`t0`tSpotify\")\n                    } else {\n                        Write-Output (\"P20S`tPLAYING`tSpotify`t$wt`t0`t0`tSpotify\")\n                    }\n                    break\n                }\n            }\n        } catch {}\n        if (-not $foundWin -and $allowAll) {\n            try {\n                foreach ($bp in [System.Diagnostics.Process]::GetProcesses()) {\n                    $pn = $bp.ProcessName\n                    if ($pn -notmatch \"^(chrome|msedge|opera|brave|firefox|vivaldi)$\") { continue }\n                    $wt = ([string]$bp.MainWindowTitle) -replace \"[\\r\\n\\t]+\",\" \"\n                    if ($wt -eq \"\") { continue }\n                    if ($wt -match \"^(.+?)\\s-\\sYouTube\") {\n                        $ytTitle = $Matches[1].Trim()\n                        if ($ytTitle -ne \"\") {\n                            Write-Output (\"P20S`tPLAYING`tYouTube`t$ytTitle`t0`t0`t$pn\")\n                            $foundWin = $true\n                            break\n                        }\n                    } elseif ($wt -match \"^(.*?)\\s-\\s(.+?)\\s-\\s(Google Chrome|Microsoft Edge|Opera|Brave|Mozilla Firefox)$\" -and $wt -match \"Spotify\") {\n                        $ar = $Matches[1].Trim()\n                        $ti = $Matches[2].Trim()\n                        Write-Output (\"P20S`tPLAYING`t$ar`t$ti`t0`t0`t$pn\")\n                        $foundWin = $true\n                        break\n                    }\n                }\n            } catch {}\n        }\n        if (-not $foundWin) {\n            Write-Output \"P20S`tNONE`t`t`t0`t0`t\"\n        }\n    }\n    [Console]::Out.Flush()\n    Start-Sleep -Milliseconds 850\n}\n".formatted(var0 ? "$true" : "$false");
   }

   static {
      snapshot = SpotifyLogic.SpotifySnapshot.DISCONNECTED;
      lastSyncWallMs = 0L;
      pollerRunning = false;
      workerProcess = null;
      generation = 0;
   }

   public static enum SpotifyColorStyle {
      SPOTIFY_GREEN("Spotify Zielony"),
      CLIENT_THEME("Motyw klienta");

      private final String label;

      private SpotifyColorStyle(String var3) {
         this.label = var3;
      }

      public String getLabel() {
         return this.label;
      }

      // $FF: synthetic method
      private static SpotifyColorStyle[] $values() {
         return new SpotifyColorStyle[]{SPOTIFY_GREEN, CLIENT_THEME};
      }
   }

   public static record SpotifySnapshot(boolean connected, boolean playing, String artist, String title, long positionMs, long durationMs, String sourceName) {
      public static final SpotifySnapshot DISCONNECTED = new SpotifySnapshot(false, false, "", "", 0L, 0L, "");

      public long getInterpolatedPosMs(long var1, long var3) {
         if (this.playing && this.durationMs > 0L) {
            long var5 = Math.max(0L, var1 - var3);
            return Math.min(this.durationMs, this.positionMs + var5);
         } else {
            return Math.max(0L, this.positionMs);
         }
      }
   }

   public static enum SpotifySource {
      SPOTIFY_ONLY("Tylko Spotify"),
      ALL_MEDIA("Spotify + Przeglądarka");

      private final String label;

      private SpotifySource(String var3) {
         this.label = var3;
      }

      public String getLabel() {
         return this.label;
      }

      // $FF: synthetic method
      private static SpotifySource[] $values() {
         return new SpotifySource[]{SPOTIFY_ONLY, ALL_MEDIA};
      }
   }
}
