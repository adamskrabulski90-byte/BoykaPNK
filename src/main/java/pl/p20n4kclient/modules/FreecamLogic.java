package pl.p20n4kclient.modules;

import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import pl.p20n4kclient.P20n4kClientState;

public final class FreecamLogic {
   private static boolean active;
   private static net.minecraft.util.math.Vec3d camPos;
   private static net.minecraft.util.math.Vec3d prevCamPos;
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
      net.minecraft.client.MinecraftClient var0 = net.minecraft.client.MinecraftClient.getInstance();
      if (var0 != null && var0.player != null && var0.world != null) {
         camPos = var0.gameRenderer != null && var0.gameRenderer.getCamera() != null ? var0.gameRenderer.getCamera().getPos() : var0.player.getEyePos();
         prevCamPos = camPos;
         camYaw = var0.player.getYaw();
         camPitch = var0.player.getPitch();
         prevCamYaw = camYaw;
         prevCamPitch = camPitch;
         savedChunkCulling = var0.chunkCullingEnabled;
         active = true;
         if (P20n4kClientState.FREECAM_DISABLE_CULLING.getValue()) {
            var0.chunkCullingEnabled = false;
            if (var0.worldRenderer != null) {
               var0.worldRenderer.scheduleTerrainUpdate();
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
         net.minecraft.client.MinecraftClient var0 = net.minecraft.client.MinecraftClient.getInstance();
         if (var0 != null) {
            var0.chunkCullingEnabled = savedChunkCulling;
            if (var0.worldRenderer != null) {
               var0.worldRenderer.scheduleTerrainUpdate();
            }
         }

      }
   }

   public static void onTick(net.minecraft.client.MinecraftClient var0) {
      if (!P20n4kClientState.FREECAM.isEnabled()) {
         if (active) {
            onDisable();
         }

      } else if (var0 != null && var0.player != null && var0.world != null) {
         if (!active) {
            onEnable();
         } else {
            boolean var1 = P20n4kClientState.FREECAM_DISABLE_CULLING.getValue();
            if (var1 && var0.chunkCullingEnabled) {
               var0.chunkCullingEnabled = false;
               if (var0.worldRenderer != null) {
                  var0.worldRenderer.scheduleTerrainUpdate();
               }
            } else if (!var1 && !var0.chunkCullingEnabled) {
               var0.chunkCullingEnabled = savedChunkCulling;
               if (var0.worldRenderer != null) {
                  var0.worldRenderer.scheduleTerrainUpdate();
               }
            }

            prevCamPos = camPos;
            prevCamYaw = camYaw;
            prevCamPitch = camPitch;
            if (var0.currentScreen == null) {
               float var2 = 0.0F;
               float var3 = 0.0F;
               float var4 = 0.0F;
               if (var0.options.forwardKey.isPressed()) {
                  ++var2;
               }

               if (var0.options.backKey.isPressed()) {
                  --var2;
               }

               if (var0.options.rightKey.isPressed()) {
                  ++var3;
               }

               if (var0.options.leftKey.isPressed()) {
                  --var3;
               }

               if (var0.options.jumpKey.isPressed()) {
                  ++var4;
               }

               if (var0.options.sneakKey.isPressed()) {
                  --var4;
               }

               double var5 = 0.45 * (double)P20n4kClientState.FREECAM_SPEED.getValue();
               if (var0.options.sprintKey.isPressed()) {
                  var5 *= (double)P20n4kClientState.FREECAM_SPRINT_MULT.getValue();
               }

               net.minecraft.util.math.Vec3d var7 = net.minecraft.util.math.Vec3d.ZERO;
               if (var2 != 0.0F || var3 != 0.0F) {
                  float var8 = camYaw * ((float)Math.PI / 180F);
                  double var9 = (double)net.minecraft.util.math.MathHelper.sin(var8);
                  double var11 = (double)net.minecraft.util.math.MathHelper.cos(var8);
                  double var13 = -var9 * (double)var2 - var11 * (double)var3;
                  double var15 = var11 * (double)var2 - var9 * (double)var3;
                  net.minecraft.util.math.Vec3d var17 = (new net.minecraft.util.math.Vec3d(var13, (double)0.0F, var15)).normalize().multiply(var5);
                  var7 = var7.add(var17);
               }

               if (var4 != 0.0F) {
                  var7 = var7.add((double)0.0F, (double)var4 * var5, (double)0.0F);
               }

               camPos = camPos.add(var7);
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
      camPitch = net.minecraft.util.math.MathHelper.clamp(camPitch + (float)(var2 * 0.15), -90.0F, 90.0F);
   }

   public static net.minecraft.util.math.Vec3d getLerpedPos(float var0) {
      return prevCamPos.lerp(camPos, (double)var0);
   }

   public static float getLerpedYaw(float var0) {
      return net.minecraft.util.math.MathHelper.lerpAngleDegrees(var0, prevCamYaw, camYaw);
   }

   public static float getLerpedPitch(float var0) {
      return net.minecraft.util.math.MathHelper.lerp(var0, prevCamPitch, camPitch);
   }

   static {
      camPos = net.minecraft.util.math.Vec3d.ZERO;
      prevCamPos = net.minecraft.util.math.Vec3d.ZERO;
      savedChunkCulling = true;
   }
}
