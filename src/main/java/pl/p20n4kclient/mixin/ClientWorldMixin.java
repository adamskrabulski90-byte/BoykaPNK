package pl.p20n4kclient.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.p20n4kclient.modules.FluidTakenAlertLogic;
import pl.p20n4kclient.modules.KillAnimationLogic;
import pl.p20n4kclient.modules.KillSoundLogic;
import pl.p20n4kclient.modules.KoparkaLeverLogic;

@Mixin({net.minecraft.client.world.ClientWorld.class})
public abstract class ClientWorldMixin {
   @Unique
   private boolean p20n4k$becameStillWater;

   @Inject(
      method = {"setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;II)Z"},
      at = {@At("HEAD")}
   )
   private void p20n4k$onClientPredictedSetBlockState(net.minecraft.util.math.BlockPos var1, net.minecraft.block.BlockState var2, int var3, int var4, CallbackInfoReturnable<Boolean> var5) {
      net.minecraft.client.world.ClientWorld var6 = (net.minecraft.client.world.ClientWorld)(Object)this;
      net.minecraft.block.BlockState var7 = var6.getBlockState(var1);
      boolean var8 = KoparkaLeverLogic.isStillWaterSource(var7);
      boolean var9 = KoparkaLeverLogic.isStillWaterSource(var2);
      boolean var10 = FluidTakenAlertLogic.isStillLavaSource(var7);
      boolean var11 = FluidTakenAlertLogic.isStillLavaSource(var2);
      if (var8 && !var9) {
         FluidTakenAlertLogic.onServerFluidRemoved(var6, var1, true, false);
      } else if (var10 && !var11) {
         FluidTakenAlertLogic.onServerFluidRemoved(var6, var1, false, true);
      }

      if (var9) {
         KoparkaLeverLogic.markClientPredictedWater(var1);
      }

   }

   @Inject(
      method = {"handleBlockUpdate(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;I)V"},
      at = {@At("HEAD")}
   )
   private void p20n4k$beforeHandleBlockUpdate(net.minecraft.util.math.BlockPos var1, net.minecraft.block.BlockState var2, int var3, CallbackInfo var4) {
      net.minecraft.client.world.ClientWorld var5 = (net.minecraft.client.world.ClientWorld)(Object)this;
      net.minecraft.block.BlockState var6 = var5.getBlockState(var1);
      boolean var7 = KoparkaLeverLogic.isStillWaterSource(var6);
      boolean var8 = KoparkaLeverLogic.isStillWaterSource(var2);
      boolean var9 = FluidTakenAlertLogic.isStillLavaSource(var6);
      boolean var10 = FluidTakenAlertLogic.isStillLavaSource(var2);
      this.p20n4k$becameStillWater = !var7 && var8;
      if (var7 && !var8) {
         FluidTakenAlertLogic.onServerFluidRemoved(var5, var1, true, false);
         KoparkaLeverLogic.onBlockNoLongerStillWater(var1);
      } else if (var9 && !var10) {
         FluidTakenAlertLogic.onServerFluidRemoved(var5, var1, false, true);
      }

   }

   @Inject(
      method = {"handleBlockUpdate(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;I)V"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/world/World;setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;II)Z",
   shift = Shift.AFTER
)}
   )
   private void p20n4k$afterServerSetBlockState(net.minecraft.util.math.BlockPos var1, net.minecraft.block.BlockState var2, int var3, CallbackInfo var4) {
      if (this.p20n4k$becameStillWater) {
         this.p20n4k$becameStillWater = false;
         KoparkaLeverLogic.onServerWaterSourcePlaced((net.minecraft.client.world.ClientWorld)(Object)this, var1);
      }

   }

   @Inject(
      method = {"handleBlockUpdate(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;I)V"},
      at = {@At("RETURN")}
   )
   private void p20n4k$resetFlag(net.minecraft.util.math.BlockPos var1, net.minecraft.block.BlockState var2, int var3, CallbackInfo var4) {
      this.p20n4k$becameStillWater = false;
   }

   @Inject(
      method = {"removeEntity(ILnet/minecraft/entity/Entity/RemovalReason;)V"},
      at = {@At("HEAD")}
   )
   private void p20n4k$onRemoveEntity(int var1, net.minecraft.entity.Entity.RemovalReason var2, CallbackInfo var3) {
      net.minecraft.client.world.ClientWorld var4 = (net.minecraft.client.world.ClientWorld)(Object)this;
      net.minecraft.entity.Entity var5 = var4.getEntityById(var1);
      if (var5 != null) {
         KillSoundLogic.onEntityRemoved(net.minecraft.client.MinecraftClient.getInstance(), var5, var2);
         KillAnimationLogic.onEntityRemoved(net.minecraft.client.MinecraftClient.getInstance(), var5, var2);
      }

   }
}
