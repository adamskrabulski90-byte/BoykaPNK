package pl.p20n4kclient.modules;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.decoration.AbstractDecorationEntity;
import net.minecraft.item.Items;
import net.minecraft.block.Block;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.block.LeverBlock;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Direction.Type;
import pl.p20n4kclient.KoparkaClientAccess;
import pl.p20n4kclient.P20n4kClientState;

public final class AutoPaintLogic {
   private static final long SERVER_SYNC_COOLDOWN_MS = 250L;
   private static final Map<String, Long> RECENTLY_SENT = new HashMap();
   private static int tickCooldown;
   private static int rotationIndex;
   private static int pendingRestoreSlot = -1;

   private AutoPaintLogic() {
   }

   public static void reset() {
      tickCooldown = 0;
      rotationIndex = 0;
      pendingRestoreSlot = -1;
      RECENTLY_SENT.clear();
   }

   public static void onClientTick(net.minecraft.client.MinecraftClient var0) {
      if (var0 != null && var0.player != null && var0.world != null && var0.interactionManager != null) {
         net.minecraft.client.network.ClientPlayerEntity var1 = var0.player;
         if (!P20n4kClientState.AUTO_PAINT.isEnabled()) {
            tickCooldown = 0;
            flushPendingRestore(var0, var1);
         } else if (var0.currentScreen != null) {
            flushPendingRestore(var0, var1);
         } else if (!var1.isSpectator() && !var1.isDead() && !var1.isUsingItem()) {
            if (tickCooldown > 0) {
               --tickCooldown;
               flushPendingRestore(var0, var1);
            } else {
               int var2 = -1;
               net.minecraft.util.Hand var3;
               if (var1.getOffHandStack().isOf(net.minecraft.item.Items.PAINTING)) {
                  var3 = net.minecraft.util.Hand.OFF_HAND;
               } else if (var1.getMainHandStack().isOf(net.minecraft.item.Items.PAINTING)) {
                  var3 = net.minecraft.util.Hand.MAIN_HAND;
               } else {
                  if (!P20n4kClientState.AUTO_PAINT_SWAP.getValue()) {
                     return;
                  }

                  var2 = findPaintingHotbarSlot(var1);
                  if (var2 < 0) {
                     return;
                  }

                  var3 = net.minecraft.util.Hand.MAIN_HAND;
               }

               double var4 = (double)P20n4kClientState.AUTO_PAINT_RANGE.getValue();
               net.minecraft.client.network.AbstractClientPlayerEntity var6 = findClosestOpponent(var0.world, var1, var4);
               if (var6 != null) {
                  long var7 = System.currentTimeMillis();
                  RECENTLY_SENT.entrySet().removeIf((var2x) -> (Long)var2x.getValue() < var7);
                  float var9 = (float)var0.player.getBlockInteractionRange();
                  List var10 = collectCandidates(var0.world, var1, var6, var9, var7);
                  if (!var10.isEmpty()) {
                     PaintCandidate var11 = (PaintCandidate)var10.get(Math.floorMod(rotationIndex, var10.size()));
                     ++rotationIndex;
                     int var12 = pendingRestoreSlot >= 0 ? pendingRestoreSlot : var1.getInventory().selectedSlot;
                     boolean var13 = var2 >= 0 && var2 != var1.getInventory().selectedSlot;
                     if (var13) {
                        var1.getInventory().selectedSlot = var2;
                        ((KoparkaClientAccess)var0.interactionManager).p20n4k$syncSelectedSlot();
                     }

                     if (P20n4kClientState.AUTO_PAINT_ROTATE.getValue()) {
                        applyLocalLook(var1, var11.hit.getPos());
                     }

                     net.minecraft.util.ActionResult var14 = var0.interactionManager.interactBlock(var1, var3, var11.hit);
                     if ((var14 instanceof net.minecraft.util.ActionResult.Success p20s && p20s.swingSource() == net.minecraft.util.ActionResult.SwingSource.CLIENT)) {
                        var1.swingHand(var3);
                     }

                     if (var13 && P20n4kClientState.AUTO_PAINT_RESTORE_SLOT.getValue()) {
                        pendingRestoreSlot = var12;
                     } else if (!P20n4kClientState.AUTO_PAINT_RESTORE_SLOT.getValue()) {
                        pendingRestoreSlot = -1;
                     }

                     if (var14.isAccepted()) {
                        RECENTLY_SENT.put(var11.key, var7 + 250L);
                        int var15 = Math.round(P20n4kClientState.AUTO_PAINT_DELAY.getValue());
                        tickCooldown = Math.max(1, var15);
                     }

                  }
               }
            }
         } else {
            flushPendingRestore(var0, var1);
         }
      } else {
         pendingRestoreSlot = -1;
      }
   }

   private static void flushPendingRestore(net.minecraft.client.MinecraftClient var0, net.minecraft.client.network.ClientPlayerEntity var1) {
      if (pendingRestoreSlot >= 0 && pendingRestoreSlot < 9) {
         if (var1.getInventory().selectedSlot != pendingRestoreSlot) {
            var1.getInventory().selectedSlot = pendingRestoreSlot;
            net.minecraft.client.network.ClientPlayerInteractionManager var3 = var0.interactionManager;
            if (var3 instanceof KoparkaClientAccess) {
               KoparkaClientAccess var2 = (KoparkaClientAccess)var3;
               var2.p20n4k$syncSelectedSlot();
            }
         }

         pendingRestoreSlot = -1;
      } else {
         pendingRestoreSlot = -1;
      }
   }

   private static void applyLocalLook(net.minecraft.client.network.ClientPlayerEntity var0, net.minecraft.util.math.Vec3d var1) {
      net.minecraft.util.math.Vec3d var2 = var0.getEyePos();
      double var3 = var1.x - var2.x;
      double var5 = var1.y - var2.y;
      double var7 = var1.z - var2.z;
      double var9 = Math.sqrt(var3 * var3 + var7 * var7);
      float var11 = (float)(net.minecraft.util.math.MathHelper.atan2(var7, var3) * (double)(180F / (float)Math.PI)) - 90.0F;
      float var12 = (float)(-(net.minecraft.util.math.MathHelper.atan2(var5, var9) * (double)(180F / (float)Math.PI)));
      var0.setYaw(var11);
      var0.setPitch(net.minecraft.util.math.MathHelper.clamp(var12, -90.0F, 90.0F));
   }

   private static net.minecraft.client.network.AbstractClientPlayerEntity findClosestOpponent(net.minecraft.client.world.ClientWorld var0, net.minecraft.client.network.ClientPlayerEntity var1, double var2) {
      double var4 = var2 * var2;
      net.minecraft.util.math.Vec3d var6 = var1.getEyePos();
      net.minecraft.client.network.AbstractClientPlayerEntity var7 = null;
      double var8 = var4;

      for(net.minecraft.client.network.AbstractClientPlayerEntity var11 : var0.getPlayers()) {
         if (var11 != var1 && !var11.isRemoved() && !var11.isDead() && !var11.isSpectator() && !FriendManager.shouldProtect(var11)) {
            double var12 = var11.getPos().squaredDistanceTo(var6);
            if (var12 <= var8) {
               var8 = var12;
               var7 = var11;
            }
         }
      }

      return var7;
   }

   private static List<PaintCandidate> collectCandidates(net.minecraft.client.world.ClientWorld var0, net.minecraft.client.network.ClientPlayerEntity var1, net.minecraft.client.network.AbstractClientPlayerEntity var2, float var3, long var4) {
      ArrayList var6 = new ArrayList();
      net.minecraft.util.math.BlockPos var7 = var2.getBlockPos();
      net.minecraft.util.math.BlockPos var8 = var7.up();
      AutoPaintTargetMode var9 = P20n4kClientState.AUTO_PAINT_MODE.getValue();
      if (var9 == AutoPaintLogic.AutoPaintTargetMode.TOP || var9 == AutoPaintLogic.AutoPaintTargetMode.BOTH) {
         addCellCandidates(var0, var1, var8, var3, var4, var6);
      }

      if (var9 == AutoPaintLogic.AutoPaintTargetMode.BOTTOM || var9 == AutoPaintLogic.AutoPaintTargetMode.BOTH) {
         addCellCandidates(var0, var1, var7, var3, var4, var6);
      }

      return var6;
   }

   private static void addCellCandidates(net.minecraft.client.world.ClientWorld var0, net.minecraft.client.network.ClientPlayerEntity var1, net.minecraft.util.math.BlockPos var2, float var3, long var4, List<PaintCandidate> var6) {
      if (!P20n4kClientState.AUTO_PAINT_NO_SELF.getValue() || !var1.getBoundingBox().contract(1.0E-7).intersects(new net.minecraft.util.math.Box(var2))) {
         net.minecraft.block.BlockState var7 = var0.getBlockState(var2);
         if (var7.getCollisionShape(var0, var2).isEmpty()) {
            if (!hasDecorationInCell(var0, var2)) {
               net.minecraft.util.math.Vec3d var8 = var1.getEyePos();
               double var9 = (double)var3 * (double)var3;
               boolean var11 = P20n4kClientState.AUTO_PAINT_SPAM.getValue();

               for(net.minecraft.util.math.Direction var13 : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
                  net.minecraft.util.math.BlockPos var14 = var2.offset(var13);
                  net.minecraft.block.BlockState var15 = var0.getBlockState(var14);
                  if (var15.isSolid() && (var1.shouldCancelInteraction() || !isInteractiveBlock(var15.getBlock()))) {
                     net.minecraft.util.math.Direction var16 = var13.getOpposite();
                     net.minecraft.util.math.Vec3d var17 = net.minecraft.util.math.Vec3d.ofCenter(var14).add((double)var16.getOffsetX() * (double)0.5F, (double)0.0F, (double)var16.getOffsetZ() * (double)0.5F);
                     if (!(var8.subtract(var17).dotProduct(net.minecraft.util.math.Vec3d.of(var16.getVector())) <= (double)0.0F) && !(var8.squaredDistanceTo(var17) > var9)) {
                        long var10000 = var2.asLong();
                        String var18 = var10000 + ":" + var16.getId();
                        Long var19 = (Long)RECENTLY_SENT.get(var18);
                        if (var19 == null || var19 < var4) {
                           var6.add(new PaintCandidate(var18, new net.minecraft.util.hit.BlockHitResult(var17, var16, var14, false)));
                           if (!var11) {
                              break;
                           }
                        }
                     }
                  }
               }

            }
         }
      }
   }

   private static boolean hasDecorationInCell(net.minecraft.client.world.ClientWorld var0, net.minecraft.util.math.BlockPos var1) {
      net.minecraft.util.math.Box var2 = (new net.minecraft.util.math.Box(var1)).contract(0.05);
      List var3 = var0.getEntitiesByClass(net.minecraft.entity.decoration.AbstractDecorationEntity.class, var2, (var0x) -> !var0x.isRemoved());
      return !var3.isEmpty();
   }

   private static boolean isInteractiveBlock(net.minecraft.block.Block var0) {
      return var0 instanceof net.minecraft.block.BlockEntityProvider || var0 instanceof net.minecraft.block.DoorBlock || var0 instanceof net.minecraft.block.TrapdoorBlock || var0 instanceof net.minecraft.block.FenceGateBlock || var0 instanceof net.minecraft.block.LeverBlock || var0 instanceof net.minecraft.block.ButtonBlock;
   }

   private static int findPaintingHotbarSlot(net.minecraft.client.network.ClientPlayerEntity var0) {
      for(int var1 = 0; var1 < 9; ++var1) {
         if (var0.getInventory().getStack(var1).isOf(net.minecraft.item.Items.PAINTING)) {
            return var1;
         }
      }

      return -1;
   }

   public static enum AutoPaintTargetMode {
      BOTH("Dół + Góra"),
      BOTTOM("Tylko dół"),
      TOP("Tylko góra");

      private final String label;

      private AutoPaintTargetMode(String var3) {
         this.label = var3;
      }

      public String getLabel() {
         return this.label;
      }

      // $FF: synthetic method
      private static AutoPaintTargetMode[] $values() {
         return new AutoPaintTargetMode[]{BOTH, BOTTOM, TOP};
      }
   }

   private static record PaintCandidate(String key, net.minecraft.util.hit.BlockHitResult hit) {
   }
}
