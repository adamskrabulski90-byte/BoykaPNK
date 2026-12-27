package pl.p20n4kclient.modules;

import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_742;
import pl.p20n4kclient.P20n4kClientState;
import pl.p20n4kclient.ui.P20n4kRenderUtil;
import pl.p20n4kclient.ui.ProjectionHelper;

public final class TracersRenderer {
   private TracersRenderer() {
   }

   public static void render(class_332 var0, class_310 var1, float var2) {
      if (P20n4kClientState.TRACERS.isEnabled() && ProjectionHelper.isValid()) {
         if (var1 != null && var1.field_1687 != null && var1.field_1724 != null) {
            int var3 = var1.method_22683().method_4486();
            int var4 = var1.method_22683().method_4502();
            float var5 = (float)var3 * 0.5F;
            float var10000;
            switch (((TracerOrigin)P20n4kClientState.TRACERS_ORIGIN.getValue()).ordinal()) {
               case 0 -> var10000 = (float)var4 * 0.5F;
               case 1 -> var10000 = (float)var4 - 2.0F;
               case 2 -> var10000 = 2.0F;
               default -> throw new IncompatibleClassChangeError();
            }

            float var6 = var10000;
            double var7 = (double)P20n4kClientState.TRACERS_DISTANCE.getValue();
            double var9 = var7 * var7;
            float var11 = P20n4kClientState.TRACERS_THICKNESS.getValue();
            int var12 = Math.max(20, Math.min(255, Math.round(P20n4kClientState.TRACERS_OPACITY.getValue() * 255.0F)));
            boolean var13 = P20n4kClientState.TRACERS_DISTANCE_COLOR.getValue();
            boolean var14 = P20n4kClientState.TRACERS_INVISIBLES.getValue();
            TracerStyle var15 = P20n4kClientState.TRACERS_STYLE.getValue();
            TracerTarget var16 = P20n4kClientState.TRACERS_TARGET.getValue();
            class_243 var17 = ProjectionHelper.getCameraPos();

            for(class_742 var19 : var1.field_1687.method_18456()) {
               if (var19 != var1.field_1724 && !var19.method_31481() && (var14 || !var19.method_5767())) {
                  class_243 var20 = var19.method_30950(var2);
                  double var21 = var20.method_1025(var17);
                  if (!(var21 > var9)) {
                     double var28;
                     switch (var16.ordinal()) {
                        case 0 -> var28 = 0.1;
                        case 1 -> var28 = (double)var19.method_17682() * (double)0.5F;
                        case 2 -> var28 = (double)var19.method_17682() - 0.15;
                        default -> throw new IncompatibleClassChangeError();
                     }

                     double var23 = var28;
                     ProjectionHelper.ProjectedPoint var25 = ProjectionHelper.project(var20.method_1031((double)0.0F, var23, (double)0.0F), var1);
                     if (var25 != null) {
                        int var26 = getTracerColor(Math.sqrt(var21), var7, var13, var12);
                        int var27 = var15 == TracersRenderer.TracerStyle.GRADIENT ? P20n4kRenderUtil.withAlpha(P20n4kClientState.hudTheme.getSecondaryColor(), var12) : var26;
                        if (FriendManager.isFriendHighlighted(var19)) {
                           var26 = P20n4kRenderUtil.withAlpha(-12976248, var12);
                           var27 = var26;
                        }

                        if (var15 == TracersRenderer.TracerStyle.DASHED) {
                           P20n4kRenderUtil.drawDashedLine(var0, var5, var6, var25.x(), var25.y(), var11, var27, var26);
                        } else {
                           P20n4kRenderUtil.drawLine(var0, var5, var6, var25.x(), var25.y(), var11, var27, var26);
                        }
                     }
                  }
               }
            }

         }
      }
   }

   private static int getTracerColor(double var0, double var2, boolean var4, int var5) {
      if (!var4) {
         return P20n4kRenderUtil.withAlpha(P20n4kClientState.hudTheme.getPrimaryColor(), var5);
      } else {
         float var6 = (float)Math.max((double)0.0F, Math.min((double)1.0F, var0 / Math.max((double)1.0F, Math.min((double)64.0F, var2))));
         int var7 = -50354;
         short var8 = -18629;
         int var9 = -14098294;
         int var10 = var6 < 0.5F ? P20n4kRenderUtil.lerpColor(var7, var8, var6 * 2.0F) : P20n4kRenderUtil.lerpColor(var8, var9, (var6 - 0.5F) * 2.0F);
         return P20n4kRenderUtil.withAlpha(var10, var5);
      }
   }

   public static enum TracerOrigin {
      CENTER("Środek"),
      BOTTOM("Dół"),
      TOP("Góra");

      private final String label;

      private TracerOrigin(String var3) {
         this.label = var3;
      }

      public String getLabel() {
         return this.label;
      }

      // $FF: synthetic method
      private static TracerOrigin[] $values() {
         return new TracerOrigin[]{CENTER, BOTTOM, TOP};
      }
   }

   public static enum TracerStyle {
      SOLID("Prosta"),
      GRADIENT("Gradient"),
      DASHED("Przerywana");

      private final String label;

      private TracerStyle(String var3) {
         this.label = var3;
      }

      public String getLabel() {
         return this.label;
      }

      // $FF: synthetic method
      private static TracerStyle[] $values() {
         return new TracerStyle[]{SOLID, GRADIENT, DASHED};
      }
   }

   public static enum TracerTarget {
      FEET("Stopy"),
      BODY("Tułów"),
      HEAD("Głowa");

      private final String label;

      private TracerTarget(String var3) {
         this.label = var3;
      }

      public String getLabel() {
         return this.label;
      }

      // $FF: synthetic method
      private static TracerTarget[] $values() {
         return new TracerTarget[]{FEET, BODY, HEAD};
      }
   }
}
