package pl.p20n4kclient.modules;

import net.minecraft.entity.Entity;
import net.minecraft.client.MinecraftClient;
import pl.p20n4kclient.P20n4kClientState;

public final class NoPushLogic {
   private NoPushLogic() {
   }

   public static boolean shouldCancelEntityPush(net.minecraft.entity.Entity var0) {
      net.minecraft.client.MinecraftClient var1 = net.minecraft.client.MinecraftClient.getInstance();
      return var1 != null && var0 == var1.player && P20n4kClientState.NO_PUSH.isEnabled() && P20n4kClientState.NO_PUSH_ENTITIES.getValue();
   }

   public static boolean shouldCancelFluidPush(net.minecraft.entity.Entity var0) {
      net.minecraft.client.MinecraftClient var1 = net.minecraft.client.MinecraftClient.getInstance();
      return var1 != null && var0 == var1.player && P20n4kClientState.NO_PUSH.isEnabled() && P20n4kClientState.NO_PUSH_FLUIDS.getValue();
   }

   public static boolean shouldCancelBlockPush(net.minecraft.entity.Entity var0) {
      net.minecraft.client.MinecraftClient var1 = net.minecraft.client.MinecraftClient.getInstance();
      return var1 != null && var0 == var1.player && P20n4kClientState.NO_PUSH.isEnabled() && P20n4kClientState.NO_PUSH_BLOCKS.getValue();
   }
}
