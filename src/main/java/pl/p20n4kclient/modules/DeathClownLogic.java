package pl.p20n4kclient.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.DeathScreen;
import pl.p20n4kclient.P20n4kClientState;
import pl.p20n4kclient.ui.P20n4kRenderUtil;

public final class DeathClownLogic {
   private static final String VOICE_PATH = "/assets/p20n4kclient/sounds/death_clown_pl.wav";
   private static final long DURATION_MS = 4200L;
   private static boolean wasDead = false;
   private static long animStartMs = 0L;
   private static long lastTriggerMs = 0L;

   private DeathClownLogic() {
   }

   public static synchronized void reset() {
      wasDead = false;
      animStartMs = 0L;
      lastTriggerMs = 0L;
   }

   public static synchronized void triggerTest() {
      long var0 = System.currentTimeMillis();
      animStartMs = var0;
      lastTriggerMs = var0;
      if (P20n4kClientState.DEATH_CLOWN_VOICE.getValue()) {
         P20n4kAudioUtil.playResourceAsync("/assets/p20n4kclient/sounds/death_clown_pl.wav", 0.95F);
      }

   }

   public static synchronized void onSelfDeathDetected() {
      if (P20n4kClientState.isActivated() && P20n4kClientState.DEATH_CLOWN.isEnabled()) {
         long var0 = System.currentTimeMillis();
         if (var0 - lastTriggerMs >= 3500L) {
            lastTriggerMs = var0;
            animStartMs = var0;
            if (P20n4kClientState.DEATH_CLOWN_VOICE.getValue()) {
               P20n4kAudioUtil.playResourceAsync("/assets/p20n4kclient/sounds/death_clown_pl.wav", 0.95F);
            }

         }
      }
   }

   public static void onClientTick(net.minecraft.client.MinecraftClient var0) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.DEATH_CLOWN.isEnabled()) {
         if (var0 != null && var0.player != null && var0.world != null) {
            boolean var1 = var0.player.isDead() || var0.player.getHealth() <= 0.0F || var0.currentScreen instanceof net.minecraft.client.gui.screen.DeathScreen;
            if (var1 && !wasDead) {
               onSelfDeathDetected();
            }

            wasDead = var1;
         } else {
            wasDead = false;
         }
      } else {
         wasDead = false;
      }
   }

   public static void renderOverlay(net.minecraft.client.gui.DrawContext var0, net.minecraft.client.MinecraftClient var1) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.DEATH_CLOWN.isEnabled()) {
         if (var1 != null && var1.getWindow() != null) {
            long var2 = System.currentTimeMillis();
            long var4 = var2 - animStartMs;
            if (animStartMs > 0L && var4 >= 0L && var4 <= 4200L) {
               float var6 = (float)var4 / 1000.0F;
               float var7 = (float)var4 / 4200.0F;
               float var8 = var7 < 0.12F ? var7 / 0.12F : (var7 > 0.82F ? Math.max(0.0F, (1.0F - var7) / 0.18F) : 1.0F);
               int var9 = Math.round(145.0F * var8);
               int var10 = var1.getWindow().getScaledWidth();
               int var11 = var1.getWindow().getScaledHeight();
               var0.getMatrices().push();
               var0.getMatrices().translate(0.0F, 0.0F, 400.0F);
               var0.fill(0, 0, var10, var11, var9 << 24 | 1442310);

               for(int var12 = 0; var12 < 8; ++var12) {
                  int var13 = Math.round(((float)(var12 * 63) + var6 * 180.0F) % (float)Math.max(40, var11));
                  int var14 = Math.round(45.0F * var8);
                  var0.fill(0, var13, var10, Math.min(var11, var13 + 2), var14 << 24 | (var12 % 2 == 0 ? 16720452 : 16764928));
               }

               float var25 = (float)var10 * 0.5F + (float)Math.sin((double)(var6 * 28.0F)) * 3.0F * var8;
               float var26 = (float)var11 * 0.5F - 6.0F + (float)Math.cos((double)(var6 * 19.0F)) * 2.5F * var8;
               float var27 = Math.min(280.0F, (float)var10 - 24.0F);
               float var15 = 152.0F;
               float var16 = var25 - var27 * 0.5F;
               float var17 = var26 - var15 * 0.5F;
               P20n4kRenderUtil.fillRoundedRect(var0, var16, var17, var27, var15, 12.0F, P20n4kRenderUtil.withAlpha(-15596278, Math.round(235.0F * var8)));
               int var18 = P20n4kRenderUtil.lerpColor(-57800, -12288, 0.5F + 0.5F * (float)Math.sin((double)(var6 * 14.0F)));
               P20n4kRenderUtil.drawRoundedBorder(var0, var16, var17, var27, var15, 12.0F, 1.8F, P20n4kRenderUtil.withAlpha(var18, Math.round(255.0F * var8)));
               float var19 = var25 - 30.0F;
               float var20 = var17 + 54.0F;
               float var21 = 1.0F + 0.08F * Math.abs((float)Math.sin((double)(var6 * 12.0F)));
               drawMockingClown(var0, var19, var20, 24.0F * var21, var6);
               float var22 = var25 + 38.0F;
               float var23 = var17 + 66.0F + (float)Math.sin((double)(var6 * 15.0F)) * 4.0F;
               drawMiddleFingerHand(var0, var22, var23, var6);
               net.minecraft.client.font.TextRenderer var24 = var1.textRenderer;
               P20n4kRenderUtil.drawCenteredText(var0, var24, "ZOSTAŁEŚ ROZJEBANY!", var25, var17 + 104.0F, 1.18F, -51123, true);
               P20n4kRenderUtil.drawCenteredText(var0, var24, "WITAMY NA SPAWNIE!", var25, var17 + 124.0F, 1.02F, -12288, true);
               var0.getMatrices().pop();
            }
         }
      }
   }

   private static void drawMockingClown(net.minecraft.client.gui.DrawContext var0, float var1, float var2, float var3, float var4) {
      float var5 = var3 * 0.42F;
      P20n4kRenderUtil.fillCircle(var0, var1 - var3 * 0.92F, var2 - var3 * 0.25F, var5, -54699);
      P20n4kRenderUtil.fillCircle(var0, var1 + var3 * 0.92F, var2 - var3 * 0.25F, var5, -14289682);
      P20n4kRenderUtil.fillCircle(var0, var1 - var3 * 0.72F, var2 - var3 * 0.72F, var5 * 0.85F, -12288);
      P20n4kRenderUtil.fillCircle(var0, var1 + var3 * 0.72F, var2 - var3 * 0.72F, var5 * 0.85F, -54699);
      P20n4kRenderUtil.fillCircle(var0, var1, var2, var3, -526342);
      P20n4kRenderUtil.fillCircle(var0, var1 - var3 * 0.36F, var2 - var3 * 0.22F, var3 * 0.16F, -15724008);
      P20n4kRenderUtil.fillCircle(var0, var1 + var3 * 0.36F, var2 - var3 * 0.22F, var3 * 0.16F, -15724008);
      P20n4kRenderUtil.fillCircle(var0, var1 - var3 * 0.32F, var2 - var3 * 0.25F, var3 * 0.06F, -1);
      P20n4kRenderUtil.fillCircle(var0, var1 + var3 * 0.4F, var2 - var3 * 0.25F, var3 * 0.06F, -1);
      P20n4kRenderUtil.fillCircle(var0, var1, var2 + var3 * 0.04F, var3 * 0.24F, -57800);
      float var6 = 0.26F + 0.12F * Math.abs((float)Math.sin((double)(var4 * 16.0F)));
      P20n4kRenderUtil.fillRoundedRect(var0, var1 - var3 * 0.56F, var2 + var3 * 0.3F, var3 * 1.12F, var3 * var6, 4.0F, -3600853);
      P20n4kRenderUtil.fillRoundedRect(var0, var1 - var3 * 0.42F, var2 + var3 * 0.32F, var3 * 0.84F, var3 * 0.09F, 1.5F, -1);
   }

   private static void drawMiddleFingerHand(net.minecraft.client.gui.DrawContext var0, float var1, float var2, float var3) {
      short var4 = -11863;
      int var5 = -13953264;
      P20n4kRenderUtil.fillRoundedRect(var0, var1 - 14.0F, var2 - 8.0F, 28.0F, 22.0F, 5.0F, var4);
      P20n4kRenderUtil.drawRoundedBorder(var0, var1 - 14.0F, var2 - 8.0F, 28.0F, 22.0F, 5.0F, 1.0F, var5);
      P20n4kRenderUtil.fillRoundedRect(var0, var1 - 13.0F, var2 - 11.0F, 7.0F, 9.0F, 3.0F, var4);
      P20n4kRenderUtil.drawRoundedBorder(var0, var1 - 13.0F, var2 - 11.0F, 7.0F, 9.0F, 3.0F, 0.9F, var5);
      P20n4kRenderUtil.fillRoundedRect(var0, var1 + 3.0F, var2 - 11.0F, 6.0F, 9.0F, 3.0F, var4);
      P20n4kRenderUtil.drawRoundedBorder(var0, var1 + 3.0F, var2 - 11.0F, 6.0F, 9.0F, 3.0F, 0.9F, var5);
      P20n4kRenderUtil.fillRoundedRect(var0, var1 + 9.0F, var2 - 9.0F, 5.5F, 8.0F, 2.5F, var4);
      P20n4kRenderUtil.drawRoundedBorder(var0, var1 + 9.0F, var2 - 9.0F, 5.5F, 8.0F, 2.5F, 0.9F, var5);
      P20n4kRenderUtil.fillRoundedRect(var0, var1 - 4.5F, var2 - 34.0F, 8.5F, 28.0F, 4.0F, var4);
      P20n4kRenderUtil.drawRoundedBorder(var0, var1 - 4.5F, var2 - 34.0F, 8.5F, 28.0F, 4.0F, 1.1F, var5);
      P20n4kRenderUtil.fillRoundedRect(var0, var1 - 19.0F, var2 - 3.0F, 8.0F, 11.0F, 3.5F, var4);
      P20n4kRenderUtil.drawRoundedBorder(var0, var1 - 19.0F, var2 - 3.0F, 8.0F, 11.0F, 3.5F, 0.9F, var5);
   }
}
