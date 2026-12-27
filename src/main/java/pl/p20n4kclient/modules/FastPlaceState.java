package pl.p20n4kclient.modules;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import pl.p20n4kclient.P20n4kClientState;

public final class FastPlaceState {
   private static final int MAX_FRAME_PLACEMENTS_PER_TICK = 2;
   private static net.minecraft.util.math.BlockPos lastHitPosInTick;
   private static net.minecraft.util.math.Direction lastHitSideInTick;
   private static net.minecraft.util.math.BlockPos lastPlacedPosInTick;
   private static int framePlacementsThisTick;
   private static boolean placedWhileHolding;
   private static long nextBlockUseAtNanos;
   private static long nextLeverUseAtNanos;

   private FastPlaceState() {
   }

   public static boolean isActiveFor(net.minecraft.client.MinecraftClient var0) {
      return P20n4kClientState.FAST_PLACE.isEnabled() && var0 != null && FastPlaceLogic.shouldFastPlace(var0.player, var0.world, var0.crosshairTarget);
   }

   public static void onNewTick(boolean var0) {
      lastHitPosInTick = null;
      lastHitSideInTick = null;
      lastPlacedPosInTick = null;
      framePlacementsThisTick = 0;
      if (!var0) {
         placedWhileHolding = false;
         nextBlockUseAtNanos = 0L;
         nextLeverUseAtNanos = 0L;
      }

   }

   public static void markPlacedWhileHolding() {
      placedWhileHolding = true;
   }

   public static boolean isTimerReady(boolean var0, long var1) {
      long var3 = var0 ? nextLeverUseAtNanos : nextBlockUseAtNanos;
      return var3 == 0L || var1 >= var3;
   }

   public static void markUsed(boolean var0, long var1) {
      double var3 = var0 ? (double)P20n4kClientState.FAST_PLACE_LEVER_SPEED.getValue() : (double)P20n4kClientState.FAST_PLACE_BLOCK_SPEED.getValue();
      if (P20n4kClientState.FAST_PLACE_ANTI_KICK.getValue()) {
         var3 = Math.min((double)24.0F, var3);
      }

      long var5 = Math.max(16500000L, Math.round((double)1.0E9F / Math.max((double)1.0F, var3)));
      long var7 = var0 ? nextLeverUseAtNanos : nextBlockUseAtNanos;
      long var9 = var7 != 0L && var1 - var7 <= 250000000L ? var7 + var5 : var1 + var5;
      if (var0) {
         nextLeverUseAtNanos = var9;
      } else {
         nextBlockUseAtNanos = var9;
      }

   }

   public static boolean shouldSuppressLeverToggle(net.minecraft.client.MinecraftClient var0) {
      if (P20n4kClientState.FAST_PLACE_LEVERS.getValue()) {
         return false;
      } else {
         return P20n4kClientState.FAST_PLACE.isEnabled() && placedWhileHolding && var0.options.useKey.isPressed() && FastPlaceLogic.isHoldingLever(var0.player) && FastPlaceLogic.isTargetLever(var0.world, var0.crosshairTarget);
      }
   }

   public static void recordPlacement(net.minecraft.util.hit.BlockHitResult var0) {
      lastHitPosInTick = var0.getBlockPos();
      lastHitSideInTick = var0.getSide();
      lastPlacedPosInTick = var0.getBlockPos().offset(var0.getSide());
   }

   public static boolean canFramePlace(net.minecraft.client.MinecraftClient var0, net.minecraft.util.hit.BlockHitResult var1) {
      if (!P20n4kClientState.FAST_PLACE_FRAME.getValue()) {
         return false;
      } else if (framePlacementsThisTick >= 2) {
         return false;
      } else {
         boolean var2 = FastPlaceLogic.isLeverContext(var0.player, var0.world, var1);
         if (var2 && P20n4kClientState.FAST_PLACE_ANTI_KICK.getValue() && framePlacementsThisTick >= 1) {
            return false;
         } else if (!isTimerReady(var2, System.nanoTime())) {
            return false;
         } else if (P20n4kClientState.FAST_PLACE_LEVERS.getValue() && FastPlaceLogic.isTargetLever(var0.world, var1)) {
            return true;
         } else {
            net.minecraft.util.math.BlockPos var3 = var1.getBlockPos();
            if (var3.equals(lastPlacedPosInTick)) {
               return false;
            } else {
               return !var3.equals(lastHitPosInTick) || var1.getSide() != lastHitSideInTick;
            }
         }
      }
   }

   public static void incrementFramePlacements() {
      ++framePlacementsThisTick;
   }
}
