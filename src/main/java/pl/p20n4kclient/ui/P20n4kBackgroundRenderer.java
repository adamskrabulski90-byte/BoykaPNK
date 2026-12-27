package pl.p20n4kclient.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import pl.p20n4kclient.P20n4kClientState;

public final class P20n4kBackgroundRenderer {
   private static final int PARTICLE_COUNT = 28;
   private static final float[] PARTICLE_X = new float[28];
   private static final float[] PARTICLE_Y = new float[28];
   private static final float[] PARTICLE_SPEED = new float[28];
   private static final float[] PARTICLE_SIZE = new float[28];
   private static final float[] PARTICLE_PHASE = new float[28];

   private P20n4kBackgroundRenderer() {
   }

   public static void renderMenuBackground(net.minecraft.client.gui.DrawContext var0, int var1, int var2, boolean var3) {
      HudTheme var4 = P20n4kClientState.hudTheme;
      double var5 = (double)(System.currentTimeMillis() % 1000000L) / (double)1000.0F;
      var0.fill(0, 0, var1, var2, -16382456);
      int var7 = Math.max(var1, var2);
      int var8 = (var1 - var7) / 2;
      int var9 = (var2 - var7) / 2;
      P20n4kRenderUtil.drawGuiImage(var0, P20n4kRenderUtil.PODZIEMIA_BG_TEX, var8, var9, var7, var7);
      var0.fillGradient(0, 0, var1, var2, -1979382520, -1106967288);

      for(int var10 = 0; var10 < 28; ++var10) {
         float var11 = (float)(((double)PARTICLE_Y[var10] - var5 * (double)PARTICLE_SPEED[var10]) % (double)1.0F);
         if (var11 < 0.0F) {
            ++var11;
         }

         float var12 = PARTICLE_X[var10] + (float)Math.sin(var5 * 0.8 + (double)PARTICLE_PHASE[var10]) * 0.012F;
         float var13 = var12 * (float)var1;
         float var14 = var11 * (float)var2;
         int var15 = P20n4kRenderUtil.withAlpha(var4.interpolate((float)(var10 % 5) / 4.0F), 72);
         P20n4kRenderUtil.fillCircle(var0, var13, var14, PARTICLE_SIZE[var10], var15);
      }

      if (var3) {
         net.minecraft.client.MinecraftClient var16 = net.minecraft.client.MinecraftClient.getInstance();
         if (var16 != null && var16.textRenderer != null) {
            net.minecraft.client.font.TextRenderer var17 = var16.textRenderer;
            byte var18 = 12;
            byte var19 = 12;
            short var20 = 148;
            byte var21 = 34;
            P20n4kRenderUtil.fillRoundedRect(var0, (float)var18, (float)var19, (float)var20, (float)var21, 7.0F, -603321842);
            P20n4kRenderUtil.drawRoundedBorder(var0, (float)var18, (float)var19, (float)var20, (float)var21, 7.0F, 1.0F, P20n4kRenderUtil.withAlpha(var4.getSecondaryColor(), 133));
            P20n4kRenderUtil.drawGuiImage(var0, P20n4kRenderUtil.AVATAR_TEX, var18 + 5, var19 + 5, 24, 24);
            P20n4kRenderUtil.drawRoundedBorder(var0, (float)(var18 + 5), (float)(var19 + 5), 24.0F, 24.0F, 3.0F, 0.9F, var4.getSecondaryColor());
            P20n4kRenderUtil.drawGradientText(var0, var17, "PODZIEMIA", (float)var18 + 35.0F, (float)var19 + 7.0F, 0.98F, var4, true);
            P20n4kRenderUtil.drawText(var0, var17, "p20n4k custom client", (float)var18 + 35.0F, (float)var19 + 19.0F, 0.74F, -4670264, false);
         }
      }

   }

   static {
      long var0 = 1592598566L;

      for(int var2 = 0; var2 < 28; ++var2) {
         long var3 = var0 * 6364136223846793005L + 1442695040888963407L;
         PARTICLE_X[var2] = (float)(var3 >>> 16 & 65535L) / 65535.0F;
         long var4 = var3 * 6364136223846793005L + 1442695040888963407L;
         PARTICLE_Y[var2] = (float)(var4 >>> 16 & 65535L) / 65535.0F;
         var0 = var4 * 6364136223846793005L + 1442695040888963407L;
         PARTICLE_SPEED[var2] = 0.014F + (float)(var0 >>> 16 & 65535L) / 65535.0F * 0.03F;
         PARTICLE_SIZE[var2] = 1.1F + (float)(var2 % 3) * 0.55F;
         PARTICLE_PHASE[var2] = (float)var2 * 0.73F;
      }

   }
}
