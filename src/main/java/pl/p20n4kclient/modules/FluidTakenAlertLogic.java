package pl.p20n4kclient.modules;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.util.Formatting;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import pl.p20n4kclient.P20n4kClientState;

public final class FluidTakenAlertLogic {
   private static final String WATER_VOICE = "/assets/p20n4kclient/sounds/water_taken_pl.wav";
   private static final String LAVA_VOICE = "/assets/p20n4kclient/sounds/lava_taken_pl.wav";
   private static final long PENDING_TTL_MS = 900L;
   private static final long ALERT_COOLDOWN_MS = 450L;
   private static final Map<net.minecraft.util.math.BlockPos, PendingFluid> PENDING = new HashMap();
   private static volatile long lastInteractMs = 0L;
   private static volatile net.minecraft.util.math.BlockPos lastInteractPos = null;
   private static volatile long lastVoiceMs = 0L;

   private FluidTakenAlertLogic() {
   }

   public static synchronized void clear() {
      PENDING.clear();
      lastInteractMs = 0L;
      lastInteractPos = null;
      lastVoiceMs = 0L;
   }

   public static boolean isStillWaterSource(net.minecraft.block.BlockState var0) {
      return var0 != null && var0.isOf(net.minecraft.block.Blocks.WATER) && var0.getFluidState().isIn(net.minecraft.registry.tag.FluidTags.WATER) && var0.getFluidState().isStill();
   }

   public static boolean isStillLavaSource(net.minecraft.block.BlockState var0) {
      return var0 != null && var0.isOf(net.minecraft.block.Blocks.LAVA) && var0.getFluidState().isIn(net.minecraft.registry.tag.FluidTags.LAVA) && var0.getFluidState().isStill();
   }

   public static synchronized void markPendingFluid(net.minecraft.client.world.ClientWorld var0, net.minecraft.util.math.BlockPos var1) {
      if (var0 != null && var1 != null) {
         long var2 = System.currentTimeMillis();
         lastInteractMs = var2;
         lastInteractPos = var1.toImmutable();
         net.minecraft.block.BlockState var4 = var0.getBlockState(var1);
         if (isStillWaterSource(var4)) {
            PENDING.put(var1.toImmutable(), new PendingFluid(false, var2 + 900L));
         } else if (isStillLavaSource(var4)) {
            PENDING.put(var1.toImmutable(), new PendingFluid(true, var2 + 900L));
         }

      }
   }

   public static synchronized void recordBlockInteract(net.minecraft.client.network.ClientPlayerEntity var0, net.minecraft.client.world.ClientWorld var1, net.minecraft.util.hit.BlockHitResult var2) {
      if (var0 != null && var1 != null) {
         long var3 = System.currentTimeMillis();
         lastInteractMs = var3;
         if (var2 != null && var2.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
            net.minecraft.util.math.BlockPos var5 = var2.getBlockPos();
            net.minecraft.util.math.BlockPos var6 = var5.offset(var2.getSide());
            lastInteractPos = var6.toImmutable();
            markPendingFluid(var1, var5);
            markPendingFluid(var1, var6);
         }

      }
   }

   public static synchronized void recordBucketItemUse(net.minecraft.client.network.ClientPlayerEntity var0, net.minecraft.client.world.ClientWorld var1) {
      if (var0 != null && var1 != null) {
         long var2 = System.currentTimeMillis();
         lastInteractMs = var2;
         net.minecraft.util.math.Vec3d var4 = var0.getEyePos();
         net.minecraft.util.math.Vec3d var5 = var0.getRotationVec(1.0F);
         net.minecraft.util.hit.BlockHitResult var6 = var1.raycast(new net.minecraft.world.RaycastContext(var4, var4.add(var5.multiply((double)5.0F)), net.minecraft.world.RaycastContext.ShapeType.OUTLINE, net.minecraft.world.RaycastContext.FluidHandling.SOURCE_ONLY, var0));
         if (var6.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
            lastInteractPos = var6.getBlockPos().toImmutable();
            markPendingFluid(var1, var6.getBlockPos());
         }

      }
   }

   public static synchronized void onServerFluidRemoved(net.minecraft.client.world.ClientWorld var0, net.minecraft.util.math.BlockPos var1, boolean var2, boolean var3) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.FLUID_TAKEN_ALERT.isEnabled()) {
         if (var2 || var3) {
            net.minecraft.client.MinecraftClient var4 = net.minecraft.client.MinecraftClient.getInstance();
            if (var4 != null && var4.player != null && var0 != null && var1 != null) {
               long var5 = System.currentTimeMillis();
               pruneExpired(var5);
               PendingFluid var7 = (PendingFluid)PENDING.remove(var1);
               if (var7 != null) {
                  boolean var8 = var7.isLava;
                  if (var8 || !P20n4kClientState.FLUID_TAKEN_IGNORE_SELF.getValue() || !KoparkaLeverLogic.isOwnWaterSource(var0, var1)) {
                     if (var5 - lastVoiceMs >= 450L) {
                        lastVoiceMs = var5;
                        if (P20n4kClientState.FLUID_TAKEN_VOICE.getValue()) {
                           P20n4kAudioUtil.playResourceAsync(var8 ? "/assets/p20n4kclient/sounds/lava_taken_pl.wav" : "/assets/p20n4kclient/sounds/water_taken_pl.wav", P20n4kClientState.FLUID_TAKEN_VOLUME.getValue());
                        }

                        if (P20n4kClientState.FLUID_TAKEN_NOTICE.getValue()) {
                           var4.player.sendMessage(net.minecraft.text.Text.literal(var8 ? "\ud83d\udd25 " : "\ud83d\udca7 ").formatted(new net.minecraft.util.Formatting[]{var8 ? net.minecraft.util.Formatting.GOLD : net.minecraft.util.Formatting.AQUA, net.minecraft.util.Formatting.BOLD}).append(net.minecraft.text.Text.literal(var8 ? "Zabrałeś lawę!" : "Zabrałeś wodę!").formatted(new net.minecraft.util.Formatting[]{net.minecraft.util.Formatting.WHITE, net.minecraft.util.Formatting.BOLD})), true);
                        }

                     }
                  }
               }
            }
         }
      }
   }

   private static void pruneExpired(long var0) {
      Iterator var2 = PENDING.entrySet().iterator();

      while(var2.hasNext()) {
         if (var0 > ((PendingFluid)((Map.Entry)var2.next()).getValue()).expiresAtMs) {
            var2.remove();
         }
      }

   }

   private static record PendingFluid(boolean isLava, long expiresAtMs) {
   }
}
