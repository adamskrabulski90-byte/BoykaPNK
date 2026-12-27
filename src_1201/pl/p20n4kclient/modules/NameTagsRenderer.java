package pl.p20n4kclient.modules;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;
import net.minecraft.class_1799;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_640;
import net.minecraft.class_742;
import pl.p20n4kclient.P20n4kClientState;
import pl.p20n4kclient.ui.P20n4kRenderUtil;
import pl.p20n4kclient.ui.ProjectionHelper;

public final class NameTagsRenderer {
   private NameTagsRenderer() {
   }

   public static void render(class_332 var0, class_310 var1, float var2) {
      if (P20n4kClientState.NAME_TAGS.isEnabled() && ProjectionHelper.isValid()) {
         if (var1 != null && var1.field_1687 != null && var1.field_1724 != null) {
            double var3 = (double)P20n4kClientState.NAME_TAGS_DISTANCE.getValue();
            double var5 = var3 * var3;
            boolean var7 = P20n4kClientState.NAME_TAGS_SELF.getValue();
            class_243 var8 = ProjectionHelper.getCameraPos();
            ArrayList var9 = new ArrayList();

            for(class_742 var11 : var1.field_1687.method_18456()) {
               if (!var11.method_31481() && (var11 != var1.field_1724 || var7 && (FreecamLogic.isActive() || !var1.field_1690.method_31044().method_31034()))) {
                  double var12 = var11.method_30950(var2).method_1025(var8);
                  if (var12 <= var5) {
                     var9.add(var11);
                  }
               }
            }

            var9.sort(Comparator.comparingDouble((var2x) -> var2x.method_30950(var2).method_1025(var8)).reversed());

            for(class_742 var15 : var9) {
               renderPlayerTag(var0, var1, var15, var8, var2);
            }

         }
      }
   }

   private static void renderPlayerTag(class_332 var0, class_310 var1, class_742 var2, class_243 var3, float var4) {
      class_243 var5 = var2.method_30950(var4);
      ProjectionHelper.ProjectedPoint var6 = ProjectionHelper.project(var5.method_1031((double)0.0F, (double)var2.method_17682() + 0.42, (double)0.0F), var1);
      if (var6 != null && var6.inFront()) {
         float var7 = (float)var5.method_1022(var3);
         float var8 = P20n4kClientState.NAME_TAGS_SCALE.getValue();
         float var9 = Math.max(0.75F, Math.min(1.0F, 14.0F / Math.max(14.0F, var7)));
         float var10 = var8 * var9;
         class_327 var11 = var1.field_1772;
         boolean var12 = FriendManager.isFriendHighlighted(var2);
         String var13 = (var12 ? "★ " : "") + var2.method_5477().getString();
         String var14 = null;
         int var15 = -12982138;
         if (P20n4kClientState.NAME_TAGS_HP.getValue()) {
            float var16 = var2.method_6032() + var2.method_6067();
            var14 = String.format(Locale.US, " %.1f", var16);
            if (var16 <= 8.0F) {
               var15 = -46501;
            } else if (var16 <= 14.0F) {
               var15 = -16059;
            }
         }

         String var27 = P20n4kClientState.NAME_TAGS_SHOW_DIST.getValue() ? " [" + Math.round(var7) + "m]" : null;
         String var17 = null;
         if (P20n4kClientState.NAME_TAGS_PING.getValue() && var1.method_1562() != null) {
            class_640 var18 = var1.method_1562().method_2871(var2.method_5667());
            if (var18 != null) {
               var17 = " " + var18.method_2959() + "ms";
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
         var0.method_51448().method_22903();
         var0.method_51448().method_46416(var6.x(), var6.y(), 0.0F);
         var0.method_51448().method_22905(var10, var10, 1.0F);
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

         var0.method_51448().method_22909();
      }
   }

   private static void renderEquipmentRow(class_332 var0, class_327 var1, class_742 var2, float var3) {
      ArrayList var4 = new ArrayList(6);
      if (!var2.method_6047().method_7960()) {
         var4.add(var2.method_6047());
      }

      for(int var5 = 3; var5 >= 0; --var5) {
         class_1799 var6 = (class_1799)var2.method_31548().field_7548.get(var5);
         if (!var6.method_7960()) {
            var4.add(var6);
         }
      }

      if (!var2.method_6079().method_7960()) {
         var4.add(var2.method_6079());
      }

      if (!var4.isEmpty()) {
         float var11 = 0.78F;
         byte var12 = 14;
         float var7 = (float)(var4.size() * var12);
         float var8 = -var7 * 0.5F;

         for(int var9 = 0; var9 < var4.size(); ++var9) {
            class_1799 var10 = (class_1799)var4.get(var9);
            var0.method_51448().method_22903();
            var0.method_51448().method_46416(var8 + (float)(var9 * var12), var3, 0.0F);
            var0.method_51448().method_22905(var11, var11, 1.0F);
            var0.method_51427(var10, 0, 0);
            var0.method_51431(var1, var10, 0, 0);
            var0.method_51448().method_22909();
         }

      }
   }
}
