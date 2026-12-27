package pl.p20n4kclient.modules;

import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import pl.p20n4kclient.P20n4kClientState;

public final class LeverThroughLogic {
   private LeverThroughLogic() {
   }

   public static void updateCrosshairThroughLever(net.minecraft.client.MinecraftClient var0, float var1) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.LEVER_THROUGH.isEnabled()) {
         if (var0 != null && var0.player != null && var0.world != null && !var0.player.isSpectator()) {
            net.minecraft.util.hit.HitResult var3 = var0.crosshairTarget;
            if (var3 instanceof net.minecraft.util.hit.BlockHitResult) {
               net.minecraft.util.hit.BlockHitResult var2 = (net.minecraft.util.hit.BlockHitResult)var3;
               if (var2.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK && var0.world.getBlockState(var2.getBlockPos()).isOf(net.minecraft.block.Blocks.LEVER)) {
                  net.minecraft.entity.Entity var19 = var0.getCameraEntity();
                  Object var4 = var19 != null ? var19 : var0.player;
                  double var5 = var0.interactionManager != null ? (double)(float)var0.player.getBlockInteractionRange() : (double)4.5F;
                  double var7 = var0.interactionManager != null && var0.player.isCreative() ? (double)6.0F : Math.min(var5, (double)3.0F);
                  net.minecraft.util.math.Vec3d var9 = ((net.minecraft.entity.Entity)var4).getCameraPosVec(var1);
                  net.minecraft.util.math.Vec3d var10 = ((net.minecraft.entity.Entity)var4).getRotationVec(var1);
                  net.minecraft.util.math.Vec3d var11 = var9.add(var10.multiply(var5));
                  net.minecraft.util.hit.BlockHitResult var12 = var0.world.raycast(new net.minecraft.world.RaycastContext(var9, var11, net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, (net.minecraft.entity.Entity)var4));
                  double var13 = var7;
                  if (var12 != null && var12.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
                     var13 = Math.min(var7, var12.getPos().distanceTo(var9));
                  }

                  net.minecraft.util.math.Vec3d var15 = var9.add(var10.multiply(var13));
                  net.minecraft.util.math.Box var16 = ((net.minecraft.entity.Entity)var4).getBoundingBox().stretch(var10.multiply(var13)).expand((double)1.0F);
                  net.minecraft.util.hit.EntityHitResult var17 = net.minecraft.entity.projectile.ProjectileUtil.raycast((net.minecraft.entity.Entity)var4, var9, var15, var16, (var1x) -> !var1x.isSpectator() && var1x.canHit() && var1x != var4, var13 * var13);
                  if (var17 != null) {
                     var0.crosshairTarget = var17;
                     var0.targetedEntity = var17.getEntity();
                     return;
                  }

                  net.minecraft.item.ItemStack var18 = var0.player.getMainHandStack();
                  if (!(var18.getItem() instanceof net.minecraft.item.SwordItem) && !var18.isOf(net.minecraft.item.Items.LEVER)) {
                     var0.crosshairTarget = var12;
                     var0.targetedEntity = null;
                     return;
                  }

                  return;
               }
            }

         }
      }
   }
}
