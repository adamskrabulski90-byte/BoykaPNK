package pl.p20n4kclient.modules;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.HoeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.consume.UseAction;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import pl.p20n4kclient.P20n4kClientState;

public final class CobwebPlacerLogic {
   private CobwebPlacerLogic() {
   }

   public static boolean isHoldingCobwebMainHand(net.minecraft.client.network.ClientPlayerEntity var0) {
      return P20n4kClientState.COBWEB_PLACER.isEnabled() && var0 != null && !var0.isUsingItem() && var0.getMainHandStack().isOf(net.minecraft.item.Items.COBWEB);
   }

   public static boolean isHoldingCobwebForUse(net.minecraft.client.network.ClientPlayerEntity var0) {
      if (P20n4kClientState.COBWEB_PLACER.isEnabled() && var0 != null && !var0.isUsingItem()) {
         net.minecraft.item.ItemStack var1 = var0.getMainHandStack();
         if (var1.isOf(net.minecraft.item.Items.COBWEB)) {
            return true;
         } else {
            net.minecraft.item.ItemStack var2 = var0.getOffHandStack();
            return var2.isOf(net.minecraft.item.Items.COBWEB) && canOffhandCobwebOverrideMainHand(var1);
         }
      } else {
         return false;
      }
   }

   private static boolean canOffhandCobwebOverrideMainHand(net.minecraft.item.ItemStack var0) {
      if (var0.isEmpty()) {
         return true;
      } else if (var0.getUseAction() != net.minecraft.item.consume.UseAction.NONE) {
         return false;
      } else {
         net.minecraft.item.Item var1 = var0.getItem();
         return var1 instanceof net.minecraft.item.SwordItem || var1 instanceof net.minecraft.item.AxeItem || var1 instanceof net.minecraft.item.PickaxeItem || var1 instanceof net.minecraft.item.ShovelItem || var1 instanceof net.minecraft.item.HoeItem || var0.isOf(net.minecraft.item.Items.TOTEM_OF_UNDYING);
      }
   }

   public static net.minecraft.util.hit.BlockHitResult raycastBlockThroughPlayer(net.minecraft.client.MinecraftClient var0, float var1) {
      if (!P20n4kClientState.COBWEB_PLACER.isEnabled()) {
         return null;
      } else if (var0 != null && var0.player != null && var0.world != null) {
         Object var2 = var0.getCameraEntity();
         if (var2 == null) {
            var2 = var0.player;
         }

         boolean var3;
         boolean var10000;
         label61: {
            var3 = P20n4kClientState.COBWEB_PLACER_THROUGH_COBWEBS.getValue();
            net.minecraft.util.hit.HitResult var6 = var0.crosshairTarget;
            if (var6 instanceof net.minecraft.util.hit.EntityHitResult) {
               net.minecraft.util.hit.EntityHitResult var5 = (net.minecraft.util.hit.EntityHitResult)var6;
               if (var5.getEntity() instanceof net.minecraft.entity.player.PlayerEntity && var5.getEntity() != var2) {
                  var10000 = true;
                  break label61;
               }
            }

            var10000 = false;
         }

         boolean var4;
         label55: {
            var4 = var10000;
            if (var3) {
               net.minecraft.util.hit.HitResult var7 = var0.crosshairTarget;
               if (var7 instanceof net.minecraft.util.hit.BlockHitResult) {
                  net.minecraft.util.hit.BlockHitResult var15 = (net.minecraft.util.hit.BlockHitResult)var7;
                  if (var0.world.getBlockState(var15.getBlockPos()).isOf(net.minecraft.block.Blocks.COBWEB)) {
                     var10000 = true;
                     break label55;
                  }
               }
            }

            var10000 = false;
         }

         boolean var14 = var10000;
         if (!var4 && !var14) {
            return null;
         } else {
            double var16 = var0.interactionManager != null ? (double)(float)var0.player.getBlockInteractionRange() : (double)4.5F;
            net.minecraft.util.math.Vec3d var8 = ((net.minecraft.entity.Entity)var2).getCameraPosVec(var1);
            net.minecraft.util.math.Vec3d var9 = ((net.minecraft.entity.Entity)var2).getRotationVec(var1);
            net.minecraft.util.math.Vec3d var10 = var8.add(var9.multiply(var16));
            net.minecraft.world.RaycastContext.ShapeType var11 = var3 ? net.minecraft.world.RaycastContext.ShapeType.COLLIDER : net.minecraft.world.RaycastContext.ShapeType.OUTLINE;
            net.minecraft.util.hit.BlockHitResult var12 = var0.world.raycast(new net.minecraft.world.RaycastContext(var8, var10, var11, net.minecraft.world.RaycastContext.FluidHandling.NONE, (net.minecraft.entity.Entity)var2));
            if (canPlaceAtHit(var0, var12)) {
               return var12;
            } else {
               if (var3) {
                  net.minecraft.util.hit.BlockHitResult var13 = var0.world.raycast(new net.minecraft.world.RaycastContext(var8, var10, net.minecraft.world.RaycastContext.ShapeType.OUTLINE, net.minecraft.world.RaycastContext.FluidHandling.NONE, (net.minecraft.entity.Entity)var2));
                  if (canPlaceAtHit(var0, var13)) {
                     return var13;
                  }
               }

               return null;
            }
         }
      } else {
         return null;
      }
   }

   private static boolean canPlaceAtHit(net.minecraft.client.MinecraftClient var0, net.minecraft.util.hit.BlockHitResult var1) {
      if (var1 != null && var1.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK && var0.world != null) {
         net.minecraft.util.math.BlockPos var2 = var1.getBlockPos();
         if (var0.world.getBlockState(var2).isReplaceable()) {
            return true;
         } else {
            net.minecraft.util.math.BlockPos var3 = var2.offset(var1.getSide());
            return var0.world.getBlockState(var3).isReplaceable();
         }
      } else {
         return false;
      }
   }
}
