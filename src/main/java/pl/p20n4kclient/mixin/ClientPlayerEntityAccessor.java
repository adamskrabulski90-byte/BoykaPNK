package pl.p20n4kclient.mixin;

import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({net.minecraft.client.network.ClientPlayerEntity.class})
public interface ClientPlayerEntityAccessor {
   @Accessor("lastYaw")
   void p20n4k$setLastYaw(float var1);
}
