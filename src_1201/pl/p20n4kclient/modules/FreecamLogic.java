package pl.p20n4kclient.modules;

import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import pl.p20n4kclient.P20n4kClientState;

public final class FreecamLogic {
   private static boolean active;
   private static class_243 camPos;
   private static class_243 prevCamPos;
   private static float camYaw;
   private static float camPitch;
   private static float prevCamYaw;
   private static float prevCamPitch;
   private static boolean savedChunkCulling;

   private FreecamLogic() {
   }

   public static boolean isActive() {
      return active && P20n4kClientState.FREECAM.isEnabled();
   }

   public static boolean shouldRenderSelf() {
      return P20n4kClientState.FREECAM_RENDER_SELF.getValue();
   }

   public static void onEnable() {
      class_310 var0 = class_310.method_1551();
      if (var0 != null && var0.field_1724 != null && var0.field_1687 != null) {
         camPos = var0.field_1773 != null && var0.field_1773.method_19418() != null ? var0.field_1773.method_19418().method_19326() : var0.field_1724.method_33571();
         prevCamPos = camPos;
         camYaw = var0.field_1724.method_36454();
         camPitch = var0.field_1724.method_36455();
         prevCamYaw = camYaw;
         prevCamPitch = camPitch;
         savedChunkCulling = var0.field_1730;
         active = true;
         if (P20n4kClientState.FREECAM_DISABLE_CULLING.getValue()) {
            var0.field_1730 = false;
            if (var0.field_1769 != null) {
               var0.field_1769.method_3292();
            }
         }

      } else {
         P20n4kClientState.FREECAM.setEnabled(false);
         active = false;
      }
   }

   public static void onDisable() {
      if (active) {
         active = false;
         class_310 var0 = class_310.method_1551();
         if (var0 != null) {
            var0.field_1730 = savedChunkCulling;
            if (var0.field_1769 != null) {
               var0.field_1769.method_3292();
            }
         }

      }
   }

   public static void onTick(class_310 var0) {
      if (!P20n4kClientState.FREECAM.isEnabled()) {
         if (active) {
            onDisable();
         }

      } else if (var0 != null && var0.field_1724 != null && var0.field_1687 != null) {
         if (!active) {
            onEnable();
         } else {
            boolean var1 = P20n4kClientState.FREECAM_DISABLE_CULLING.getValue();
            if (var1 && var0.field_1730) {
               var0.field_1730 = false;
               if (var0.field_1769 != null) {
                  var0.field_1769.method_3292();
               }
            } else if (!var1 && !var0.field_1730) {
               var0.field_1730 = savedChunkCulling;
               if (var0.field_1769 != null) {
                  var0.field_1769.method_3292();
               }
            }

            prevCamPos = camPos;
            prevCamYaw = camYaw;
            prevCamPitch = camPitch;
            if (var0.field_1755 == null) {
               float var2 = 0.0F;
               float var3 = 0.0F;
               float var4 = 0.0F;
               if (var0.field_1690.field_1894.method_1434()) {
                  ++var2;
               }

               if (var0.field_1690.field_1881.method_1434()) {
                  --var2;
               }

               if (var0.field_1690.field_1849.method_1434()) {
                  ++var3;
               }

               if (var0.field_1690.field_1913.method_1434()) {
                  --var3;
               }

               if (var0.field_1690.field_1903.method_1434()) {
                  ++var4;
               }

               if (var0.field_1690.field_1832.method_1434()) {
                  --var4;
               }

               double var5 = 0.45 * (double)P20n4kClientState.FREECAM_SPEED.getValue();
               if (var0.field_1690.field_1867.method_1434()) {
                  var5 *= (double)P20n4kClientState.FREECAM_SPRINT_MULT.getValue();
               }

               class_243 var7 = class_243.field_1353;
               if (var2 != 0.0F || var3 != 0.0F) {
                  float var8 = camYaw * ((float)Math.PI / 180F);
                  double var9 = (double)class_3532.method_15374(var8);
                  double var11 = (double)class_3532.method_15362(var8);
                  double var13 = -var9 * (double)var2 - var11 * (double)var3;
                  double var15 = var11 * (double)var2 - var9 * (double)var3;
                  class_243 var17 = (new class_243(var13, (double)0.0F, var15)).method_1029().method_1021(var5);
                  var7 = var7.method_1019(var17);
               }

               if (var4 != 0.0F) {
                  var7 = var7.method_1031((double)0.0F, (double)var4 * var5, (double)0.0F);
               }

               camPos = camPos.method_1019(var7);
            }
         }
      } else {
         P20n4kClientState.FREECAM.setEnabled(false);
         onDisable();
      }
   }

   public static void handleMouseLook(double var0, double var2) {
      prevCamYaw = camYaw;
      prevCamPitch = camPitch;
      camYaw += (float)(var0 * 0.15);
      camPitch = class_3532.method_15363(camPitch + (float)(var2 * 0.15), -90.0F, 90.0F);
   }

   public static class_243 getLerpedPos(float var0) {
      return prevCamPos.method_35590(camPos, (double)var0);
   }

   public static float getLerpedYaw(float var0) {
      return class_3532.method_17821(var0, prevCamYaw, camYaw);
   }

   public static float getLerpedPitch(float var0) {
      return class_3532.method_16439(var0, prevCamPitch, camPitch);
   }

   static {
      camPos = class_243.field_1353;
      prevCamPos = class_243.field_1353;
      savedChunkCulling = true;
   }
}
