package pl.p20n4kclient.ui;

import net.minecraft.class_243;
import net.minecraft.class_310;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public final class ProjectionHelper {
   private static final Matrix4f MODEL_VIEW = new Matrix4f();
   private static final Matrix4f PROJECTION = new Matrix4f();
   private static class_243 cameraPos;
   private static boolean valid;

   private ProjectionHelper() {
   }

   public static void capture(Matrix4f var0, Matrix4f var1, class_243 var2) {
      MODEL_VIEW.set(var0);
      PROJECTION.set(var1);
      cameraPos = var2;
      valid = true;
   }

   public static void invalidate() {
      valid = false;
   }

   public static boolean isValid() {
      return valid;
   }

   public static class_243 getCameraPos() {
      return cameraPos;
   }

   public static Matrix4f getModelView() {
      return MODEL_VIEW;
   }

   public static ProjectedPoint project(class_243 var0, class_310 var1) {
      if (valid && var1 != null) {
         int var2 = var1.method_22683().method_4486();
         int var3 = var1.method_22683().method_4502();
         float var4 = (float)(var0.field_1352 - cameraPos.field_1352);
         float var5 = (float)(var0.field_1351 - cameraPos.field_1351);
         float var6 = (float)(var0.field_1350 - cameraPos.field_1350);
         Vector4f var7 = new Vector4f(var4, var5, var6, 1.0F);
         var7.mul(MODEL_VIEW);
         var7.mul(PROJECTION);
         boolean var8 = var7.w > 0.001F;
         float var9 = Math.max(1.0E-4F, Math.abs(var7.w));
         float var10 = var7.x / var9;
         float var11 = var7.y / var9;
         if (!var8) {
            float var12 = Math.max(Math.abs(var10), Math.abs(var11));
            if (var12 < 1.0E-4F) {
               var10 = 0.0F;
               var11 = -1.0F;
            } else if (var12 < 1.0F) {
               var10 /= var12;
               var11 /= var12;
            }
         }

         float var14 = (var10 + 1.0F) * 0.5F * (float)var2;
         float var13 = (1.0F - var11) * 0.5F * (float)var3;
         return new ProjectedPoint(var14, var13, var8);
      } else {
         return null;
      }
   }

   static {
      cameraPos = class_243.field_1353;
   }

   public static record ProjectedPoint(float x, float y, boolean inFront) {
   }
}
