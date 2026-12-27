package pl.p20n4kclient.modules;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.util.math.Direction;
import net.minecraft.block.LeverBlock;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Direction.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import pl.p20n4kclient.KoparkaClientAccess;
import pl.p20n4kclient.P20n4kClientState;

public final class KoparkaLeverLogic {
   private static final long SELF_WATER_PREDICTION_TTL_MS = 2000L;
   private static final long SELF_WATER_PROXIMITY_WINDOW_MS = 650L;
   private static final long PENDING_TARGET_TTL_MS = 350L;
   private static final long HANDLED_COOLDOWN_MS = 500L;
   private static final double BUCKET_RAYCAST_REACH = (double)5.0F;
   private static final Map<net.minecraft.util.math.BlockPos, Long> SELF_WATER_EXPIRATIONS = new HashMap();
   private static final Set<net.minecraft.util.math.BlockPos> KNOWN_SELF_WATER_SOURCES = new HashSet();
   private static final Map<net.minecraft.util.math.BlockPos, Long> PENDING_TARGETS = new HashMap();
   private static final Map<net.minecraft.util.math.BlockPos, Long> RECENTLY_HANDLED = new HashMap();
   private static net.minecraft.client.world.ClientWorld lastWorld;
   private static long lastSelfWaterUseMs;
   private static net.minecraft.util.math.BlockPos lastSelfWaterTarget;
   private static int pendingRestoreSlot = -1;

   private KoparkaLeverLogic() {
   }

   public static void clearPending() {
      PENDING_TARGETS.clear();
      RECENTLY_HANDLED.clear();
      pendingRestoreSlot = -1;
   }

   public static boolean isStillWaterSource(net.minecraft.block.BlockState var0) {
      return var0 != null && var0.isOf(net.minecraft.block.Blocks.WATER) && var0.getFluidState().isIn(net.minecraft.registry.tag.FluidTags.WATER) && var0.getFluidState().isStill();
   }

   public static void onClientTick(net.minecraft.client.MinecraftClient var0) {
      if (var0.world != lastWorld) {
         lastWorld = var0.world;
         reset();
      }

      if (pendingRestoreSlot >= 0 && var0.player != null && var0.interactionManager != null) {
         if (var0.player.getInventory().selectedSlot != pendingRestoreSlot) {
            var0.player.getInventory().selectedSlot = pendingRestoreSlot;
            ((KoparkaClientAccess)var0.interactionManager).p20n4k$syncSelectedSlot();
         }

         pendingRestoreSlot = -1;
      }

      if (var0.world != null && P20n4kClientState.KOPARKA_LEVER.isEnabled() && !PENDING_TARGETS.isEmpty()) {
         long var1 = System.currentTimeMillis();
         pruneExpired(var1);
         Iterator var3 = PENDING_TARGETS.entrySet().iterator();

         while(var3.hasNext()) {
            net.minecraft.util.math.BlockPos var4 = (net.minecraft.util.math.BlockPos)((Map.Entry)var3.next()).getKey();
            if (!isStillWaterSource(var0.world.getBlockState(var4))) {
               var3.remove();
            } else if (tryPlaceCobweb(var0, var0.world, var4, var1)) {
               var3.remove();
               break;
            }
         }

      }
   }

   public static void recordSelfWaterUse(net.minecraft.client.network.ClientPlayerEntity var0, net.minecraft.client.world.ClientWorld var1, net.minecraft.util.hit.BlockHitResult var2) {
      if (var0 != null && var1 != null) {
         long var3 = System.currentTimeMillis();
         lastSelfWaterUseMs = var3;
         if (var2 != null && var2.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
            markSelfWaterCandidate(var2, var3);
         }

         net.minecraft.util.hit.BlockHitResult var5 = raycastBucket(var0, var1, net.minecraft.world.RaycastContext.FluidHandling.NONE);
         if (var5.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
            markSelfWaterCandidate(var5, var3);
         }

      }
   }

   public static void recordSelfBucketPickup(net.minecraft.client.network.ClientPlayerEntity var0, net.minecraft.client.world.ClientWorld var1) {
      if (var0 != null && var1 != null) {
         net.minecraft.util.hit.BlockHitResult var2 = raycastBucket(var0, var1, net.minecraft.world.RaycastContext.FluidHandling.SOURCE_ONLY);
         if (var2.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
            net.minecraft.util.math.BlockPos var3 = var2.getBlockPos();
            KNOWN_SELF_WATER_SOURCES.remove(var3);
            SELF_WATER_EXPIRATIONS.remove(var3);
         }

      }
   }

   public static void markClientPredictedWater(net.minecraft.util.math.BlockPos var0) {
      net.minecraft.util.math.BlockPos var1 = var0.toImmutable();
      long var2 = System.currentTimeMillis();
      lastSelfWaterUseMs = var2;
      lastSelfWaterTarget = var1;
      KNOWN_SELF_WATER_SOURCES.add(var1);
      SELF_WATER_EXPIRATIONS.put(var1, var2 + 2000L);
   }

   public static void onBlockNoLongerStillWater(net.minecraft.util.math.BlockPos var0) {
      long var1 = System.currentTimeMillis();
      KNOWN_SELF_WATER_SOURCES.remove(var0);
      PENDING_TARGETS.remove(var0);
      RECENTLY_HANDLED.remove(var0);
      if (var1 - lastSelfWaterUseMs > 250L) {
         SELF_WATER_EXPIRATIONS.remove(var0);
      }

   }

   public static void onServerWaterSourcePlaced(net.minecraft.client.world.ClientWorld var0, net.minecraft.util.math.BlockPos var1) {
      if (var0 != null && isStillWaterSource(var0.getBlockState(var1))) {
         long var2 = System.currentTimeMillis();
         pruneExpired(var2);
         if (!isSelfWater(var0, var1, var2)) {
            WaterStealerLogic.onEnemyWaterPlaced(var0, var1);
            if (P20n4kClientState.KOPARKA_LEVER.isEnabled()) {
               net.minecraft.client.MinecraftClient var4 = net.minecraft.client.MinecraftClient.getInstance();
               if (!tryPlaceCobweb(var4, var0, var1, var2)) {
                  PENDING_TARGETS.put(var1.toImmutable(), var2 + 350L);
               }

            }
         }
      }
   }

   public static boolean isOwnWaterSource(net.minecraft.client.world.ClientWorld var0, net.minecraft.util.math.BlockPos var1) {
      return var0 != null && var1 != null ? isSelfWater(var0, var1, System.currentTimeMillis()) : false;
   }

   private static void markSelfWaterCandidate(net.minecraft.util.hit.BlockHitResult var0, long var1) {
      net.minecraft.util.math.BlockPos var3 = var0.getBlockPos().toImmutable();
      net.minecraft.util.math.BlockPos var4 = var3.offset(var0.getSide()).toImmutable();
      SELF_WATER_EXPIRATIONS.put(var3, var1 + 2000L);
      SELF_WATER_EXPIRATIONS.put(var4, var1 + 2000L);
      lastSelfWaterTarget = var4;
   }

   private static net.minecraft.util.hit.BlockHitResult raycastBucket(net.minecraft.client.network.ClientPlayerEntity var0, net.minecraft.client.world.ClientWorld var1, net.minecraft.world.RaycastContext.FluidHandling var2) {
      net.minecraft.util.math.Vec3d var3 = var0.getEyePos();
      net.minecraft.util.math.Vec3d var4 = var0.getRotationVec(1.0F);
      net.minecraft.util.math.Vec3d var5 = var3.add(var4.multiply((double)5.0F));
      return var1.raycast(new net.minecraft.world.RaycastContext(var3, var5, net.minecraft.world.RaycastContext.ShapeType.OUTLINE, var2, var0));
   }

   private static boolean isSelfWater(net.minecraft.client.world.ClientWorld var0, net.minecraft.util.math.BlockPos var1, long var2) {
      if (KNOWN_SELF_WATER_SOURCES.contains(var1)) {
         return true;
      } else {
         Long var4 = (Long)SELF_WATER_EXPIRATIONS.remove(var1);
         if (var4 != null && var4 >= var2) {
            KNOWN_SELF_WATER_SOURCES.add(var1.toImmutable());
            return true;
         } else if (var2 - lastSelfWaterUseMs <= 650L && lastSelfWaterTarget != null && var1.getSquaredDistance(lastSelfWaterTarget) <= (double)2.25F) {
            KNOWN_SELF_WATER_SOURCES.add(var1.toImmutable());
            return true;
         } else {
            int var5 = 0;
            boolean var6 = false;

            for(net.minecraft.util.math.Direction var8 : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
               net.minecraft.util.math.BlockPos var9 = var1.offset(var8);
               if (isStillWaterSource(var0.getBlockState(var9))) {
                  ++var5;
                  if (KNOWN_SELF_WATER_SOURCES.contains(var9)) {
                     var6 = true;
                  }
               }
            }

            if (var5 >= 2 && var6) {
               KNOWN_SELF_WATER_SOURCES.add(var1.toImmutable());
               return true;
            } else {
               return false;
            }
         }
      }
   }

   private static boolean tryPlaceCobweb(net.minecraft.client.MinecraftClient var0, net.minecraft.client.world.ClientWorld var1, net.minecraft.util.math.BlockPos var2, long var3) {
      if (P20n4kClientState.KOPARKA_LEVER.isEnabled() && var0.player != null && var0.interactionManager != null && var0.currentScreen == null) {
         net.minecraft.client.network.ClientPlayerEntity var5 = var0.player;
         if (!var5.isSpectator() && !var5.isDead() && !var5.isUsingItem()) {
            if (!isStillWaterSource(var1.getBlockState(var2))) {
               return false;
            } else {
               if (P20n4kClientState.FRIENDS.isEnabled() && P20n4kClientState.FRIENDS_PROTECT.getValue()) {
                  net.minecraft.util.math.Vec3d var6 = net.minecraft.util.math.Vec3d.ofCenter(var2);
                  net.minecraft.client.network.AbstractClientPlayerEntity var7 = null;
                  double var8 = (double)30.25F;

                  for(net.minecraft.client.network.AbstractClientPlayerEntity var11 : var1.getPlayers()) {
                     if (var11 != var5 && !var11.isRemoved() && !var11.isDead() && !var11.isSpectator()) {
                        double var12 = var11.squaredDistanceTo(var6);
                        if (var12 <= var8) {
                           var8 = var12;
                           var7 = var11;
                        }
                     }
                  }

                  if (var7 != null && FriendManager.shouldProtect(var7)) {
                     return false;
                  }
               }

               Long var14 = (Long)RECENTLY_HANDLED.get(var2);
               if (var14 != null && var14 >= var3) {
                  return true;
               } else {
                  int var15 = -1;
                  net.minecraft.util.Hand var16;
                  if (var5.getOffHandStack().isOf(net.minecraft.item.Items.COBWEB)) {
                     var16 = net.minecraft.util.Hand.OFF_HAND;
                  } else if (var5.getMainHandStack().isOf(net.minecraft.item.Items.COBWEB)) {
                     var16 = net.minecraft.util.Hand.MAIN_HAND;
                  } else {
                     var15 = findCobwebHotbarSlot(var5);
                     if (var15 < 0) {
                        return false;
                     }

                     var16 = net.minecraft.util.Hand.MAIN_HAND;
                  }

                  net.minecraft.util.hit.BlockHitResult var9 = findSupportHit(var5, var1, var2, (float)var0.player.getBlockInteractionRange());
                  if (var9 == null) {
                     return false;
                  } else {
                     int var17 = var5.getInventory().selectedSlot;
                     boolean var18 = var15 >= 0 && var15 != var17;
                     if (var18) {
                        var5.getInventory().selectedSlot = var15;
                        ((KoparkaClientAccess)var0.interactionManager).p20n4k$syncSelectedSlot();
                     }

                     FluidTakenAlertLogic.markPendingFluid(var1, var2);
                     net.minecraft.util.ActionResult var19 = var0.interactionManager.interactBlock(var5, var16, var9);
                     if ((var19 instanceof net.minecraft.util.ActionResult.Success p20s && p20s.swingSource() == net.minecraft.util.ActionResult.SwingSource.CLIENT)) {
                        var5.swingHand(var16);
                     }

                     if (var18) {
                        pendingRestoreSlot = var17;
                     }

                     if (var19.isAccepted()) {
                        RECENTLY_HANDLED.put(var2.toImmutable(), var3 + 500L);
                        return true;
                     } else {
                        return false;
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

   private static int findCobwebHotbarSlot(net.minecraft.client.network.ClientPlayerEntity var0) {
      for(int var1 = 0; var1 < 9; ++var1) {
         if (var0.getInventory().getStack(var1).isOf(net.minecraft.item.Items.COBWEB)) {
            return var1;
         }
      }

      return -1;
   }

   private static net.minecraft.util.hit.BlockHitResult findSupportHit(net.minecraft.client.network.ClientPlayerEntity var0, net.minecraft.client.world.ClientWorld var1, net.minecraft.util.math.BlockPos var2, float var3) {
      net.minecraft.util.math.Vec3d var4 = var0.getEyePos();
      double var5 = (double)var3 * (double)var3;
      net.minecraft.util.hit.BlockHitResult var7 = null;
      double var8 = Double.NEGATIVE_INFINITY;

      for(net.minecraft.util.math.Direction var13 : net.minecraft.util.math.Direction.values()) {
         net.minecraft.util.math.BlockPos var14 = var2.offset(var13);
         net.minecraft.block.BlockState var15 = var1.getBlockState(var14);
         if (!var15.isAir() && var15.getFluidState().isEmpty() && !var15.isReplaceable() && !var15.getCollisionShape(var1, var14).isEmpty()) {
            net.minecraft.util.math.Direction var16 = var13.getOpposite();
            net.minecraft.util.math.Vec3d var17 = net.minecraft.util.math.Vec3d.ofCenter(var14).add((double)var16.getOffsetX() * (double)0.5F, (double)var16.getOffsetY() * (double)0.5F, (double)var16.getOffsetZ() * (double)0.5F);
            double var18 = var4.squaredDistanceTo(var17);
            if (!(var18 > var5)) {
               double var20 = -var18;
               net.minecraft.util.math.Vec3d var22 = var4.subtract(var17);
               if (var22.dotProduct(net.minecraft.util.math.Vec3d.of(var16.getVector())) > (double)0.0F) {
                  var20 += (double)1000.0F;
               }

               if (!isInteractiveBlock(var15.getBlock())) {
                  var20 += (double)200.0F;
               }

               if (var13 == net.minecraft.util.math.Direction.DOWN) {
                  var20 += (double)50.0F;
               }

               if (var20 > var8) {
                  var8 = var20;
                  var7 = new net.minecraft.util.hit.BlockHitResult(var17, var16, var14, false);
               }
            }
         }
      }

      return var7;
   }

   private static boolean isInteractiveBlock(net.minecraft.block.Block var0) {
      return var0 instanceof net.minecraft.block.BlockEntityProvider || var0 instanceof net.minecraft.block.DoorBlock || var0 instanceof net.minecraft.block.TrapdoorBlock || var0 instanceof net.minecraft.block.FenceGateBlock || var0 instanceof net.minecraft.block.LeverBlock || var0 instanceof net.minecraft.block.ButtonBlock;
   }

   private static void pruneExpired(long var0) {
      SELF_WATER_EXPIRATIONS.entrySet().removeIf((var2) -> (Long)var2.getValue() < var0);
      PENDING_TARGETS.entrySet().removeIf((var2) -> (Long)var2.getValue() < var0);
      RECENTLY_HANDLED.entrySet().removeIf((var2) -> (Long)var2.getValue() < var0);
   }

   private static void reset() {
      SELF_WATER_EXPIRATIONS.clear();
      KNOWN_SELF_WATER_SOURCES.clear();
      PENDING_TARGETS.clear();
      RECENTLY_HANDLED.clear();
      lastSelfWaterUseMs = 0L;
      lastSelfWaterTarget = null;
      pendingRestoreSlot = -1;
   }
}
