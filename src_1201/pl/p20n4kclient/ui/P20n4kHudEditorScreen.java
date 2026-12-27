package pl.p20n4kclient.ui;

import net.minecraft.class_1109;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_3417;
import net.minecraft.class_437;
import pl.p20n4kclient.P20n4kClientState;
import pl.p20n4kclient.P20n4kConfig;

public class P20n4kHudEditorScreen extends class_437 {
   private final class_437 parent;
   private DragTarget dragTarget;
   private double dragOffsetX;
   private double dragOffsetY;

   public P20n4kHudEditorScreen(class_437 var1) {
      super(class_2561.method_43470("p20n4k HUD Editor"));
      this.dragTarget = P20n4kHudEditorScreen.DragTarget.NONE;
      this.parent = var1;
   }

   public boolean method_25421() {
      return false;
   }

   public void method_25419() {
      P20n4kConfig.save();
      if (this.field_22787 != null) {
         this.field_22787.method_1507(this.parent);
      }

   }

   public void method_25394(class_332 var1, int var2, int var3, float var4) {
      var1.method_25294(0, 0, this.field_22789, this.field_22790, 1426590224);
      if (this.field_22787 != null) {
         HudTheme var5 = P20n4kClientState.hudTheme;
         if (this.dragTarget != P20n4kHudEditorScreen.DragTarget.NONE) {
            var1.method_25294(this.field_22789 / 2, 0, this.field_22789 / 2 + 1, this.field_22790, 872415231);
            var1.method_25294(0, this.field_22790 / 2, this.field_22789, this.field_22790 / 2 + 1, 872415231);
         }

         P20n4kHudRenderer.HudBox var6 = P20n4kHudRenderer.getWatermarkBounds(this.field_22787);
         P20n4kHudRenderer.renderWatermark(var1, this.field_22787, true);
         if (this.dragTarget == P20n4kHudEditorScreen.DragTarget.WATERMARK || var6.contains((double)var2, (double)var3)) {
            P20n4kRenderUtil.drawRoundedBorder(var1, (float)(var6.x() - 2), (float)(var6.y() - 2), (float)(var6.width() + 4), (float)(var6.height() + 4), 7.0F, 1.2F, var5.getSecondaryColor());
         }

         P20n4kHudRenderer.HudBox var7 = P20n4kHudRenderer.getArrayListBounds(this.field_22787, true);
         P20n4kHudRenderer.renderArrayList(var1, this.field_22787, true);
         if (this.dragTarget == P20n4kHudEditorScreen.DragTarget.ARRAY_LIST || var7.contains((double)var2, (double)var3)) {
            P20n4kRenderUtil.drawRoundedBorder(var1, (float)(var7.x() - 2), (float)(var7.y() - 2), (float)(var7.width() + 4), (float)(var7.height() + 4), 6.0F, 1.2F, var5.getSecondaryColor());
         }

         P20n4kHudRenderer.HudBox var8 = P20n4kHudRenderer.getSpotifyBounds(this.field_22787);
         P20n4kHudRenderer.renderSpotifyWidget(var1, this.field_22787, true);
         if (this.dragTarget == P20n4kHudEditorScreen.DragTarget.SPOTIFY || var8.contains((double)var2, (double)var3)) {
            P20n4kRenderUtil.drawRoundedBorder(var1, (float)(var8.x() - 2), (float)(var8.y() - 2), (float)(var8.width() + 4), (float)(var8.height() + 4), 7.0F, 1.2F, -14829228);
         }

         short var9 = 316;
         byte var10 = 30;
         int var11 = (this.field_22789 - var9) / 2;
         int var12 = this.field_22790 - 44;
         P20n4kRenderUtil.fillRoundedRect(var1, (float)var11, (float)var12, (float)var9, (float)var10, 8.0F, -435482854);
         P20n4kRenderUtil.drawRoundedBorder(var1, (float)var11, (float)var12, (float)var9, (float)var10, 8.0F, 1.0F, P20n4kRenderUtil.withAlpha(var5.getPrimaryColor(), 136));
         P20n4kRenderUtil.drawText(var1, this.field_22793, "Przeciągnij HUD lub Spotify myszką", (float)(var11 + 12), (float)(var12 + 11), 0.88F, -1643273, false);
         int var13 = var11 + var9 - 124;
         int var14 = var12 + 6;
         byte var15 = 54;
         byte var16 = 18;
         boolean var17 = isInside((double)var2, (double)var3, var13, var14, var15, var16);
         P20n4kRenderUtil.fillRoundedRect(var1, (float)var13, (float)var14, (float)var15, (float)var16, 5.0F, var17 ? -13945782 : -14735816);
         P20n4kRenderUtil.drawCenteredText(var1, this.field_22793, "Resetuj", (float)var13 + (float)var15 * 0.5F, (float)var14 + 5.5F, 0.85F, -722948, false);
         int var18 = var11 + var9 - 64;
         byte var19 = 54;
         boolean var20 = isInside((double)var2, (double)var3, var18, var14, var19, var16);
         P20n4kRenderUtil.fillRoundedRect(var1, (float)var18, (float)var14, (float)var19, (float)var16, 5.0F, var20 ? -14305164 : -14770589);
         P20n4kRenderUtil.drawCenteredText(var1, this.field_22793, "Gotowe", (float)var18 + (float)var19 * 0.5F, (float)var14 + 5.5F, 0.85F, -722948, false);
         super.method_25394(var1, var2, var3, var4);
      }
   }

   public boolean method_25402(double var1, double var3, int var5) {
      if (var5 == 0 && this.field_22787 != null) {
         short var6 = 316;
         int var7 = (this.field_22789 - var6) / 2;
         int var8 = this.field_22790 - 44;
         int var9 = var7 + var6 - 124;
         int var10 = var8 + 6;
         if (isInside(var1, var3, var9, var10, 54, 18)) {
            this.playClickSound();
            P20n4kClientState.resetHudPositions();
            return true;
         } else {
            int var11 = var7 + var6 - 64;
            if (isInside(var1, var3, var11, var10, 54, 18)) {
               this.playClickSound();
               this.method_25419();
               return true;
            } else {
               P20n4kHudRenderer.HudBox var12 = P20n4kHudRenderer.getSpotifyBounds(this.field_22787);
               if (var12.contains(var1, var3)) {
                  this.dragTarget = P20n4kHudEditorScreen.DragTarget.SPOTIFY;
                  this.dragOffsetX = var1 - (double)var12.x();
                  this.dragOffsetY = var3 - (double)var12.y();
                  return true;
               } else {
                  P20n4kHudRenderer.HudBox var13 = P20n4kHudRenderer.getWatermarkBounds(this.field_22787);
                  if (var13.contains(var1, var3)) {
                     this.dragTarget = P20n4kHudEditorScreen.DragTarget.WATERMARK;
                     this.dragOffsetX = var1 - (double)var13.x();
                     this.dragOffsetY = var3 - (double)var13.y();
                     return true;
                  } else {
                     P20n4kHudRenderer.HudBox var14 = P20n4kHudRenderer.getArrayListBounds(this.field_22787, true);
                     if (var14.contains(var1, var3)) {
                        this.dragTarget = P20n4kHudEditorScreen.DragTarget.ARRAY_LIST;
                        this.dragOffsetX = var1 - (double)var14.x();
                        this.dragOffsetY = var3 - (double)var14.y();
                        return true;
                     } else {
                        return super.method_25402(var1, var3, var5);
                     }
                  }
               }
            }
         }
      } else {
         return super.method_25402(var1, var3, var5);
      }
   }

   public boolean method_25403(double var1, double var3, int var5, double var6, double var8) {
      if (var5 == 0 && this.field_22787 != null && this.dragTarget != P20n4kHudEditorScreen.DragTarget.NONE) {
         if (this.dragTarget == P20n4kHudEditorScreen.DragTarget.WATERMARK) {
            P20n4kHudRenderer.HudBox var10 = P20n4kHudRenderer.getWatermarkBounds(this.field_22787);
            float var11 = Math.max(1.0F, (float)(this.field_22789 - var10.width()));
            float var12 = Math.max(1.0F, (float)(this.field_22790 - var10.height()));
            P20n4kClientState.watermarkX = clamp01((float)(var1 - this.dragOffsetX) / var11);
            P20n4kClientState.watermarkY = clamp01((float)(var3 - this.dragOffsetY) / var12);
         } else if (this.dragTarget == P20n4kHudEditorScreen.DragTarget.ARRAY_LIST) {
            P20n4kHudRenderer.HudBox var13 = P20n4kHudRenderer.getArrayListBounds(this.field_22787, true);
            float var15 = Math.max(1.0F, (float)(this.field_22789 - var13.width()));
            float var17 = Math.max(1.0F, (float)(this.field_22790 - var13.height()));
            P20n4kClientState.arrayListX = clamp01((float)(var1 - this.dragOffsetX) / var15);
            P20n4kClientState.arrayListY = clamp01((float)(var3 - this.dragOffsetY) / var17);
         } else if (this.dragTarget == P20n4kHudEditorScreen.DragTarget.SPOTIFY) {
            P20n4kHudRenderer.HudBox var14 = P20n4kHudRenderer.getSpotifyBounds(this.field_22787);
            float var16 = Math.max(1.0F, (float)(this.field_22789 - var14.width()));
            float var18 = Math.max(1.0F, (float)(this.field_22790 - var14.height()));
            P20n4kClientState.spotifyX = clamp01((float)(var1 - this.dragOffsetX) / var16);
            P20n4kClientState.spotifyY = clamp01((float)(var3 - this.dragOffsetY) / var18);
         }

         return true;
      } else {
         return super.method_25403(var1, var3, var5, var6, var8);
      }
   }

   public boolean method_25406(double var1, double var3, int var5) {
      if (var5 == 0 && this.dragTarget != P20n4kHudEditorScreen.DragTarget.NONE) {
         this.dragTarget = P20n4kHudEditorScreen.DragTarget.NONE;
         P20n4kConfig.save();
         return true;
      } else {
         return super.method_25406(var1, var3, var5);
      }
   }

   private void playClickSound() {
      if (this.field_22787 != null) {
         this.field_22787.method_1483().method_4873(class_1109.method_47978(class_3417.field_15015, 1.0F));
      }

   }

   private static boolean isInside(double var0, double var2, int var4, int var5, int var6, int var7) {
      return var0 >= (double)var4 && var0 < (double)(var4 + var6) && var2 >= (double)var5 && var2 < (double)(var5 + var7);
   }

   private static float clamp01(float var0) {
      return Math.max(0.0F, Math.min(1.0F, var0));
   }

   private static enum DragTarget {
      NONE,
      WATERMARK,
      ARRAY_LIST,
      SPOTIFY;

      // $FF: synthetic method
      private static DragTarget[] $values() {
         return new DragTarget[]{NONE, WATERMARK, ARRAY_LIST, SPOTIFY};
      }
   }
}
