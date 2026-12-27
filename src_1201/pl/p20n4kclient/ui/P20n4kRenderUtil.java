package pl.p20n4kclient.ui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_5250;
import net.minecraft.class_757;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import pl.p20n4kclient.P20n4kClientState;

public final class P20n4kRenderUtil {
   private static final int CORNER_SEGMENTS = 10;
   private static final int PERIMETER_POINTS = 44;
   private static final int CIRCLE_SEGMENTS = 28;
   private static final class_2960 UNIFORM_FONT = new class_2960("minecraft", "uniform");
   public static final class_2960 PODZIEMIA_BG_TEX = new class_2960("p20n4kclient", "textures/gui/podziemia_bg.png");
   public static final class_2960 AVATAR_TEX = new class_2960("p20n4kclient", "textures/gui/avatar_meme.png");

   private P20n4kRenderUtil() {
   }

   public static void drawGuiImage(class_332 var0, class_2960 var1, int var2, int var3, int var4, int var5) {
      var0.method_25290(var1, var2, var3, 0.0F, 0.0F, var4, var5, var4, var5);
   }

   public static void fillRoundedRect(class_332 var0, float var1, float var2, float var3, float var4, float var5, int var6) {
      if (!(var3 <= 0.0F) && !(var4 <= 0.0F) && (var6 >>> 24 & 255) != 0) {
         float var7 = clampRadius(var3, var4, var5);
         float[] var8 = new float[44];
         float[] var9 = new float[44];
         computeRoundedPerimeter(var1, var2, var3, var4, var7, var8, var9);
         float var10 = var1 + var3 * 0.5F;
         float var11 = var2 + var4 * 0.5F;
         Matrix4f var12 = var0.method_51448().method_23760().method_23761();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableCull();
         RenderSystem.setShader(class_757::method_34540);
         class_287 var13 = class_289.method_1348().method_1349();
         var13.method_1328(class_5596.field_27379, class_290.field_1576);

         for(int var14 = 0; var14 < 44; ++var14) {
            int var15 = (var14 + 1) % 44;
            vertexColor(var13, var12, var10, var11, var6);
            vertexColor(var13, var12, var8[var14], var9[var14], var6);
            vertexColor(var13, var12, var8[var15], var9[var15], var6);
         }

         class_286.method_43433(var13.method_1326());
         RenderSystem.enableCull();
         RenderSystem.disableBlend();
      }
   }

   public static void fillRoundedRectGradientH(class_332 var0, float var1, float var2, float var3, float var4, float var5, int var6, int var7) {
      if (!(var3 <= 0.0F) && !(var4 <= 0.0F)) {
         float var8 = clampRadius(var3, var4, var5);
         float[] var9 = new float[44];
         float[] var10 = new float[44];
         computeRoundedPerimeter(var1, var2, var3, var4, var8, var9, var10);
         float var11 = var1 + var3 * 0.5F;
         float var12 = var2 + var4 * 0.5F;
         int var13 = lerpColor(var6, var7, 0.5F);
         Matrix4f var14 = var0.method_51448().method_23760().method_23761();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableCull();
         RenderSystem.setShader(class_757::method_34540);
         class_287 var15 = class_289.method_1348().method_1349();
         var15.method_1328(class_5596.field_27379, class_290.field_1576);

         for(int var16 = 0; var16 < 44; ++var16) {
            int var17 = (var16 + 1) % 44;
            int var18 = lerpColor(var6, var7, (var9[var16] - var1) / var3);
            int var19 = lerpColor(var6, var7, (var9[var17] - var1) / var3);
            vertexColor(var15, var14, var11, var12, var13);
            vertexColor(var15, var14, var9[var16], var10[var16], var18);
            vertexColor(var15, var14, var9[var17], var10[var17], var19);
         }

         class_286.method_43433(var15.method_1326());
         RenderSystem.enableCull();
         RenderSystem.disableBlend();
      }
   }

   public static void drawRoundedBorder(class_332 var0, float var1, float var2, float var3, float var4, float var5, float var6, int var7) {
      if (!(var3 <= 0.0F) && !(var4 <= 0.0F) && !(var6 <= 0.0F) && (var7 >>> 24 & 255) != 0) {
         float var8 = clampRadius(var3, var4, var5);
         float var9 = Math.max(0.0F, var3 - var6 * 2.0F);
         float var10 = Math.max(0.0F, var4 - var6 * 2.0F);
         float var11 = clampRadius(var9, var10, Math.max(0.0F, var8 - var6));
         float[] var12 = new float[44];
         float[] var13 = new float[44];
         float[] var14 = new float[44];
         float[] var15 = new float[44];
         computeRoundedPerimeter(var1, var2, var3, var4, var8, var12, var13);
         computeRoundedPerimeter(var1 + var6, var2 + var6, var9, var10, var11, var14, var15);
         Matrix4f var16 = var0.method_51448().method_23760().method_23761();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableCull();
         RenderSystem.setShader(class_757::method_34540);
         class_287 var17 = class_289.method_1348().method_1349();
         var17.method_1328(class_5596.field_27379, class_290.field_1576);

         for(int var18 = 0; var18 < 44; ++var18) {
            int var19 = (var18 + 1) % 44;
            vertexColor(var17, var16, var12[var18], var13[var18], var7);
            vertexColor(var17, var16, var14[var18], var15[var18], var7);
            vertexColor(var17, var16, var12[var19], var13[var19], var7);
            vertexColor(var17, var16, var12[var19], var13[var19], var7);
            vertexColor(var17, var16, var14[var18], var15[var18], var7);
            vertexColor(var17, var16, var14[var19], var15[var19], var7);
         }

         class_286.method_43433(var17.method_1326());
         RenderSystem.enableCull();
         RenderSystem.disableBlend();
      }
   }

   public static void fillCircle(class_332 var0, float var1, float var2, float var3, int var4) {
      if (!(var3 <= 0.0F) && (var4 >>> 24 & 255) != 0) {
         Matrix4f var5 = var0.method_51448().method_23760().method_23761();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableCull();
         RenderSystem.setShader(class_757::method_34540);
         class_287 var6 = class_289.method_1348().method_1349();
         var6.method_1328(class_5596.field_27379, class_290.field_1576);

         for(int var7 = 0; var7 < 28; ++var7) {
            double var8 = (Math.PI * 2D) * (double)var7 / (double)28.0F;
            double var10 = (Math.PI * 2D) * (double)(var7 + 1) / (double)28.0F;
            float var12 = var1 + (float)Math.cos(var8) * var3;
            float var13 = var2 + (float)Math.sin(var8) * var3;
            float var14 = var1 + (float)Math.cos(var10) * var3;
            float var15 = var2 + (float)Math.sin(var10) * var3;
            vertexColor(var6, var5, var1, var2, var4);
            vertexColor(var6, var5, var12, var13, var4);
            vertexColor(var6, var5, var14, var15, var4);
         }

         class_286.method_43433(var6.method_1326());
         RenderSystem.enableCull();
         RenderSystem.disableBlend();
      }
   }

   public static void drawLine(class_332 var0, float var1, float var2, float var3, float var4, float var5, int var6, int var7) {
      float var8 = var3 - var1;
      float var9 = var4 - var2;
      float var10 = (float)Math.hypot((double)var8, (double)var9);
      if (!(var10 < 0.5F)) {
         float var11 = var5 * 0.5F;
         float var12 = -var9 / var10 * var11;
         float var13 = var8 / var10 * var11;
         Matrix4f var14 = var0.method_51448().method_23760().method_23761();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableCull();
         RenderSystem.setShader(class_757::method_34540);
         class_287 var15 = class_289.method_1348().method_1349();
         var15.method_1328(class_5596.field_27379, class_290.field_1576);
         vertexColor(var15, var14, var1 + var12, var2 + var13, var6);
         vertexColor(var15, var14, var1 - var12, var2 - var13, var6);
         vertexColor(var15, var14, var3 + var12, var4 + var13, var7);
         vertexColor(var15, var14, var3 + var12, var4 + var13, var7);
         vertexColor(var15, var14, var1 - var12, var2 - var13, var6);
         vertexColor(var15, var14, var3 - var12, var4 - var13, var7);
         class_286.method_43433(var15.method_1326());
         RenderSystem.enableCull();
         RenderSystem.disableBlend();
      }
   }

   public static void drawDashedLine(class_332 var0, float var1, float var2, float var3, float var4, float var5, int var6, int var7) {
      float var8 = var3 - var1;
      float var9 = var4 - var2;
      float var10 = (float)Math.hypot((double)var8, (double)var9);
      if (!(var10 < 1.0F)) {
         float var11 = 8.0F;
         float var12 = 13.0F;
         float var13 = var8 / var10;
         float var14 = var9 / var10;

         for(float var15 = 0.0F; var15 < var10; var15 += var12) {
            float var16 = Math.min(var10, var15 + var11);
            float var17 = var1 + var13 * var15;
            float var18 = var2 + var14 * var15;
            float var19 = var1 + var13 * var16;
            float var20 = var2 + var14 * var16;
            int var21 = lerpColor(var6, var7, var15 / var10);
            int var22 = lerpColor(var6, var7, var16 / var10);
            drawLine(var0, var17, var18, var19, var20, var5, var21, var22);
         }

      }
   }

   public static class_2561 styledText(String var0) {
      FontStyle var1 = P20n4kClientState.fontStyle;
      return var1 == FontStyle.MODERN ? class_2561.method_43470(var0).method_10862(class_2583.field_24360.method_27704(UNIFORM_FONT)) : class_2561.method_43470(var0);
   }

   public static int getTextWidth(class_327 var0, String var1, float var2) {
      return Math.round((float)var0.method_27525(styledText(var1)) * var2);
   }

   public static float drawText(class_332 var0, class_327 var1, String var2, float var3, float var4, float var5, int var6, boolean var7) {
      FontStyle var8 = P20n4kClientState.fontStyle;
      boolean var9 = var7 || var8 == FontStyle.CLASSIC;
      class_2561 var10 = styledText(var2);
      var0.method_51448().method_22903();
      var0.method_51448().method_46416(var3, var4, 0.0F);
      var0.method_51448().method_22905(var5, var5, 1.0F);
      var0.method_51439(var1, var10, 0, 0, var6, var9);
      var0.method_51448().method_22909();
      return var3 + (float)var1.method_27525(var10) * var5;
   }

   public static float drawCenteredText(class_332 var0, class_327 var1, String var2, float var3, float var4, float var5, int var6, boolean var7) {
      class_2561 var8 = styledText(var2);
      float var9 = (float)var1.method_27525(var8) * var5;
      return drawText(var0, var1, var2, var3 - var9 * 0.5F, var4, var5, var6, var7);
   }

   public static float drawGradientText(class_332 var0, class_327 var1, String var2, float var3, float var4, float var5, HudTheme var6, boolean var7) {
      FontStyle var8 = P20n4kClientState.fontStyle;
      boolean var9 = var7 || var8 == FontStyle.CLASSIC;
      int var10 = var2.length();
      var0.method_51448().method_22903();
      var0.method_51448().method_46416(var3, var4, 0.0F);
      var0.method_51448().method_22905(var5, var5, 1.0F);
      float var11 = 0.0F;

      for(int var12 = 0; var12 < var10; ++var12) {
         String var13 = String.valueOf(var2.charAt(var12));
         class_5250 var14 = var8 == FontStyle.MODERN ? class_2561.method_43470(var13).method_10862(class_2583.field_24360.method_27704(UNIFORM_FONT)) : class_2561.method_43470(var13);
         float var15 = var10 > 1 ? (float)var12 / (float)(var10 - 1) : 0.0F;
         var0.method_51439(var1, var14, Math.round(var11), 0, var6.interpolate(var15), var9);
         var11 += (float)var1.method_27525(var14);
      }

      var0.method_51448().method_22909();
      return var3 + var11 * var5;
   }

   public static int withAlpha(int var0, int var1) {
      return var1 << 24 | var0 & 16777215;
   }

   public static int lerpColor(int var0, int var1, float var2) {
      float var3 = Math.max(0.0F, Math.min(1.0F, var2));
      int var4 = var0 >>> 24 & 255;
      int var5 = var0 >>> 16 & 255;
      int var6 = var0 >>> 8 & 255;
      int var7 = var0 & 255;
      int var8 = var1 >>> 24 & 255;
      int var9 = var1 >>> 16 & 255;
      int var10 = var1 >>> 8 & 255;
      int var11 = var1 & 255;
      int var12 = Math.round((float)var4 + (float)(var8 - var4) * var3);
      int var13 = Math.round((float)var5 + (float)(var9 - var5) * var3);
      int var14 = Math.round((float)var6 + (float)(var10 - var6) * var3);
      int var15 = Math.round((float)var7 + (float)(var11 - var7) * var3);
      return var12 << 24 | var13 << 16 | var14 << 8 | var15;
   }

   private static float clampRadius(float var0, float var1, float var2) {
      return Math.max(0.0F, Math.min(var2, Math.min(var0, var1) * 0.5F));
   }

   private static void computeRoundedPerimeter(float var0, float var1, float var2, float var3, float var4, float[] var5, float[] var6) {
      float[][] var7 = new float[][]{{var0 + var2 - var4, var1 + var4}, {var0 + var2 - var4, var1 + var3 - var4}, {var0 + var4, var1 + var3 - var4}, {var0 + var4, var1 + var4}};
      double[] var8 = new double[]{(-Math.PI / 2D), (double)0.0F, (Math.PI / 2D), Math.PI};
      int var9 = 0;

      for(int var10 = 0; var10 < 4; ++var10) {
         for(int var11 = 0; var11 <= 10; ++var11) {
            double var12 = var8[var10] + (Math.PI / 2D) * (double)var11 / (double)10.0F;
            var5[var9] = var7[var10][0] + (float)Math.cos(var12) * var4;
            var6[var9] = var7[var10][1] + (float)Math.sin(var12) * var4;
            ++var9;
         }
      }

   }

   private static void vertexColor(class_287 var0, Matrix4f var1, float var2, float var3, int var4) {
      float var5 = (float)(var4 >>> 24 & 255) / 255.0F;
      float var6 = (float)(var4 >>> 16 & 255) / 255.0F;
      float var7 = (float)(var4 >>> 8 & 255) / 255.0F;
      float var8 = (float)(var4 & 255) / 255.0F;
      var0.method_22918(var1, var2, var3, 0.0F).method_22915(var6, var7, var8, var5).method_1344();
   }
}
