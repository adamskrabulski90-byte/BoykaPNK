package pl.p20n4kclient.modules;

import com.mojang.blaze3d.platform.GlStateManager.DstFactor;
import com.mojang.blaze3d.platform.GlStateManager.SrcFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.VertexFormat.DrawMode;
import org.joml.Matrix4f;
import pl.p20n4kclient.P20n4kClientState;
import pl.p20n4kclient.ui.HudTheme;
import pl.p20n4kclient.ui.P20n4kRenderUtil;

public final class CombatVisualsLogic {
   private static final Map<Integer, TargetEffect> TARGETS = new LinkedHashMap();
   private static final List<SparkParticle> SPARKS = new ArrayList();

   private CombatVisualsLogic() {
   }

   public static synchronized void clear() {
      TARGETS.clear();
      SPARKS.clear();
   }

   public static synchronized void recordHit(net.minecraft.entity.Entity var0) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.TARGET_VISUALS.isEnabled()) {
         if (var0 instanceof net.minecraft.entity.LivingEntity) {
            if (!P20n4kClientState.TARGET_VISUALS_PLAYERS_ONLY.getValue() || var0 instanceof net.minecraft.entity.player.PlayerEntity) {
               long var1 = System.currentTimeMillis();
               TargetEffect var3 = (TargetEffect)TARGETS.get(var0.getId());
               long var4 = var3 != null ? var3.firstHitMs : var1;
               TARGETS.put(var0.getId(), new TargetEffect(var0.getId(), var4, var1));
               if (P20n4kClientState.TARGET_VISUALS_PARTICLES.getValue() && SPARKS.size() < 160) {
                  net.minecraft.util.math.Vec3d var6 = var0.getPos().add((double)0.0F, (double)var0.getHeight() * 0.55, (double)0.0F);
                  float var7 = Math.max(0.45F, var0.getWidth() * 0.65F);

                  for(int var8 = 0; var8 < 12; ++var8) {
                     double var9 = (Math.PI * 2D) * (double)var8 / (double)12.0F + (Math.random() - (double)0.5F) * 0.35;
                     double var11 = (double)0.75F + Math.random() * 1.15;
                     double var13 = Math.cos(var9) * var11;
                     double var15 = Math.sin(var9) * var11;
                     double var17 = 0.55 + Math.random() * 1.15;
                     SPARKS.add(new SparkParticle(var6.x + Math.cos(var9) * (double)var7 * 0.35, var6.y + (Math.random() - (double)0.5F) * 0.35, var6.z + Math.sin(var9) * (double)var7 * 0.35, var13, var17, var15, var1, 520L + (long)(Math.random() * (double)320.0F), (float)var8 / 12.0F));
                  }
               }

            }
         }
      }
   }

   public static void renderWorld(net.minecraft.client.MinecraftClient var0, Matrix4f var1, net.minecraft.util.math.Vec3d var2, float var3) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.TARGET_VISUALS.isEnabled()) {
         if (var0 != null && var0.world != null && var0.player != null) {
            long var6 = System.currentTimeMillis();
            long var8 = (long)Math.round(P20n4kClientState.TARGET_VISUALS_DURATION.getValue() * 1000.0F);
            ArrayList var4;
            ArrayList var5;
            synchronized(CombatVisualsLogic.class) {
               if (TARGETS.isEmpty() && SPARKS.isEmpty()) {
                  return;
               }

               Iterator var11 = TARGETS.entrySet().iterator();

               while(var11.hasNext()) {
                  TargetEffect var12 = (TargetEffect)((Map.Entry)var11.next()).getValue();
                  if (var6 - var12.lastHitMs > var8) {
                     var11.remove();
                  }
               }

               Iterator var37 = SPARKS.iterator();

               while(var37.hasNext()) {
                  SparkParticle var13 = (SparkParticle)var37.next();
                  if (var6 - var13.bornMs > var13.lifeMs) {
                     var37.remove();
                  }
               }

               if (TARGETS.isEmpty() && SPARKS.isEmpty()) {
                  return;
               }

               var4 = new ArrayList(TARGETS.values());
               var5 = new ArrayList(SPARKS);
            }

            VisualStyle var35 = P20n4kClientState.TARGET_VISUALS_STYLE.getValue();
            VisualColorMode var36 = P20n4kClientState.TARGET_VISUALS_COLOR.getValue();
            float var38 = P20n4kClientState.TARGET_VISUALS_SPEED.getValue();
            float var39 = P20n4kClientState.TARGET_VISUALS_RADIUS.getValue();
            double var14 = (double)System.nanoTime() / (double)1.0E9F * (double)var38;
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(com.mojang.blaze3d.platform.GlStateManager.SrcFactor.SRC_ALPHA, com.mojang.blaze3d.platform.GlStateManager.DstFactor.ONE);
            RenderSystem.disableCull();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.setShader(net.minecraft.client.render.ShaderProgramKeys.POSITION_COLOR);
            net.minecraft.client.render.BufferBuilder var16 = net.minecraft.client.render.Tessellator.getInstance().begin(net.minecraft.client.render.VertexFormat.DrawMode.TRIANGLES, net.minecraft.client.render.VertexFormats.POSITION_COLOR);
            
            boolean var17 = false;

            for(TargetEffect var19 : (Iterable<TargetEffect>)(Iterable<?>)var4) {
               net.minecraft.entity.Entity var20 = var0.world.getEntityById(var19.entityId);
               if (var20 instanceof net.minecraft.entity.LivingEntity) {
                  net.minecraft.entity.LivingEntity var21 = (net.minecraft.entity.LivingEntity)var20;
                  if (!var20.isRemoved() && var21.isAlive()) {
                     float var22 = (float)(var6 - var19.lastHitMs) / (float)Math.max(200L, var8);
                     float var23 = 1.0F - net.minecraft.util.math.MathHelper.clamp((var22 - 0.65F) / 0.35F, 0.0F, 1.0F);
                     if (!(var23 <= 0.02F)) {
                        float var24 = 1.0F - net.minecraft.util.math.MathHelper.clamp((float)(var6 - var19.lastHitMs) / 380.0F, 0.0F, 1.0F);
                        net.minecraft.util.math.Vec3d var25 = var20.getLerpedPos(var3);
                        double var26 = var25.x - var2.x;
                        double var28 = var25.y - var2.y;
                        double var30 = var25.z - var2.z;
                        float var32 = Math.max(0.8F, var20.getHeight());
                        float var33 = Math.max(0.45F, var20.getWidth() * 0.85F) * var39;
                        var17 = true;
                        switch (var35.ordinal()) {
                           case 0:
                              drawNeonRing(var16, var1, var26, var28, var30, var33, var32, var14, var23, var24, var36);
                              break;
                           case 1:
                              drawDoubleHelix(var16, var1, var26, var28, var30, var33, var32, var14, var23, var24, var36);
                              break;
                           case 2:
                              drawShockwave(var16, var1, var26, var28, var30, var33, var32, var14, var23, var24, var36);
                              break;
                           case 3:
                              drawCrystalOrbit(var16, var1, var26, var28, var30, var33, var32, var14, var23, var24, var36);
                        }
                     }
                  }
               }
            }

            if (P20n4kClientState.TARGET_VISUALS_PARTICLES.getValue() && !var5.isEmpty()) {
               for(SparkParticle var41 : (Iterable<SparkParticle>)(Iterable<?>)var5) {
                  float var42 = (float)(var6 - var41.bornMs) / (float)var41.lifeMs;
                  if (!(var42 < 0.0F) && !(var42 >= 1.0F)) {
                     float var43 = (float)(var6 - var41.bornMs) / 1000.0F;
                     float var44 = (float)(var41.x + var41.vx * (double)var43 * ((double)1.0F - (double)var42 * 0.35) - var2.x);
                     float var45 = (float)(var41.y + var41.vy * (double)var43 - 0.65 * (double)var43 * (double)var43 - var2.y);
                     float var46 = (float)(var41.z + var41.vz * (double)var43 * ((double)1.0F - (double)var42 * 0.35) - var2.z);
                     int var47 = resolveColor(var36, var41.hueOffset + var43 * 0.6F, (float)var14);
                     int var48 = Math.round((1.0F - var42) * 235.0F);
                     drawDiamondQuad3D(var16, var1, var44, var45, var46, 0.055F * (1.0F - var42 * 0.45F), withAlpha(var47, var48));
                     var17 = true;
                  }
               }
            }

            if (var17) {
               { var p20b = var16.endNullable(); if (p20b != null) net.minecraft.client.render.BufferRenderer.drawWithGlobalProgram(p20b); }
            } else {
               { var p20b = var16.endNullable(); if (p20b != null) p20b.close(); }
            }

            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
         }
      }
   }

   private static void drawNeonRing(net.minecraft.client.render.BufferBuilder var0, Matrix4f var1, double var2, double var4, double var6, float var8, float var9, double var10, float var12, float var13, VisualColorMode var14) {
      float var15 = (float)((double)0.5F + (double)0.5F * Math.sin(var10 * 2.8));
      float var16 = (float)(var4 + (double)0.12F + (double)(var15 * (var9 - 0.15F)));
      float var17 = var8 * (1.0F + var13 * 0.18F);
      drawHorizontalRibbon(var0, var1, (float)var2, var16, (float)var6, var17, 0.055F, 56, var10, var12, 235, var14);
      drawVerticalAuraSkirt(var0, var1, (float)var2, var16, (float)var6, var17 * 0.99F, 0.34F * (0.6F + 0.4F * var15), 48, var10, var12, 110, var14, -1.0F);
      drawHorizontalRibbon(var0, var1, (float)var2, (float)(var4 + (double)0.04F), (float)var6, var17 * 1.08F, 0.045F, 52, -var10 * 0.8, var12 * 0.75F, 180, var14);
   }

   private static void drawDoubleHelix(net.minecraft.client.render.BufferBuilder var0, Matrix4f var1, double var2, double var4, double var6, float var8, float var9, double var10, float var12, float var13, VisualColorMode var14) {
      float var15 = var8 * (1.0F + var13 * 0.16F);
      drawHorizontalRibbon(var0, var1, (float)var2, (float)(var4 + (double)0.04F), (float)var6, var15 * 1.05F, 0.04F, 48, var10, var12 * 0.85F, 180, var14);
      byte var16 = 64;

      for(int var17 = 0; var17 < 2; ++var17) {
         double var18 = (double)var17 * Math.PI;

         for(int var20 = 0; var20 < var16; ++var20) {
            float var21 = (float)var20 / (float)var16;
            float var22 = (float)(var20 + 1) / (float)var16;
            double var23 = (double)var21 * Math.PI * (double)3.5F + var10 * 3.4 + var18;
            double var25 = (double)var22 * Math.PI * (double)3.5F + var10 * 3.4 + var18;
            float var27 = var15 * (0.95F - 0.12F * var21);
            float var28 = var15 * (0.95F - 0.12F * var22);
            float var29 = (float)(var2 + Math.cos(var23) * (double)var27);
            float var30 = (float)(var4 + (double)0.06F + (double)(var21 * var9));
            float var31 = (float)(var6 + Math.sin(var23) * (double)var27);
            float var32 = (float)(var2 + Math.cos(var25) * (double)var28);
            float var33 = (float)(var4 + (double)0.06F + (double)(var22 * var9));
            float var34 = (float)(var6 + Math.sin(var25) * (double)var28);
            float var35 = (float)Math.sin(Math.PI * (double)var21);
            int var36 = withAlpha(resolveColor(var14, var21 + (float)var17 * 0.5F, (float)var10), Math.round(230.0F * var12 * (0.25F + 0.75F * var35)));
            int var37 = withAlpha(resolveColor(var14, var22 + (float)var17 * 0.5F, (float)var10), Math.round(230.0F * var12 * (0.25F + 0.75F * var35)));
            float var38 = 0.038F;
            emitVerticalSegment(var0, var1, var29, var30, var31, var32, var33, var34, var38, var36, var37);
         }
      }

   }

   private static void drawShockwave(net.minecraft.client.render.BufferBuilder var0, Matrix4f var1, double var2, double var4, double var6, float var8, float var9, double var10, float var12, float var13, VisualColorMode var14) {
      drawHorizontalRibbon(var0, var1, (float)var2, (float)(var4 + (double)(var9 * 0.5F)), (float)var6, var8 * 1.02F, 0.05F, 52, var10 * (double)1.5F, var12 * 0.9F, 210, var14);
      if (var13 > 0.02F) {
         float var15 = 1.0F - var13;
         float var16 = var8 * (0.85F + var15 * 1.25F);
         int var17 = Math.round(var13 * 240.0F * var12);
         drawHorizontalRibbon(var0, var1, (float)var2, (float)(var4 + (double)0.08F + (double)(var15 * var9 * 0.7F)), (float)var6, var16, 0.075F, 52, var10 * (double)2.0F, 1.0F, var17, var14);
         drawHorizontalRibbon(var0, var1, (float)var2, (float)(var4 + (double)0.04F), (float)var6, var16 * 1.12F, 0.05F, 52, -var10 * (double)2.0F, 1.0F, Math.round((float)var17 * 0.7F), var14);
      }

      float var18 = (float)(var10 * 0.9 % (double)1.0F);
      float var19 = var8 * (0.8F + var18 * 0.75F);
      drawHorizontalRibbon(var0, var1, (float)var2, (float)(var4 + (double)0.05F), (float)var6, var19, 0.04F, 48, var10, var12 * (1.0F - var18), 175, var14);
   }

   private static void drawCrystalOrbit(net.minecraft.client.render.BufferBuilder var0, Matrix4f var1, double var2, double var4, double var6, float var8, float var9, double var10, float var12, float var13, VisualColorMode var14) {
      float var15 = var8 * (1.12F + var13 * 0.2F);
      drawHorizontalRibbon(var0, var1, (float)var2, (float)(var4 + (double)0.04F), (float)var6, var15, 0.038F, 48, var10, var12 * 0.75F, 175, var14);

      for(int var16 = 0; var16 < 4; ++var16) {
         double var17 = var10 * 2.6 + (double)var16 * (Math.PI / 2D);
         float var19 = (float)(var2 + Math.cos(var17) * (double)var15);
         float var20 = (float)(var6 + Math.sin(var17) * (double)var15);
         float var21 = (float)(var4 + (double)(var9 * 0.45F) + Math.sin(var10 * (double)3.5F + (double)var16 * 1.57) * (double)(var9 * 0.26F));
         int var22 = withAlpha(resolveColor(var14, (float)var16 * 0.25F, (float)var10), Math.round(235.0F * var12));
         drawDiamondQuad3D(var0, var1, var19, var21, var20, 0.13F + var13 * 0.04F, var22);
      }

   }

   private static void drawHorizontalRibbon(net.minecraft.client.render.BufferBuilder var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, int var7, double var8, float var10, int var11, VisualColorMode var12) {
      float var13 = Math.max(0.05F, var5 - var6);
      float var14 = var5 + var6;
      int var15 = Math.max(0, Math.min(255, Math.round((float)var11 * var10)));

      for(int var16 = 0; var16 < var7; ++var16) {
         double var17 = (Math.PI * 2D) * (double)var16 / (double)var7;
         double var19 = (Math.PI * 2D) * (double)(var16 + 1) / (double)var7;
         float var21 = (float)Math.cos(var17);
         float var22 = (float)Math.sin(var17);
         float var23 = (float)Math.cos(var19);
         float var24 = (float)Math.sin(var19);
         int var25 = withAlpha(resolveColor(var12, (float)var16 / (float)var7, (float)var8), var15);
         int var26 = withAlpha(resolveColor(var12, (float)(var16 + 1) / (float)var7, (float)var8), var15);
         float var27 = var2 + var21 * var13;
         float var28 = var4 + var22 * var13;
         float var29 = var2 + var21 * var14;
         float var30 = var4 + var22 * var14;
         float var31 = var2 + var23 * var13;
         float var32 = var4 + var24 * var13;
         float var33 = var2 + var23 * var14;
         float var34 = var4 + var24 * var14;
         vtx(var0, var1, var27, var3, var28, var25);
         vtx(var0, var1, var29, var3, var30, var25);
         vtx(var0, var1, var33, var3, var34, var26);
         vtx(var0, var1, var27, var3, var28, var25);
         vtx(var0, var1, var33, var3, var34, var26);
         vtx(var0, var1, var31, var3, var32, var26);
      }

   }

   private static void drawVerticalAuraSkirt(net.minecraft.client.render.BufferBuilder var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, int var7, double var8, float var10, int var11, VisualColorMode var12, float var13) {
      int var14 = Math.max(0, Math.min(255, Math.round((float)var11 * var10)));
      float var15 = var3 + var6 * var13;

      for(int var16 = 0; var16 < var7; ++var16) {
         double var17 = (Math.PI * 2D) * (double)var16 / (double)var7;
         double var19 = (Math.PI * 2D) * (double)(var16 + 1) / (double)var7;
         float var21 = var2 + (float)Math.cos(var17) * var5;
         float var22 = var4 + (float)Math.sin(var17) * var5;
         float var23 = var2 + (float)Math.cos(var19) * var5;
         float var24 = var4 + (float)Math.sin(var19) * var5;
         int var25 = resolveColor(var12, (float)var16 / (float)var7, (float)var8);
         int var26 = resolveColor(var12, (float)(var16 + 1) / (float)var7, (float)var8);
         int var27 = withAlpha(var25, var14);
         int var28 = withAlpha(var26, var14);
         int var29 = withAlpha(var25, 0);
         int var30 = withAlpha(var26, 0);
         vtx(var0, var1, var21, var3, var22, var27);
         vtx(var0, var1, var21, var15, var22, var29);
         vtx(var0, var1, var23, var15, var24, var30);
         vtx(var0, var1, var21, var3, var22, var27);
         vtx(var0, var1, var23, var15, var24, var30);
         vtx(var0, var1, var23, var3, var24, var28);
      }

   }

   private static void emitVerticalSegment(net.minecraft.client.render.BufferBuilder var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9, int var10) {
      vtx(var0, var1, var2, var3 - var8, var4, var9);
      vtx(var0, var1, var2, var3 + var8, var4, var9);
      vtx(var0, var1, var5, var6 + var8, var7, var10);
      vtx(var0, var1, var2, var3 - var8, var4, var9);
      vtx(var0, var1, var5, var6 + var8, var7, var10);
      vtx(var0, var1, var5, var6 - var8, var7, var10);
   }

   private static void drawDiamondQuad3D(net.minecraft.client.render.BufferBuilder var0, Matrix4f var1, float var2, float var3, float var4, float var5, int var6) {
      int var7 = withAlpha(var6, Math.round((float)(var6 >>> 24 & 255) * 0.55F));
      float[][] var8 = new float[][]{{var2 + var5, var3, var4}, {var2, var3, var4 + var5}, {var2 - var5, var3, var4}, {var2, var3, var4 - var5}};

      for(int var9 = 0; var9 < 4; ++var9) {
         float[] var10 = var8[var9];
         float[] var11 = var8[(var9 + 1) % 4];
         vtx(var0, var1, var2, var3 + var5 * 1.35F, var4, var7);
         vtx(var0, var1, var10[0], var10[1], var10[2], var6);
         vtx(var0, var1, var11[0], var11[1], var11[2], var6);
         vtx(var0, var1, var2, var3 - var5 * 1.35F, var4, var7);
         vtx(var0, var1, var11[0], var11[1], var11[2], var6);
         vtx(var0, var1, var10[0], var10[1], var10[2], var6);
      }

   }

   private static void vtx(net.minecraft.client.render.BufferBuilder var0, Matrix4f var1, float var2, float var3, float var4, int var5) {
      int var6 = var5 >>> 24 & 255;
      int var7 = var5 >>> 16 & 255;
      int var8 = var5 >>> 8 & 255;
      int var9 = var5 & 255;
      var0.vertex(var1, var2, var3, var4).color(var7, var8, var9, var6);
   }

   private static int resolveColor(VisualColorMode var0, float var1, float var2) {
      float var3 = 0.5F + 0.5F * (float)Math.sin((double)var1 * Math.PI * (double)2.0F + (double)var2 * (double)2.0F);
      int var10000;
      switch (var0.ordinal()) {
         case 0:
            HudTheme var5 = P20n4kClientState.hudTheme;
            var10000 = var5.interpolate(var3);
            break;
         case 1:
            var10000 = P20n4kRenderUtil.lerpColor(-16718337, -11699713, var3);
            break;
         case 2:
            var10000 = P20n4kRenderUtil.lerpColor(-57779, -30669, var3);
            break;
         case 3:
            var10000 = P20n4kRenderUtil.lerpColor(-5745161, -45622, var3);
            break;
         case 4:
            var10000 = P20n4kRenderUtil.lerpColor(-16121, -37632, var3);
            break;
         case 5:
            var10000 = P20n4kRenderUtil.lerpColor(-16718218, -16718337, var3);
            break;
         case 6:
            float var4 = (var1 + var2 * 0.22F) % 1.0F;
            if (var4 < 0.0F) {
               ++var4;
            }

            var10000 = Color.HSBtoRGB(var4, 0.88F, 1.0F) | -16777216;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      return var10000;
   }

   private static int withAlpha(int var0, int var1) {
      return (var1 & 255) << 24 | var0 & 16777215;
   }

   private static record SparkParticle(double x, double y, double z, double vx, double vy, double vz, long bornMs, long lifeMs, float hueOffset) {
   }

   private static record TargetEffect(int entityId, long firstHitMs, long lastHitMs) {
   }

   public static enum VisualColorMode {
      CLIENT_THEME("Motyw klienta"),
      NEON_CYAN("Cyjan / Neon"),
      CRIMSON("Czerwony"),
      PURPLE("Fioletowy"),
      GOLD("Złoty"),
      GREEN("Szmaragdowy"),
      RAINBOW("Tęcza RGB");

      private final String label;

      private VisualColorMode(String var3) {
         this.label = var3;
      }

      public String getLabel() {
         return this.label;
      }

      // $FF: synthetic method
      private static VisualColorMode[] $values() {
         return new VisualColorMode[]{CLIENT_THEME, NEON_CYAN, CRIMSON, PURPLE, GOLD, GREEN, RAINBOW};
      }
   }

   public static enum VisualStyle {
      NEON_RING("Neonowy Pierścień"),
      DOUBLE_HELIX("Podwójna Helisa"),
      SHOCKWAVE("Fala + Orbita"),
      CRYSTAL_ORBIT("Orbitujące Kryształy");

      private final String label;

      private VisualStyle(String var3) {
         this.label = var3;
      }

      public String getLabel() {
         return this.label;
      }

      // $FF: synthetic method
      private static VisualStyle[] $values() {
         return new VisualStyle[]{NEON_RING, DOUBLE_HELIX, SHOCKWAVE, CRYSTAL_ORBIT};
      }
   }
}
