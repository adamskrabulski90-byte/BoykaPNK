package pl.p20n4kclient.modules;

import net.minecraft.util.Hand;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.hit.HitResult.Type;
import pl.p20n4kclient.P20n4kClientState;

public final class NoSelfCobwebLogic {
   private static final double HITBOX_EPSILON = 1.0E-7;

   private NoSelfCobwebLogic() {
   }

   public static boolean shouldBlockCobwebPlacement(net.minecraft.client.network.ClientPlayerEntity var0, net.minecraft.util.Hand var1, net.minecraft.util.hit.BlockHitResult var2) {
      if (!P20n4kClientState.NO_SELF_COBWEB.isEnabled()) {
         return false;
      } else if (var0 != null && var1 != null && var2 != null && !var0.isSpectator()) {
         if (var2.getType() != net.minecraft.util.hit.HitResult.Type.BLOCK) {
            return false;
         } else {
            net.minecraft.item.ItemStack var3 = var0.getStackInHand(var1);
            if (!var3.isOf(net.minecraft.item.Items.COBWEB)) {
               return false;
            } else {
               net.minecraft.item.ItemPlacementContext var4 = new net.minecraft.item.ItemPlacementContext(var0, var1, var3, var2);
               net.minecraft.util.math.BlockPos var5 = var4.getBlockPos();
               net.minecraft.util.math.Box var6 = var0.getBoundingBox().contract(1.0E-7);
               return var6.intersects(new net.minecraft.util.math.Box(var5));
            }
         }
      } else {
         return false;
      }
   }
}
