package pl.p20n4kclient.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ServerInfo;
import pl.p20n4kclient.P20n4kClientState;
import pl.p20n4kclient.ui.HudTheme;
import pl.p20n4kclient.ui.P20n4kRenderUtil;

public final class ServerJoinLogic {
   private static final String VOICE_PATH = "/assets/p20n4kclient/sounds/server_join_pl.wav";
   private static final long DURATION_MS = 4200L;
   private static long animStartMs = 0L;
   private static String currentIp = "Singleplayer";
   private static long lastJoinTriggerMs = 0L;

   private ServerJoinLogic() {
   }

   public static synchronized void reset() {
      animStartMs = 0L;
      lastJoinTriggerMs = 0L;
   }

   public static synchronized void triggerTest() {
      net.minecraft.client.MinecraftClient var0 = net.minecraft.client.MinecraftClient.getInstance();
      currentIp = resolveServerIp(var0);
      animStartMs = System.currentTimeMillis();
      if (P20n4kClientState.SERVER_JOIN_VOICE.getValue()) {
         P20n4kAudioUtil.playResourceAsync("/assets/p20n4kclient/sounds/server_join_pl.wav", 0.92F);
      }

   }

   public static synchronized void onGameJoin(net.minecraft.client.MinecraftClient var0) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.SERVER_JOIN_ALERT.isEnabled()) {
         if (var0 != null) {
            long var1 = System.currentTimeMillis();
            if (var1 - lastJoinTriggerMs >= 3000L) {
               lastJoinTriggerMs = var1;
               currentIp = resolveServerIp(var0);
               animStartMs = var1;
               if (P20n4kClientState.SERVER_JOIN_VOICE.getValue()) {
                  P20n4kAudioUtil.playResourceAsync("/assets/p20n4kclient/sounds/server_join_pl.wav", 0.92F);
               }

            }
         }
      }
   }

   private static String resolveServerIp(net.minecraft.client.MinecraftClient var0) {
      if (var0 != null) {
         net.minecraft.client.network.ServerInfo var1 = var0.getCurrentServerEntry();
         if (var1 != null && var1.address != null && !var1.address.isBlank()) {
            return var1.address.trim();
         }
      }

      return "Singleplayer (Lokalny)";
   }

   public static void renderOverlay(net.minecraft.client.gui.DrawContext var0, net.minecraft.client.MinecraftClient var1) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.SERVER_JOIN_ALERT.isEnabled() && P20n4kClientState.SERVER_JOIN_ANIM.getValue()) {
         if (var1 != null && var1.getWindow() != null) {
            long var2 = System.currentTimeMillis();
            long var4 = var2 - animStartMs;
            if (animStartMs > 0L && var4 >= 0L && var4 <= 4200L) {
               float var6 = (float)var4 / 4200.0F;
               float var7 = var6 < 0.14F ? easeOutCubic(var6 / 0.14F) : (var6 > 0.84F ? Math.max(0.0F, (1.0F - var6) / 0.16F) : 1.0F);
               int var8 = Math.round(255.0F * var7);
               int var9 = var1.getWindow().getScaledWidth();
               HudTheme var10 = P20n4kClientState.hudTheme;
               net.minecraft.client.font.TextRenderer var11 = var1.textRenderer;
               String var12 = "IP: " + currentIp;
               int var13 = Math.max(P20n4kRenderUtil.getTextWidth(var11, "WBIŁEŚ NA SERWER", 0.98F), P20n4kRenderUtil.getTextWidth(var11, var12, 0.88F));
               float var14 = Math.max(196.0F, (float)var13 + 40.0F);
               float var15 = 44.0F;
               float var16 = ((float)var9 - var14) * 0.5F;
               float var17 = -var15 + (var15 + 16.0F) * var7;
               var0.getMatrices().push();
               var0.getMatrices().translate(0.0F, 0.0F, 350.0F);
               P20n4kRenderUtil.fillRoundedRect(var0, var16, var17, var14, var15, 8.0F, P20n4kRenderUtil.withAlpha(-16118506, Math.round(232.0F * var7)));
               P20n4kRenderUtil.drawRoundedBorder(var0, var16, var17, var14, var15, 8.0F, 1.2F, P20n4kRenderUtil.withAlpha(var10.getSecondaryColor(), var8));
               P20n4kRenderUtil.fillRoundedRectGradientH(var0, var16 + 8.0F, var17 + 2.0F, var14 - 16.0F, 2.2F, 1.1F, P20n4kRenderUtil.withAlpha(var10.getPrimaryColor(), var8), P20n4kRenderUtil.withAlpha(var10.getSecondaryColor(), var8));
               float var18 = 0.5F + 0.5F * (float)Math.sin((double)var4 / (double)120.0F);
               int var19 = P20n4kRenderUtil.withAlpha(P20n4kRenderUtil.lerpColor(-12976248, var10.getSecondaryColor(), var18), var8);
               P20n4kRenderUtil.fillCircle(var0, var16 + 14.0F, var17 + 15.0F, 3.5F, var19);
               P20n4kRenderUtil.drawCenteredText(var0, var11, "WBIŁEŚ NA SERWER", (float)var9 * 0.5F, var17 + 10.0F, 0.98F, P20n4kRenderUtil.withAlpha(-657155, var8), true);
               P20n4kRenderUtil.drawCenteredText(var0, var11, var12, (float)var9 * 0.5F, var17 + 23.0F, 0.88F, P20n4kRenderUtil.withAlpha(var10.getSecondaryColor(), var8), true);
               float var20 = var14 - 20.0F;
               P20n4kRenderUtil.fillRoundedRect(var0, var16 + 10.0F, var17 + var15 - 6.0F, var20, 2.5F, 1.25F, P20n4kRenderUtil.withAlpha(-15064524, var8));
               P20n4kRenderUtil.fillRoundedRectGradientH(var0, var16 + 10.0F, var17 + var15 - 6.0F, Math.max(4.0F, var20 * (1.0F - var6)), 2.5F, 1.25F, P20n4kRenderUtil.withAlpha(var10.getPrimaryColor(), var8), P20n4kRenderUtil.withAlpha(var10.getSecondaryColor(), var8));
               var0.getMatrices().pop();
            }
         }
      }
   }

   private static float easeOutCubic(float var0) {
      float var1 = 1.0F - Math.max(0.0F, Math.min(1.0F, var0));
      return 1.0F - var1 * var1 * var1;
   }
}
