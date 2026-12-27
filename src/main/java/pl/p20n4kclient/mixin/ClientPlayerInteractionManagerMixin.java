package pl.p20n4kclient.mixin;

import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.GameMode;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.SequencedPacketCreator;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.p20n4kclient.KoparkaClientAccess;
import pl.p20n4kclient.P20n4kClientState;
import pl.p20n4kclient.modules.BackKnockLogic;
import pl.p20n4kclient.modules.CombatVisualsLogic;
import pl.p20n4kclient.modules.FastBreakLogic;
import pl.p20n4kclient.modules.FluidTakenAlertLogic;
import pl.p20n4kclient.modules.KillAnimationLogic;
import pl.p20n4kclient.modules.KillSoundLogic;
import pl.p20n4kclient.modules.KoparkaLeverLogic;
import pl.p20n4kclient.modules.NoSelfCobwebLogic;

@Mixin({net.minecraft.client.network.ClientPlayerInteractionManager.class})
public abstract class ClientPlayerInteractionManagerMixin implements KoparkaClientAccess {
   @Shadow
   @Final
   private net.minecraft.client.MinecraftClient client;
   @Shadow
   private net.minecraft.world.GameMode gameMode;
   @Shadow
   private float currentBreakingProgress;
   @Shadow
   private int blockBreakingCooldown;
   @Shadow
   private boolean breakingBlock;

   @Shadow
   public abstract boolean breakBlock(net.minecraft.util.math.BlockPos var1);

   @Shadow
   protected abstract void sendSequencedPacket(net.minecraft.client.world.ClientWorld var1, net.minecraft.client.network.SequencedPacketCreator var2);

   @Invoker("syncSelectedSlot")
   public abstract void p20n4k$syncSelectedSlot();

   @Inject(
      method = {"attackBlock(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)Z"},
      at = {@At("TAIL")}
   )
   private void p20n4k$onAttackBlockInstant(net.minecraft.util.math.BlockPos var1, net.minecraft.util.math.Direction var2, CallbackInfoReturnable<Boolean> var3) {
      if (FastBreakLogic.isActive(this.client) && !this.gameMode.isCreative() && this.client.world != null && this.client.player != null) {
         if (P20n4kClientState.FAST_BREAK_MODE.getValue() == FastBreakLogic.FastBreakMode.INSTANT) {
            net.minecraft.block.BlockState var4 = this.client.world.getBlockState(var1);
            if (!var4.isAir() && !(var4.getHardness(this.client.world, var1) < 0.0F)) {
               if (this.breakingBlock && this.blockBreakingCooldown <= 0) {
                  this.breakBlock(var1);
                  this.sendSequencedPacket(this.client.world, (var2x) -> new net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket(net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK, var1, var2, var2x));
                  this.currentBreakingProgress = 0.0F;
                  this.breakingBlock = false;
                  this.blockBreakingCooldown = Math.max(2, FastBreakLogic.clampCooldown(5));
               }

            }
         }
      }
   }

   @Inject(
      method = {"updateBlockBreakingProgress(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)Z"},
      at = {@At("HEAD")}
   )
   private void p20n4k$onUpdateBlockBreakingProgress(net.minecraft.util.math.BlockPos var1, net.minecraft.util.math.Direction var2, CallbackInfoReturnable<Boolean> var3) {
      if (FastBreakLogic.isActive(this.client)) {
         this.blockBreakingCooldown = FastBreakLogic.clampCooldown(this.blockBreakingCooldown);
         if (this.blockBreakingCooldown <= 0 && !this.gameMode.isCreative()) {
            this.currentBreakingProgress = FastBreakLogic.adjustBreakingProgress(this.client, var1, this.currentBreakingProgress);
         }

      }
   }

   @Inject(
      method = {"interactBlock(Lnet/minecraft/client/network/ClientPlayerEntity;Lnet/minecraft/util/Hand;Lnet/minecraft/util/hit/BlockHitResult;)Lnet/minecraft/util/ActionResult;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void p20n4k$onInteractBlock(net.minecraft.client.network.ClientPlayerEntity var1, net.minecraft.util.Hand var2, net.minecraft.util.hit.BlockHitResult var3, CallbackInfoReturnable<net.minecraft.util.ActionResult> var4) {
      if (this.gameMode != net.minecraft.world.GameMode.SPECTATOR && this.client.world != null && NoSelfCobwebLogic.shouldBlockCobwebPlacement(var1, var2, var3)) {
         var4.setReturnValue(net.minecraft.util.ActionResult.FAIL);
      } else {
         if (var1 == this.client.player && this.client.world != null) {
            net.minecraft.item.ItemStack var5 = var1.getStackInHand(var2);
            if (var5.getItem() instanceof net.minecraft.item.BlockItem || var5.isOf(net.minecraft.item.Items.BUCKET)) {
               FluidTakenAlertLogic.recordBlockInteract(var1, this.client.world, var3);
            }

            if (var5.isOf(net.minecraft.item.Items.WATER_BUCKET)) {
               KoparkaLeverLogic.recordSelfWaterUse(var1, this.client.world, var3);
            } else if (var5.isOf(net.minecraft.item.Items.BUCKET)) {
               KoparkaLeverLogic.recordSelfBucketPickup(var1, this.client.world);
            }
         }

      }
   }

   @Inject(
      method = {"interactItem(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;"},
      at = {@At("HEAD")}
   )
   private void p20n4k$onInteractItem(net.minecraft.entity.player.PlayerEntity var1, net.minecraft.util.Hand var2, CallbackInfoReturnable<net.minecraft.util.ActionResult> var3) {
      if (var1 == this.client.player && this.client.world != null) {
         KillSoundLogic.recordCombatAction();
         net.minecraft.item.ItemStack var4 = var1.getStackInHand(var2);
         if (var4.isOf(net.minecraft.item.Items.WATER_BUCKET)) {
            KoparkaLeverLogic.recordSelfWaterUse(this.client.player, this.client.world, (net.minecraft.util.hit.BlockHitResult)null);
         } else if (var4.isOf(net.minecraft.item.Items.BUCKET)) {
            FluidTakenAlertLogic.recordBucketItemUse(this.client.player, this.client.world);
            KoparkaLeverLogic.recordSelfBucketPickup(this.client.player, this.client.world);
         }
      }

   }

   @Inject(
      method = {"attackEntity(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/Entity;)V"},
      at = {@At("HEAD")}
   )
   private void p20n4k$onAttackEntity(net.minecraft.entity.player.PlayerEntity var1, net.minecraft.entity.Entity var2, CallbackInfo var3) {
      if (var1 == this.client.player) {
         CombatVisualsLogic.recordHit(var2);
         KillSoundLogic.recordAttack(var2);
         KillAnimationLogic.recordAttack(var2);
      }

      BackKnockLogic.onBeforeAttack(this.client, var1, var2);
   }
}
