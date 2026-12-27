package pl.p20n4kclient.modules;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.PickaxeItem;
import net.minecraft.util.hit.HitResult;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult.Type;
import pl.p20n4kclient.P20n4kClientState;

public final class BreakThroughPlayersLogic {
   private BreakThroughPlayersLogic() {
   }

   public static net.minecraft.util.hit.BlockHitResult raycastBlockThroughPlayer(net.minecraft.client.MinecraftClient var0, float var1) {
      if (!P20n4kClientState.BREAK_THROUGH.isEnabled()) {
         return null;
      } else if (var0 != null && var0.player != null && var0.world != null && !var0.player.isSpectator()) {
         if (!(var0.player.getMainHandStack().getItem() instanceof net.minecraft.item.PickaxeItem)) {
            return null;
         } else {
            net.minecraft.util.hit.HitResult var3 = var0.crosshairTarget;
            if (var3 instanceof net.minecraft.util.hit.EntityHitResult) {
               net.minecraft.util.hit.EntityHitResult var2 = (net.minecraft.util.hit.EntityHitResult)var3;
               Object var9 = var0.getCameraEntity();
               if (var9 == null) {
                  var9 = var0.player;
               }

               net.minecraft.entity.Entity var4 = var2.getEntity();
               if (var4 instanceof net.minecraft.entity.player.PlayerEntity && var4 != var9) {
                  double var5 = var0.interactionManager != null ? (double)(float)var0.player.getBlockInteractionRange() : (double)4.5F;
                  net.minecraft.util.hit.HitResult var7 = ((net.minecraft.entity.Entity)var9).raycast(var5, var1, false);
                  if (var7 instanceof net.minecraft.util.hit.BlockHitResult) {
                     net.minecraft.util.hit.BlockHitResult var8 = (net.minecraft.util.hit.BlockHitResult)var7;
                     if (var7.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
                        return var8;
                     }
                  }

                  return null;
               } else {
                  return null;
               }
            } else {
               return null;
            }
         }
      } else {
         return null;
      }
   }
}
