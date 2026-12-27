package pl.p20n4kclient.modules;

import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.item.Items;
import net.minecraft.util.hit.HitResult;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import pl.p20n4kclient.P20n4kClientState;

public final class AutoDripLogic {
   private AutoDripLogic() {
   }

   public static boolean tryPlaceAndOpenTrapdoor(net.minecraft.client.MinecraftClient var0) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.AUTO_DRIP.isEnabled()) {
         if (var0 != null && var0.player != null && var0.world != null && var0.interactionManager != null) {
            net.minecraft.util.hit.HitResult var2 = var0.crosshairTarget;
            if (var2 instanceof net.minecraft.util.hit.BlockHitResult) {
               net.minecraft.util.hit.BlockHitResult var1 = (net.minecraft.util.hit.BlockHitResult)var2;
               if (var1.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
                  net.minecraft.block.BlockState var10 = var0.world.getBlockState(var1.getBlockPos());
                  if (!(var10.getBlock() instanceof net.minecraft.block.TrapdoorBlock)) {
                     return false;
                  }

                  net.minecraft.client.network.ClientPlayerEntity var3 = var0.player;
                  net.minecraft.util.Hand var4 = null;
                  if (var3.getMainHandStack().isOf(net.minecraft.item.Items.POINTED_DRIPSTONE)) {
                     var4 = net.minecraft.util.Hand.MAIN_HAND;
                  } else if (var3.getOffHandStack().isOf(net.minecraft.item.Items.POINTED_DRIPSTONE) && var3.getMainHandStack().isEmpty()) {
                     var4 = net.minecraft.util.Hand.OFF_HAND;
                  }

                  if (var4 == null) {
                     return false;
                  }

                  boolean var5 = var3.isSneaking();
                  if (!var5) {
                     var3.setSneaking(true);
                     if (var3.networkHandler != null) {
                        var3.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket(var3, net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode.PRESS_SHIFT_KEY));
                     }
                  }

                  net.minecraft.util.ActionResult var6 = var0.interactionManager.interactBlock(var3, var4, var1);
                  if (var6.isAccepted()) {
                     var3.swingHand(var4);
                  }

                  var3.setSneaking(false);
                  if (var3.networkHandler != null) {
                     var3.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket(var3, net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode.RELEASE_SHIFT_KEY));
                  }

                  net.minecraft.block.BlockState var7 = var0.world.getBlockState(var1.getBlockPos());
                  if (var7.getBlock() instanceof net.minecraft.block.TrapdoorBlock) {
                     boolean var8 = (Boolean)var7.get(net.minecraft.block.TrapdoorBlock.OPEN);
                     if (!P20n4kClientState.AUTO_DRIP_ONLY_OPEN.getValue() || !var8) {
                        net.minecraft.util.ActionResult var9 = var0.interactionManager.interactBlock(var3, var4, var1);
                        if (var9.isAccepted()) {
                           var3.swingHand(var4);
                        }
                     }
                  }

                  if (var5) {
                     var3.setSneaking(true);
                     if (var3.networkHandler != null) {
                        var3.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket(var3, net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode.PRESS_SHIFT_KEY));
                     }
                  }

                  return true;
               }
            }

            return false;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }
}
