package pl.p20n4kclient.modules;

import com.mojang.blaze3d.platform.GlStateManager.DstFactor;
import com.mojang.blaze3d.platform.GlStateManager.SrcFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.VertexFormat.DrawMode;
import org.joml.Matrix4f;
import pl.p20n4kclient.P20n4kClientState;
import pl.p20n4kclient.ui.HudTheme;
import pl.p20n4kclient.ui.P20n4kRenderUtil;

public final class DuelWinLogic {
   private static final String DEFAULT_MUSIC_PATH = "/assets/p20n4kclient/sounds/duel_win_toctoc.wav";
   private static final long DURATION_MS = 10000L;
   private static final Random RNG = new Random();
   private static volatile boolean active = false;
   private static volatile long startMs = 0L;
   private static volatile double posX = (double)0.0F;
   private static volatile double posY = (double)0.0F;
   private static volatile double posZ = (double)0.0F;
   private static volatile float posYaw = 0.0F;
   private static volatile String defeatedName = "";
   private static final List<Confetti> CONFETTI = new ArrayList();
   private static long lastConfettiSpawnMs = 0L;

   private DuelWinLogic() {
   }

   public static synchronized void clear() {
      active = false;
      startMs = 0L;
      defeatedName = "";
      CONFETTI.clear();
      P20n4kAudioUtil.stopBoundedAudio();
   }

   public static void triggerTest() {
      net.minecraft.client.MinecraftClient var0 = net.minecraft.client.MinecraftClient.getInstance();
      if (var0 != null && var0.player != null) {
         net.minecraft.util.math.Vec3d var1 = var0.player.getRotationVec(1.0F);
         net.minecraft.util.math.Vec3d var2 = new net.minecraft.util.math.Vec3d(var1.x, (double)0.0F, var1.z);
         if (var2.lengthSquared() < 0.001) {
            var2 = new net.minecraft.util.math.Vec3d((double)0.0F, (double)0.0F, (double)1.0F);
         } else {
            var2 = var2.normalize();
         }

         net.minecraft.util.math.Vec3d var3 = var0.player.getPos().add(var2.multiply(2.6));
         startCelebration(var0, var3.x, var3.y, var3.z, var0.player.getYaw() + 180.0F, "Przeciwnik");
      }
   }

   public static void onPlayerDefeated(net.minecraft.client.MinecraftClient var0, double var1, double var3, double var5, float var7, String var8) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.DUEL_WIN.isEnabled()) {
         startCelebration(var0, var1, var3, var5, var7, var8 == null ? "" : var8);
      }
   }

   private static void startCelebration(net.minecraft.client.MinecraftClient var0, double var1, double var3, double var5, float var7, String var8) {
      long var9 = System.currentTimeMillis();
      synchronized(DuelWinLogic.class) {
         active = true;
         startMs = var9;
         posX = var1;
         posY = var3;
         posZ = var5;
         posYaw = var7;
         defeatedName = var8 == null ? "" : var8;
         CONFETTI.clear();
         lastConfettiSpawnMs = 0L;
         spawnConfettiBurst(var1, var3 + 1.1, var5, 28, var9);
      }

      if (P20n4kClientState.DUEL_WIN_MUSIC.getValue()) {
         File var14 = var0 != null && var0.runDirectory != null ? new File(new File(var0.runDirectory, "p20n4k-configs"), "duel_win.wav") : null;
         P20n4kAudioUtil.playBoundedAsync(var14, "/assets/p20n4kclient/sounds/duel_win_toctoc.wav", P20n4kClientState.DUEL_WIN_VOLUME.getValue(), P20n4kClientState.DUEL_WIN_START_SEC.getValue(), 10000L);
      }

   }

   private static void spawnConfettiBurst(double var0, double var2, double var4, int var6, long var7) {
      int[] var9 = new int[]{-12288, -14289682, -46244, -11470213, -43521};

      for(int var10 = 0; var10 < var6; ++var10) {
         double var11 = RNG.nextDouble() * Math.PI * (double)2.0F;
         double var13 = 0.8 + RNG.nextDouble() * 2.2;
         double var15 = (double)2.0F + RNG.nextDouble() * 2.6;
         int var17 = var9[RNG.nextInt(var9.length)];
         CONFETTI.add(new Confetti(var0, var2, var4, Math.cos(var11) * var13, var15, Math.sin(var11) * var13, var17, var7, 1600L + (long)RNG.nextInt(700)));
      }

   }

   public static void renderWorld(net.minecraft.client.MinecraftClient var0, Matrix4f var1, net.minecraft.util.math.Vec3d var2, float var3) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.DUEL_WIN.isEnabled()) {
         if (var0 != null && var0.world != null && active) {
            long var4 = System.currentTimeMillis();
            long var6 = var4 - startMs;
            if (var6 >= 0L && var6 <= 10000L) {
               ArrayList var8;
               synchronized(DuelWinLogic.class) {
                  if (var4 - lastConfettiSpawnMs >= 650L) {
                     lastConfettiSpawnMs = var4;
                     spawnConfettiBurst(posX, posY + 1.1, posZ, 12, var4);
                  }

                  CONFETTI.removeIf((var2x) -> var4 - var2x.bornMs > var2x.lifeMs);
                  var8 = new ArrayList(CONFETTI);
               }

               float var31 = (float)var6 / 1000.0F;
               float var10 = (float)var6 / 10000.0F;
               float var11 = var10 < 0.05F ? var10 / 0.05F : (var10 > 0.9F ? Math.max(0.0F, (1.0F - var10) / 0.1F) : 1.0F);
               RenderSystem.enableBlend();
               RenderSystem.blendFunc(com.mojang.blaze3d.platform.GlStateManager.SrcFactor.SRC_ALPHA, com.mojang.blaze3d.platform.GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA);
               RenderSystem.disableCull();
               RenderSystem.enableDepthTest();
               RenderSystem.depthMask(false);
               RenderSystem.setShader(net.minecraft.client.render.ShaderProgramKeys.POSITION_COLOR);
               net.minecraft.client.render.BufferBuilder var12 = net.minecraft.client.render.Tessellator.getInstance().begin(net.minecraft.client.render.VertexFormat.DrawMode.TRIANGLES, net.minecraft.client.render.VertexFormats.POSITION_COLOR);
               
               float var13 = (float)(posX - var2.x);
               float var14 = (float)(posY - var2.y);
               float var15 = (float)(posZ - var2.z);
               drawDiscoFloor(var12, var1, var13, var14 + 0.03F, var15, var31, var11);
               float var16 = var31 * 128.0F / 60.0F;
               float var17 = Math.abs((float)Math.sin((double)var16 * Math.PI)) * 0.34F;
               float var18 = (float)Math.sin((double)var16 * Math.PI * (double)0.5F) * 14.0F;
               float var19 = var31 * 135.0F;
               float var20 = 1.0F - (float)Math.pow(Math.sin((double)var16 * Math.PI), (double)4.0F) * 0.12F;
               Matrix4f var21 = (new Matrix4f(var1)).translate(var13, var14 + 0.12F + var17, var15).rotateY((float)Math.toRadians((double)(-posYaw + var19))).rotateZ((float)Math.toRadians((double)var18)).scale(1.0F + (1.0F - var20) * 0.5F, var20, 1.0F + (1.0F - var20) * 0.5F);
               drawDancingPoop3D(var12, var21, var31, var16, var11);

               for(Confetti var23 : (Iterable<Confetti>)(Iterable<?>)var8) {
                  float var24 = (float)(var4 - var23.bornMs) / (float)var23.lifeMs;
                  if (!(var24 < 0.0F) && !(var24 >= 1.0F)) {
                     float var25 = (float)(var4 - var23.bornMs) / 1000.0F;
                     float var26 = (float)(var23.x + var23.vx * (double)var25 - var2.x);
                     float var27 = (float)(Math.max(var23.y - (double)1.0F, var23.y + var23.vy * (double)var25 - 3.6 * (double)var25 * (double)var25) - var2.y);
                     float var28 = (float)(var23.z + var23.vz * (double)var25 - var2.z);
                     int var29 = Math.round((1.0F - var24) * 240.0F * var11);
                     drawBox(var12, var1, var26 - 0.05F, var27 - 0.05F, var28 - 0.05F, var26 + 0.05F, var27 + 0.05F, var28 + 0.05F, withAlpha(var23.color, var29));
                  }
               }

               { var p20b = var12.endNullable(); if (p20b != null) net.minecraft.client.render.BufferRenderer.drawWithGlobalProgram(p20b); }
               RenderSystem.depthMask(true);
               RenderSystem.enableCull();
               RenderSystem.defaultBlendFunc();
               RenderSystem.disableBlend();
            } else {
               active = false;
            }
         }
      }
   }

   public static void renderOverlay(net.minecraft.client.gui.DrawContext var0, net.minecraft.client.MinecraftClient var1) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.DUEL_WIN.isEnabled()) {
         if (var1 != null && var1.getWindow() != null && active) {
            long var2 = System.currentTimeMillis();
            long var4 = var2 - startMs;
            if (var4 >= 0L && var4 <= 10000L) {
               float var6 = (float)var4 / 1000.0F;
               float var7 = (float)var4 / 10000.0F;
               float var8 = var7 < 0.08F ? var7 / 0.08F : (var7 > 0.88F ? Math.max(0.0F, (1.0F - var7) / 0.12F) : 1.0F);
               HudTheme var9 = P20n4kClientState.hudTheme;
               int var10 = var1.getWindow().getScaledWidth();
               float var11 = 216.0F;
               float var12 = 44.0F;
               float var13 = ((float)var10 - var11) * 0.5F;
               float var14 = 18.0F + (1.0F - Math.min(1.0F, var7 / 0.08F)) * -20.0F;
               P20n4kRenderUtil.fillRoundedRect(var0, var13, var14, var11, var12, 8.0F, P20n4kRenderUtil.withAlpha(-16053230, Math.round(225.0F * var8)));
               int var15 = P20n4kRenderUtil.lerpColor(var9.getPrimaryColor(), -12288, 0.5F + 0.5F * (float)Math.sin((double)(var6 * 9.0F)));
               P20n4kRenderUtil.drawRoundedBorder(var0, var13, var14, var11, var12, 8.0F, 1.3F, P20n4kRenderUtil.withAlpha(var15, Math.round(255.0F * var8)));
               String var16 = defeatedName.isEmpty() ? "WYGRANA! // GG" : "WYGRANA! (" + defeatedName + ")";
               P20n4kRenderUtil.drawGradientText(var0, var1.textRenderer, var16, var13 + 12.0F, var14 + 7.0F, 1.02F, var9, false);
               float var17 = var13 + 12.0F;
               float var18 = var14 + 33.0F;

               for(int var19 = 0; var19 < 16; ++var19) {
                  float var20 = 3.0F + Math.abs((float)Math.sin((double)(var6 * 13.4F + (float)var19 * 0.65F))) * 10.0F;
                  int var21 = P20n4kRenderUtil.withAlpha(var9.interpolate((float)var19 / 15.0F), Math.round(230.0F * var8));
                  P20n4kRenderUtil.fillRoundedRect(var0, var17 + (float)var19 * 6.5F, var18 - var20, 4.2F, var20, 1.5F, var21);
               }

               String var22 = String.format("%.1fs", Math.max(0.0F, (float)(10000L - var4) / 1000.0F));
               P20n4kRenderUtil.drawText(var0, var1.textRenderer, "TOC TOC  " + var22, var13 + 124.0F, var14 + 23.5F, 0.78F, P20n4kRenderUtil.withAlpha(-12288, Math.round(240.0F * var8)), false);
               float var23 = Math.max(2.0F, (var11 - 16.0F) * (1.0F - var7));
               P20n4kRenderUtil.fillRoundedRectGradientH(var0, var13 + 8.0F, var14 + var12 - 5.0F, var23, 2.2F, 1.1F, var9.getPrimaryColor(), -12288);
            } else {
               active = false;
            }
         }
      }
   }

   private static void drawDancingPoop3D(net.minecraft.client.render.BufferBuilder var0, Matrix4f var1, float var2, float var3, float var4) {
      int var5 = Math.round(245.0F * var4);
      int var6 = withAlpha(-9748963, var5);
      int var7 = withAlpha(-8566493, var5);
      int var8 = withAlpha(-7383508, var5);
      int var9 = withAlpha(-1, var5);
      int var10 = withAlpha(-15592938, var5);
      int var11 = withAlpha(-12288, var5);
      drawBox(var0, var1, -0.44F, 0.0F, -0.44F, 0.44F, 0.28F, 0.44F, var6);
      drawBox(var0, var1, -0.34F, 0.28F, -0.34F, 0.34F, 0.56F, 0.34F, var7);
      drawBox(var0, var1, -0.22F, 0.56F, -0.22F, 0.22F, 0.8F, 0.22F, var8);
      drawBox(var0, var1, -0.09F, 0.8F, -0.09F, 0.09F, 0.96F, 0.09F, var7);
      drawBox(var0, var1, -0.18F, 0.96F, -0.18F, 0.18F, 1.08F, 0.18F, var11);
      drawBox(var0, var1, -0.18F, 1.08F, -0.18F, -0.08F, 1.18F, -0.08F, var11);
      drawBox(var0, var1, 0.08F, 1.08F, -0.18F, 0.18F, 1.18F, -0.08F, var11);
      drawBox(var0, var1, -0.18F, 1.08F, 0.08F, -0.08F, 1.18F, 0.18F, var11);
      drawBox(var0, var1, 0.08F, 1.08F, 0.08F, 0.18F, 1.18F, 0.18F, var11);
      drawBox(var0, var1, -0.2F, 0.36F, -0.36F, -0.05F, 0.5F, -0.33F, var9);
      drawBox(var0, var1, 0.05F, 0.36F, -0.36F, 0.2F, 0.5F, -0.33F, var9);
      float var12 = (float)Math.sin((double)(var2 * 11.0F)) * 0.025F;
      drawBox(var0, var1, -0.15F + var12, 0.4F, -0.37F, -0.09F + var12, 0.46F, -0.35F, var10);
      drawBox(var0, var1, 0.09F + var12, 0.4F, -0.37F, 0.15F + var12, 0.46F, -0.35F, var10);
      drawBox(var0, var1, -0.14F, 0.2F, -0.45F, 0.14F, 0.25F, -0.43F, var9);
      float var13 = (float)Math.sin((double)var3 * Math.PI) * 55.0F;
      Matrix4f var14 = (new Matrix4f(var1)).translate(-0.38F, 0.42F, 0.0F).rotateZ((float)Math.toRadians((double)(65.0F + var13)));
      drawBox(var0, var14, -0.24F, -0.06F, -0.06F, 0.0F, 0.06F, 0.06F, var7);
      Matrix4f var15 = (new Matrix4f(var1)).translate(0.38F, 0.42F, 0.0F).rotateZ((float)Math.toRadians((double)(-65.0F + var13)));
      drawBox(var0, var15, 0.0F, -0.06F, -0.06F, 0.24F, 0.06F, 0.06F, var7);
      float var16 = (float)Math.sin((double)var3 * Math.PI) * 35.0F;
      Matrix4f var17 = (new Matrix4f(var1)).translate(-0.18F, 0.0F, 0.0F).rotateX((float)Math.toRadians((double)var16));
      drawBox(var0, var17, -0.06F, -0.14F, -0.06F, 0.06F, 0.0F, 0.06F, var6);
      Matrix4f var18 = (new Matrix4f(var1)).translate(0.18F, 0.0F, 0.0F).rotateX((float)Math.toRadians((double)(-var16)));
      drawBox(var0, var18, -0.06F, -0.14F, -0.06F, 0.06F, 0.0F, 0.06F, var6);
   }

   private static void drawDiscoFloor(net.minecraft.client.render.BufferBuilder var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6) {
      byte var7 = 28;
      float var8 = 0.65F;
      float var9 = 1.05F + (float)Math.sin((double)(var5 * 8.0F)) * 0.08F;
      int var10 = Math.round(190.0F * var6);

      for(int var11 = 0; var11 < var7; ++var11) {
         double var12 = (Math.PI * 2D) * (double)var11 / (double)var7 + (double)var5 * 1.4;
         double var14 = (Math.PI * 2D) * (double)(var11 + 1) / (double)var7 + (double)var5 * 1.4;
         float var16 = (float)Math.cos(var12);
         float var17 = (float)Math.sin(var12);
         float var18 = (float)Math.cos(var14);
         float var19 = (float)Math.sin(var14);
         int var20 = withAlpha(Color.HSBtoRGB(((float)var11 / (float)var7 + var5 * 0.35F) % 1.0F, 0.9F, 1.0F), var10);
         vtx(var0, var1, var2 + var16 * var8, var3, var4 + var17 * var8, var20);
         vtx(var0, var1, var2 + var16 * var9, var3, var4 + var17 * var9, var20);
         vtx(var0, var1, var2 + var18 * var9, var3, var4 + var19 * var9, var20);
         vtx(var0, var1, var2 + var16 * var8, var3, var4 + var17 * var8, var20);
         vtx(var0, var1, var2 + var18 * var9, var3, var4 + var19 * var9, var20);
         vtx(var0, var1, var2 + var18 * var8, var3, var4 + var19 * var8, var20);
      }

   }

   private static void drawBox(net.minecraft.client.render.BufferBuilder var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8) {
      quad(var0, var1, var2, var3, var4, var5, var3, var4, var5, var3, var7, var2, var3, var7, var8);
      quad(var0, var1, var2, var6, var4, var2, var6, var7, var5, var6, var7, var5, var6, var4, var8);
      quad(var0, var1, var2, var3, var4, var2, var6, var4, var5, var6, var4, var5, var3, var4, var8);
      quad(var0, var1, var2, var3, var7, var5, var3, var7, var5, var6, var7, var2, var6, var7, var8);
      quad(var0, var1, var2, var3, var4, var2, var3, var7, var2, var6, var7, var2, var6, var4, var8);
      quad(var0, var1, var5, var3, var4, var5, var6, var4, var5, var6, var7, var5, var3, var7, var8);
   }

   private static void quad(net.minecraft.client.render.BufferBuilder var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10, float var11, float var12, float var13, int var14) {
      vtx(var0, var1, var2, var3, var4, var14);
      vtx(var0, var1, var5, var6, var7, var14);
      vtx(var0, var1, var8, var9, var10, var14);
      vtx(var0, var1, var2, var3, var4, var14);
      vtx(var0, var1, var8, var9, var10, var14);
      vtx(var0, var1, var11, var12, var13, var14);
   }

   private static void vtx(net.minecraft.client.render.BufferBuilder var0, Matrix4f var1, float var2, float var3, float var4, int var5) {
      int var6 = var5 >>> 24 & 255;
      int var7 = var5 >>> 16 & 255;
      int var8 = var5 >>> 8 & 255;
      int var9 = var5 & 255;
      var0.vertex(var1, var2, var3, var4).color(var7, var8, var9, var6);
   }

   private static int withAlpha(int var0, int var1) {
      return (var1 & 255) << 24 | var0 & 16777215;
   }

   private static record Confetti(double x, double y, double z, double vx, double vy, double vz, int color, long bornMs, long lifeMs) {
   }
}
