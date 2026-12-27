package pl.p20n4kclient.modules;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.network.ClientPlayerEntity;
import pl.p20n4kclient.P20n4kClientState;
import pl.p20n4kclient.mixin.ClientPlayerEntityAccessor;

public final class BackKnockLogic {
   private BackKnockLogic() {
   }

   public static boolean hasKnockbackEnchant(net.minecraft.item.ItemStack var0) {
      return var0 != null && !var0.isEmpty() && var0.getEnchantments().getEnchantments().stream().anyMatch(e -> e.matchesKey(net.minecraft.enchantment.Enchantments.KNOCKBACK));
   }

   public static void onBeforeAttack(net.minecraft.client.MinecraftClient var0, net.minecraft.entity.player.PlayerEntity var1, net.minecraft.entity.Entity var2) {
      if (P20n4kClientState.BACK_KNOCK.isEnabled() && var0 != null && var1 instanceof net.minecraft.client.network.ClientPlayerEntity var3) {
         if (var2 != null && var2 != var3 && var2 instanceof net.minecraft.entity.LivingEntity) {
            if (!FriendManager.shouldProtect(var2)) {
               if (!P20n4kClientState.BACK_KNOCK_ONLY_ENCHANT.getValue() || hasKnockbackEnchant(var3.getMainHandStack())) {
                  if (var3.networkHandler != null) {
                     float var4 = P20n4kClientState.BACK_KNOCK_ANGLE.getValue();
                     float var5 = net.minecraft.util.math.MathHelper.wrapDegrees(var3.getYaw() + var4);
                     float var6 = var3.getPitch();
                     if (!P20n4kClientState.BACK_KNOCK_SILENT.getValue()) {
                        var3.setYaw(var5);
                     }

                     var3.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround(var5, var6, var3.isOnGround(), var3.horizontalCollision));
                     ((ClientPlayerEntityAccessor)var3).p20n4k$setLastYaw(var5);
                  }
               }
            }
         }
      }
   }
}
