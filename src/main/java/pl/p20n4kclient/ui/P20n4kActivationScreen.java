package pl.p20n4kclient.ui;

import java.io.BufferedInputStream;
import java.io.InputStream;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.SourceDataLine;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.text.Text;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.sound.SoundEvents;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import pl.p20n4kclient.P20n4kActivationLogic;
import pl.p20n4kclient.P20n4kClientState;
import pl.p20n4kclient.P20n4kConfig;
import pl.p20n4kclient.modules.P20n4kAudioUtil;

public class P20n4kActivationScreen extends net.minecraft.client.gui.screen.Screen {
   @Override
   public void blur() {
   }

   private static final int CARD_BG = -334952179;
   private static final int HEADER_BG = -15724264;
   private static final int TEXT_WHITE = -657155;
   private static final int TEXT_MUTED = -6115385;
   private static final float BREACH_DURATION_SEC = 11.2F;
   private static final float CLOWN_PHASE_SEC = 5.8F;
   private static final String[] BREACH_LOG_LINES = new String[]{"> ERROR 0xDEAD: ZŁY KOD PO RAZ 2!", "> p20n4k DOSTAJE WSZYSTKIE DANE Z TWOJEGO KOMPUTERA!", "> KOPIOWANIE SESJI I HASEŁ... [100% FAKE PRANK]", "> PRZESYŁANIE DO: PODZIEMIA // p20n4k boss...", "> HAHAHAHA! KLAUN PRZEJĄŁ KOMPUTER!", "> ERROR 0xDEAD: Zamykanie Minecrafta za: 1s..."};
   private net.minecraft.client.gui.widget.TextFieldWidget codeField;
   private String errorMessage;
   private long errorUntilMs;
   private float shakeTime;
   private long lastNs;
   private boolean wasLockedOut;
   private boolean breachActive;
   private float breachElapsedSec;
   private int breachSoundStage;
   private boolean stopScheduled;
   private boolean successActive;
   private float successElapsedSec;
   private static final float SUCCESS_DURATION_SEC = 3.6F;
   private int btnX;
   private int btnY;
   private int btnW;
   private int btnH;

   public P20n4kActivationScreen() {
      super(net.minecraft.text.Text.literal("p20n4k client — Aktywacja"));
   }

   public boolean shouldCloseOnEsc() {
      return false;
   }

   protected void init() {
      super.init();
      this.lastNs = System.nanoTime();
      int var1 = Math.min(320, this.width - 24);
      short var2 = 164;
      int var3 = (this.width - var1) / 2;
      int var4 = (this.height - var2) / 2;
      this.codeField = new net.minecraft.client.gui.widget.TextFieldWidget(this.textRenderer, var3 + 22, var4 + 76, var1 - 44, 20, net.minecraft.text.Text.literal("Kod aktywacyjny"));
      this.codeField.setMaxLength(64);
      boolean var5 = P20n4kActivationLogic.isLockedOut();
      this.wasLockedOut = var5;
      this.codeField.setEditable(!var5 && !this.breachActive);
      this.codeField.setVisible(!this.breachActive);
      this.codeField.setPlaceholder(net.minecraft.text.Text.literal(var5 ? "Blokada aktywacji..." : "Wpisz kod aktywacyjny..."));
      this.addDrawableChild(this.codeField);
      if (!this.breachActive) {
         this.setInitialFocus(this.codeField);
      }

   }

   public void render(net.minecraft.client.gui.DrawContext var1, int var2, int var3, float var4) {
      long var5 = System.nanoTime();
      float var7 = this.lastNs == 0L ? 0.016F : Math.min(0.05F, Math.max(0.001F, (float)(var5 - this.lastNs) / 1.0E9F));
      this.lastNs = var5;
      if (this.breachActive) {
         this.renderBreachTakeover(var1, var7);
      } else if (this.successActive) {
         this.renderSuccessTransition(var1, var7);
      } else {
         if (this.shakeTime > 0.0F) {
            this.shakeTime = Math.max(0.0F, this.shakeTime - var7 * 4.5F);
         }

         long var8 = P20n4kActivationLogic.getRemainingLockoutMs();
         boolean var10 = var8 > 0L;
         long var11 = var10 ? (var8 + 999L) / 1000L : 0L;
         if (this.codeField != null) {
            this.codeField.setEditable(!var10);
            this.codeField.setPlaceholder(net.minecraft.text.Text.literal(var10 ? "Zablokowano na " + var11 + "s..." : "Wpisz kod aktywacyjny..."));
         }

         if (this.wasLockedOut && !var10) {
            this.errorMessage = null;
            P20n4kConfig.save();
         }

         this.wasLockedOut = var10;
         P20n4kBackgroundRenderer.renderMenuBackground(var1, this.width, this.height, false);
         HudTheme var13 = P20n4kClientState.hudTheme;
         int var14 = Math.min(320, this.width - 24);
         short var15 = 164;
         int var16 = this.shakeTime > 0.0F ? Math.round((float)Math.sin((double)this.shakeTime * Math.PI * (double)6.0F) * 5.0F * this.shakeTime) : 0;
         int var17 = (this.width - var14) / 2 + var16;
         int var18 = (this.height - var15) / 2;
         if (this.codeField != null) {
            this.codeField.setX(var17 + 22);
            this.codeField.setY(var18 + 76);
         }

         P20n4kRenderUtil.fillRoundedRect(var1, (float)var17, (float)var18, (float)var14, (float)var15, 10.0F, -334952179);
         P20n4kRenderUtil.drawRoundedBorder(var1, (float)var17, (float)var18, (float)var14, (float)var15, 10.0F, 1.2F, var10 ? -46244 : var13.getSecondaryColor());
         P20n4kRenderUtil.fillRoundedRect(var1, (float)(var17 + 2), (float)(var18 + 2), (float)(var14 - 4), 40.0F, 8.0F, -15724264);
         P20n4kRenderUtil.fillRoundedRectGradientH(var1, (float)(var17 + 14), (float)(var18 + 2), (float)(var14 - 28), 2.5F, 1.2F, var13.getPrimaryColor(), var13.getSecondaryColor());
         P20n4kRenderUtil.drawGuiImage(var1, P20n4kRenderUtil.AVATAR_TEX, var17 + 10, var18 + 9, 26, 26);
         P20n4kRenderUtil.drawRoundedBorder(var1, (float)var17 + 10.0F, (float)var18 + 9.0F, 26.0F, 26.0F, 4.0F, 0.9F, var13.getSecondaryColor());
         float var19 = (float)P20n4kRenderUtil.getTextWidth(this.textRenderer, "PODZIEMIA", 1.22F);
         float var20 = (float)var17 + (float)var14 * 0.5F - var19 * 0.5F + 8.0F;
         P20n4kRenderUtil.drawGradientText(var1, this.textRenderer, "PODZIEMIA", var20, (float)var18 + 10.0F, 1.22F, var13, false);
         P20n4kRenderUtil.drawCenteredText(var1, this.textRenderer, "p20n4k  •  CUSTOM CLIENT", (float)var17 + (float)var14 * 0.5F + 8.0F, (float)var18 + 28.0F, 0.8F, var13.getSecondaryColor(), false);
         String var21 = var10 ? "Wpisano błędny kod — blokada 1 min" : (P20n4kActivationLogic.getWrongAttempts() >= 1 ? "UWAGA: Ostatnia próba przed zamknięciem MC!" : "Podaj kod aktywacyjny, aby odblokować MC");
         int var22 = var10 ? -34171 : (P20n4kActivationLogic.getWrongAttempts() >= 1 ? -18355 : -6115385);
         P20n4kRenderUtil.drawCenteredText(var1, this.textRenderer, var21, (float)var17 + (float)var14 * 0.5F, (float)var18 + 55.0F, 0.88F, var22, false);
         if (var10) {
            String var23 = String.format("Odblokowanie za: %02d:%02d (%ds)", var11 / 60L, var11 % 60L, var11);
            P20n4kRenderUtil.drawCenteredText(var1, this.textRenderer, var23, (float)var17 + (float)var14 * 0.5F, (float)var18 + 102.0F, 0.86F, -46244, false);
         } else if (this.errorMessage != null && System.currentTimeMillis() < this.errorUntilMs) {
            P20n4kRenderUtil.drawCenteredText(var1, this.textRenderer, this.errorMessage, (float)var17 + (float)var14 * 0.5F, (float)var18 + 102.0F, 0.84F, -46244, false);
         } else {
            P20n4kRenderUtil.drawCenteredText(var1, this.textRenderer, "TikTok: @p20n4k  •  YouTube: @p20n4k", (float)var17 + (float)var14 * 0.5F, (float)var18 + 102.0F, 0.8F, -14289682, false);
         }

         this.btnW = var14 - 44;
         this.btnH = 24;
         this.btnX = var17 + 22;
         this.btnY = var18 + 122;
         boolean var27 = !var10 && var2 >= this.btnX && var2 < this.btnX + this.btnW && var3 >= this.btnY && var3 < this.btnY + this.btnH;
         int var24 = var10 ? -14019040 : (var27 ? P20n4kRenderUtil.lerpColor(-14734780, var13.getPrimaryColor(), 0.65F) : P20n4kRenderUtil.lerpColor(-15064522, var13.getPrimaryColor(), 0.42F));
         int var25 = var10 ? -46244 : var13.getSecondaryColor();
         String var26 = var10 ? "Zablokowano (" + var11 + "s)" : "Aktywuj i odblokuj";
         P20n4kRenderUtil.fillRoundedRect(var1, (float)this.btnX, (float)this.btnY, (float)this.btnW, (float)this.btnH, 7.0F, var24);
         P20n4kRenderUtil.drawRoundedBorder(var1, (float)this.btnX, (float)this.btnY, (float)this.btnW, (float)this.btnH, 7.0F, 1.1F, var25);
         P20n4kRenderUtil.drawCenteredText(var1, this.textRenderer, var26, (float)this.btnX + (float)this.btnW * 0.5F, (float)this.btnY + 8.0F, 0.95F, var10 ? -25435 : -657155, false);
         super.render(var1, var2, var3, var4);
      }
   }

   private void renderBreachTakeover(net.minecraft.client.gui.DrawContext var1, float var2) {
      this.breachElapsedSec += var2;
      float var3 = this.breachElapsedSec;
      float var4 = Math.min(1.0F, var3 / 11.2F);
      boolean var5 = var3 >= 5.8F;
      if (this.breachSoundStage == 0) {
         this.breachSoundStage = 1;
         playBreachClownAudioAsync();
      }

      float var6 = 0.5F + 0.5F * (float)Math.sin((double)(var3 * (var5 ? 28.0F : 20.0F)));
      var1.fill(0, 0, this.width, this.height, var6 > 0.72F ? -14810101 : -16317948);

      for(int var7 = 0; var7 < 16; ++var7) {
         int var8 = Math.round(((float)(var7 * 47) + var3 * 210.0F) % (float)Math.max(40, this.height));
         int var9 = var7 % 3 + 1;
         int var10 = var5 ? (var7 % 2 == 0 ? 1157571157 : 872410658) : (var7 % 2 == 0 ? 1157570104 : 654245973);
         var1.fill(0, var8, this.width, Math.min(this.height, var8 + var9), var10);
      }

      float var32 = var5 ? 3.5F + 5.5F * var4 : 2.0F + 3.0F * var4;
      int var33 = Math.round((float)Math.sin((double)(var3 * 53.0F)) * var32);
      int var34 = Math.round((float)Math.cos((double)(var3 * 41.0F)) * var32 * 0.6F);
      int var35 = Math.min(376, this.width - 20);
      short var11 = 228;
      int var12 = (this.width - var35) / 2 + var33;
      int var13 = (this.height - var11) / 2 + var34;
      P20n4kRenderUtil.fillRoundedRect(var1, (float)var12, (float)var13, (float)var35, (float)var11, 10.0F, -15662071);
      int var14 = P20n4kRenderUtil.lerpColor(-57800, var5 ? -12288 : -38400, var6);
      P20n4kRenderUtil.drawRoundedBorder(var1, (float)var12, (float)var13, (float)var35, (float)var11, 10.0F, 1.8F, var14);
      boolean var15 = (int)(var3 * 8.0F) % 2 == 0;
      P20n4kRenderUtil.fillRoundedRect(var1, (float)(var12 + 10), (float)(var13 + 10), (float)(var35 - 20), 22.0F, 6.0F, var15 ? -7599333 : -11598320);
      String var16 = var5 ? "HAHAHA! p20n4k MA WSZYSTKIE DANE!" : "CRITICAL ERROR // p20n4k DATA BREACH";
      P20n4kRenderUtil.drawCenteredText(var1, this.textRenderer, var16, (float)var12 + (float)var35 * 0.5F, (float)var13 + 16.5F, 0.96F, var15 ? -1 : -30572, false);
      float var17 = (float)var12 + (float)var35 * 0.5F;
      float var18 = (float)var13 + 72.0F;
      float var19 = 1.0F + (var5 ? 0.12F * Math.abs((float)Math.sin((double)(var3 * 14.0F))) : 0.08F * (float)Math.sin((double)(var3 * 12.0F)));
      if (var5) {
         drawLaughingClownFace(var1, var17, var18, 27.0F * var19, var3);
         float var20 = (float)Math.sin((double)(var3 * 20.0F)) * 4.0F;
         P20n4kRenderUtil.drawCenteredText(var1, this.textRenderer, "HAHA!", var17 - 58.0F, var18 - 12.0F + var20, 0.92F, -12288, false);
         P20n4kRenderUtil.drawCenteredText(var1, this.textRenderer, "HEHE!", var17 + 58.0F, var18 - 8.0F - var20, 0.92F, -46244, false);
      } else {
         drawAngryFace(var1, var17, var18, 27.0F * var19, var3);
      }

      int var36 = var12 + 14;
      int var21 = var13 + 110;
      int var22 = var35 - 28;
      byte var23 = 80;
      P20n4kRenderUtil.fillRoundedRect(var1, (float)var36, (float)var21, (float)var22, (float)var23, 6.0F, -16252411);
      P20n4kRenderUtil.drawRoundedBorder(var1, (float)var36, (float)var21, (float)var22, (float)var23, 6.0F, 1.0F, -10612192);
      int var24;
      if (var5) {
         var24 = Math.min(BREACH_LOG_LINES.length, 5 + (int)((var3 - 5.8F) / 2.2F));
      } else {
         var24 = Math.min(4, 1 + (int)(var3 / 1.35F));
      }

      for(int var25 = 0; var25 < var24; ++var25) {
         String var26 = BREACH_LOG_LINES[var25];
         if (var25 == BREACH_LOG_LINES.length - 1) {
            int var27 = Math.max(0, (int)Math.ceil((double)(11.2F - var3)));
            var26 = "> ERROR 0xDEAD: Zamykanie Minecrafta za: " + var27 + "s...";
         }

         int var39 = var25 == 4 ? -12288 : (var25 == var24 - 1 ? -46244 : (var25 <= 1 ? -30572 : -12976248));
         P20n4kRenderUtil.drawText(var1, this.textRenderer, var26, (float)var36 + 8.0F, (float)var21 + 7.0F + (float)var25 * 11.5F, 0.78F, var39, false);
      }

      int var37 = var12 + 14;
      int var38 = var13 + 198;
      int var40 = var35 - 28;
      byte var28 = 12;
      P20n4kRenderUtil.fillRoundedRect(var1, (float)var37, (float)var38, (float)var40, (float)var28, 4.0F, -14153456);
      float var29 = Math.max(8.0F, (float)var40 * var4);
      P20n4kRenderUtil.fillRoundedRectGradientH(var1, (float)var37, (float)var38, var29, (float)var28, 4.0F, -57800, var5 ? -12288 : -34304);
      int var30 = Math.min(100, Math.round(var4 * 100.0F));
      String var31 = var5 ? "CLOWN LAUGH MODE: " + var30 + "%" : "PRZESYŁANIE DANYCH: " + var30 + "%";
      P20n4kRenderUtil.drawCenteredText(var1, this.textRenderer, var31, (float)var12 + (float)var35 * 0.5F, (float)var38 + 2.5F, 0.78F, -1, false);
      if (var3 >= 11.2F && !this.stopScheduled) {
         this.stopScheduled = true;
         P20n4kActivationLogic.resetAfterSecondFail();
         P20n4kConfig.save();
         if (this.client != null) {
            this.client.scheduleStop();
         }
      }

   }

   private static void playBreachClownAudioAsync() {
      Thread var0 = new Thread(() -> {
         try {
            InputStream p20in = P20n4kActivationScreen.class.getResourceAsStream("/assets/p20n4kclient/sounds/breach_clown.wav");

            label123: {
               try {
                  if (p20in == null) {
                     break label123;
                  }

                  BufferedInputStream var1 = new BufferedInputStream(p20in);

                  try {
                     AudioInputStream var2 = AudioSystem.getAudioInputStream(var1);

                     try {
                        AudioFormat var3 = var2.getFormat();
                        DataLine.Info var4 = new DataLine.Info(SourceDataLine.class, var3);
                        SourceDataLine var5 = (SourceDataLine)AudioSystem.getLine(var4);

                        try {
                           var5.open(var3);
                           var5.start();
                           byte[] var6 = new byte[4096];

                           int var7;
                           while((var7 = var2.read(var6, 0, var6.length)) != -1) {
                              var5.write(var6, 0, var7);
                           }

                           var5.drain();
                        } catch (Throwable var12) {
                           if (var5 != null) {
                              try {
                                 var5.close();
                              } catch (Throwable var11) {
                                 var12.addSuppressed(var11);
                              }
                           }

                           throw var12;
                        }

                        if (var5 != null) {
                           var5.close();
                        }
                     } catch (Throwable var13) {
                        if (var2 != null) {
                           try {
                              var2.close();
                           } catch (Throwable var10) {
                              var13.addSuppressed(var10);
                           }
                        }

                        throw var13;
                     }

                     if (var2 != null) {
                        var2.close();
                     }
                  } catch (Throwable var14) {
                     try {
                        var1.close();
                     } catch (Throwable var9) {
                        var14.addSuppressed(var9);
                     }

                     throw var14;
                  }

                  var1.close();
               } catch (Throwable var15) {
                  if (p20in != null) {
                     try {
                        p20in.close();
                     } catch (Throwable var8) {
                        var15.addSuppressed(var8);
                     }
                  }

                  throw var15;
               }

               if (p20in != null) {
                  p20in.close();
               }

               return;
            }

            if (p20in != null) {
               p20in.close();
            }

         } catch (Throwable var16) {
         }
      }, "p20n4k-breach-audio");
      var0.setDaemon(true);
      var0.start();
   }

   private static void drawLaughingClownFace(net.minecraft.client.gui.DrawContext var0, float var1, float var2, float var3, float var4) {
      float var5 = 0.5F + 0.5F * (float)Math.sin((double)(var4 * 20.0F));
      P20n4kRenderUtil.fillCircle(var0, var1, var2, var3 + 6.0F, P20n4kRenderUtil.lerpColor(1727995448, -1711288320, var5));
      P20n4kRenderUtil.fillCircle(var0, var1 - var3 * 0.92F, var2 - var3 * 0.25F, var3 * 0.34F, -56259);
      P20n4kRenderUtil.fillCircle(var0, var1 + var3 * 0.92F, var2 - var3 * 0.25F, var3 * 0.34F, -56259);
      P20n4kRenderUtil.fillCircle(var0, var1 - var3 * 0.85F, var2 + var3 * 0.12F, var3 * 0.26F, -30720);
      P20n4kRenderUtil.fillCircle(var0, var1 + var3 * 0.85F, var2 + var3 * 0.12F, var3 * 0.26F, -30720);
      P20n4kRenderUtil.fillCircle(var0, var1, var2, var3, -527627);
      float var6 = var3 * 0.38F;
      float var7 = var2 - var3 * 0.14F;
      P20n4kRenderUtil.fillCircle(var0, var1 - var6, var7, var3 * 0.21F, -14887681);
      P20n4kRenderUtil.fillCircle(var0, var1 + var6, var7, var3 * 0.21F, -14887681);
      P20n4kRenderUtil.fillCircle(var0, var1 - var6, var7, var3 * 0.1F, -15596014);
      P20n4kRenderUtil.fillCircle(var0, var1 + var6, var7, var3 * 0.1F, -15596014);
      P20n4kRenderUtil.fillCircle(var0, var1 - var6 + 1.0F, var7 - 1.0F, var3 * 0.04F, -56259);
      P20n4kRenderUtil.fillCircle(var0, var1 + var6 + 1.0F, var7 - 1.0F, var3 * 0.04F, -56259);
      P20n4kRenderUtil.drawLine(var0, var1 - var3 * 0.62F, var2 - var3 * 0.48F, var1 - var3 * 0.16F, var2 - var3 * 0.3F, 2.8F, -57800, -57800);
      P20n4kRenderUtil.drawLine(var0, var1 + var3 * 0.62F, var2 - var3 * 0.48F, var1 + var3 * 0.16F, var2 - var3 * 0.3F, 2.8F, -57800, -57800);
      float var8 = var3 * (0.14F + 0.1F * Math.abs((float)Math.sin((double)(var4 * 22.0F))));
      float var9 = var1 - var3 * 0.56F;
      float var10 = var1 + var3 * 0.56F;
      float var11 = var2 + var3 * 0.18F;
      float var12 = var2 + var3 * 0.42F + var8;
      P20n4kRenderUtil.drawLine(var0, var9, var11, var1 - var3 * 0.22F, var12, 3.6F, -57800, -57800);
      P20n4kRenderUtil.drawLine(var0, var1 - var3 * 0.22F, var12, var1 + var3 * 0.22F, var12, 3.6F, -57800, -57800);
      P20n4kRenderUtil.drawLine(var0, var1 + var3 * 0.22F, var12, var10, var11, 3.6F, -57800, -57800);
      P20n4kRenderUtil.drawLine(var0, var9, var11, var10, var11, 2.0F, -1, -1);
      P20n4kRenderUtil.fillCircle(var0, var1, var2 + var3 * 0.05F, var3 * 0.2F, -60112);
      P20n4kRenderUtil.fillCircle(var0, var1 - var3 * 0.05F, var2, var3 * 0.06F, -20294);
   }

   private static void drawAngryFace(net.minecraft.client.gui.DrawContext var0, float var1, float var2, float var3, float var4) {
      float var5 = 0.5F + 0.5F * (float)Math.sin((double)(var4 * 14.0F));
      int var6 = P20n4kRenderUtil.lerpColor(1442782776, -1711341534, var5);
      P20n4kRenderUtil.fillCircle(var0, var1, var2, var3 + 5.0F, var6);
      P20n4kRenderUtil.fillCircle(var0, var1, var2, var3, -14022898);
      P20n4kRenderUtil.fillCircle(var0, var1, var2, var3 - 2.2F, -15334391);
      float var7 = var3 * 0.38F;
      float var8 = var2 - var3 * 0.08F;
      P20n4kRenderUtil.fillCircle(var0, var1 - var7, var8, var3 * 0.16F, -56259);
      P20n4kRenderUtil.fillCircle(var0, var1 + var7, var8, var3 * 0.16F, -56259);
      P20n4kRenderUtil.fillCircle(var0, var1 - var7, var8, var3 * 0.06F, -1);
      P20n4kRenderUtil.fillCircle(var0, var1 + var7, var8, var3 * 0.06F, -1);
      float var9 = var3 * 0.62F;
      float var10 = var3 * 0.14F;
      float var11 = var2 - var3 * 0.42F;
      float var12 = var2 - var3 * 0.18F;
      P20n4kRenderUtil.drawLine(var0, var1 - var9, var11, var1 - var10, var12, 3.2F, -53688, -28516);
      P20n4kRenderUtil.drawLine(var0, var1 + var9, var11, var1 + var10, var12, 3.2F, -53688, -28516);
      float var13 = var1 - var3 * 0.48F;
      float var14 = var1 - var3 * 0.18F;
      float var15 = var1 + var3 * 0.18F;
      float var16 = var1 + var3 * 0.48F;
      float var17 = var2 + var3 * 0.46F;
      float var18 = var2 + var3 * 0.25F;
      P20n4kRenderUtil.drawLine(var0, var13, var17, var14, var18, 2.8F, -56259, -43670);
      P20n4kRenderUtil.drawLine(var0, var14, var18, var15, var18, 2.8F, -43670, -43670);
      P20n4kRenderUtil.drawLine(var0, var15, var18, var16, var17, 2.8F, -43670, -56259);
   }

   private void tryActivate() {
      if (!this.breachActive) {
         long var1 = P20n4kActivationLogic.getRemainingLockoutMs();
         if (var1 > 0L) {
            long var5 = (var1 + 999L) / 1000L;
            this.errorMessage = "Blokada aktywacji: odczekaj " + var5 + "s";
            this.errorUntilMs = System.currentTimeMillis() + 2000L;
            this.shakeTime = 1.0F;
            if (this.client != null) {
               this.client.getSoundManager().play(net.minecraft.client.sound.PositionedSoundInstance.master(net.minecraft.sound.SoundEvents.ENTITY_VILLAGER_NO, 1.0F));
            }

         } else {
            String var3 = this.codeField != null ? this.codeField.getText() : "";
            if (var3.trim().isEmpty()) {
               this.errorMessage = "Wpisz kod aktywacyjny!";
               this.errorUntilMs = System.currentTimeMillis() + 2500L;
               this.shakeTime = 1.0F;
               if (this.client != null) {
                  this.client.getSoundManager().play(net.minecraft.client.sound.PositionedSoundInstance.master(net.minecraft.sound.SoundEvents.ENTITY_VILLAGER_NO, 1.0F));
               }

            } else if (P20n4kActivationLogic.isValidCode(var3)) {
               P20n4kActivationLogic.clearLockout();
               P20n4kClientState.setActivated(true);
               P20n4kConfig.save();
               this.successActive = true;
               this.successElapsedSec = 0.0F;
               if (this.codeField != null) {
                  this.codeField.setEditable(false);
                  this.codeField.setVisible(false);
               }

               if (this.client != null) {
                  this.client.getSoundManager().play(net.minecraft.client.sound.PositionedSoundInstance.master(net.minecraft.sound.SoundEvents.ENTITY_PLAYER_LEVELUP, 0.9F));
               }

               P20n4kAudioUtil.playResourceAsync("/assets/p20n4kclient/sounds/activation_welcome_pl.wav", 0.95F);
            } else {
               int var4 = P20n4kActivationLogic.recordWrongAttempt();
               if (var4 >= 2) {
                  this.breachActive = true;
                  this.breachElapsedSec = 0.0F;
                  this.breachSoundStage = 0;
                  this.stopScheduled = false;
                  if (this.codeField != null) {
                     this.codeField.setText("");
                     this.codeField.setEditable(false);
                     this.codeField.setVisible(false);
                  }

                  P20n4kConfig.save();
               } else {
                  P20n4kConfig.save();
                  if (this.codeField != null) {
                     this.codeField.setText("");
                     this.codeField.setEditable(false);
                  }

                  this.wasLockedOut = true;
                  this.errorMessage = "Zły kod! Blokada na 60 sekund!";
                  this.errorUntilMs = System.currentTimeMillis() + 60000L;
                  this.shakeTime = 1.0F;
                  if (this.client != null) {
                     this.client.getSoundManager().play(net.minecraft.client.sound.PositionedSoundInstance.master(net.minecraft.sound.SoundEvents.ENTITY_VILLAGER_NO, 1.0F));
                  }

               }
            }
         }
      }
   }

   private void renderSuccessTransition(net.minecraft.client.gui.DrawContext var1, float var2) {
      this.successElapsedSec += var2;
      float var3 = this.successElapsedSec;
      float var4 = Math.min(1.0F, var3 / 3.6F);
      P20n4kBackgroundRenderer.renderMenuBackground(var1, this.width, this.height, false);
      HudTheme var5 = P20n4kClientState.hudTheme;
      float var6 = (float)this.width * 0.5F;
      float var7 = (float)this.height * 0.5F;

      for(int var8 = 0; var8 < 3; ++var8) {
         float var9 = (var4 * 1.6F + (float)var8 * 0.33F) % 1.0F;
         float var10 = 36.0F + var9 * 150.0F;
         int var11 = Math.max(0, Math.min(255, Math.round((1.0F - var9) * 190.0F)));
         int var12 = P20n4kRenderUtil.withAlpha(P20n4kRenderUtil.lerpColor(var5.getPrimaryColor(), var5.getSecondaryColor(), (float)var8 / 2.0F), var11);
         P20n4kRenderUtil.drawRoundedBorder(var1, var6 - var10, var7 - var10 * 0.55F, var10 * 2.0F, var10 * 1.1F, 18.0F, 1.8F, var12);
      }

      for(int var20 = 0; var20 < 16; ++var20) {
         double var22 = (Math.PI * 2D) * (double)var20 / (double)16.0F + (double)var3 * 2.4;
         double var25 = (double)52.0F + Math.sin((double)var3 * (double)4.0F + (double)var20) * (double)18.0F + (double)var4 * (double)40.0F;
         float var13 = var6 + (float)(Math.cos(var22) * var25 * 1.45);
         float var14 = var7 + (float)(Math.sin(var22) * var25 * 0.78);
         int var15 = P20n4kRenderUtil.lerpColor(var5.getPrimaryColor(), var5.getSecondaryColor(), (float)(var20 % 4) / 3.0F);
         P20n4kRenderUtil.fillRoundedRect(var1, var13 - 2.0F, var14 - 2.0F, 4.0F, 4.0F, 2.0F, var15);
      }

      float var21 = var4 < 0.15F ? 0.82F + 0.18F * (var4 / 0.15F) : 1.0F;
      int var23 = Math.round((float)Math.min(360, this.width - 24) * var21);
      int var24 = Math.round(138.0F * var21);
      float var26 = var6 - (float)var23 * 0.5F;
      float var27 = var7 - (float)var24 * 0.5F;
      P20n4kRenderUtil.fillRoundedRect(var1, var26, var27, (float)var23, (float)var24, 12.0F, -334753508);
      P20n4kRenderUtil.drawRoundedBorder(var1, var26, var27, (float)var23, (float)var24, 12.0F, 1.5F, var5.getSecondaryColor());
      P20n4kRenderUtil.fillRoundedRectGradientH(var1, var26 + 16.0F, var27 + 2.0F, (float)var23 - 32.0F, 2.8F, 1.4F, var5.getPrimaryColor(), var5.getSecondaryColor());
      P20n4kRenderUtil.drawCenteredText(var1, this.textRenderer, "DOSTĘP PRZYZNANY", var6, var27 + 18.0F, 1.05F, -12976248, false);
      float var28 = (float)P20n4kRenderUtil.getTextWidth(this.textRenderer, "p20n4k client", 1.32F);
      float var29 = P20n4kRenderUtil.drawGradientText(var1, this.textRenderer, "p20n4k", var6 - var28 * 0.5F, var27 + 42.0F, 1.32F, var5, false);
      P20n4kRenderUtil.drawText(var1, this.textRenderer, " client", var29, var27 + 42.0F, 1.32F, -657155, false);
      P20n4kRenderUtil.drawCenteredText(var1, this.textRenderer, "Gratuluję! Właśnie dostałeś się do najlepszego clienta", var6, var27 + 72.0F, 0.86F, -6115385, false);
      float var30 = (float)var23 - 44.0F;
      float var16 = var26 + 22.0F;
      float var17 = var27 + 98.0F;
      P20n4kRenderUtil.fillRoundedRect(var1, var16, var17, var30, 5.0F, 2.5F, -15064524);
      P20n4kRenderUtil.fillRoundedRectGradientH(var1, var16, var17, Math.max(8.0F, var30 * var4), 5.0F, 2.5F, var5.getPrimaryColor(), var5.getSecondaryColor());
      if (var4 > 0.82F) {
         float var18 = (var4 - 0.82F) / 0.18F;
         int var19 = Math.max(0, Math.min(255, Math.round(var18 * 255.0F)));
         var1.fill(0, 0, this.width, this.height, var19 << 24 | 329484);
      }

      if (var4 >= 1.0F && this.client != null) {
         this.client.setScreen(new net.minecraft.client.gui.screen.TitleScreen());
      }

   }

   public boolean mouseClicked(double var1, double var3, int var5) {
      if (!this.breachActive && !this.successActive) {
         if (var5 == 0 && var1 >= (double)this.btnX && var1 < (double)(this.btnX + this.btnW) && var3 >= (double)this.btnY && var3 < (double)(this.btnY + this.btnH)) {
            this.tryActivate();
            return true;
         } else {
            return super.mouseClicked(var1, var3, var5);
         }
      } else {
         return true;
      }
   }

   public boolean keyPressed(int var1, int var2, int var3) {
      if (!this.breachActive && !this.successActive) {
         if (var1 != 257 && var1 != 335) {
            return super.keyPressed(var1, var2, var3);
         } else {
            this.tryActivate();
            return true;
         }
      } else {
         return true;
      }
   }
}
