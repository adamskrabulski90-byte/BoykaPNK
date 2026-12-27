package pl.p20n4kclient.modules;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.SourceDataLine;

public final class P20n4kAudioUtil {
   private static final AtomicInteger BOUNDED_GEN = new AtomicInteger(0);

   private P20n4kAudioUtil() {
   }

   public static void stopBoundedAudio() {
      BOUNDED_GEN.incrementAndGet();
   }

   public static void playResourceAsync(String var0, float var1) {
      if (var0 != null && !var0.isBlank()) {
         float var2 = Math.max(0.05F, Math.min(1.0F, var1));
         Thread var3 = new Thread(() -> {
            try {
               InputStream var2x = P20n4kAudioUtil.class.getResourceAsStream(var0);

               label50: {
                  try {
                     if (var2x == null) {
                        break label50;
                     }

                     streamAudio(var2x, var2, 0.0F, 0L, -1);
                  } catch (Throwable var6) {
                     if (var2x != null) {
                        try {
                           var2x.close();
                        } catch (Throwable var5) {
                           var6.addSuppressed(var5);
                        }
                     }

                     throw var6;
                  }

                  if (var2x != null) {
                     var2x.close();
                  }

                  return;
               }

               if (var2x != null) {
                  var2x.close();
               }

            } catch (Throwable var7) {
            }
         }, "p20n4k-voice-audio");
         var3.setDaemon(true);
         var3.start();
      }
   }

   public static void playBoundedAsync(File var0, String var1, float var2, float var3, long var4) {
      float var6 = Math.max(0.05F, Math.min(1.0F, var2));
      int var7 = BOUNDED_GEN.incrementAndGet();
      Thread var8 = new Thread(() -> {
         try {
            if (var0 != null && var0.isFile()) {
               try {
                  FileInputStream var16 = new FileInputStream(var0);

                  try {
                     streamAudio(var16, var6, Math.max(0.0F, var3), var4, var7);
                  } catch (Throwable var12) {
                     try {
                        ((InputStream)var16).close();
                     } catch (Throwable var11) {
                        var12.addSuppressed(var11);
                     }

                     throw var12;
                  }

                  ((InputStream)var16).close();
                  return;
               } catch (Throwable var14) {
               }
            }

            if (var1 != null && !var1.isBlank()) {
               InputStream var7x = P20n4kAudioUtil.class.getResourceAsStream(var1);

               try {
                  if (var7x != null) {
                     streamAudio(var7x, var6, 0.0F, var4, var7);
                  }
               } catch (Throwable var13) {
                  if (var7x != null) {
                     try {
                        var7x.close();
                     } catch (Throwable var10) {
                        var13.addSuppressed(var10);
                     }
                  }

                  throw var13;
               }

               if (var7x != null) {
                  var7x.close();
               }
            }
         } catch (Throwable var15) {
         }

      }, "p20n4k-music-audio");
      var8.setDaemon(true);
      var8.start();
   }

   private static void streamAudio(InputStream var0, float var1, float var2, long var3, int var5) throws Exception {
      BufferedInputStream var6 = new BufferedInputStream(var0);

      try {
         AudioInputStream var7 = AudioSystem.getAudioInputStream(var6);

         try {
            AudioFormat var8 = var7.getFormat();
            if (var2 > 0.0F && var8.getFrameRate() > 0.0F && var8.getFrameSize() > 0) {
               long var9 = (long)Math.round(var2 * var8.getFrameRate()) * (long)var8.getFrameSize();
               long var11 = 0L;

               int var14;
               for(byte[] var13 = new byte[4096]; var11 < var9; var11 += (long)var14) {
                  var14 = var7.read(var13, 0, (int)Math.min((long)var13.length, var9 - var11));
                  if (var14 <= 0) {
                     break;
                  }
               }
            }

            long var25 = System.currentTimeMillis();
            DataLine.Info var26 = new DataLine.Info(SourceDataLine.class, var8);
            SourceDataLine var12 = (SourceDataLine)AudioSystem.getLine(var26);

            try {
               var12.open(var8);
               var12.start();
               byte[] var27 = new byte[4096];

               int var28;
               for(boolean var15 = var8.getSampleSizeInBits() == 16 && !var8.isBigEndian(); (var28 = var7.read(var27, 0, var27.length)) != -1 && (var5 < 0 || BOUNDED_GEN.get() == var5) && (var3 <= 0L || System.currentTimeMillis() - var25 < var3); var12.write(var27, 0, var28)) {
                  if (var15 && var1 < 0.99F) {
                     for(int var16 = 0; var16 + 1 < var28; var16 += 2) {
                        short var17 = (short)(var27[var16] & 255 | var27[var16 + 1] << 8);
                        short var18 = (short)Math.round((float)var17 * var1);
                        var27[var16] = (byte)(var18 & 255);
                        var27[var16 + 1] = (byte)(var18 >>> 8 & 255);
                     }
                  }
               }

               if (var5 >= 0 && BOUNDED_GEN.get() != var5) {
                  var12.flush();
               } else {
                  var12.drain();
               }
            } catch (Throwable var22) {
               if (var12 != null) {
                  try {
                     var12.close();
                  } catch (Throwable var21) {
                     var22.addSuppressed(var21);
                  }
               }

               throw var22;
            }

            if (var12 != null) {
               var12.close();
            }
         } catch (Throwable var23) {
            if (var7 != null) {
               try {
                  var7.close();
               } catch (Throwable var20) {
                  var23.addSuppressed(var20);
               }
            }

            throw var23;
         }

         if (var7 != null) {
            var7.close();
         }
      } catch (Throwable var24) {
         try {
            var6.close();
         } catch (Throwable var19) {
            var24.addSuppressed(var19);
         }

         throw var24;
      }

      var6.close();
   }
}
