package pl.p20n4kclient.modules;

import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import pl.p20n4kclient.P20n4kClientState;

public final class WaterThroughCobwebLogic {
   private static final double[] SAMPLE_OFFSETS = new double[]{(double)0.5F, 0.04, 0.96, 0.22, 0.78};
   private static final double[] SAMPLE_OFFSETS_Y = new double[]{0.45, 0.06, 0.84, 0.24, 0.68};

   private WaterThroughCobwebLogic() {
   }

   public static boolean isHoldingEmptyBucket(net.minecraft.entity.player.PlayerEntity var0) {
      if (var0 == null) {
         return false;
      } else if (var0.getMainHandStack().isOf(net.minecraft.item.Items.BUCKET)) {
         return true;
      } else {
         return var0.getMainHandStack().isEmpty() && var0.getOffHandStack().isOf(net.minecraft.item.Items.BUCKET);
      }
   }

   public static void updateCrosshairThroughCobweb(net.minecraft.client.MinecraftClient var0, float var1) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.WATER_THROUGH_COBWEB.isEnabled()) {
         if (var0 != null && var0.player != null && var0.world != null && !var0.player.isSpectator()) {
            if (isHoldingEmptyBucket(var0.player)) {
               net.minecraft.util.hit.HitResult var3 = var0.crosshairTarget;
               if (var3 instanceof net.minecraft.util.hit.BlockHitResult) {
                  net.minecraft.util.hit.BlockHitResult var2 = (net.minecraft.util.hit.BlockHitResult)var3;
                  if (var2.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK && var0.world.getBlockState(var2.getBlockPos()).isOf(net.minecraft.block.Blocks.COBWEB)) {
                     Object var10 = var0.getCameraEntity() != null ? var0.getCameraEntity() : var0.player;
                     double var4 = var0.interactionManager != null ? (double)(float)var0.player.getBlockInteractionRange() : (double)4.5F;
                     net.minecraft.util.math.Vec3d var6 = ((net.minecraft.entity.Entity)var10).getCameraPosVec(var1);
                     net.minecraft.util.math.Vec3d var7 = ((net.minecraft.entity.Entity)var10).getRotationVec(var1);
                     net.minecraft.util.math.Vec3d var8 = var6.add(var7.multiply(var4));
                     net.minecraft.util.hit.BlockHitResult var9 = var0.world.raycast(new net.minecraft.world.RaycastContext(var6, var8, net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.SOURCE_ONLY, (net.minecraft.entity.Entity)var10));
                     if (var9 != null && var9.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK && var0.world.getFluidState(var9.getBlockPos()).isIn(net.minecraft.registry.tag.FluidTags.WATER)) {
                        var0.crosshairTarget = var9;
                        var0.targetedEntity = null;
                     }

                     return;
                  }
               }

            }
         }
      }
   }

   public static boolean tryUseEmptyBucketThroughCobweb(net.minecraft.client.MinecraftClient var0) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.WATER_THROUGH_COBWEB.isEnabled()) {
         if (var0 != null && var0.player != null && var0.world != null && var0.interactionManager != null) {
            net.minecraft.client.network.ClientPlayerEntity var1 = var0.player;
            net.minecraft.util.Hand var2 = null;
            if (var1.getMainHandStack().isOf(net.minecraft.item.Items.BUCKET)) {
               var2 = net.minecraft.util.Hand.MAIN_HAND;
            } else if (var1.getMainHandStack().isEmpty() && var1.getOffHandStack().isOf(net.minecraft.item.Items.BUCKET)) {
               var2 = net.minecraft.util.Hand.OFF_HAND;
            }

            if (var2 == null) {
               return false;
            } else {
               double var3 = (double)(float)var0.player.getBlockInteractionRange();
               net.minecraft.util.math.BlockPos var5 = null;
               net.minecraft.util.hit.HitResult var7 = var0.crosshairTarget;
               if (var7 instanceof net.minecraft.util.hit.BlockHitResult) {
                  net.minecraft.util.hit.BlockHitResult var6 = (net.minecraft.util.hit.BlockHitResult)var7;
                  if (var6.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
                     if (var0.world.getFluidState(var6.getBlockPos()).isIn(net.minecraft.registry.tag.FluidTags.WATER)) {
                        var5 = var6.getBlockPos();
                     } else if (var0.world.getBlockState(var6.getBlockPos()).isOf(net.minecraft.block.Blocks.COBWEB)) {
                        net.minecraft.util.math.Vec3d var23 = var1.getEyePos();
                        net.minecraft.util.math.Vec3d var8 = var23.add(var1.getRotationVec(1.0F).multiply(var3));
                        net.minecraft.util.hit.BlockHitResult var9 = var0.world.raycast(new net.minecraft.world.RaycastContext(var23, var8, net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.SOURCE_ONLY, var1));
                        if (var9 != null && var9.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK && var0.world.getFluidState(var9.getBlockPos()).isIn(net.minecraft.registry.tag.FluidTags.WATER)) {
                           var5 = var9.getBlockPos();
                        }
                     }
                  }
               }

               if (var5 == null) {
                  return false;
               } else {
                  net.minecraft.util.math.Vec3d var22 = var1.getEyePos();
                  net.minecraft.util.hit.BlockHitResult var24 = var0.world.raycast(new net.minecraft.world.RaycastContext(var22, var22.add(var1.getRotationVec(1.0F).multiply(var3)), net.minecraft.world.RaycastContext.ShapeType.OUTLINE, net.minecraft.world.RaycastContext.FluidHandling.SOURCE_ONLY, var1));
                  if (var24 != null && var24.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK && var24.getBlockPos().equals(var5)) {
                     return false;
                  } else {
                     net.minecraft.util.math.Vec3d var25 = findUnobstructedWaterPoint(var0, var1, var22, var5, var3);
                     if (var25 == null) {
                        return false;
                     } else {
                        double var26 = var25.x - var22.x;
                        double var11 = var25.y - var22.y;
                        double var13 = var25.z - var22.z;
                        double var15 = Math.sqrt(var26 * var26 + var13 * var13);
                        float var17 = (float)(Math.toDegrees(Math.atan2(var13, var26)) - (double)90.0F);
                        float var18 = (float)(-Math.toDegrees(Math.atan2(var11, var15)));
                        float var19 = var1.getYaw();
                        float var20 = var1.getPitch();
                        var1.setYaw(var17);
                        var1.setPitch(var18);
                        if (var1.networkHandler != null) {
                           var1.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround(var17, var18, var1.isOnGround(), var1.horizontalCollision));
                        }

                        net.minecraft.util.ActionResult var21 = var0.interactionManager.interactItem(var1, var2);
                        if (var21.isAccepted()) {
                           var1.swingHand(var2);
                        }

                        var1.setYaw(var19);
                        var1.setPitch(var20);
                        if (var1.networkHandler != null) {
                           var1.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround(var19, var20, var1.isOnGround(), var1.horizontalCollision));
                        }

                        return true;
                     }
                  }
               }
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static net.minecraft.util.math.Vec3d findUnobstructedWaterPoint(net.minecraft.client.MinecraftClient var0, net.minecraft.client.network.ClientPlayerEntity var1, net.minecraft.util.math.Vec3d var2, net.minecraft.util.math.BlockPos var3, double var4) {
      double var6 = var4 * var4;

      for(double var11 : SAMPLE_OFFSETS) {
         for(double var16 : SAMPLE_OFFSETS_Y) {
            for(double var21 : SAMPLE_OFFSETS) {
               net.minecraft.util.math.Vec3d var23 = new net.minecraft.util.math.Vec3d((double)var3.getX() + var11, (double)var3.getY() + var16, (double)var3.getZ() + var21);
               if (!(var2.squaredDistanceTo(var23) > var6)) {
                  net.minecraft.util.math.Vec3d var24 = var23.subtract(var2).normalize();
                  net.minecraft.util.hit.BlockHitResult var25 = var0.world.raycast(new net.minecraft.world.RaycastContext(var2, var2.add(var24.multiply(var4)), net.minecraft.world.RaycastContext.ShapeType.OUTLINE, net.minecraft.world.RaycastContext.FluidHandling.SOURCE_ONLY, var1));
                  if (var25 != null && var25.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK && var25.getBlockPos().equals(var3)) {
                     return var23;
                  }
               }
            }
         }
      }

      return null;
   }
}
