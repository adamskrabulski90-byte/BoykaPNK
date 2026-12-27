package pl.p20n4kclient.ui;

import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public final class ProjectionHelper {
   private static final Matrix4f MODEL_VIEW = new Matrix4f();
   private static final Matrix4f PROJECTION = new Matrix4f();
   private static net.minecraft.util.math.Vec3d cameraPos;
   private static boolean valid;

   private ProjectionHelper() {
   }

   public static void capture(Matrix4f var0, Matrix4f var1, net.minecraft.util.math.Vec3d var2) {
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

   public static net.minecraft.util.math.Vec3d getCameraPos() {
      return cameraPos;
   }

   public static Matrix4f getModelView() {
      return MODEL_VIEW;
   }

   public static ProjectedPoint project(net.minecraft.util.math.Vec3d var0, net.minecraft.client.MinecraftClient var1) {
      if (valid && var1 != null) {
         int var2 = var1.getWindow().getScaledWidth();
         int var3 = var1.getWindow().getScaledHeight();
         float var4 = (float)(var0.x - cameraPos.x);
         float var5 = (float)(var0.y - cameraPos.y);
         float var6 = (float)(var0.z - cameraPos.z);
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
      cameraPos = net.minecraft.util.math.Vec3d.ZERO;
   }

   public static record ProjectedPoint(float x, float y, boolean inFront) {
   }
}
