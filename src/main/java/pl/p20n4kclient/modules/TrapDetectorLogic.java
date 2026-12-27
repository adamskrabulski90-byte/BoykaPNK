package pl.p20n4kclient.modules;

import com.mojang.blaze3d.platform.GlStateManager.DstFactor;
import com.mojang.blaze3d.platform.GlStateManager.SrcFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.util.Formatting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.block.BannerBlock;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.SignBlock;
import net.minecraft.block.WallBannerBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.text.Text;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.MutableText;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.block.HangingSignBlock;
import net.minecraft.block.WallHangingSignBlock;
import net.minecraft.client.render.VertexFormat.DrawMode;
import org.joml.Matrix4f;
import pl.p20n4kclient.P20n4kClientState;
import pl.p20n4kclient.ui.P20n4kRenderUtil;
import pl.p20n4kclient.ui.ProjectionHelper;

public final class TrapDetectorLogic {
   private static final String VOICE_PATH = "/assets/p20n4kclient/sounds/trap_alert_pl.wav";
   private static final long WAYPOINT_TTL_MS = 25000L;
   private static final long ALERT_COOLDOWN_MS = 16000L;
   private static final List<TrapWaypoint> WAYPOINTS = new ArrayList();
   private static int scanTickCounter = 0;
   private static long lastVoiceMs = 0L;

   private TrapDetectorLogic() {
   }

   public static synchronized void clear() {
      WAYPOINTS.clear();
      scanTickCounter = 0;
      lastVoiceMs = 0L;
   }

   public static void onClientTick(net.minecraft.client.MinecraftClient var0) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.TRAP_DETECTOR.isEnabled()) {
         if (var0 != null && var0.world != null && var0.player != null) {
            long var1 = System.currentTimeMillis();
            synchronized(TrapDetectorLogic.class) {
               Iterator var4 = WAYPOINTS.iterator();

               while(var4.hasNext()) {
                  if (var1 > ((TrapWaypoint)var4.next()).expiresAtMs) {
                     var4.remove();
                  }
               }
            }

            if (++scanTickCounter >= 10) {
               scanTickCounter = 0;
               int var31 = Math.max(8, Math.min(48, Math.round(P20n4kClientState.TRAP_DETECTOR_RADIUS.getValue())));
               int var32 = Math.max(1, Math.round(P20n4kClientState.TRAP_DETECTOR_MIN_BLOCKS.getValue()));
               net.minecraft.util.math.BlockPos var5 = var0.player.getBlockPos();
               int var6 = 0;
               int var7 = 0;
               double var8 = (double)0.0F;
               double var10 = (double)0.0F;
               double var12 = (double)0.0F;
               int var14 = 0;
               String var15 = null;
               double var16 = (double)var31 * (double)var31;

               for(net.minecraft.entity.Entity var19 : var0.world.getEntities()) {
                  if (!(var19.squaredDistanceTo(var0.player) > var16)) {
                     if (var19 instanceof net.minecraft.entity.vehicle.AbstractMinecartEntity) {
                        ++var6;
                        var8 += var19.getX();
                        var10 += var19.getY();
                        var12 += var19.getZ();
                        ++var14;
                        var15 = "Wagonik";
                     } else if (var19 instanceof net.minecraft.entity.decoration.painting.PaintingEntity || var19 instanceof net.minecraft.entity.decoration.ItemFrameEntity) {
                        ++var7;
                        var8 += var19.getX();
                        var10 += var19.getY();
                        var12 += var19.getZ();
                        ++var14;
                        if (var15 == null) {
                           var15 = var19 instanceof net.minecraft.entity.decoration.painting.PaintingEntity ? "Obrazy" : "Ramki";
                        }
                     }
                  }
               }

               int var33 = Math.max(var0.world.getBottomY(), var5.getY() - 12);
               int var34 = Math.min(var0.world.getTopYInclusive() - 1, var5.getY() + 14);
               net.minecraft.util.math.BlockPos.Mutable var20 = new net.minecraft.util.math.BlockPos.Mutable();

               for(int var21 = -var31; var21 <= var31; ++var21) {
                  for(int var22 = -var31; var22 <= var31; ++var22) {
                     if (var21 * var21 + var22 * var22 <= var31 * var31) {
                        int var23 = var5.getX() + var21;
                        int var24 = var5.getZ() + var22;

                        for(int var25 = var33; var25 <= var34; ++var25) {
                           var20.set(var23, var25, var24);
                           net.minecraft.block.BlockState var26 = var0.world.getBlockState(var20);
                           if (!var26.isAir()) {
                              net.minecraft.block.Block var27 = var26.getBlock();
                              if (isTrapBlock(var27)) {
                                 ++var7;
                                 var8 += (double)var23 + (double)0.5F;
                                 var10 += (double)var25 + (double)0.5F;
                                 var12 += (double)var24 + (double)0.5F;
                                 ++var14;
                                 if (var15 == null) {
                                    var15 = !(var27 instanceof net.minecraft.block.BannerBlock) && !(var27 instanceof net.minecraft.block.WallBannerBlock) ? "Tabliczki" : "Banery";
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               boolean var35 = var6 >= 1 || var7 >= var32;
               if (var35 && var14 > 0) {
                  net.minecraft.util.math.BlockPos var36 = net.minecraft.util.math.BlockPos.ofFloored(var8 / (double)var14, var10 / (double)var14, var12 / (double)var14);
                  String var37 = var15 == null ? "Trap" : var15;
                  synchronized(TrapDetectorLogic.class) {
                     for(TrapWaypoint var41 : WAYPOINTS) {
                        if (var41.pos.getSquaredDistance(var36) <= (double)144.0F) {
                           var41.expiresAtMs = var1 + 25000L;
                           if (var1 - var41.lastAlertMs < 16000L) {
                              return;
                           }

                           var41.lastAlertMs = var1;
                           dispatchAlert(var0, var41.pos, var37, var1);
                           return;
                        }
                     }

                     TrapWaypoint var40 = new TrapWaypoint(var36, var37, var1 + 25000L, var1);
                     WAYPOINTS.add(var40);
                     dispatchAlert(var0, var36, var37, var1);
                  }
               }
            }
         }
      }
   }

   private static void dispatchAlert(net.minecraft.client.MinecraftClient var0, net.minecraft.util.math.BlockPos var1, String var2, long var3) {
      if (P20n4kClientState.TRAP_DETECTOR_VOICE.getValue() && var3 - lastVoiceMs >= 4500L) {
         lastVoiceMs = var3;
         P20n4kAudioUtil.playResourceAsync("/assets/p20n4kclient/sounds/trap_alert_pl.wav", 0.92F);
      }

      if (P20n4kClientState.TRAP_DETECTOR_NOTICE.getValue() && var0.player != null) {
         net.minecraft.client.network.ClientPlayerEntity var10000 = var0.player;
         net.minecraft.text.MutableText var10001 = net.minecraft.text.Text.literal("⚠ UWAGA: ").formatted(new net.minecraft.util.Formatting[]{net.minecraft.util.Formatting.RED, net.minecraft.util.Formatting.BOLD}).append(net.minecraft.text.Text.literal("Możliwy trap w pobliżu (" + var2 + ") ").formatted(net.minecraft.util.Formatting.YELLOW));
         int var10002 = var1.getX();
         var10000.sendMessage(var10001.append(net.minecraft.text.Text.literal("[" + var10002 + ", " + var1.getY() + ", " + var1.getZ() + "]").formatted(net.minecraft.util.Formatting.WHITE)), false);
         var0.player.sendMessage(net.minecraft.text.Text.literal("⚠ Możliwy trap (" + var2 + ") @ " + var1.getX() + " " + var1.getY() + " " + var1.getZ()).formatted(new net.minecraft.util.Formatting[]{net.minecraft.util.Formatting.RED, net.minecraft.util.Formatting.BOLD}), true);
      }

   }

   private static boolean isTrapBlock(net.minecraft.block.Block var0) {
      return var0 instanceof net.minecraft.block.SignBlock || var0 instanceof net.minecraft.block.WallSignBlock || var0 instanceof net.minecraft.block.HangingSignBlock || var0 instanceof net.minecraft.block.WallHangingSignBlock || var0 instanceof net.minecraft.block.BannerBlock || var0 instanceof net.minecraft.block.WallBannerBlock;
   }

   public static void renderWorld(net.minecraft.client.MinecraftClient var0, Matrix4f var1, net.minecraft.util.math.Vec3d var2, float var3) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.TRAP_DETECTOR.isEnabled() && P20n4kClientState.TRAP_DETECTOR_WAYPOINT.getValue() && var0 != null && var0.world != null) {
         ArrayList var4;
         synchronized(TrapDetectorLogic.class) {
            if (WAYPOINTS.isEmpty()) {
               return;
            }

            var4 = new ArrayList(WAYPOINTS);
         }

         RenderSystem.enableBlend();
         RenderSystem.blendFuncSeparate(com.mojang.blaze3d.platform.GlStateManager.SrcFactor.SRC_ALPHA, com.mojang.blaze3d.platform.GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA, com.mojang.blaze3d.platform.GlStateManager.SrcFactor.ONE, com.mojang.blaze3d.platform.GlStateManager.DstFactor.ZERO);
         RenderSystem.disableDepthTest();
         RenderSystem.disableCull();
         RenderSystem.setShader(net.minecraft.client.render.ShaderProgramKeys.POSITION_COLOR);
         double var24 = (double)0.5F + (double)0.5F * Math.sin((double)System.nanoTime() / (double)1.6E8F);
         float var7 = 1.0F;
         float var8 = (float)(0.2 + 0.3 * var24);
         float var9 = 0.15F;
         float var10 = (float)(0.55 + 0.35 * var24);
         net.minecraft.client.render.Tessellator var11 = net.minecraft.client.render.Tessellator.getInstance();
         net.minecraft.client.render.BufferBuilder var12 = var11.begin(net.minecraft.client.render.VertexFormat.DrawMode.DEBUG_LINES, net.minecraft.client.render.VertexFormats.POSITION_COLOR);
         

         for(TrapWaypoint var14 : (Iterable<TrapWaypoint>)(Iterable<?>)var4) {
            float var15 = (float)((double)var14.pos.getX() - var2.x);
            float var16 = (float)((double)var14.pos.getY() - var2.y);
            float var17 = (float)((double)var14.pos.getZ() - var2.z);
            float var18 = var15 + 1.0F;
            float var19 = var16 + 1.0F;
            float var20 = var17 + 1.0F;
            drawBoxLines(var12, var1, var15, var16, var17, var18, var19, var20, var7, var8, var9, var10);
            float var21 = var15 + 0.5F;
            float var22 = var17 + 0.5F;
            var12.vertex(var1, var21, var16, var22).color(var7, var8, var9, 0.9F);
            var12.vertex(var1, var21, var16 + 18.0F, var22).color(var7, var8, var9, 0.08F);
         }

         { var p20b = var12.endNullable(); if (p20b != null) net.minecraft.client.render.BufferRenderer.drawWithGlobalProgram(p20b); }
         RenderSystem.enableCull();
         RenderSystem.enableDepthTest();
         RenderSystem.disableBlend();
      }
   }

   public static void renderOverlay(net.minecraft.client.gui.DrawContext var0, net.minecraft.client.MinecraftClient var1, float var2) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.TRAP_DETECTOR.isEnabled() && P20n4kClientState.TRAP_DETECTOR_WAYPOINT.getValue() && ProjectionHelper.isValid() && var1 != null && var1.player != null) {
         ArrayList var3;
         synchronized(TrapDetectorLogic.class) {
            if (WAYPOINTS.isEmpty()) {
               return;
            }

            var3 = new ArrayList(WAYPOINTS);
         }

         net.minecraft.client.font.TextRenderer var15 = var1.textRenderer;

         for(TrapWaypoint var6 : (Iterable<TrapWaypoint>)(Iterable<?>)var3) {
            net.minecraft.util.math.Vec3d var7 = net.minecraft.util.math.Vec3d.ofCenter(var6.pos).add((double)0.0F, 1.35, (double)0.0F);
            ProjectionHelper.ProjectedPoint var8 = ProjectionHelper.project(var7, var1);
            if (var8 != null && var8.inFront()) {
               int var9 = (int)Math.round(Math.sqrt(var1.player.squaredDistanceTo(var7)));
               String var10 = "⚠ TRAP (" + var6.reason + ") [" + var9 + "m]";
               int var11 = P20n4kRenderUtil.getTextWidth(var15, var10, 0.88F);
               float var12 = var8.x() - (float)(var11 + 12) * 0.5F;
               float var13 = var8.y() - 10.0F;
               P20n4kRenderUtil.fillRoundedRect(var0, var12, var13, (float)var11 + 12.0F, 15.0F, 4.0F, -551941874);
               P20n4kRenderUtil.drawRoundedBorder(var0, var12, var13, (float)var11 + 12.0F, 15.0F, 4.0F, 0.9F, -49067);
               P20n4kRenderUtil.drawText(var0, var15, var10, var12 + 6.0F, var13 + 3.5F, 0.88F, -39307, true);
            }
         }

      }
   }

   private static void drawBoxLines(net.minecraft.client.render.BufferBuilder var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10, float var11) {
      line(var0, var1, var2, var3, var4, var5, var3, var4, var8, var9, var10, var11);
      line(var0, var1, var5, var3, var4, var5, var3, var7, var8, var9, var10, var11);
      line(var0, var1, var5, var3, var7, var2, var3, var7, var8, var9, var10, var11);
      line(var0, var1, var2, var3, var7, var2, var3, var4, var8, var9, var10, var11);
      line(var0, var1, var2, var6, var4, var5, var6, var4, var8, var9, var10, var11);
      line(var0, var1, var5, var6, var4, var5, var6, var7, var8, var9, var10, var11);
      line(var0, var1, var5, var6, var7, var2, var6, var7, var8, var9, var10, var11);
      line(var0, var1, var2, var6, var7, var2, var6, var4, var8, var9, var10, var11);
      line(var0, var1, var2, var3, var4, var2, var6, var4, var8, var9, var10, var11);
      line(var0, var1, var5, var3, var4, var5, var6, var4, var8, var9, var10, var11);
      line(var0, var1, var5, var3, var7, var5, var6, var7, var8, var9, var10, var11);
      line(var0, var1, var2, var3, var7, var2, var6, var7, var8, var9, var10, var11);
   }

   private static void line(net.minecraft.client.render.BufferBuilder var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10, float var11) {
      var0.vertex(var1, var2, var3, var4).color(var8, var9, var10, var11);
      var0.vertex(var1, var5, var6, var7).color(var8, var9, var10, var11);
   }

   private static final class TrapWaypoint {
      final net.minecraft.util.math.BlockPos pos;
      final String reason;
      long expiresAtMs;
      long lastAlertMs;

      TrapWaypoint(net.minecraft.util.math.BlockPos var1, String var2, long var3, long var5) {
         this.pos = var1;
         this.reason = var2;
         this.expiresAtMs = var3;
         this.lastAlertMs = var5;
      }
   }
}
