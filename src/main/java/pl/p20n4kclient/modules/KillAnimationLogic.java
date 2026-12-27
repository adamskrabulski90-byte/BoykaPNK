package pl.p20n4kclient.modules;

import com.mojang.blaze3d.platform.GlStateManager.DstFactor;
import com.mojang.blaze3d.platform.GlStateManager.SrcFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.client.render.VertexFormat.DrawMode;
import org.joml.Matrix4f;
import pl.p20n4kclient.P20n4kClientState;

public final class KillAnimationLogic {
   private static final long TRACK_WINDOW_MS = 25000L;
   private static final long DEDUPE_MS = 4000L;
   private static final long EFFECT_DURATION_MS = 3200L;
   private static final Map<Integer, Long> RECENT_TARGETS = new LinkedHashMap();
   private static final Map<Integer, Long> TRIGGERED_IDS = new LinkedHashMap();
   private static final List<KillEffectInstance> EFFECTS = new ArrayList();
   private static final List<BloodParticle> BLOOD_PARTICLES = new ArrayList();
   private static final Random RNG = new Random();
   private static volatile long lastCombatActionMs = 0L;

   private KillAnimationLogic() {
   }

   public static synchronized void clear() {
      RECENT_TARGETS.clear();
      TRIGGERED_IDS.clear();
      EFFECTS.clear();
      BLOOD_PARTICLES.clear();
      lastCombatActionMs = 0L;
   }

   public static synchronized void recordAttack(net.minecraft.entity.Entity var0) {
      long var1 = System.currentTimeMillis();
      lastCombatActionMs = var1;
      if (var0 instanceof net.minecraft.entity.player.PlayerEntity) {
         RECENT_TARGETS.put(var0.getId(), var1);
      }

   }

   public static void triggerTest() {
      net.minecraft.client.MinecraftClient var0 = net.minecraft.client.MinecraftClient.getInstance();
      if (var0 != null && var0.player != null && var0.world != null) {
         net.minecraft.util.math.Vec3d var1 = var0.player.getRotationVec(1.0F);
         net.minecraft.util.math.Vec3d var2 = new net.minecraft.util.math.Vec3d(var1.x, (double)0.0F, var1.z);
         if (var2.lengthSquared() < 0.001) {
            var2 = new net.minecraft.util.math.Vec3d((double)0.0F, (double)0.0F, (double)1.0F);
         } else {
            var2 = var2.normalize();
         }

         net.minecraft.util.math.Vec3d var3 = var0.player.getPos().add(var2.multiply(2.4));
         float var4 = var0.player.getYaw() + 180.0F;
         spawnEffect(var0, var3.x, var3.y, var3.z, var4, P20n4kClientState.KILL_ANIMATION_STYLE.getValue());
      }
   }

   public static void onClientTick(net.minecraft.client.MinecraftClient var0) {
      if (P20n4kClientState.isActivated() && (P20n4kClientState.KILL_ANIMATION.isEnabled() || P20n4kClientState.DUEL_WIN.isEnabled())) {
         if (var0 != null && var0.world != null && var0.player != null) {
            long var1 = System.currentTimeMillis();
            boolean var3 = P20n4kClientState.KILL_ANIMATION_ONLY_MY_HITS.getValue();
            synchronized(KillAnimationLogic.class) {
               pruneExpired(var1);

               for(net.minecraft.entity.Entity var6 : var0.world.getEntities()) {
                  if (var6 instanceof net.minecraft.entity.player.PlayerEntity) {
                     net.minecraft.entity.player.PlayerEntity var7 = (net.minecraft.entity.player.PlayerEntity)var6;
                     if (var6 != var0.player) {
                        int var8 = var6.getId();
                        boolean var9 = RECENT_TARGETS.containsKey(var8) || var1 - lastCombatActionMs <= 3500L && var6.squaredDistanceTo(var0.player) <= (double)49.0F;
                        if ((!var3 || var9) && (var3 || var9 || !(var6.squaredDistanceTo(var0.player) > (double)1600.0F)) && (var7.isDead() || !var7.isAlive() || var7.getHealth() <= 0.0F || var7.deathTime > 0)) {
                           triggerOnceForEntity(var0, var7);
                        }
                     }
                  }
               }

               tickEffects(var0, var1);
            }
         }
      }
   }

   public static void onDeathStatus(net.minecraft.client.MinecraftClient var0, net.minecraft.entity.Entity var1) {
      if (P20n4kClientState.isActivated() && (P20n4kClientState.KILL_ANIMATION.isEnabled() || P20n4kClientState.DUEL_WIN.isEnabled())) {
         if (var0 != null && var0.player != null && var1 instanceof net.minecraft.entity.player.PlayerEntity) {
            net.minecraft.entity.player.PlayerEntity var2 = (net.minecraft.entity.player.PlayerEntity)var1;
            if (var1 != var0.player) {
               long var3 = System.currentTimeMillis();
               synchronized(KillAnimationLogic.class) {
                  pruneExpired(var3);
                  boolean var6 = RECENT_TARGETS.containsKey(var1.getId()) || var3 - lastCombatActionMs <= 3500L && var1.squaredDistanceTo(var0.player) <= (double)49.0F;
                  if (P20n4kClientState.KILL_ANIMATION_ONLY_MY_HITS.getValue() && !var6) {
                     return;
                  }

                  triggerOnceForEntity(var0, var2);
                  return;
               }
            }
         }

      }
   }

   public static void onEntityRemoved(net.minecraft.client.MinecraftClient var0, net.minecraft.entity.Entity var1, net.minecraft.entity.Entity.RemovalReason var2) {
      if (P20n4kClientState.isActivated() && (P20n4kClientState.KILL_ANIMATION.isEnabled() || P20n4kClientState.DUEL_WIN.isEnabled())) {
         if (var0 != null && var0.player != null && var1 instanceof net.minecraft.entity.player.PlayerEntity) {
            net.minecraft.entity.player.PlayerEntity var3 = (net.minecraft.entity.player.PlayerEntity)var1;
            if (var1 != var0.player) {
               long var4 = System.currentTimeMillis();
               synchronized(KillAnimationLogic.class) {
                  pruneExpired(var4);
                  boolean var7 = RECENT_TARGETS.containsKey(var1.getId());
                  if (P20n4kClientState.KILL_ANIMATION_ONLY_MY_HITS.getValue() && !var7) {
                     return;
                  }

                  boolean var8 = var2 == net.minecraft.entity.Entity.RemovalReason.KILLED || var3.isDead() || var3.getHealth() <= 0.0F || var3.deathTime > 0;
                  if (var8 || var7 && var2 == net.minecraft.entity.Entity.RemovalReason.DISCARDED) {
                     triggerOnceForEntity(var0, var3);
                  }

                  return;
               }
            }
         }

      }
   }

   private static void triggerOnceForEntity(net.minecraft.client.MinecraftClient var0, net.minecraft.entity.LivingEntity var1) {
      long var2 = System.currentTimeMillis();
      int var4 = var1.getId();
      Long var5 = (Long)TRIGGERED_IDS.get(var4);
      if (var5 == null || var2 - var5 >= 4000L) {
         TRIGGERED_IDS.put(var4, var2);
         RECENT_TARGETS.remove(var4);
         if (P20n4kClientState.KILL_ANIMATION.isEnabled()) {
            spawnEffect(var0, var1.getX(), var1.getY(), var1.getZ(), var1.getYaw(), P20n4kClientState.KILL_ANIMATION_STYLE.getValue());
         }

         DuelWinLogic.onPlayerDefeated(var0, var1.getX(), var1.getY(), var1.getZ(), var1.getYaw(), var1.getName().getString());
      }
   }

   private static void spawnEffect(net.minecraft.client.MinecraftClient var0, double var1, double var3, double var5, float var7, KillAnimStyle var8) {
      long var9 = System.currentTimeMillis();
      synchronized(KillAnimationLogic.class) {
         EFFECTS.add(new KillEffectInstance(var1, var3, var5, var7, var8, var9));
         if (EFFECTS.size() > 12) {
            EFFECTS.remove(0);
         }
      }

      if (var8 == KillAnimationLogic.KillAnimStyle.WEIRD_RAGDOLL) {
         spawnBloodBurst(var1, var3 + 0.7, var5, 28, (double)0.25F);
      } else if (var8 == KillAnimationLogic.KillAnimStyle.LIGHTNING_LAUNCH) {
         if (var0.player != null) {
            var0.player.playSound(net.minecraft.sound.SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 0.55F, 1.15F);
         }

         spawnBloodBurst(var1, var3 + 0.9, var5, 24, 0.32);
      }

   }

   private static void tickEffects(net.minecraft.client.MinecraftClient var0, long var1) {
      for(KillEffectInstance var4 : EFFECTS) {
         float var5 = (float)(var1 - var4.startMs) / 1000.0F;
         if (var4.style == KillAnimationLogic.KillAnimStyle.ANVIL_BLOOD && !var4.impactDone && var5 >= 0.42F) {
            var4.impactDone = true;
            if (var0.player != null) {
               var0.player.playSound(net.minecraft.sound.SoundEvents.BLOCK_ANVIL_LAND, 0.85F, 0.95F);
            }

            spawnBloodBurst(var4.x, var4.y + 0.35, var4.z, 36, 0.34);
         } else if (var4.style == KillAnimationLogic.KillAnimStyle.BEND_SLAP) {
            float[] var6 = new float[]{0.35F, 0.85F, 1.35F, 1.85F};

            for(int var7 = 0; var7 < var6.length; ++var7) {
               if (var4.slapCount <= var7 && var5 >= var6[var7]) {
                  var4.slapCount = var7 + 1;
                  if (var0.player != null) {
                     var0.player.playSound(net.minecraft.sound.SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, 0.85F, 1.35F);
                     var0.player.playSound(net.minecraft.sound.SoundEvents.ENTITY_SLIME_SQUISH, 0.55F, 1.25F);
                  }

                  spawnSlapBurst(var4.x, var4.y + 0.85, var4.z, 14);
               }
            }
         }
      }

   }

   private static void spawnBloodBurst(double var0, double var2, double var4, int var6, double var7) {
      long var9 = System.currentTimeMillis();

      for(int var11 = 0; var11 < var6; ++var11) {
         double var12 = RNG.nextDouble() * Math.PI * (double)2.0F;
         double var14 = var7 * (0.35 + RNG.nextDouble() * 0.85);
         double var16 = Math.cos(var12) * var14;
         double var18 = Math.sin(var12) * var14;
         double var20 = 1.4 + RNG.nextDouble() * 2.4;
         int var22 = RNG.nextBoolean() ? -3665888 : -7731182;
         BLOOD_PARTICLES.add(new BloodParticle(var0, var2, var4, var16 * (double)6.0F, var20, var18 * (double)6.0F, var22, var9, 1100L + (long)RNG.nextInt(700)));
      }

   }

   private static void spawnSlapBurst(double var0, double var2, double var4, int var6) {
      long var7 = System.currentTimeMillis();

      for(int var9 = 0; var9 < var6; ++var9) {
         double var10 = RNG.nextDouble() * Math.PI * (double)2.0F;
         double var12 = 1.2 + RNG.nextDouble() * 1.8;
         double var14 = Math.cos(var10) * var12;
         double var16 = Math.sin(var10) * var12;
         double var18 = 0.8 + RNG.nextDouble() * (double)1.5F;
         int var20 = RNG.nextBoolean() ? -43606 : -56764;
         BLOOD_PARTICLES.add(new BloodParticle(var0, var2, var4, var14, var18, var16, var20, var7, 650L + (long)RNG.nextInt(300)));
      }

   }

   private static void pruneExpired(long var0) {
      RECENT_TARGETS.entrySet().removeIf((var2) -> var0 - (Long)var2.getValue() > 25000L);
      TRIGGERED_IDS.entrySet().removeIf((var2) -> var0 - (Long)var2.getValue() > 4000L);
      EFFECTS.removeIf((var2) -> var0 - var2.startMs > 3200L);
      BLOOD_PARTICLES.removeIf((var2) -> var0 - var2.bornMs > var2.lifeMs);
   }

   public static void renderWorld(net.minecraft.client.MinecraftClient var0, Matrix4f var1, net.minecraft.util.math.Vec3d var2, float var3) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.KILL_ANIMATION.isEnabled()) {
         if (var0 != null && var0.world != null) {
            long var4 = System.currentTimeMillis();
            ArrayList var6;
            ArrayList var7;
            synchronized(KillAnimationLogic.class) {
               pruneExpired(var4);
               if (EFFECTS.isEmpty() && BLOOD_PARTICLES.isEmpty()) {
                  return;
               }

               var6 = new ArrayList(EFFECTS);
               var7 = new ArrayList(BLOOD_PARTICLES);
            }

            RenderSystem.enableBlend();
            RenderSystem.blendFunc(com.mojang.blaze3d.platform.GlStateManager.SrcFactor.SRC_ALPHA, com.mojang.blaze3d.platform.GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA);
            RenderSystem.disableCull();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.setShader(net.minecraft.client.render.ShaderProgramKeys.POSITION_COLOR);
            net.minecraft.client.render.BufferBuilder var19 = net.minecraft.client.render.Tessellator.getInstance().begin(net.minecraft.client.render.VertexFormat.DrawMode.TRIANGLES, net.minecraft.client.render.VertexFormats.POSITION_COLOR);
            
            boolean var9 = false;

            for(KillEffectInstance var11 : (Iterable<KillEffectInstance>)(Iterable<?>)var6) {
               float var12 = (float)(var4 - var11.startMs) / 1000.0F;
               float var13 = net.minecraft.util.math.MathHelper.clamp((float)(var4 - var11.startMs) / 3200.0F, 0.0F, 1.0F);
               float var14 = 1.0F - net.minecraft.util.math.MathHelper.clamp((var13 - 0.78F) / 0.22F, 0.0F, 1.0F);
               if (!(var14 <= 0.02F)) {
                  var9 = true;
                  float var15 = (float)(var11.x - var2.x);
                  float var16 = (float)(var11.y - var2.y);
                  float var17 = (float)(var11.z - var2.z);
                  switch (var11.style.ordinal()) {
                     case 0:
                        renderAnvilBlood(var19, var1, var15, var16, var17, var11.yaw, var12, var14);
                        break;
                     case 1:
                        renderBendSlap(var19, var1, var15, var16, var17, var11.yaw, var12, var14);
                        break;
                     case 2:
                        renderWeirdRagdoll(var19, var1, var15, var16, var17, var11.yaw, var12, var14);
                        break;
                     case 3:
                        renderLightningLaunch(var19, var1, var15, var16, var17, var11.yaw, var12, var14);
                  }
               }
            }

            for(BloodParticle var21 : (Iterable<BloodParticle>)(Iterable<?>)var7) {
               float var22 = (float)(var4 - var21.bornMs) / (float)var21.lifeMs;
               if (!(var22 < 0.0F) && !(var22 >= 1.0F)) {
                  float var23 = (float)(var4 - var21.bornMs) / 1000.0F;
                  float var24 = (float)(var21.x + var21.vx * (double)var23 - var2.x);
                  float var25 = (float)(Math.max(var21.y - 0.85, var21.y + var21.vy * (double)var23 - (double)4.5F * (double)var23 * (double)var23) - var2.y);
                  float var26 = (float)(var21.z + var21.vz * (double)var23 - var2.z);
                  int var27 = Math.round((1.0F - var22) * 240.0F);
                  drawCube(var19, var1, var24, var25, var26, 0.055F, withAlpha(var21.color, var27));
                  var9 = true;
               }
            }

            if (var9) {
               { var p20b = var19.endNullable(); if (p20b != null) net.minecraft.client.render.BufferRenderer.drawWithGlobalProgram(p20b); }
            } else {
               { var p20b = var19.endNullable(); if (p20b != null) p20b.close(); }
            }

            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
         }
      }
   }

   private static void renderAnvilBlood(net.minecraft.client.render.BufferBuilder var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      float var8 = net.minecraft.util.math.MathHelper.clamp(var6 / 0.35F, 0.0F, 1.0F);
      float var9 = net.minecraft.util.math.MathHelper.clamp(var6 / 0.42F, 0.0F, 1.0F);
      float var10 = Math.max(0.0F, var6 - 0.42F);
      float var11 = var6 >= 0.42F ? 0.22F : 1.0F;
      if (var6 >= 0.42F) {
         float var12 = net.minecraft.util.math.MathHelper.clamp(0.35F + var10 * 1.4F, 0.35F, 1.45F);
         drawBloodPool(var0, var1, var2, var3 + 0.02F, var4, var12, var7 * 0.85F);
      }

      Matrix4f var15 = (new Matrix4f(var1)).translate(var2, var3 + 0.18F, var4).rotateY((float)Math.toRadians((double)(-var5))).scale(1.0F, var11, 1.0F).rotateX((float)Math.toRadians((double)(86.0F * var8))).rotateZ((float)Math.toRadians((double)(22.0F * var8)));
      drawHumanoid(var0, var15, 0.0F, 0.0F, 0.25F, -0.25F, -0.35F, 0.35F, 0.0F, var7);
      float var13 = var3 + 0.05F + (1.0F - var9 * var9) * 4.8F;
      Matrix4f var14 = (new Matrix4f(var1)).translate(var2, var13, var4).rotateY((float)Math.toRadians((double)(-var5)));
      drawAnvil3D(var0, var14, var7);
   }

   private static void renderBendSlap(net.minecraft.client.render.BufferBuilder var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      float var8 = var6 % 0.5F / 0.5F;
      float var9 = (float)Math.sin((double)var8 * Math.PI);
      float var10 = var8 > 0.65F ? (float)Math.sin((double)((var8 - 0.65F) / 0.35F) * Math.PI) * 0.14F : 0.0F;
      Matrix4f var11 = (new Matrix4f(var1)).translate(var2, var3, var4).rotateY((float)Math.toRadians((double)(-var5)));
      drawBox(var0, var11, -0.2F, 0.0F, -0.1F, 0.0F, 0.72F, 0.1F, withAlpha(-13944217, Math.round(235.0F * var7)));
      drawBox(var0, var11, 0.02F, 0.0F, -0.1F, 0.22F, 0.72F, 0.1F, withAlpha(-13944217, Math.round(235.0F * var7)));
      Matrix4f var12 = (new Matrix4f(var11)).translate(0.0F, 0.72F + var10 * 0.25F, 0.0F).rotateX((float)Math.toRadians((double)(76.0F + var10 * 35.0F)));
      drawBox(var0, var12, -0.22F, 0.0F, -0.12F, 0.22F, 0.72F, 0.12F, withAlpha(-12944219, Math.round(235.0F * var7)));
      Matrix4f var13 = (new Matrix4f(var12)).translate(0.0F, 0.72F, 0.0F).rotateX((float)Math.toRadians((double)-35.0F));
      drawBox(var0, var13, -0.2F, 0.0F, -0.2F, 0.2F, 0.4F, 0.2F, withAlpha(-1524066, Math.round(240.0F * var7)));
      Matrix4f var14 = (new Matrix4f(var12)).translate(-0.32F, 0.68F, 0.0F).rotateX((float)Math.toRadians((double)-65.0F));
      drawBox(var0, var14, -0.09F, -0.66F, -0.09F, 0.09F, 0.0F, 0.09F, withAlpha(-1524066, Math.round(235.0F * var7)));
      float var15 = -115.0F + var9 * 145.0F;
      Matrix4f var16 = (new Matrix4f(var12)).translate(0.3F, 0.65F, 0.0F).rotateX((float)Math.toRadians((double)var15)).rotateZ((float)Math.toRadians((double)-22.0F));
      drawBox(var0, var16, -0.09F, -0.68F, -0.09F, 0.09F, 0.0F, 0.09F, withAlpha(-1524066, Math.round(240.0F * var7)));
      if (var8 > 0.65F) {
         float var17 = 0.18F + (var8 - 0.65F) * 1.6F;
         drawRingXZ(var0, var1, var2, var3 + 0.85F, var4, var17, 0.04F, withAlpha(-47992, Math.round(210.0F * (1.0F - (var8 - 0.65F) / 0.35F) * var7)));
      }

   }

   private static void renderWeirdRagdoll(net.minecraft.client.render.BufferBuilder var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      float var8 = net.minecraft.util.math.MathHelper.clamp(var6 / 0.45F, 0.0F, 1.0F);
      float var9 = (float)Math.sin((double)var8 * Math.PI) * 0.75F;
      float var10 = net.minecraft.util.math.MathHelper.clamp(0.25F + var6 * 0.9F, 0.25F, 1.35F);
      drawBloodPool(var0, var1, var2, var3 + 0.02F, var4, var10, var7 * 0.8F);
      float var11 = (float)Math.sin((double)(var6 * 24.0F)) * 18.0F * (1.0F - net.minecraft.util.math.MathHelper.clamp(var6 / 2.2F, 0.0F, 1.0F));
      Matrix4f var12 = (new Matrix4f(var1)).translate(var2, var3 + 0.2F + var9, var4).rotateY((float)Math.toRadians((double)(-var5 + var6 * 220.0F * (1.0F - var8)))).rotateX((float)Math.toRadians((double)(-92.0F * var8))).rotateZ((float)Math.toRadians((double)(38.0F * var8)));
      drawHumanoid(var0, var12, -50.0F + var11, 60.0F - var11, -40.0F - var11, 45.0F + var11, 25.0F, -20.0F, 0.0F, var7);
   }

   private static void renderLightningLaunch(net.minecraft.client.render.BufferBuilder var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      if (var6 < 0.45F) {
         float var8 = (1.0F - var6 / 0.45F) * var7;
         int var9 = withAlpha(-6686977, Math.round(240.0F * var8));
         float var10 = var2;
         float var11 = var4;

         for(int var12 = 0; var12 < 6; ++var12) {
            float var13 = var3 + (float)var12 * 1.1F;
            float var14 = var3 + (float)(var12 + 1) * 1.1F;
            float var15 = var2 + (float)Math.sin((double)var12 * 2.7 + (double)(var6 * 20.0F)) * 0.35F;
            float var16 = var4 + (float)Math.cos((double)var12 * 3.1 + (double)(var6 * 20.0F)) * 0.35F;
            drawBox(var0, var1, Math.min(var10, var15) - 0.07F, var13, Math.min(var11, var16) - 0.07F, Math.max(var10, var15) + 0.07F, var14, Math.max(var11, var16) + 0.07F, var9);
            var10 = var15;
            var11 = var16;
         }
      }

      float var17 = var6 * var6 * 3.2F;
      Matrix4f var18 = (new Matrix4f(var1)).translate(var2, var3 + var17, var4).rotateY((float)Math.toRadians((double)(-var5 + var6 * 720.0F))).rotateX((float)Math.toRadians((double)(var6 * 240.0F)));
      drawHumanoid(var0, var18, -120.0F, -120.0F, 35.0F, -35.0F, 15.0F, 0.0F, 0.0F, var7);
   }

   private static void drawHumanoid(net.minecraft.client.render.BufferBuilder var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9) {
      int var10 = Math.round(235.0F * var9);
      int var11 = withAlpha(-1524066, var10);
      int var12 = withAlpha(-12944219, var10);
      int var13 = withAlpha(-13944217, var10);
      Matrix4f var14 = (new Matrix4f(var1)).translate(-0.11F, 0.72F, 0.0F).rotateX((float)Math.toRadians((double)var4));
      drawBox(var0, var14, -0.09F, -0.72F, -0.09F, 0.09F, 0.0F, 0.09F, var13);
      Matrix4f var15 = (new Matrix4f(var1)).translate(0.11F, 0.72F, 0.0F).rotateX((float)Math.toRadians((double)var5));
      drawBox(var0, var15, -0.09F, -0.72F, -0.09F, 0.09F, 0.0F, 0.09F, var13);
      Matrix4f var16 = (new Matrix4f(var1)).translate(0.0F, 0.72F, 0.0F).rotateX((float)Math.toRadians((double)var8));
      drawBox(var0, var16, -0.22F, 0.0F, -0.11F, 0.22F, 0.72F, 0.11F, var12);
      Matrix4f var17 = (new Matrix4f(var16)).translate(0.0F, 0.72F, 0.0F).rotateY((float)Math.toRadians((double)var7)).rotateX((float)Math.toRadians((double)var6));
      drawBox(var0, var17, -0.2F, 0.0F, -0.2F, 0.2F, 0.4F, 0.2F, var11);
      Matrix4f var18 = (new Matrix4f(var16)).translate(-0.31F, 0.68F, 0.0F).rotateX((float)Math.toRadians((double)var2));
      drawBox(var0, var18, -0.09F, -0.68F, -0.09F, 0.09F, 0.0F, 0.09F, var11);
      Matrix4f var19 = (new Matrix4f(var16)).translate(0.31F, 0.68F, 0.0F).rotateX((float)Math.toRadians((double)var3));
      drawBox(var0, var19, -0.09F, -0.68F, -0.09F, 0.09F, 0.0F, 0.09F, var11);
   }

   private static void drawAnvil3D(net.minecraft.client.render.BufferBuilder var0, Matrix4f var1, float var2) {
      int var3 = withAlpha(-13947338, Math.round(250.0F * var2));
      int var4 = withAlpha(-12696754, Math.round(250.0F * var2));
      drawBox(var0, var1, -0.38F, 0.0F, -0.38F, 0.38F, 0.24F, 0.38F, var3);
      drawBox(var0, var1, -0.25F, 0.24F, -0.3F, 0.25F, 0.38F, 0.3F, var4);
      drawBox(var0, var1, -0.16F, 0.38F, -0.24F, 0.16F, 0.62F, 0.24F, var3);
      drawBox(var0, var1, -0.32F, 0.62F, -0.48F, 0.32F, 0.98F, 0.48F, var4);
   }

   private static void drawBloodPool(net.minecraft.client.render.BufferBuilder var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6) {
      byte var7 = 24;
      int var8 = withAlpha(-8780272, Math.round(220.0F * var6));
      int var9 = withAlpha(-3928030, Math.round(180.0F * var6));

      for(int var10 = 0; var10 < var7; ++var10) {
         double var11 = (Math.PI * 2D) * (double)var10 / (double)var7;
         double var13 = (Math.PI * 2D) * (double)(var10 + 1) / (double)var7;
         float var15 = 0.85F + 0.15F * (float)Math.sin((double)var10 * 1.9);
         float var16 = 0.85F + 0.15F * (float)Math.sin((double)(var10 + 1) * 1.9);
         float var17 = var2 + (float)Math.cos(var11) * var5 * var15;
         float var18 = var4 + (float)Math.sin(var11) * var5 * var15;
         float var19 = var2 + (float)Math.cos(var13) * var5 * var16;
         float var20 = var4 + (float)Math.sin(var13) * var5 * var16;
         vtx(var0, var1, var2, var3, var4, var8);
         vtx(var0, var1, var17, var3, var18, var9);
         vtx(var0, var1, var19, var3, var20, var9);
      }

   }

   private static void drawRingXZ(net.minecraft.client.render.BufferBuilder var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, int var7) {
      byte var8 = 20;
      float var9 = Math.max(0.02F, var5 - var6);
      float var10 = var5 + var6;

      for(int var11 = 0; var11 < var8; ++var11) {
         double var12 = (Math.PI * 2D) * (double)var11 / (double)var8;
         double var14 = (Math.PI * 2D) * (double)(var11 + 1) / (double)var8;
         float var16 = (float)Math.cos(var12);
         float var17 = (float)Math.sin(var12);
         float var18 = (float)Math.cos(var14);
         float var19 = (float)Math.sin(var14);
         vtx(var0, var1, var2 + var16 * var9, var3, var4 + var17 * var9, var7);
         vtx(var0, var1, var2 + var16 * var10, var3, var4 + var17 * var10, var7);
         vtx(var0, var1, var2 + var18 * var10, var3, var4 + var19 * var10, var7);
         vtx(var0, var1, var2 + var16 * var9, var3, var4 + var17 * var9, var7);
         vtx(var0, var1, var2 + var18 * var10, var3, var4 + var19 * var10, var7);
         vtx(var0, var1, var2 + var18 * var9, var3, var4 + var19 * var9, var7);
      }

   }

   private static void drawCube(net.minecraft.client.render.BufferBuilder var0, Matrix4f var1, float var2, float var3, float var4, float var5, int var6) {
      drawBox(var0, var1, var2 - var5, var3 - var5, var4 - var5, var2 + var5, var3 + var5, var4 + var5, var6);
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

   private static record BloodParticle(double x, double y, double z, double vx, double vy, double vz, int color, long bornMs, long lifeMs) {
   }

   public static enum KillAnimStyle {
      ANVIL_BLOOD("Kowadło + Krew"),
      BEND_SLAP("Wypięcie + Klaps"),
      WEIRD_RAGDOLL("Dziwny Upadek"),
      LIGHTNING_LAUNCH("Piorun + Odlot");

      private final String label;

      private KillAnimStyle(String var3) {
         this.label = var3;
      }

      public String getLabel() {
         return this.label;
      }

      // $FF: synthetic method
      private static KillAnimStyle[] $values() {
         return new KillAnimStyle[]{ANVIL_BLOOD, BEND_SLAP, WEIRD_RAGDOLL, LIGHTNING_LAUNCH};
      }
   }

   private static final class KillEffectInstance {
      final double x;
      final double y;
      final double z;
      final float yaw;
      final KillAnimStyle style;
      final long startMs;
      boolean impactDone;
      int slapCount;

      KillEffectInstance(double var1, double var3, double var5, float var7, KillAnimStyle var8, long var9) {
         this.x = var1;
         this.y = var3;
         this.z = var5;
         this.yaw = var7;
         this.style = var8;
         this.startMs = var9;
      }
   }
}
