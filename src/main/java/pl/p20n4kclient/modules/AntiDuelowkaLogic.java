package pl.p20n4kclient.modules;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.network.ClientPlayerEntity;
import pl.p20n4kclient.KoparkaClientAccess;
import pl.p20n4kclient.P20n4kClientState;

public final class AntiDuelowkaLogic {
   private static final Map<Integer, Long> HANDLED_PEARLS = new HashMap();
   private static long lastNoticeMs = 0L;

   private AntiDuelowkaLogic() {
   }

   public static synchronized void clear() {
      HANDLED_PEARLS.clear();
      lastNoticeMs = 0L;
   }

   public static void onClientTick(net.minecraft.client.MinecraftClient var0) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.ANTI_DUELOWKA.isEnabled()) {
         if (var0 != null && var0.world != null && var0.player != null) {
            long var1 = System.currentTimeMillis();
            synchronized(AntiDuelowkaLogic.class) {
               Iterator var4 = HANDLED_PEARLS.entrySet().iterator();

               while(var4.hasNext()) {
                  if (var1 - (Long)((Map.Entry)var4.next()).getValue() > 4000L) {
                     var4.remove();
                  }
               }
            }

            net.minecraft.client.network.ClientPlayerEntity var36 = var0.player;
            net.minecraft.util.math.Vec3d var37 = var36.getPos().add((double)0.0F, (double)var36.getHeight() * (double)0.5F, (double)0.0F);
            net.minecraft.util.math.BlockPos var5 = var36.getBlockPos();

            for(net.minecraft.entity.Entity var7 : var0.world.getEntities()) {
               if (var7 instanceof net.minecraft.entity.projectile.thrown.EnderPearlEntity) {
                  net.minecraft.entity.projectile.thrown.EnderPearlEntity var8 = (net.minecraft.entity.projectile.thrown.EnderPearlEntity)var7;
                  if (var8.getOwner() != var36) {
                     double var9 = var8.squaredDistanceTo(var36);
                     if (!(var9 > (double)144.0F)) {
                        net.minecraft.util.math.Vec3d var11 = var8.getVelocity();
                        if (!(var11.lengthSquared() < 0.02)) {
                           net.minecraft.util.math.Vec3d var12 = var8.getPos();
                           net.minecraft.util.math.Vec3d var13 = var37.subtract(var12);
                           double var14 = var13.dotProduct(var11);
                           if (!(var14 <= (double)0.0F)) {
                              double var16 = Math.min((double)8.0F, var14 / var11.lengthSquared());
                              net.minecraft.util.math.Vec3d var18 = var12.add(var11.multiply(var16));
                              double var19 = var18.squaredDistanceTo(var37);
                              if (!(var19 > (double)2.25F)) {
                                 boolean var21;
                                 synchronized(AntiDuelowkaLogic.class) {
                                    var21 = HANDLED_PEARLS.containsKey(var8.getId());
                                 }

                                 if (P20n4kClientState.ANTI_DUELOWKA_BODY_BLOCK.getValue()) {
                                    net.minecraft.util.math.Vec3d var38 = new net.minecraft.util.math.Vec3d(var12.x - var36.getX(), (double)0.0F, var12.z - var36.getZ());
                                    if (var38.lengthSquared() > 0.01) {
                                       net.minecraft.util.math.Vec3d var23 = var38.normalize();
                                       double var24 = (double)var5.getX() + (double)0.5F + var23.x * 0.18;
                                       double var26 = (double)var5.getZ() + (double)0.5F + var23.z * 0.18;
                                       double var28 = Math.max(-0.08, Math.min(0.08, var24 - var36.getX()));
                                       double var30 = Math.max(-0.08, Math.min(0.08, var26 - var36.getZ()));
                                       var36.setVelocity(var36.getVelocity().x * (double)0.5F + var28, var36.getVelocity().y, var36.getVelocity().z * (double)0.5F + var30);
                                    }
                                 }

                                 if (!var21) {
                                    synchronized(AntiDuelowkaLogic.class) {
                                       HANDLED_PEARLS.put(var8.getId(), var1);
                                    }

                                    if (P20n4kClientState.ANTI_DUELOWKA_BLOCK.getValue()) {
                                       tryPlaceInterceptor(var0, var36, var5, var12);
                                    }

                                    if (P20n4kClientState.ANTI_DUELOWKA_NOTICE.getValue() && var1 - lastNoticeMs >= 1200L) {
                                       lastNoticeMs = var1;
                                       var36.sendMessage(net.minecraft.text.Text.literal("⛨ Anty-Duelówka: ").formatted(new net.minecraft.util.Formatting[]{net.minecraft.util.Formatting.LIGHT_PURPLE, net.minecraft.util.Formatting.BOLD}).append(net.minecraft.text.Text.literal("Zablokowano wrogą perłę!").formatted(net.minecraft.util.Formatting.WHITE)), true);
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }

         }
      }
   }

   private static void tryPlaceInterceptor(net.minecraft.client.MinecraftClient var0, net.minecraft.client.network.ClientPlayerEntity var1, net.minecraft.util.math.BlockPos var2, net.minecraft.util.math.Vec3d var3) {
      if (var0.world != null && var0.interactionManager != null) {
         int var4 = findBlockingSlot(var1);
         if (var4 >= 0) {
            net.minecraft.util.math.Direction var5 = net.minecraft.util.math.Direction.getFacing((float)(var3.x - ((double)var2.getX() + (double)0.5F)), 0.0F, (float)(var3.z - ((double)var2.getZ() + (double)0.5F)));
            net.minecraft.util.math.BlockPos var6 = var2.offset(var5);
            if (!var0.world.getBlockState(var6).isReplaceable()) {
               var6 = var2;
               if (!var0.world.getBlockState(var2).isReplaceable()) {
                  return;
               }
            }

            int var7 = var1.getInventory().selectedSlot;
            if (var4 != var7) {
               var1.getInventory().selectedSlot = var4;
               ((KoparkaClientAccess)var0.interactionManager).p20n4k$syncSelectedSlot();
            }

            net.minecraft.util.math.BlockPos var8 = var6.down();
            net.minecraft.util.math.Direction var9 = net.minecraft.util.math.Direction.UP;
            if (var0.world.getBlockState(var8).isAir()) {
               var8 = var2;
               var9 = var5;
            }

            net.minecraft.util.hit.BlockHitResult var10 = new net.minecraft.util.hit.BlockHitResult(net.minecraft.util.math.Vec3d.ofCenter(var8), var9, var8, false);
            net.minecraft.util.ActionResult var11 = var0.interactionManager.interactBlock(var1, net.minecraft.util.Hand.MAIN_HAND, var10);
            if (var11.isAccepted()) {
               var1.swingHand(net.minecraft.util.Hand.MAIN_HAND);
            }

            if (var4 != var7) {
               var1.getInventory().selectedSlot = var7;
               ((KoparkaClientAccess)var0.interactionManager).p20n4k$syncSelectedSlot();
            }

         }
      }
   }

   private static int findBlockingSlot(net.minecraft.client.network.ClientPlayerEntity var0) {
      int var1 = -1;
      int var2 = -1;

      for(int var3 = 0; var3 < 9; ++var3) {
         net.minecraft.item.ItemStack var4 = var0.getInventory().getStack(var3);
         if (!var4.isEmpty()) {
            if (var4.isOf(net.minecraft.item.Items.COBWEB)) {
               var1 = var3;
               break;
            }

            if (var2 < 0 && var4.getItem() instanceof net.minecraft.item.BlockItem) {
               var2 = var3;
            }
         }
      }

      return var1 >= 0 ? var1 : var2;
   }
}
