package pl.p20n4kclient.modules;

import net.minecraft.item.BlockItem;
import net.minecraft.item.BucketItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.hit.HitResult;
import net.minecraft.block.LeverBlock;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.item.PowderSnowBucketItem;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.hit.HitResult.Type;
import pl.p20n4kclient.P20n4kClientState;

public final class FastPlaceLogic {
   private FastPlaceLogic() {
   }

   public static boolean isExcludedBucket(net.minecraft.item.ItemStack var0) {
      if (var0.isEmpty()) {
         return false;
      } else {
         net.minecraft.item.Item var1 = var0.getItem();
         return var1 instanceof net.minecraft.item.BucketItem || var1 instanceof net.minecraft.item.PowderSnowBucketItem || var0.isOf(net.minecraft.item.Items.MILK_BUCKET) || var0.isOf(net.minecraft.item.Items.WATER_BUCKET) || var0.isOf(net.minecraft.item.Items.LAVA_BUCKET) || var0.isOf(net.minecraft.item.Items.BUCKET);
      }
   }

   private static boolean isRegularBlock(net.minecraft.item.ItemStack var0) {
      return !var0.isEmpty() && !isExcludedBucket(var0) && !var0.isOf(net.minecraft.item.Items.LEVER) ? var0.getItem() instanceof net.minecraft.item.BlockItem : false;
   }

   public static boolean isLeverContext(net.minecraft.client.network.ClientPlayerEntity var0, net.minecraft.client.world.ClientWorld var1, net.minecraft.util.hit.HitResult var2) {
      return isTargetLever(var1, var2) || isHoldingLever(var0);
   }

   public static boolean shouldFastPlace(net.minecraft.client.network.ClientPlayerEntity var0, net.minecraft.client.world.ClientWorld var1, net.minecraft.util.hit.HitResult var2) {
      if (var0 != null && !var0.isUsingItem()) {
         net.minecraft.item.ItemStack var3 = var0.getMainHandStack();
         if (isExcludedBucket(var3)) {
            return false;
         } else if (isTargetLever(var1, var2)) {
            return P20n4kClientState.FAST_PLACE_LEVERS.getValue();
         } else if (isHoldingLever(var0)) {
            return P20n4kClientState.FAST_PLACE_LEVERS.getValue();
         } else if (isRegularBlock(var3)) {
            return P20n4kClientState.FAST_PLACE_BLOCKS.getValue();
         } else {
            net.minecraft.item.ItemStack var4 = var0.getOffHandStack();
            if (isExcludedBucket(var4)) {
               return false;
            } else {
               return var3.isEmpty() && isRegularBlock(var4) && P20n4kClientState.FAST_PLACE_BLOCKS.getValue();
            }
         }
      } else {
         return false;
      }
   }

   public static boolean isHoldingLever(net.minecraft.client.network.ClientPlayerEntity var0) {
      if (var0 == null) {
         return false;
      } else {
         net.minecraft.item.ItemStack var1 = var0.getMainHandStack();
         return !var1.isEmpty() ? var1.isOf(net.minecraft.item.Items.LEVER) : var0.getOffHandStack().isOf(net.minecraft.item.Items.LEVER);
      }
   }

   public static boolean isTargetLever(net.minecraft.client.world.ClientWorld var0, net.minecraft.util.hit.HitResult var1) {
      if (var0 != null && var1 instanceof net.minecraft.util.hit.BlockHitResult var2) {
         return var2.getType() != net.minecraft.util.hit.HitResult.Type.BLOCK ? false : var0.getBlockState(var2.getBlockPos()).getBlock() instanceof net.minecraft.block.LeverBlock;
      } else {
         return false;
      }
   }
}
