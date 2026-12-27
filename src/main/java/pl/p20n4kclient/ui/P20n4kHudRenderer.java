package pl.p20n4kclient.ui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.util.math.BlockPos;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import pl.p20n4kclient.ClientModule;
import pl.p20n4kclient.P20n4kClientState;
import pl.p20n4kclient.modules.SpotifyLogic;

public final class P20n4kHudRenderer {
   private static final int BG_COLOR = -335017973;
   private static final int BG_DIM_COLOR = -938997749;
   private static final int BORDER_SUBTLE = -14144972;
   private static final int TEXT_WHITE = -657670;
   private static final int TEXT_MUTED = -4670264;
   private static final int TEXT_DIM = -9275772;
   private static final int TIKTOK_COLOR = -14289682;
   private static final int YOUTUBE_COLOR = -46244;
   private static final int SPOTIFY_GREEN = -14829228;

   private P20n4kHudRenderer() {
   }

   public static void render(net.minecraft.client.gui.DrawContext var0, float var1) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.hudEnabled) {
         net.minecraft.client.MinecraftClient var2 = net.minecraft.client.MinecraftClient.getInstance();
         if (var2 != null && var2.player != null && !var2.options.hudHidden && !var2.getDebugHud().shouldShowDebugHud()) {
            if (!(var2.currentScreen instanceof P20n4kHudEditorScreen) && !(var2.currentScreen instanceof P20n4kClientScreen)) {
               if (P20n4kClientState.showWatermark) {
                  renderWatermark(var0, var2, false);
               }

               if (P20n4kClientState.showArrayList) {
                  renderArrayList(var0, var2, false);
               }

               if (P20n4kClientState.SPOTIFY_HUD.isEnabled()) {
                  renderSpotifyWidget(var0, var2, false);
               }

            }
         }
      }
   }

   public static HudBox getWatermarkBounds(net.minecraft.client.MinecraftClient var0) {
      net.minecraft.client.font.TextRenderer var1 = var0.textRenderer;
      int var2 = var0.getWindow().getScaledWidth();
      int var3 = var0.getWindow().getScaledHeight();
      float var4 = P20n4kClientState.HUD_SCALE.getValue();
      float var5 = 24.0F + (float)P20n4kRenderUtil.getTextWidth(var1, "PODZIEMIA", 1.04F) + (float)P20n4kRenderUtil.getTextWidth(var1, " // p20n4k", 0.88F) + (float)P20n4kRenderUtil.getTextWidth(var1, " 1.20.1", 0.78F) + 10.0F;
      float var6 = P20n4kClientState.showSocialsOnHud ? (float)(P20n4kRenderUtil.getTextWidth(var1, "TT @p20n4k", 0.82F) + P20n4kRenderUtil.getTextWidth(var1, "  |  ", 0.82F) + P20n4kRenderUtil.getTextWidth(var1, "YT @p20n4k", 0.82F)) : 0.0F;
      String var7 = getStatsText(var0);
      float var8 = var7 != null ? (float)P20n4kRenderUtil.getTextWidth(var1, var7, 0.82F) : 0.0F;
      int var9 = Math.round(Math.max(122.0F, Math.max(var5, Math.max(var6, var8))));
      int var10 = (P20n4kClientState.showSocialsOnHud ? 1 : 0) + (var7 != null ? 1 : 0);
      int var11 = var9 + 24;
      int var12 = 29 + (var10 > 0 ? 4 + var10 * 11 : 0);
      int var13 = Math.round((float)var11 * var4);
      int var14 = Math.round((float)var12 * var4);
      int var15 = Math.max(0, var2 - var13);
      int var16 = Math.max(0, var3 - var14);
      int var17 = Math.round(P20n4kClientState.watermarkX * (float)var15);
      int var18 = Math.round(P20n4kClientState.watermarkY * (float)var16);
      return new HudBox(var17, var18, var13, var14);
   }

   public static HudBox getArrayListBounds(net.minecraft.client.MinecraftClient var0, boolean var1) {
      net.minecraft.client.font.TextRenderer var2 = var0.textRenderer;
      int var3 = var0.getWindow().getScaledWidth();
      int var4 = var0.getWindow().getScaledHeight();
      float var5 = P20n4kClientState.HUD_SCALE.getValue();
      List<ClientModule> var6 = getVisibleModules(var1);
      int var7;
      int var8;
      if (var6.isEmpty()) {
         var7 = 104;
         var8 = 16;
      } else {
         int var9 = 0;

         for(ClientModule var11 : var6) {
            var9 = Math.max(var9, getHudEntryWidth(var2, var11) + 16);
         }

         byte var16 = 15;
         byte var18 = 2;
         var7 = var9;
         var8 = var6.size() * var16 + Math.max(0, var6.size() - 1) * var18;
      }

      int var15 = Math.round((float)var7 * var5);
      int var17 = Math.round((float)var8 * var5);
      int var19 = Math.max(0, var3 - var15);
      int var12 = Math.max(0, var4 - var17);
      int var13 = Math.round(P20n4kClientState.arrayListX * (float)var19);
      int var14 = Math.round(P20n4kClientState.arrayListY * (float)var12);
      return new HudBox(var13, var14, var15, var17);
   }

   public static HudBox getSpotifyBounds(net.minecraft.client.MinecraftClient var0) {
      int var1 = var0.getWindow().getScaledWidth();
      int var2 = var0.getWindow().getScaledHeight();
      float var3 = P20n4kClientState.HUD_SCALE.getValue();
      short var4 = 186;
      int var5 = P20n4kClientState.SPOTIFY_SHOW_PROGRESS.getValue() ? 44 : 34;
      int var6 = Math.round((float)var4 * var3);
      int var7 = Math.round((float)var5 * var3);
      int var8 = Math.max(0, var1 - var6);
      int var9 = Math.max(0, var2 - var7);
      int var10 = Math.round(P20n4kClientState.spotifyX * (float)var8);
      int var11 = Math.round(P20n4kClientState.spotifyY * (float)var9);
      return new HudBox(var10, var11, var6, var7);
   }

   public static void renderWatermark(net.minecraft.client.gui.DrawContext var0, net.minecraft.client.MinecraftClient var1, boolean var2) {
      net.minecraft.client.font.TextRenderer var3 = var1.textRenderer;
      HudTheme var4 = P20n4kClientState.hudTheme;
      float var5 = P20n4kClientState.HUD_SCALE.getValue();
      HudBox var6 = getWatermarkBounds(var1);
      float var7 = (float)var6.width / var5;
      float var8 = (float)var6.height / var5;
      var0.getMatrices().push();
      var0.getMatrices().translate((float)var6.x, (float)var6.y, 0.0F);
      var0.getMatrices().scale(var5, var5, 1.0F);
      P20n4kRenderUtil.fillRoundedRect(var0, 0.0F, 0.0F, var7, var8, 6.0F, -335017973);
      P20n4kRenderUtil.drawRoundedBorder(var0, 0.0F, 0.0F, var7, var8, 6.0F, 1.0F, var2 ? var4.getSecondaryColor() : P20n4kRenderUtil.withAlpha(var4.getPrimaryColor(), 88));
      P20n4kRenderUtil.drawGuiImage(var0, P20n4kRenderUtil.AVATAR_TEX, 8, 5, 20, 20);
      P20n4kRenderUtil.drawRoundedBorder(var0, 8.0F, 5.0F, 20.0F, 20.0F, 3.0F, 0.9F, var4.getSecondaryColor());
      float var9 = 33.0F;
      float var10 = 6.5F;
      float var11 = P20n4kRenderUtil.drawGradientText(var0, var3, "PODZIEMIA", var9, var10, 1.04F, var4, true);
      P20n4kRenderUtil.drawText(var0, var3, " // p20n4k", var11, var10 + 0.5F, 0.88F, -657670, true);
      String var12 = "1.20.1";
      int var13 = P20n4kRenderUtil.getTextWidth(var3, var12, 0.78F) + 8;
      P20n4kRenderUtil.fillRoundedRect(var0, var7 - 7.0F - (float)var13, var10 - 1.0F, (float)var13, 11.0F, 3.5F, -15395299);
      P20n4kRenderUtil.drawCenteredText(var0, var3, var12, var7 - 7.0F - (float)var13 * 0.5F, var10 + 1.0F, 0.78F, var4.getSecondaryColor(), false);
      String var14 = getStatsText(var1);
      boolean var15 = P20n4kClientState.showSocialsOnHud || var14 != null;
      if (var15) {
         P20n4kRenderUtil.fillRoundedRectGradientH(var0, 8.0F, 27.5F, var7 - 16.0F, 1.0F, 0.5F, P20n4kRenderUtil.withAlpha(var4.getSecondaryColor(), 144), 268435456);
         var9 = 10.0F;
         var10 = 30.5F;
      }

      if (P20n4kClientState.showSocialsOnHud) {
         float var16 = P20n4kRenderUtil.drawText(var0, var3, "TT @p20n4k", var9, var10, 0.82F, -14289682, true);
         var16 = P20n4kRenderUtil.drawText(var0, var3, "  |  ", var16, var10, 0.82F, -9275772, false);
         P20n4kRenderUtil.drawText(var0, var3, "YT @p20n4k", var16, var10, 0.82F, -46244, true);
         var10 += 11.0F;
      }

      if (var14 != null) {
         P20n4kRenderUtil.drawText(var0, var3, var14, var9, var10, 0.82F, -4670264, true);
      }

      var0.getMatrices().pop();
   }

   public static void renderArrayList(net.minecraft.client.gui.DrawContext var0, net.minecraft.client.MinecraftClient var1, boolean var2) {
      net.minecraft.client.font.TextRenderer var3 = var1.textRenderer;
      HudTheme var4 = P20n4kClientState.hudTheme;
      float var5 = P20n4kClientState.HUD_SCALE.getValue();
      List<ClientModule> var6 = getVisibleModules(var2);
      if (!var6.isEmpty()) {
         var6.sort(Comparator.comparingInt((ClientModule var1x) -> getHudEntryWidth(var3, var1x)).reversed());
         HudBox var7 = getArrayListBounds(var1, var2);
         float var8 = (float)var7.width / var5;
         boolean var9 = P20n4kClientState.arrayListX >= 0.5F;
         byte var10 = 15;
         byte var11 = 2;
         float var12 = 0.0F;
         int var13 = var6.size();
         var0.getMatrices().push();
         var0.getMatrices().translate((float)var7.x, (float)var7.y, 0.0F);
         var0.getMatrices().scale(var5, var5, 1.0F);

         for(int var14 = 0; var14 < var13; ++var14) {
            ClientModule var15 = (ClientModule)var6.get(var14);
            boolean var16 = var15.isEnabled();
            float var17 = var13 > 1 ? (float)var14 / (float)(var13 - 1) : 0.0F;
            int var18 = var16 ? var4.interpolate(var17) : -11840925;
            String var19 = var15.getName();
            String var20 = var15.getKeyBinding().isUnbound() ? "" : " [" + var15.getBoundKeyShortLabel() + "]";
            int var21 = getHudEntryWidth(var3, var15);
            float var22 = (float)var21 + 16.0F;
            float var23 = var9 ? var8 - var22 : 0.0F;
            P20n4kRenderUtil.fillRoundedRect(var0, var23, var12, var22, (float)var10, 4.0F, var16 ? -335017973 : -938997749);
            P20n4kRenderUtil.drawRoundedBorder(var0, var23, var12, var22, (float)var10, 4.0F, 0.8F, var16 ? P20n4kRenderUtil.withAlpha(var18, 69) : 857811262);
            float var24 = var9 ? var23 + var22 - 3.5F : var23 + 1.5F;
            P20n4kRenderUtil.fillRoundedRect(var0, var24, var12 + 2.5F, 2.2F, (float)var10 - 5.0F, 1.1F, var18);
            float var25 = var9 ? var23 + 6.0F : var23 + 8.0F;
            float var26 = var12 + 3.8F;
            float var27 = P20n4kRenderUtil.drawText(var0, var3, var19, var25, var26, 0.92F, var16 ? -657670 : -9275772, true);
            if (!var20.isEmpty()) {
               P20n4kRenderUtil.drawText(var0, var3, var20, var27, var26 + 0.5F, 0.8F, var16 ? -4670264 : -9275772, true);
            }

            var12 += (float)(var10 + var11);
         }

         var0.getMatrices().pop();
      }
   }

   public static void renderSpotifyWidget(net.minecraft.client.gui.DrawContext var0, net.minecraft.client.MinecraftClient var1, boolean var2) {
      SpotifyLogic.SpotifySnapshot var3 = SpotifyLogic.getSnapshot();
      boolean var4 = var3.connected() && !var3.title().isBlank();
      if (!var2) {
         if (!var4 && !P20n4kClientState.SPOTIFY_SHOW_PAUSED.getValue()) {
            return;
         }

         if (var4 && !var3.playing() && !P20n4kClientState.SPOTIFY_SHOW_PAUSED.getValue()) {
            return;
         }
      }

      net.minecraft.client.font.TextRenderer var5 = var1.textRenderer;
      HudTheme var6 = P20n4kClientState.hudTheme;
      float var7 = P20n4kClientState.HUD_SCALE.getValue();
      HudBox var8 = getSpotifyBounds(var1);
      float var9 = (float)var8.width / var7;
      float var10 = (float)var8.height / var7;
      boolean var11 = P20n4kClientState.SPOTIFY_COLOR_STYLE.getValue() == SpotifyLogic.SpotifyColorStyle.SPOTIFY_GREEN;
      int var12 = var11 ? -14829228 : var6.getPrimaryColor();
      int var13 = var11 ? -11736958 : var6.getSecondaryColor();
      String var14 = var4 ? var3.title() : (var2 ? "Spotify HUD (Podgląd)" : "Spotify HUD");
      String var15 = var4 ? (var3.artist().isBlank() ? "Spotify" : var3.artist()) : (var2 ? "Włącz utwór w Spotify lub przeglądarce" : SpotifyLogic.getConnectionStatusLabel());
      boolean var16 = var4 ? var3.playing() : var2;
      long var17 = var4 ? var3.durationMs() : (var2 ? 185000L : 0L);
      long var19 = var4 ? var3.getInterpolatedPosMs(System.currentTimeMillis(), SpotifyLogic.getLastSyncWallMs()) : (var2 ? 68000L : 0L);
      var0.getMatrices().push();
      var0.getMatrices().translate((float)var8.x, (float)var8.y, 0.0F);
      var0.getMatrices().scale(var7, var7, 1.0F);
      P20n4kRenderUtil.fillRoundedRect(var0, 0.0F, 0.0F, var9, var10, 6.0F, -335017973);
      P20n4kRenderUtil.drawRoundedBorder(var0, 0.0F, 0.0F, var9, var10, 6.0F, 1.0F, var2 ? var13 : P20n4kRenderUtil.withAlpha(var12, var16 ? 128 : 69));
      P20n4kRenderUtil.fillRoundedRectGradientH(var0, 3.0F, 4.0F, 2.5F, var10 - 8.0F, 1.2F, var12, var13);
      float var21 = 9.0F;
      float var22 = 6.0F;
      float var23 = 22.0F;
      P20n4kRenderUtil.fillRoundedRect(var0, var21, var22, var23, var23, 5.0F, -15525592);
      P20n4kRenderUtil.drawRoundedBorder(var0, var21, var22, var23, var23, 5.0F, 0.8F, P20n4kRenderUtil.withAlpha(var12, 101));
      double var24 = (double)System.nanoTime() / (double)1.0E9F;

      for(int var26 = 0; var26 < 4; ++var26) {
         float var27 = var16 ? 0.28F + 0.72F * (float)((double)0.5F + (double)0.5F * Math.sin(var24 * (5.2 + (double)var26 * 1.1) + (double)var26 * 1.3)) : 0.25F;
         float var28 = 13.0F * var27;
         float var29 = var21 + 4.2F + (float)var26 * 3.8F;
         float var30 = var22 + var23 - 4.5F - var28;
         int var31 = var16 ? P20n4kRenderUtil.lerpColor(var12, var13, (float)var26 / 3.0F) : -9275772;
         P20n4kRenderUtil.fillRoundedRect(var0, var29, var30, 2.4F, var28, 1.0F, var31);
      }

      String var39 = var16 ? "SPOTIFY" : "PAUZA";
      int var40 = P20n4kRenderUtil.getTextWidth(var5, var39, 0.68F) + 8;
      float var41 = var9 - 7.0F - (float)var40;
      P20n4kRenderUtil.fillRoundedRect(var0, var41, 6.0F, (float)var40, 10.0F, 3.0F, var16 ? P20n4kRenderUtil.withAlpha(var12, 53) : -14670282);
      P20n4kRenderUtil.drawCenteredText(var0, var5, var39, var41 + (float)var40 * 0.5F, 8.0F, 0.68F, var16 ? var13 : -4670264, false);
      float var42 = var21 + var23 + 7.0F;
      float var43 = Math.max(40.0F, var41 - var42 - 5.0F);
      String var44 = trimToWidth(var5, var14, 0.9F, var43);
      String var32 = trimToWidth(var5, var15, 0.78F, Math.max(40.0F, var9 - var42 - 8.0F));
      P20n4kRenderUtil.drawText(var0, var5, var44, var42, 6.5F, 0.9F, -657670, true);
      P20n4kRenderUtil.drawText(var0, var5, var32, var42, 17.5F, 0.78F, -4670264, true);
      if (P20n4kClientState.SPOTIFY_SHOW_PROGRESS.getValue()) {
         float var33 = 33.5F;
         String var34 = var17 > 0L ? formatTime(var19) + "/" + formatTime(var17) : (var16 ? "LIVE" : "--:--");
         int var35 = P20n4kRenderUtil.getTextWidth(var5, var34, 0.7F);
         float var36 = 9.0F;
         float var37 = Math.max(24.0F, var9 - 14.0F - (float)var35 - var36);
         P20n4kRenderUtil.fillRoundedRect(var0, var36, var33, var37, 3.5F, 1.75F, -14867402);
         float var38 = var17 > 0L ? Math.max(0.04F, Math.min(1.0F, (float)var19 / (float)var17)) : (var16 ? 1.0F : 0.0F);
         if (var38 > 0.0F) {
            P20n4kRenderUtil.fillRoundedRectGradientH(var0, var36, var33, Math.max(4.0F, var37 * var38), 3.5F, 1.75F, var12, var13);
         }

         P20n4kRenderUtil.drawText(var0, var5, var34, var9 - 7.0F - (float)var35, var33 - 1.5F, 0.7F, -4670264, false);
      }

      var0.getMatrices().pop();
   }

   private static String trimToWidth(net.minecraft.client.font.TextRenderer var0, String var1, float var2, float var3) {
      if ((float)P20n4kRenderUtil.getTextWidth(var0, var1, var2) <= var3) {
         return var1;
      } else {
         String var4 = "...";

         int var5;
         for(var5 = var1.length(); var5 > 1 && (float)P20n4kRenderUtil.getTextWidth(var0, var1.substring(0, var5) + var4, var2) > var3; --var5) {
         }

         String var10000 = var1.substring(0, var5);
         return var10000 + var4;
      }
   }

   private static String formatTime(long var0) {
      long var2 = Math.max(0L, var0 / 1000L);
      long var4 = var2 / 60L;
      long var6 = var2 % 60L;
      return var4 + ":" + (var6 < 10L ? "0" : "") + var6;
   }

   private static List<ClientModule> getVisibleModules(boolean var0) {
      ArrayList var1 = new ArrayList();

      for(ClientModule var3 : P20n4kClientState.getModules()) {
         if (var3.isEnabled() || P20n4kClientState.showDisabledInHud) {
            var1.add(var3);
         }
      }

      if (var1.isEmpty() && var0) {
         var1.addAll(P20n4kClientState.getModules());
      }

      return var1;
   }

   private static String getStatsText(net.minecraft.client.MinecraftClient var0) {
      if (!P20n4kClientState.showStatsOnHud) {
         return null;
      } else if (var0.player == null) {
         return "FPS: " + var0.getCurrentFps() + "  |  XYZ: 0 / 64 / 0";
      } else {
         net.minecraft.util.math.BlockPos var1 = var0.player.getBlockPos();
         int var10000 = var0.getCurrentFps();
         return "FPS: " + var10000 + "  |  XYZ: " + var1.getX() + " / " + var1.getY() + " / " + var1.getZ();
      }
   }

   private static int getHudEntryWidth(net.minecraft.client.font.TextRenderer var0, ClientModule var1) {
      String var2 = var1.getKeyBinding().isUnbound() ? "" : " [" + var1.getBoundKeyShortLabel() + "]";
      return P20n4kRenderUtil.getTextWidth(var0, var1.getName(), 0.92F) + (var2.isEmpty() ? 0 : P20n4kRenderUtil.getTextWidth(var0, var2, 0.8F));
   }

   public static record HudBox(int x, int y, int width, int height) {
      public boolean contains(double var1, double var3) {
         return var1 >= (double)this.x && var1 < (double)(this.x + this.width) && var3 >= (double)this.y && var3 < (double)(this.y + this.height);
      }
   }
}
