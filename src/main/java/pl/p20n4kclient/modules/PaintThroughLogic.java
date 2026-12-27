package pl.p20n4kclient.modules;

import net.minecraft.entity.Entity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.HoeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.consume.UseAction;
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

public final class PaintThroughLogic {
   private PaintThroughLogic() {
   }

   public static boolean isHoldingPaintingMainHand(net.minecraft.client.network.ClientPlayerEntity var0) {
      return P20n4kClientState.PAINT_THROUGH.isEnabled() && var0 != null && !var0.isUsingItem() && var0.getMainHandStack().isOf(net.minecraft.item.Items.PAINTING);
   }

   public static boolean isHoldingPaintingForUse(net.minecraft.client.network.ClientPlayerEntity var0) {
      if (P20n4kClientState.PAINT_THROUGH.isEnabled() && var0 != null && !var0.isUsingItem()) {
         net.minecraft.item.ItemStack var1 = var0.getMainHandStack();
         if (var1.isOf(net.minecraft.item.Items.PAINTING)) {
            return true;
         } else {
            net.minecraft.item.ItemStack var2 = var0.getOffHandStack();
            return var2.isOf(net.minecraft.item.Items.PAINTING) && canOffhandPaintingOverrideMainHand(var1);
         }
      } else {
         return false;
      }
   }

   private static boolean canOffhandPaintingOverrideMainHand(net.minecraft.item.ItemStack var0) {
      if (var0.isEmpty()) {
         return true;
      } else if (var0.getUseAction() != net.minecraft.item.consume.UseAction.NONE) {
         return false;
      } else {
         net.minecraft.item.Item var1 = var0.getItem();
         return var1 instanceof net.minecraft.item.SwordItem || var1 instanceof net.minecraft.item.AxeItem || var1 instanceof net.minecraft.item.PickaxeItem || var1 instanceof net.minecraft.item.ShovelItem || var1 instanceof net.minecraft.item.HoeItem || var0.isOf(net.minecraft.item.Items.TOTEM_OF_UNDYING);
      }
   }

   public static net.minecraft.util.hit.BlockHitResult raycastBlockForPainting(net.minecraft.client.MinecraftClient var0, float var1, boolean var2) {
      if (!P20n4kClientState.PAINT_THROUGH.isEnabled()) {
         return null;
      } else if (var0 != null && var0.player != null && var0.world != null) {
         boolean var10000;
         label47: {
            net.minecraft.util.hit.HitResult var5 = var0.crosshairTarget;
            if (var5 instanceof net.minecraft.util.hit.EntityHitResult) {
               net.minecraft.util.hit.EntityHitResult var4 = (net.minecraft.util.hit.EntityHitResult)var5;
               if (var4.getEntity() != var0.getCameraEntity()) {
                  var10000 = true;
                  break label47;
               }
            }

            var10000 = false;
         }

         boolean var3 = var10000;
         boolean var13 = P20n4kClientState.PAINT_THROUGH_COBWEBS.getValue();
         if (!var3 && !var13 && !var2) {
            return null;
         } else {
            Object var14 = var0.getCameraEntity();
            if (var14 == null) {
               var14 = var0.player;
            }

            double var6 = var0.interactionManager != null ? (double)(float)var0.player.getBlockInteractionRange() : (double)4.5F;
            net.minecraft.util.math.Vec3d var8 = ((net.minecraft.entity.Entity)var14).getCameraPosVec(var1);
            net.minecraft.util.math.Vec3d var9 = ((net.minecraft.entity.Entity)var14).getRotationVec(var1);
            net.minecraft.util.math.Vec3d var10 = var8.add(var9.multiply(var6));
            net.minecraft.world.RaycastContext.ShapeType var11 = var13 ? net.minecraft.world.RaycastContext.ShapeType.COLLIDER : net.minecraft.world.RaycastContext.ShapeType.OUTLINE;
            net.minecraft.util.hit.BlockHitResult var12 = var0.world.raycast(new net.minecraft.world.RaycastContext(var8, var10, var11, net.minecraft.world.RaycastContext.FluidHandling.NONE, (net.minecraft.entity.Entity)var14));
            return var12 != null && var12.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK ? var12 : null;
         }
      } else {
         return null;
      }
   }
}
