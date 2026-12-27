package pl.p20n4kclient.modules;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import pl.p20n4kclient.KoparkaClientAccess;
import pl.p20n4kclient.P20n4kClientState;

public final class WaterStealerLogic {
   private static final Map<net.minecraft.util.math.BlockPos, Long> COOLDOWNS = new HashMap();

   private WaterStealerLogic() {
   }

   public static synchronized void clear() {
      COOLDOWNS.clear();
   }

   public static void onEnemyWaterPlaced(net.minecraft.client.world.ClientWorld var0, net.minecraft.util.math.BlockPos var1) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.WATER_STEALER.isEnabled()) {
         net.minecraft.client.MinecraftClient var2 = net.minecraft.client.MinecraftClient.getInstance();
         if (var2 != null && var2.player != null && var2.interactionManager != null && var0 != null) {
            if (var2.currentScreen == null) {
               tryPickupWaterAt(var2, var0, var1);
            }
         }
      }
   }

   public static void onClientTick(net.minecraft.client.MinecraftClient var0) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.WATER_STEALER.isEnabled()) {
         if (var0 != null && var0.world != null && var0.player != null && var0.interactionManager != null) {
            if (var0.currentScreen == null) {
               long var1 = System.currentTimeMillis();
               synchronized(WaterStealerLogic.class) {
                  Iterator var4 = COOLDOWNS.entrySet().iterator();

                  while(var4.hasNext()) {
                     if (var1 - (Long)((Map.Entry)var4.next()).getValue() > 450L) {
                        var4.remove();
                     }
                  }
               }

               if (hasEmptyBucketReady(var0.player)) {
                  double var23 = (double)P20n4kClientState.WATER_STEALER_RANGE.getValue();
                  double var5 = var23 * var23;
                  net.minecraft.util.math.Vec3d var7 = var0.player.getEyePos();
                  net.minecraft.util.math.BlockPos var8 = net.minecraft.util.math.BlockPos.ofFloored(var7);
                  int var9 = (int)Math.ceil(var23);
                  net.minecraft.util.math.BlockPos var10 = null;
                  double var11 = Double.MAX_VALUE;
                  net.minecraft.util.math.BlockPos.Mutable var13 = new net.minecraft.util.math.BlockPos.Mutable();

                  for(int var14 = -var9; var14 <= var9; ++var14) {
                     for(int var15 = -var9; var15 <= var9; ++var15) {
                        for(int var16 = -var9; var16 <= var9; ++var16) {
                           var13.set(var8.getX() + var14, var8.getY() + var15, var8.getZ() + var16);
                           double var17 = var7.squaredDistanceTo((double)var13.getX() + (double)0.5F, (double)var13.getY() + (double)0.5F, (double)var13.getZ() + (double)0.5F);
                           if (!(var17 > var5) && !(var17 >= var11) && KoparkaLeverLogic.isStillWaterSource(var0.world.getBlockState(var13)) && !KoparkaLeverLogic.isOwnWaterSource(var0.world, var13)) {
                              synchronized(WaterStealerLogic.class) {
                                 if (COOLDOWNS.containsKey(var13)) {
                                    continue;
                                 }
                              }

                              var11 = var17;
                              var10 = var13.toImmutable();
                           }
                        }
                     }
                  }

                  if (var10 != null) {
                     tryPickupWaterAt(var0, var0.world, var10);
                  }

               }
            }
         }
      }
   }

   private static boolean hasEmptyBucketReady(net.minecraft.client.network.ClientPlayerEntity var0) {
      if (!var0.getMainHandStack().isOf(net.minecraft.item.Items.BUCKET) && !var0.getOffHandStack().isOf(net.minecraft.item.Items.BUCKET)) {
         if (!P20n4kClientState.WATER_STEALER_AUTO_SWAP.getValue()) {
            return false;
         } else {
            for(int var1 = 0; var1 < 36; ++var1) {
               if (var0.getInventory().getStack(var1).isOf(net.minecraft.item.Items.BUCKET)) {
                  return true;
               }
            }

            return false;
         }
      } else {
         return true;
      }
   }

   private static void tryPickupWaterAt(net.minecraft.client.MinecraftClient var0, net.minecraft.client.world.ClientWorld var1, net.minecraft.util.math.BlockPos var2) {
      net.minecraft.client.network.ClientPlayerEntity var3 = var0.player;
      if (var3 != null && var0.interactionManager != null) {
         if (KoparkaLeverLogic.isStillWaterSource(var1.getBlockState(var2))) {
            if (!KoparkaLeverLogic.isOwnWaterSource(var1, var2)) {
               double var4 = (double)P20n4kClientState.WATER_STEALER_RANGE.getValue();
               net.minecraft.util.math.Vec3d var6 = var3.getEyePos();
               if (!(var6.squaredDistanceTo((double)var2.getX() + (double)0.5F, (double)var2.getY() + (double)0.5F, (double)var2.getZ() + (double)0.5F) > var4 * var4)) {
                  synchronized(WaterStealerLogic.class) {
                     if (COOLDOWNS.containsKey(var2)) {
                        return;
                     }

                     COOLDOWNS.put(var2.toImmutable(), System.currentTimeMillis());
                  }

                  net.minecraft.util.Hand var26 = null;
                  int var8 = var3.getInventory().selectedSlot;
                  int var9 = -1;
                  int var10 = -1;
                  if (var3.getMainHandStack().isOf(net.minecraft.item.Items.BUCKET)) {
                     var26 = net.minecraft.util.Hand.MAIN_HAND;
                  } else if (var3.getOffHandStack().isOf(net.minecraft.item.Items.BUCKET)) {
                     var26 = net.minecraft.util.Hand.OFF_HAND;
                  } else if (P20n4kClientState.WATER_STEALER_AUTO_SWAP.getValue()) {
                     for(int var11 = 0; var11 < 9; ++var11) {
                        if (var3.getInventory().getStack(var11).isOf(net.minecraft.item.Items.BUCKET)) {
                           var9 = var11;
                           var3.getInventory().selectedSlot = var11;
                           ((KoparkaClientAccess)var0.interactionManager).p20n4k$syncSelectedSlot();
                           var26 = net.minecraft.util.Hand.MAIN_HAND;
                           break;
                        }
                     }

                     if (var26 == null) {
                        for(int var27 = 9; var27 < 36; ++var27) {
                           if (var3.getInventory().getStack(var27).isOf(net.minecraft.item.Items.BUCKET)) {
                              var10 = var27;
                              int var12 = var3.playerScreenHandler.syncId;
                              var0.interactionManager.clickSlot(var12, var27, var8, net.minecraft.screen.slot.SlotActionType.SWAP, var3);
                              var26 = net.minecraft.util.Hand.MAIN_HAND;
                              break;
                           }
                        }
                     }
                  }

                  if (var26 != null) {
                     double var28 = (double)var2.getX() + (double)0.5F - var6.x;
                     double var13 = (double)var2.getY() + (double)0.5F - var6.y;
                     double var15 = (double)var2.getZ() + (double)0.5F - var6.z;
                     double var17 = Math.sqrt(var28 * var28 + var15 * var15);
                     float var19 = (float)(Math.toDegrees(Math.atan2(var15, var28)) - (double)90.0F);
                     float var20 = (float)(-Math.toDegrees(Math.atan2(var13, var17)));
                     float var21 = var3.getYaw();
                     float var22 = var3.getPitch();
                     var3.setYaw(var19);
                     var3.setPitch(var20);
                     if (var3.networkHandler != null) {
                        var3.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround(var19, var20, var3.isOnGround(), var3.horizontalCollision));
                     }

                     net.minecraft.util.ActionResult var23 = var0.interactionManager.interactItem(var3, var26);
                     if (!var23.isAccepted()) {
                        net.minecraft.util.hit.BlockHitResult var24 = new net.minecraft.util.hit.BlockHitResult(net.minecraft.util.math.Vec3d.ofCenter(var2), net.minecraft.util.math.Direction.UP, var2.toImmutable(), false);
                        var23 = var0.interactionManager.interactBlock(var3, var26, var24);
                     }

                     if (var23.isAccepted()) {
                        FluidTakenAlertLogic.markPendingFluid(var1, var2);
                        var3.swingHand(var26);
                     }

                     var3.setYaw(var21);
                     var3.setPitch(var22);
                     if (var3.networkHandler != null) {
                        var3.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround(var21, var22, var3.isOnGround(), var3.horizontalCollision));
                     }

                     if (var10 >= 9) {
                        int var29 = var3.playerScreenHandler.syncId;
                        var0.interactionManager.clickSlot(var29, var10, var8, net.minecraft.screen.slot.SlotActionType.SWAP, var3);
                     } else if (var9 >= 0 && var8 != var9) {
                        var3.getInventory().selectedSlot = var8;
                        ((KoparkaClientAccess)var0.interactionManager).p20n4k$syncSelectedSlot();
                     }

                  }
               }
            }
         }
      }
   }
}
