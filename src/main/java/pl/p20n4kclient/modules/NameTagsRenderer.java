package pl.p20n4kclient.modules;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import pl.p20n4kclient.P20n4kClientState;
import pl.p20n4kclient.ui.P20n4kRenderUtil;
import pl.p20n4kclient.ui.ProjectionHelper;

public final class NameTagsRenderer {
   private NameTagsRenderer() {
   }

   public static void render(net.minecraft.client.gui.DrawContext var0, net.minecraft.client.MinecraftClient var1, float var2) {
      if (P20n4kClientState.NAME_TAGS.isEnabled() && ProjectionHelper.isValid()) {
         if (var1 != null && var1.world != null && var1.player != null) {
            double var3 = (double)P20n4kClientState.NAME_TAGS_DISTANCE.getValue();
            double var5 = var3 * var3;
            boolean var7 = P20n4kClientState.NAME_TAGS_SELF.getValue();
            net.minecraft.util.math.Vec3d var8 = ProjectionHelper.getCameraPos();
            ArrayList<net.minecraft.client.network.AbstractClientPlayerEntity> var9 = new ArrayList<>();

            for(net.minecraft.client.network.AbstractClientPlayerEntity var11 : var1.world.getPlayers()) {
               if (!var11.isRemoved() && (var11 != var1.player || var7 && (FreecamLogic.isActive() || !var1.options.getPerspective().isFirstPerson()))) {
                  double var12 = var11.getLerpedPos(var2).squaredDistanceTo(var8);
                  if (var12 <= var5) {
                     var9.add(var11);
                  }
               }
            }

            var9.sort(Comparator.comparingDouble((net.minecraft.client.network.AbstractClientPlayerEntity var2x) -> var2x.getLerpedPos(var2).squaredDistanceTo(var8)).reversed());

            for(net.minecraft.client.network.AbstractClientPlayerEntity var15 : (Iterable<net.minecraft.client.network.AbstractClientPlayerEntity>)(Iterable<?>)var9) {
               renderPlayerTag(var0, var1, var15, var8, var2);
            }

         }
      }
   }

   private static void renderPlayerTag(net.minecraft.client.gui.DrawContext var0, net.minecraft.client.MinecraftClient var1, net.minecraft.client.network.AbstractClientPlayerEntity var2, net.minecraft.util.math.Vec3d var3, float var4) {
      net.minecraft.util.math.Vec3d var5 = var2.getLerpedPos(var4);
      ProjectionHelper.ProjectedPoint var6 = ProjectionHelper.project(var5.add((double)0.0F, (double)var2.getHeight() + 0.42, (double)0.0F), var1);
      if (var6 != null && var6.inFront()) {
         float var7 = (float)var5.distanceTo(var3);
         float var8 = P20n4kClientState.NAME_TAGS_SCALE.getValue();
         float var9 = Math.max(0.75F, Math.min(1.0F, 14.0F / Math.max(14.0F, var7)));
         float var10 = var8 * var9;
         net.minecraft.client.font.TextRenderer var11 = var1.textRenderer;
         boolean var12 = FriendManager.isFriendHighlighted(var2);
         String var13 = (var12 ? "★ " : "") + var2.getName().getString();
         String var14 = null;
         int var15 = -12982138;
         if (P20n4kClientState.NAME_TAGS_HP.getValue()) {
            float var16 = var2.getHealth() + var2.getAbsorptionAmount();
            var14 = String.format(Locale.US, " %.1f", var16);
            if (var16 <= 8.0F) {
               var15 = -46501;
            } else if (var16 <= 14.0F) {
               var15 = -16059;
            }
         }

         String var27 = P20n4kClientState.NAME_TAGS_SHOW_DIST.getValue() ? " [" + Math.round(var7) + "m]" : null;
         String var17 = null;
         if (P20n4kClientState.NAME_TAGS_PING.getValue() && var1.getNetworkHandler() != null) {
            net.minecraft.client.network.PlayerListEntry var18 = var1.getNetworkHandler().getPlayerListEntry(var2.getUuid());
            if (var18 != null) {
               var17 = " " + var18.getLatency() + "ms";
            }
         }

         int var28 = P20n4kRenderUtil.getTextWidth(var11, var13, 1.0F);
         if (var14 != null) {
            var28 += P20n4kRenderUtil.getTextWidth(var11, var14, 1.0F);
         }

         if (var27 != null) {
            var28 += P20n4kRenderUtil.getTextWidth(var11, var27, 1.0F);
         }

         if (var17 != null) {
            var28 += P20n4kRenderUtil.getTextWidth(var11, var17, 1.0F);
         }

         byte var19 = 6;
         byte var20 = 4;
         int var21 = var28 + var19 * 2;
         int var22 = 9 + var20 * 2;
         var0.getMatrices().push();
         var0.getMatrices().translate(var6.x(), var6.y(), 0.0F);
         var0.getMatrices().scale(var10, var10, 1.0F);
         float var23 = (float)(-var21) * 0.5F;
         float var24 = (float)(-var22);
         if (P20n4kClientState.NAME_TAGS_ROUNDED_BG.getValue()) {
            P20n4kRenderUtil.fillRoundedRect(var0, var23, var24, (float)var21, (float)var22, 4.5F, -334622180);
            P20n4kRenderUtil.drawRoundedBorder(var0, var23, var24, (float)var21, (float)var22, 4.5F, 0.9F, var12 ? -868614264 : P20n4kRenderUtil.withAlpha(P20n4kClientState.hudTheme.getPrimaryColor(), 170));
         }

         float var25 = var23 + (float)var19;
         float var26 = var24 + (float)var20 + 0.5F;
         var25 = P20n4kRenderUtil.drawText(var0, var11, var13, var25, var26, 1.0F, var12 ? -12976248 : -657155, !P20n4kClientState.NAME_TAGS_ROUNDED_BG.getValue());
         if (var14 != null) {
            var25 = P20n4kRenderUtil.drawText(var0, var11, var14, var25, var26, 1.0F, var15, !P20n4kClientState.NAME_TAGS_ROUNDED_BG.getValue());
         }

         if (var27 != null) {
            var25 = P20n4kRenderUtil.drawText(var0, var11, var27, var25, var26, 1.0F, -6115385, !P20n4kClientState.NAME_TAGS_ROUNDED_BG.getValue());
         }

         if (var17 != null) {
            P20n4kRenderUtil.drawText(var0, var11, var17, var25, var26, 1.0F, -9971713, !P20n4kClientState.NAME_TAGS_ROUNDED_BG.getValue());
         }

         if (P20n4kClientState.NAME_TAGS_ARMOR.getValue()) {
            renderEquipmentRow(var0, var11, var2, var24 - 16.0F);
         }

         var0.getMatrices().pop();
      }
   }

   private static void renderEquipmentRow(net.minecraft.client.gui.DrawContext var0, net.minecraft.client.font.TextRenderer var1, net.minecraft.client.network.AbstractClientPlayerEntity var2, float var3) {
      ArrayList var4 = new ArrayList(6);
      if (!var2.getMainHandStack().isEmpty()) {
         var4.add(var2.getMainHandStack());
      }

      for(int var5 = 3; var5 >= 0; --var5) {
         net.minecraft.item.ItemStack var6 = (net.minecraft.item.ItemStack)var2.getInventory().armor.get(var5);
         if (!var6.isEmpty()) {
            var4.add(var6);
         }
      }

      if (!var2.getOffHandStack().isEmpty()) {
         var4.add(var2.getOffHandStack());
      }

      if (!var4.isEmpty()) {
         float var11 = 0.78F;
         byte var12 = 14;
         float var7 = (float)(var4.size() * var12);
         float var8 = -var7 * 0.5F;

         for(int var9 = 0; var9 < var4.size(); ++var9) {
            net.minecraft.item.ItemStack var10 = (net.minecraft.item.ItemStack)var4.get(var9);
            var0.getMatrices().push();
            var0.getMatrices().translate(var8 + (float)(var9 * var12), var3, 0.0F);
            var0.getMatrices().scale(var11, var11, 1.0F);
            var0.drawItem(var10, 0, 0);
            var0.drawStackOverlay(var1, var10, 0, 0);
            var0.getMatrices().pop();
         }

      }
   }
}
