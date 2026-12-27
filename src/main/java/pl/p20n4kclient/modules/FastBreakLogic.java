package pl.p20n4kclient.modules;

import net.minecraft.item.PickaxeItem;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import pl.p20n4kclient.P20n4kClientState;

public final class FastBreakLogic {
   private FastBreakLogic() {
   }

   public static boolean isActive(net.minecraft.client.MinecraftClient var0) {
      if (P20n4kClientState.FAST_BREAK.isEnabled() && var0 != null && var0.player != null && var0.world != null) {
         return P20n4kClientState.FAST_BREAK_ONLY_PICKAXE.getValue() ? var0.player.getMainHandStack().getItem() instanceof net.minecraft.item.PickaxeItem : true;
      } else {
         return false;
      }
   }

   public static int clampCooldown(int var0) {
      int var1 = Math.round(P20n4kClientState.FAST_BREAK_DELAY.getValue());
      return Math.min(var0, var1);
   }

   public static float adjustBreakingProgress(net.minecraft.client.MinecraftClient var0, net.minecraft.util.math.BlockPos var1, float var2) {
      if (!isActive(var0)) {
         return var2;
      } else {
         net.minecraft.block.BlockState var3 = var0.world.getBlockState(var1);
         if (var3.isAir()) {
            return var2;
         } else {
            float var4 = var3.calcBlockBreakingDelta(var0.player, var0.world, var1);
            FastBreakMode var5 = P20n4kClientState.FAST_BREAK_MODE.getValue();
            float var10000;
            switch (var5.ordinal()) {
               case 0:
                  float var7 = P20n4kClientState.FAST_BREAK_DAMAGE.getValue();
                  var10000 = var2 + var4 >= var7 ? 1.0F : var2;
                  break;
               case 1:
                  if (var2 <= 0.0F) {
                     var10000 = var2;
                  } else {
                     float var6 = Math.max(0.0F, P20n4kClientState.FAST_BREAK_SPEED.getValue() - 1.0F) * var4;
                     var10000 = Math.min(1.0F, var2 + var6);
                  }
                  break;
               case 2:
                  var10000 = 1.0F;
                  break;
               default:
                  throw new IncompatibleClassChangeError();
            }

            return var10000;
         }
      }
   }

   public static enum FastBreakMode {
      DAMAGE("Damage"),
      SPEED("Speed"),
      INSTANT("Instant");

      private final String label;

      private FastBreakMode(String var3) {
         this.label = var3;
      }

      public String getLabel() {
         return this.label;
      }

      // $FF: synthetic method
      private static FastBreakMode[] $values() {
         return new FastBreakMode[]{DAMAGE, SPEED, INSTANT};
      }
   }
}
