package pl.p20n4kclient.ui;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.util.Util;
import net.minecraft.text.Text;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.sound.SoundEvents;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.gui.screen.ConfirmLinkScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.InputUtil.Type;
import pl.p20n4kclient.ClientModule;
import pl.p20n4kclient.P20n4kClientState;
import pl.p20n4kclient.P20n4kConfig;
import pl.p20n4kclient.modules.FriendManager;
import pl.p20n4kclient.modules.ModsConfigManager;
import pl.p20n4kclient.modules.SpotifyLogic;
import pl.p20n4kclient.settings.ActionSetting;
import pl.p20n4kclient.settings.BooleanSetting;
import pl.p20n4kclient.settings.EnumSetting;
import pl.p20n4kclient.settings.FloatSetting;
import pl.p20n4kclient.settings.ModuleSetting;

public class P20n4kClientScreen extends net.minecraft.client.gui.screen.Screen {
   @Override
   public void blur() {
   }

   private static final String TIKTOK_URL = "https://www.tiktok.com/@p20n4k";
   private static final String YOUTUBE_URL = "https://www.youtube.com/@p20n4k";
   private static final String DC_TIERLISTA_URL = "https://discord.gg/ADApRnpm5k";
   private static final String DC_P20N4K_URL = "https://discord.gg/tA7GqNjG7y";
   private static final int BACKDROP_COLOR = -872152058;
   private static final int PANEL_BG = -200800245;
   private static final int HEADER_BG = -15855852;
   private static final int CARD_BG = -15592678;
   private static final int CARD_HOVER_BG = -15000281;
   private static final int TEXT_WHITE = -657670;
   private static final int TEXT_MUTED = -4933436;
   private static final int TEXT_SUBTLE = -8551790;
   private static final int TOGGLE_ON_BG = -14694537;
   private static final int TOGGLE_OFF_BG = -13024681;
   private static final int TIKTOK_ACCENT = -14289682;
   private static final int YOUTUBE_ACCENT = -46244;
   private static final int DISCORD_ACCENT = -10983950;
   private final net.minecraft.client.gui.screen.Screen parent;
   private final List<ClickableZone> clickZones = new ArrayList();
   private final List<ClickableZone> rightClickZones = new ArrayList();
   private Tab activeTab;
   private ModuleCategory selectedCategory;
   private ClientModule listeningModule;
   private net.minecraft.client.option.KeyBinding listeningExtraKey;
   private String listeningExtraLabel;
   private ClientModule editingModule;
   private FloatSetting draggingSlider;
   private int draggingSliderX;
   private int draggingSliderW;
   private net.minecraft.client.gui.widget.TextFieldWidget searchField;
   private net.minecraft.client.gui.widget.TextFieldWidget bioField;
   private net.minecraft.client.gui.widget.TextFieldWidget friendField;
   private net.minecraft.client.gui.widget.TextFieldWidget configNameField;
   private String statusNotice;
   private long statusNoticeUntilMs;
   private long lastFrameNs;
   private float openAnim;
   private float tabSliderX;
   private float tabSliderW;
   private final float[] colScroll;
   private final float[] colScrollTarget;
   private final float[] colMaxScroll;
   private final int[][] colBounds;
   private float moduleScroll;
   private float moduleScrollTarget;
   private float moduleMaxScroll;
   private float settingScroll;
   private float settingScrollTarget;
   private float settingMaxScroll;
   private float friendScroll;
   private float friendScrollTarget;
   private float friendMaxScroll;
   private int lastBodyX;
   private int lastBodyY;
   private int lastBodyW;
   private int lastBodyH;
   private int lastModListY;
   private int lastModListH;

   public P20n4kClientScreen(net.minecraft.client.gui.screen.Screen var1) {
      super(net.minecraft.text.Text.literal("p20n4k client"));
      this.activeTab = P20n4kClientScreen.Tab.MODULES;
      this.selectedCategory = P20n4kClientScreen.ModuleCategory.ALL;
      this.openAnim = 0.0F;
      this.tabSliderX = -1.0F;
      this.tabSliderW = 72.0F;
      this.colScroll = new float[3];
      this.colScrollTarget = new float[3];
      this.colMaxScroll = new float[3];
      this.colBounds = new int[3][4];
      this.parent = var1;
   }

   protected void init() {
      super.init();
      this.lastFrameNs = System.nanoTime();
      int var1 = this.getPanelWidth();
      int var2 = this.getPanelHeight();
      int var3 = (this.width - var1) / 2;
      int var4 = (this.height - var2) / 2;
      int var5 = Math.min(200, Math.max(120, var1 - 430));
      this.searchField = new net.minecraft.client.gui.widget.TextFieldWidget(this.textRenderer, var3 + 148, var4 + 6, var5, 18, net.minecraft.text.Text.literal("Szukaj moda"));
      this.searchField.setMaxLength(40);
      this.searchField.setPlaceholder(net.minecraft.text.Text.literal("Szukaj moda (np. lever)..."));
      this.searchField.setVisible(this.activeTab == P20n4kClientScreen.Tab.MODULES && this.editingModule == null);
      this.addDrawableChild(this.searchField);
      int var6 = var3 + 22;
      int var7 = var4 + 102;
      int var8 = var1 - 44;
      this.bioField = new net.minecraft.client.gui.widget.TextFieldWidget(this.textRenderer, var6, var7, var8, 17, net.minecraft.text.Text.literal("Self Description"));
      this.bioField.setMaxLength(160);
      this.bioField.setText(P20n4kClientState.selfDescription);
      this.bioField.setVisible(this.activeTab == P20n4kClientScreen.Tab.ABOUT);
      this.addDrawableChild(this.bioField);
      int var9 = var3 + 22;
      int var10 = var4 + 98;
      int var11 = Math.max(80, var1 - 134);
      this.friendField = new net.minecraft.client.gui.widget.TextFieldWidget(this.textRenderer, var9, var10, var11, 17, net.minecraft.text.Text.literal("Nick znajomego"));
      this.friendField.setMaxLength(32);
      this.friendField.setVisible(this.activeTab == P20n4kClientScreen.Tab.FRIENDS);
      this.addDrawableChild(this.friendField);
      int var12 = Math.max(80, (var1 - 32) / 2 - 74);
      this.configNameField = new net.minecraft.client.gui.widget.TextFieldWidget(this.textRenderer, var3 + 20, var4 + 96, var12, 16, net.minecraft.text.Text.literal("Nazwa configu"));
      this.configNameField.setMaxLength(32);
      this.configNameField.setPlaceholder(net.minecraft.text.Text.literal("Nazwa configu..."));
      this.configNameField.setVisible(this.activeTab == P20n4kClientScreen.Tab.MODS_CFG);
      this.addDrawableChild(this.configNameField);
   }

   public boolean shouldPause() {
      return false;
   }

   public void close() {
      this.saveBioFromField();
      P20n4kConfig.save();
      if (this.client != null) {
         this.client.setScreen(this.parent);
      }

   }

   private int getPanelWidth() {
      return Math.min(688, this.width - 14);
   }

   private int getPanelHeight() {
      return Math.min(334, this.height - 14);
   }

   public void render(net.minecraft.client.gui.DrawContext var1, int var2, int var3, float var4) {
      long var5 = System.nanoTime();
      float var7 = this.lastFrameNs == 0L ? 0.016F : Math.min(0.05F, Math.max(0.001F, (float)(var5 - this.lastFrameNs) / 1.0E9F));
      this.lastFrameNs = var5;
      this.openAnim += (1.0F - this.openAnim) * (1.0F - (float)Math.exp((double)-18.0F * (double)var7));
      if (1.0F - this.openAnim < 0.015F) {
         this.openAnim = 1.0F;
      }

      float var8 = 1.0F - (float)Math.exp((double)-18.0F * (double)var7);
      this.moduleScroll += (this.moduleScrollTarget - this.moduleScroll) * var8;

      for(int var9 = 0; var9 < 3; ++var9) {
         float[] var10000 = this.colScroll;
         var10000[var9] += (this.colScrollTarget[var9] - this.colScroll[var9]) * var8;
      }

      this.settingScroll += (this.settingScrollTarget - this.settingScroll) * var8;
      this.friendScroll += (this.friendScrollTarget - this.friendScroll) * var8;
      var1.fill(0, 0, this.width, this.height, -872152058);
      this.clickZones.clear();
      this.rightClickZones.clear();
      if (this.searchField != null) {
         this.searchField.setVisible(this.activeTab == P20n4kClientScreen.Tab.MODULES && this.openAnim >= 0.98F && this.editingModule == null);
      }

      if (this.bioField != null) {
         this.bioField.setVisible(this.activeTab == P20n4kClientScreen.Tab.ABOUT && this.openAnim >= 0.98F);
      }

      if (this.friendField != null) {
         this.friendField.setVisible(this.activeTab == P20n4kClientScreen.Tab.FRIENDS && this.openAnim >= 0.98F);
      }

      if (this.configNameField != null) {
         this.configNameField.setVisible(this.activeTab == P20n4kClientScreen.Tab.MODS_CFG && this.openAnim >= 0.98F);
      }

      HudTheme var44 = P20n4kClientState.hudTheme;
      int var10 = this.getPanelWidth();
      int var11 = this.getPanelHeight();
      int var12 = (this.width - var10) / 2;
      int var13 = (this.height - var11) / 2;
      boolean var14 = this.openAnim < 1.0F;
      if (var14) {
         float var15 = 0.94F + 0.06F * this.openAnim;
         float var16 = (float)var12 + (float)var10 * 0.5F;
         float var17 = (float)var13 + (float)var11 * 0.5F;
         var1.getMatrices().push();
         var1.getMatrices().translate(var16, var17, 0.0F);
         var1.getMatrices().scale(var15, var15, 1.0F);
         var1.getMatrices().translate(-var16, -var17, 0.0F);
      }

      byte var45 = 30;
      P20n4kRenderUtil.fillRoundedRect(var1, (float)var12, (float)var13, (float)var10, (float)var45, 8.0F, -267711469);
      P20n4kRenderUtil.drawRoundedBorder(var1, (float)var12, (float)var13, (float)var10, (float)var45, 8.0F, 1.1F, P20n4kRenderUtil.withAlpha(var44.getPrimaryColor(), 160));
      P20n4kRenderUtil.fillRoundedRectGradientH(var1, (float)(var12 + 10), (float)(var13 + 1), (float)(var10 - 20), 2.0F, 1.0F, var44.getPrimaryColor(), var44.getSecondaryColor());
      P20n4kRenderUtil.drawGuiImage(var1, P20n4kRenderUtil.AVATAR_TEX, var12 + 7, var13 + 5, 20, 20);
      P20n4kRenderUtil.drawRoundedBorder(var1, (float)var12 + 7.0F, (float)var13 + 5.0F, 20.0F, 20.0F, 4.0F, 0.9F, var44.getSecondaryColor());
      P20n4kRenderUtil.drawGradientText(var1, this.textRenderer, "PODZIEMIA", (float)var12 + 32.0F, (float)var13 + 7.0F, 0.95F, var44, false);
      P20n4kRenderUtil.drawText(var1, this.textRenderer, "Doomsday 1.20.1", (float)var12 + 32.0F, (float)var13 + 18.0F, 0.68F, -8551790, false);
      int var46 = var12 + 124;
      int var47 = Math.max(110, var10 - 392);
      if (this.searchField != null) {
         this.searchField.setX(var46);
         this.searchField.setY(var13 + 6);
         this.searchField.setWidth(var47);
         if (this.activeTab == P20n4kClientScreen.Tab.MODULES && !this.searchField.getText().isEmpty()) {
            this.drawPillButton(var1, var46 + var47 + 4, var13 + 7, 16, 16, "X", -2534577, var2, var3, () -> this.searchField.setText(""));
         }
      }

      byte var18 = 46;
      byte var19 = 44;
      int var20 = var12 + var10 - 7 - var18;
      int var21 = var20 - 4 - var19;
      int var22 = Math.max(96, var10 - (var46 + var47 + 28) - var19 - var18 - 18);
      int var23 = var21 - 6 - var22;
      int var24 = var13 + 6;
      boolean var25 = isInside((double)var2, (double)var3, var23, var24, var22, 18);
      int var26 = P20n4kRenderUtil.lerpColor(-15394780, var44.getPrimaryColor(), var25 ? 0.55F : 0.35F);
      P20n4kRenderUtil.fillRoundedRectGradientH(var1, (float)var23, (float)var24, (float)var22, 18.0F, 5.5F, var26, P20n4kRenderUtil.lerpColor(-15394780, var44.getSecondaryColor(), 0.45F));
      P20n4kRenderUtil.drawRoundedBorder(var1, (float)var23, (float)var24, (float)var22, 18.0F, 5.5F, 1.0F, var44.getSecondaryColor());
      P20n4kRenderUtil.drawCenteredText(var1, this.textRenderer, "Motyw: " + var44.getDisplayName(), (float)var23 + (float)var22 * 0.5F, (float)var24 + 5.5F, 0.74F, -657670, false);
      this.clickZones.add(new ClickableZone(var23, var24, var22, 18, () -> {
         P20n4kClientState.hudTheme = P20n4kClientState.hudTheme.next();
         P20n4kConfig.save();
         this.showNotice("Motyw: " + P20n4kClientState.hudTheme.getDisplayName());
      }));
      this.drawPillButton(var1, var21, var24, var19, 18, "All ON", -14694537, var2, var3, () -> {
         P20n4kClientState.setAllModulesEnabled(true);
         this.showNotice("Włączono wszystkie moduły");
      });
      this.drawPillButton(var1, var20, var24, var18, 18, "All OFF", -2534577, var2, var3, () -> {
         P20n4kClientState.setAllModulesEnabled(false);
         this.showNotice("Wyłączono wszystkie moduły");
      });
      int var28 = var13 + var45 + 6;
      byte var30 = 26;
      int var31 = var13 + var11 - var30;
      int var32 = var31 - 6 - var28;
      this.lastBodyX = var12;
      this.lastBodyY = var28;
      this.lastBodyW = var10;
      this.lastBodyH = var32;
      if (this.activeTab == P20n4kClientScreen.Tab.MODULES) {
         if (this.editingModule != null) {
            int var33 = Math.min(540, var10 - 16);
            int var35 = var12 + (var10 - var33) / 2;
            P20n4kRenderUtil.fillRoundedRect(var1, (float)var35, (float)var28, (float)var33, (float)var32, 10.0F, -200800245);
            P20n4kRenderUtil.drawRoundedBorder(var1, (float)var35, (float)var28, (float)var33, (float)var32, 10.0F, 1.3F, var44.getSecondaryColor());
            P20n4kRenderUtil.fillRoundedRectGradientH(var1, (float)(var35 + 12), (float)(var28 + 1), (float)(var33 - 24), 2.2F, 1.1F, var44.getPrimaryColor(), var44.getSecondaryColor());
            this.renderModuleSettingsView(var1, var35 + 10, var28 + 10, var33 - 20, var32 - 20, var44, var2, var3, var7, !var14);
         } else {
            String var48 = this.searchField != null ? this.searchField.getText().trim().toLowerCase(Locale.ROOT) : "";
            this.renderDoomsdayColumns(var1, var12, var28, var10, var32, var44, var2, var3, var7, !var14, var48);
         }
      } else {
         P20n4kRenderUtil.fillRoundedRect(var1, (float)var12, (float)var28, (float)var10, (float)var32, 10.0F, -200800245);
         P20n4kRenderUtil.drawRoundedBorder(var1, (float)var12, (float)var28, (float)var10, (float)var32, 10.0F, 1.1F, P20n4kRenderUtil.withAlpha(var44.getPrimaryColor(), 133));
         int var49 = var12 + 10;
         int var34 = var28 + 10;
         int var52 = var10 - 20;
         int var36 = var32 - 20;
         if (this.activeTab == P20n4kClientScreen.Tab.HUD) {
            this.renderHudTab(var1, var49, var34, var52, var44, var2, var3);
         } else if (this.activeTab == P20n4kClientScreen.Tab.FRIENDS) {
            this.renderFriendsTab(var1, var49, var34, var52, var36, var44, var2, var3, !var14);
         } else if (this.activeTab == P20n4kClientScreen.Tab.MODS_CFG) {
            this.renderModsCfgTab(var1, var49, var34, var52, var36, var44, var2, var3);
         } else {
            this.renderAboutTab(var1, var49, var34, var52, var44, var2, var3);
         }
      }

      P20n4kRenderUtil.fillRoundedRect(var1, (float)var12, (float)var31, (float)var10, (float)var30, 8.0F, -267711469);
      P20n4kRenderUtil.drawRoundedBorder(var1, (float)var12, (float)var31, (float)var10, (float)var30, 8.0F, 1.0F, -14473931);
      String[] var50 = new String[]{"Moduły", "HUD", "Friends", "Mody/Cfg", "O cliencie"};
      Tab[] var51 = new Tab[]{P20n4kClientScreen.Tab.MODULES, P20n4kClientScreen.Tab.HUD, P20n4kClientScreen.Tab.FRIENDS, P20n4kClientScreen.Tab.MODS_CFG, P20n4kClientScreen.Tab.ABOUT};
      int var53 = var12 + 6;

      for(int var54 = 0; var54 < var51.length; ++var54) {
         Tab var37 = var51[var54];
         int var38 = P20n4kRenderUtil.getTextWidth(this.textRenderer, var50[var54], 0.78F) + 14;
         boolean var39 = this.activeTab == var37;
         boolean var40 = isInside((double)var2, (double)var3, var53, var31 + 4, var38, 18);
         int var41 = var39 ? P20n4kRenderUtil.lerpColor(-15000281, var44.getPrimaryColor(), 0.45F) : (var40 ? -15000281 : -15592418);
         P20n4kRenderUtil.fillRoundedRect(var1, (float)var53, (float)(var31 + 4), (float)var38, 18.0F, 5.0F, var41);
         P20n4kRenderUtil.drawRoundedBorder(var1, (float)var53, (float)(var31 + 4), (float)var38, 18.0F, 5.0F, 0.9F, var39 ? var44.getSecondaryColor() : -14341572);
         P20n4kRenderUtil.drawCenteredText(var1, this.textRenderer, var50[var54], (float)var53 + (float)var38 * 0.5F, (float)var31 + 9.5F, 0.78F, var39 ? -657670 : -4933436, false);
         this.clickZones.add(new ClickableZone(var53, var31 + 4, var38, 18, () -> this.switchTab(var37)));
         var53 += var38 + 4;
      }

      int var55 = var12 + var10 - 6;
      byte var60 = 54;
      var55 -= var60;
      this.drawPillButton(var1, var55, var31 + 5, var60, 16, "DC p20n4k", -10983950, var2, var3, () -> this.openSocialLink("https://discord.gg/tA7GqNjG7y", "Skopiowano/otwarto DC p20n4k"));
      byte var61 = 46;
      var55 -= var61 + 4;
      this.drawPillButton(var1, var55, var31 + 5, var61, 16, "DC Tier", -10983950, var2, var3, () -> this.openSocialLink("https://discord.gg/ADApRnpm5k", "Skopiowano/otwarto DC Tierlista"));
      byte var62 = 48;
      var55 -= var62 + 4;
      this.drawPillButton(var1, var55, var31 + 5, var62, 16, "YouTube", -46244, var2, var3, () -> this.openSocialLink("https://www.youtube.com/@p20n4k", "Skopiowano/otwarto YouTube: p20n4k"));
      byte var63 = 42;
      var55 -= var63 + 4;
      this.drawPillButton(var1, var55, var31 + 5, var63, 16, "TikTok", -14289682, var2, var3, () -> this.openSocialLink("https://www.tiktok.com/@p20n4k", "Skopiowano/otwarto TikTok: p20n4k"));
      if (this.statusNotice != null && System.currentTimeMillis() < this.statusNoticeUntilMs) {
         int var64 = P20n4kRenderUtil.getTextWidth(this.textRenderer, this.statusNotice, 0.78F) + 18;
         int var42 = var12 + (var10 - var64) / 2;
         int var43 = var13 - 22;
         if (var43 > 2) {
            P20n4kRenderUtil.fillRoundedRect(var1, (float)var42, (float)var43, (float)var64, 17.0F, 5.0F, -301265901);
            P20n4kRenderUtil.drawRoundedBorder(var1, (float)var42, (float)var43, (float)var64, 17.0F, 5.0F, 1.0F, var44.getSecondaryColor());
            P20n4kRenderUtil.drawCenteredText(var1, this.textRenderer, this.statusNotice, (float)var42 + (float)var64 * 0.5F, (float)var43 + 5.0F, 0.78F, var44.getSecondaryColor(), false);
         }
      }

      if (var14) {
         var1.getMatrices().pop();
      }

      super.render(var1, var2, var3, var4);
   }

   private List<ClientModule> getFilteredModules() {
      if (this.selectedCategory == P20n4kClientScreen.ModuleCategory.ALL) {
         return P20n4kClientState.getModules();
      } else {
         ArrayList var1 = new ArrayList();

         for(ClientModule var3 : P20n4kClientState.getModules()) {
            if (getCategoryOf(var3) == this.selectedCategory) {
               var1.add(var3);
            }
         }

         return var1;
      }
   }

   private static ModuleCategory getCategoryOf(ClientModule var0) {
      if (var0 != P20n4kClientState.BACK_KNOCK && var0 != P20n4kClientState.KOPARKA_LEVER && var0 != P20n4kClientState.WATER_STEALER && var0 != P20n4kClientState.ANTI_DUELOWKA && var0 != P20n4kClientState.AUTO_TOTEM && var0 != P20n4kClientState.COBWEB_PLACER && var0 != P20n4kClientState.PAINT_THROUGH && var0 != P20n4kClientState.AUTO_PAINT && var0 != P20n4kClientState.AUTO_CLICKER && var0 != P20n4kClientState.BREAK_THROUGH && var0 != P20n4kClientState.NO_SELF_COBWEB) {
         return var0 != P20n4kClientState.TARGET_VISUALS && var0 != P20n4kClientState.KILL_SOUND && var0 != P20n4kClientState.KILL_ANIMATION && var0 != P20n4kClientState.DUEL_WIN && var0 != P20n4kClientState.DEATH_CLOWN && var0 != P20n4kClientState.FLUID_TAKEN_ALERT && var0 != P20n4kClientState.SERVER_JOIN_ALERT && var0 != P20n4kClientState.ARMOR_DURA_ALERT && var0 != P20n4kClientState.TRAP_DETECTOR && var0 != P20n4kClientState.ELYTRA_ALERT && var0 != P20n4kClientState.NAME_TAGS && var0 != P20n4kClientState.TRACERS && var0 != P20n4kClientState.SPOTIFY_HUD ? P20n4kClientScreen.ModuleCategory.UTILITY : P20n4kClientScreen.ModuleCategory.VISUAL;
      } else {
         return P20n4kClientScreen.ModuleCategory.COMBAT;
      }
   }

   private void renderDoomsdayColumns(net.minecraft.client.gui.DrawContext var1, int var2, int var3, int var4, int var5, HudTheme var6, int var7, int var8, float var9, boolean var10, String var11) {
      ModuleCategory[] var12 = new ModuleCategory[]{P20n4kClientScreen.ModuleCategory.COMBAT, P20n4kClientScreen.ModuleCategory.UTILITY, P20n4kClientScreen.ModuleCategory.VISUAL};
      String[] var13 = new String[]{"Combat", "World / Utility", "Visual & HUD"};
      byte var14 = 8;
      int var15 = (var4 - var14 * 2) / 3;

      for(int var16 = 0; var16 < 3; ++var16) {
         ModuleCategory var18 = var12[var16];
         int var19 = var2 + var16 * (var15 + var14);
         int var20 = var16 == 2 ? var2 + var4 - var19 : var15;
         this.colBounds[var16][0] = var19;
         this.colBounds[var16][1] = var3;
         this.colBounds[var16][2] = var20;
         this.colBounds[var16][3] = var5;
         int var21 = var6.interpolate((float)var16 * 0.35F);
         int var22 = var6.interpolate(Math.min(1.0F, (float)var16 * 0.35F + 0.45F));
         P20n4kRenderUtil.fillRoundedRect(var1, (float)var19, (float)var3, (float)var20, (float)var5, 8.0F, -301265902);
         P20n4kRenderUtil.drawRoundedBorder(var1, (float)var19, (float)var3, (float)var20, (float)var5, 8.0F, 1.0F, P20n4kRenderUtil.withAlpha(var22, 112));
         byte var23 = 22;
         P20n4kRenderUtil.fillRoundedRectGradientH(var1, (float)(var19 + 1), (float)(var3 + 1), (float)(var20 - 2), (float)var23, 7.0F, P20n4kRenderUtil.lerpColor(-15460830, var21, 0.65F), P20n4kRenderUtil.lerpColor(-15460830, var22, 0.65F));
         ArrayList var24 = new ArrayList();

         for(ClientModule var26 : P20n4kClientState.getModules()) {
            if (getCategoryOf(var26) == var18) {
               if (!var11.isEmpty()) {
                  String var27 = var26.getName().toLowerCase(Locale.ROOT);
                  String var28 = var26.getDescription().toLowerCase(Locale.ROOT);
                  if (!var27.contains(var11) && !var28.contains(var11)) {
                     continue;
                  }
               }

               var24.add(var26);
            }
         }

         String var59 = var13[var16] + " (" + var24.size() + ")";
         P20n4kRenderUtil.drawText(var1, this.textRenderer, var59, (float)var19 + 8.0F, (float)var3 + 7.0F, 0.85F, -657670, false);
         int var60 = var3 + var23 + 5;
         int var61 = Math.max(20, var3 + var5 - var60 - 4);
         byte var62 = 23;
         byte var29 = 3;
         int var30 = var24.size() * var62 + Math.max(0, var24.size() - 1) * var29;
         this.colMaxScroll[var16] = Math.max(0.0F, (float)(var30 - var61));
         this.colScrollTarget[var16] = Math.max(0.0F, Math.min(this.colMaxScroll[var16], this.colScrollTarget[var16]));
         this.colScroll[var16] = Math.max(0.0F, Math.min(this.colMaxScroll[var16], this.colScroll[var16]));
         int var31 = var19 + 4;
         int var32 = this.colMaxScroll[var16] > 0.5F ? var20 - 12 : var20 - 8;
         boolean var33 = this.editingModule == null && isInside((double)var7, (double)var8, var31, var60, var32, var61);
         if (var10) {
            var1.enableScissor(var31, var60, var31 + var32, var60 + var61);
         }

         if (var24.isEmpty()) {
            P20n4kRenderUtil.drawCenteredText(var1, this.textRenderer, "Brak wyników", (float)var31 + (float)var32 * 0.5F, (float)var60 + 18.0F, 0.78F, -8551790, false);
         }

         for(int var34 = 0; var34 < var24.size(); ++var34) {
            ClientModule var35 = (ClientModule)var24.get(var34);
            int var36 = Math.round((float)(var60 + var34 * (var62 + var29)) - this.colScroll[var16]);
            if (var36 + var62 >= var60 && var36 <= var60 + var61) {
               boolean var37 = var33 && isInside((double)var7, (double)var8, var31, var36, var32, var62);
               boolean var38 = var35.isEnabled();
               float var39 = var35.updateToggleAnim(var9);
               float var40 = var35.updateHoverAnim(var37, var9);
               float var41 = var35.updateClickPulse(var9);
               int var42 = var38 ? var6.interpolate(((float)var16 * 0.25F + (float)var34 / (float)Math.max(1, var24.size())) % 1.0F) : -12103578;
               int var43 = var38 ? P20n4kRenderUtil.lerpColor(-15526624, var42, 0.34F * var39) : -15592419;
               int var44 = var38 ? P20n4kRenderUtil.lerpColor(-15526624, var6.getSecondaryColor(), 0.2F * var39) : -15592419;
               if (var40 > 0.01F) {
                  var43 = P20n4kRenderUtil.lerpColor(var43, -15000281, var40 * 0.65F);
                  var44 = P20n4kRenderUtil.lerpColor(var44, -15000281, var40 * 0.65F);
               }

               int var45 = P20n4kRenderUtil.lerpColor(var38 ? var42 : -14604744, var6.getSecondaryColor(), Math.max(var40 * 0.5F, var41));
               P20n4kRenderUtil.fillRoundedRectGradientH(var1, (float)var31, (float)var36, (float)var32, (float)var62, 5.0F, var43, var44);
               P20n4kRenderUtil.drawRoundedBorder(var1, (float)var31, (float)var36, (float)var32, (float)var62, 5.0F, 0.9F, var45);
               if (var38) {
                  P20n4kRenderUtil.fillRoundedRect(var1, (float)var31 + 2.0F, (float)var36 + 4.0F, 2.5F, (float)var62 - 8.0F, 1.2F, var42);
               }

               byte var46 = 14;
               int var47 = var36 + (var62 - var46) / 2;
               boolean var48 = this.listeningModule == var35;
               String var49 = var48 ? "..." : "[" + var35.getBoundKeyShortLabel() + "]";
               int var50 = Math.max(26, P20n4kRenderUtil.getTextWidth(this.textRenderer, var49, 0.68F) + 8);
               int var51 = var31 + var32 - 4 - var50;
               boolean var52 = var33 && isInside((double)var7, (double)var8, var51, var47, var50, var46);
               int var53 = var48 ? var6.getPrimaryColor() : (var52 ? -13813934 : -15197141);
               P20n4kRenderUtil.fillRoundedRect(var1, (float)var51, (float)var47, (float)var50, (float)var46, 4.0F, var53);
               P20n4kRenderUtil.drawRoundedBorder(var1, (float)var51, (float)var47, (float)var50, (float)var46, 4.0F, 0.8F, var48 ? var6.getSecondaryColor() : -13353640);
               P20n4kRenderUtil.drawCenteredText(var1, this.textRenderer, var49, (float)var51 + (float)var50 * 0.5F, (float)var47 + 3.8F, 0.68F, var48 ? -657670 : -4933436, false);
               int var54 = var51;
               final ClientModule var28 = var35; if (var35.hasSettings()) {
                  byte var55 = 16;
                  int var56 = var51 - 3 - var55;
                  boolean var57 = var33 && isInside((double)var7, (double)var8, var56, var47, var55, var46);
                  int var58 = var57 ? P20n4kRenderUtil.lerpColor(-15197141, var6.getSecondaryColor(), 0.45F) : -15197141;
                  P20n4kRenderUtil.fillRoundedRect(var1, (float)var56, (float)var47, (float)var55, (float)var46, 4.0F, var58);
                  P20n4kRenderUtil.drawRoundedBorder(var1, (float)var56, (float)var47, (float)var55, (float)var46, 4.0F, 0.8F, var57 ? -657670 : var6.getSecondaryColor());
                  P20n4kRenderUtil.drawCenteredText(var1, this.textRenderer, "...", (float)var56 + (float)var55 * 0.5F, (float)var47 + 3.5F, 0.72F, var57 ? -657670 : var6.getSecondaryColor(), false);
                  if (var33) {
                     this.addClippedZone(var31, var60, var32, var61, var56, var47, var55, var46, () -> this.openModuleSettings(var28));
                  }

                  var54 = var56;
               }

               int var63 = Math.max(24, var54 - (var31 + 8) - 3);
               String var64 = this.textRenderer.trimToWidth(var35.getName(), Math.round((float)var63 / 0.82F));
               P20n4kRenderUtil.drawText(var1, this.textRenderer, var64, (float)var31 + 8.0F, (float)var36 + 7.5F, 0.82F, var38 ? -657670 : -4933436, false);
               if (var33) {
                  this.addClippedZone(var31, var60, var32, var61, var51, var47, var50, var46, () -> {
                     this.listeningModule = var52 ? null : var28;
                     var28.triggerClickPulse();
                     if (this.listeningModule != null) {
                        this.showNotice("Naciśnij klawisz dla " + var28.getName() + " (ESC = wyczyść)");
                     }

                  });
                  this.addClippedZone(var31, var60, var32, var61, var31, var36, Math.max(16, var54 - var31 - 2), var62, () -> {
                     this.listeningModule = null;
                     P20n4kClientState.toggleModule(var28, this.client, false);
                  });
                  if (var35.hasSettings()) {
                     int var65 = Math.max(var60, var36);
                     int var66 = Math.min(var60 + var61, var36 + var62);
                     if (var66 > var65) {
                        this.rightClickZones.add(new ClickableZone(var31, var65, var32, var66 - var65, () -> this.openModuleSettings(var28)));
                     }
                  }
               }
            } else {
               var35.updateToggleAnim(var9);
               var35.updateHoverAnim(false, var9);
               var35.updateClickPulse(var9);
            }
         }

         if (var10) {
            var1.disableScissor();
         }

         if (this.colMaxScroll[var16] > 0.5F) {
            this.drawScrollbar(var1, var19 + var20 - 5, var60, 3, var61, this.colScroll[var16], this.colMaxScroll[var16], var30, var6);
         }
      }

   }

   private void renderModulesTab(net.minecraft.client.gui.DrawContext var1, int var2, int var3, int var4, int var5, HudTheme var6, int var7, int var8, float var9, boolean var10, boolean var11) {
      byte var12 = 18;
      int var13 = var2;
      ModuleCategory[] var14 = P20n4kClientScreen.ModuleCategory.values();

      for(int var15 = 0; var15 < var14.length; ++var15) {
         ModuleCategory var16 = var14[var15];
         String var17 = var16 == P20n4kClientScreen.ModuleCategory.ALL ? var16.getLabel() + " (" + P20n4kClientState.getModules().size() + ")" : var16.getLabel();
         int var18 = P20n4kRenderUtil.getTextWidth(this.textRenderer, var17, 0.78F) + 12;
         boolean var19 = this.selectedCategory == var16;
         boolean var20 = isInside((double)var7, (double)var8, var13, var3, var18, var12);
         int var21 = var19 ? P20n4kRenderUtil.lerpColor(-15000281, var6.getPrimaryColor(), 0.35F) : (var20 ? -15000281 : -15592678);
         int var22 = var19 ? var6.getSecondaryColor() : -14473936;
         P20n4kRenderUtil.fillRoundedRect(var1, (float)var13, (float)var3, (float)var18, (float)var12, 5.0F, var21);
         P20n4kRenderUtil.drawRoundedBorder(var1, (float)var13, (float)var3, (float)var18, (float)var12, 5.0F, 0.9F, var22);
         P20n4kRenderUtil.drawCenteredText(var1, this.textRenderer, var17, (float)var13 + (float)var18 * 0.5F, (float)var3 + 5.5F, 0.78F, var19 ? -657670 : -4933436, false);
         this.clickZones.add(new ClickableZone(var13, var3, var18, var12, () -> {
            this.selectedCategory = var16;
            this.moduleScroll = 0.0F;
            this.moduleScrollTarget = 0.0F;
         }));
         var13 += var18 + 4;
      }

      int var62 = var3 + var12 + 6;
      int var63 = Math.max(20, var5 - var12 - 6);
      this.lastModListY = var62;
      this.lastModListH = var63;
      List var64 = this.getFilteredModules();
      int var65 = var11 && var4 >= 360 ? 2 : 1;
      byte var66 = 6;
      int var67 = var65 == 2 ? 38 : 34;
      byte var68 = 5;
      int var69 = (var64.size() + var65 - 1) / var65;
      int var23 = var69 * var67 + Math.max(0, var69 - 1) * var68;
      this.moduleMaxScroll = Math.max(0.0F, (float)(var23 - var63));
      this.moduleScrollTarget = Math.max(0.0F, Math.min(this.moduleMaxScroll, this.moduleScrollTarget));
      this.moduleScroll = Math.max(0.0F, Math.min(this.moduleMaxScroll, this.moduleScroll));
      int var24 = this.moduleMaxScroll > 0.5F ? var4 - 8 : var4;
      int var25 = var65 == 2 ? (var24 - var66) / 2 : var24;
      boolean var26 = isInside((double)var7, (double)var8, var2, var62, var24, var63);
      if (var10) {
         var1.enableScissor(var2, var62, var2 + var24, var62 + var63);
      }

      for(int var27 = 0; var27 < var64.size(); ++var27) {
         ClientModule var28 = (ClientModule)var64.get(var27);
         int var29 = var27 / var65;
         int var30 = var27 % var65;
         int var31 = var2 + var30 * (var25 + var66);
         int var32 = Math.round((float)(var62 + var29 * (var67 + var68)) - this.moduleScroll);
         if (var32 + var67 >= var62 && var32 <= var62 + var63) {
            boolean var33 = var26 && isInside((double)var7, (double)var8, var31, var32, var25, var67);
            boolean var34 = var28.isEnabled();
            boolean var35 = this.editingModule == var28;
            float var36 = var28.updateToggleAnim(var9);
            float var37 = var28.updateHoverAnim(var33, var9);
            float var38 = var28.updateClickPulse(var9);
            int var39 = var34 ? var6.interpolate((float)var27 / (float)Math.max(1, var64.size() - 1)) : -12103578;
            int var40 = var34 ? P20n4kRenderUtil.lerpColor(-15592678, var39, 0.09F) : -15592678;
            int var41 = P20n4kRenderUtil.lerpColor(var40, -15000281, var37);
            if (var38 > 0.01F) {
               var41 = P20n4kRenderUtil.lerpColor(var41, var39, var38 * 0.22F);
            }

            int var42 = var35 ? var6.getSecondaryColor() : P20n4kRenderUtil.lerpColor(var34 ? -13354936 : -14671316, var39, Math.max(var37 * 0.65F, var38));
            P20n4kRenderUtil.fillRoundedRect(var1, (float)var31, (float)var32, (float)var25, (float)var67, 6.5F, var41);
            P20n4kRenderUtil.drawRoundedBorder(var1, (float)var31, (float)var32, (float)var25, (float)var67, 6.5F, var35 ? 1.3F : 1.0F, var42);
            P20n4kRenderUtil.fillRoundedRect(var1, (float)var31 + 3.0F, (float)var32 + 5.0F, 2.5F, (float)var67 - 10.0F, 1.25F, var39);
            String var43 = var28.getName();
            if (var65 == 2 && var43.length() > 19) {
               var43 = var43.substring(0, 17) + "..";
            }

            P20n4kRenderUtil.drawText(var1, this.textRenderer, var43, (float)(var31 + 10), (float)var32 + 5.5F, 0.92F, var34 ? -657670 : -4933436, false);
            byte var44 = 40;
            byte var45 = 15;
            int var46 = var31 + var25 - 6 - var44;
            int var47 = var32 + 4;
            boolean var48 = var26 && isInside((double)var7, (double)var8, var46, var47, var44, var45);
            int var49 = P20n4kRenderUtil.lerpColor(-13024681, -14694537, var36);
            if (var48) {
               var49 = brighten(var49);
            }

            P20n4kRenderUtil.fillRoundedRect(var1, (float)var46, (float)var47, (float)var44, (float)var45, (float)var45 * 0.5F, var49);
            P20n4kRenderUtil.drawRoundedBorder(var1, (float)var46, (float)var47, (float)var44, (float)var45, (float)var45 * 0.5F, 0.85F, var34 ? -9637710 : -11708302);
            float var50 = (float)var46 + 7.5F + var36 * ((float)var44 - 15.0F);
            P20n4kRenderUtil.fillCircle(var1, var50, (float)var47 + (float)var45 * 0.5F, 4.8F + var38 * 0.5F, -657670);
            int var51 = var32 + var67 - 15;
            boolean var52 = this.listeningModule == var28;
            String var53 = var52 ? "..." : "[" + var28.getBoundKeyShortLabel() + "]";
            int var54 = Math.max(32, P20n4kRenderUtil.getTextWidth(this.textRenderer, var53, 0.74F) + 10);
            int var55 = var31 + 10;
            boolean var56 = var26 && isInside((double)var7, (double)var8, var55, var51, var54, 12);
            int var57 = var52 ? var6.getPrimaryColor() : (var56 ? -14144968 : -15197662);
            P20n4kRenderUtil.fillRoundedRect(var1, (float)var55, (float)var51, (float)var54, 12.0F, 3.5F, var57);
            P20n4kRenderUtil.drawRoundedBorder(var1, (float)var55, (float)var51, (float)var54, 12.0F, 3.5F, 0.8F, var52 ? var6.getSecondaryColor() : -13749952);
            P20n4kRenderUtil.drawCenteredText(var1, this.textRenderer, var53, (float)var55 + (float)var54 * 0.5F, (float)var51 + 2.5F, 0.74F, var52 ? -657670 : -4933436, false);
            if (var28.hasSettings()) {
               byte var58 = 40;
               int var59 = var31 + var25 - 6 - var58;
               boolean var60 = var26 && isInside((double)var7, (double)var8, var59, var51, var58, 12);
               int var61 = var35 ? P20n4kRenderUtil.lerpColor(-15197662, var6.getSecondaryColor(), 0.45F) : (var60 ? P20n4kRenderUtil.lerpColor(-15197662, var6.getPrimaryColor(), 0.4F) : -15197662);
               P20n4kRenderUtil.fillRoundedRect(var1, (float)var59, (float)var51, (float)var58, 12.0F, 3.5F, var61);
               P20n4kRenderUtil.drawRoundedBorder(var1, (float)var59, (float)var51, (float)var58, 12.0F, 3.5F, 0.8F, !var35 && !var60 ? -13749952 : var6.getSecondaryColor());
               P20n4kRenderUtil.drawCenteredText(var1, this.textRenderer, "Opcje", (float)var59 + (float)var58 * 0.5F, (float)var51 + 2.5F, 0.74F, !var35 && !var60 ? var6.getSecondaryColor() : -657670, false);
               if (var26) {
                  this.addClippedZone(var2, var62, var24, var63, var59, var51, var58, 12, () -> this.openModuleSettings(var28));
               }
            }

            if (var26) {
               this.addClippedZone(var2, var62, var24, var63, var46 - 2, var47 - 2, var44 + 4, var45 + 4, () -> {
                  this.listeningModule = null;
                  P20n4kClientState.toggleModule(var28, this.client, false);
               });
               this.addClippedZone(var2, var62, var24, var63, var55, var51, var54, 12, () -> {
                  this.listeningModule = var52 ? null : var28;
                  var28.triggerClickPulse();
                  if (this.listeningModule != null) {
                     this.showNotice("Naciśnij klawisz dla " + var28.getName() + " (ESC = wyczyść)");
                  }

               });
               this.addClippedZone(var2, var62, var24, var63, var31, var32, var25 - var44 - 10, var67 - 14, () -> {
                  this.listeningModule = null;
                  P20n4kClientState.toggleModule(var28, this.client, false);
               });
            }
         } else {
            var28.updateToggleAnim(var9);
            var28.updateHoverAnim(false, var9);
            var28.updateClickPulse(var9);
         }
      }

      if (var10) {
         var1.disableScissor();
      }

      if (this.moduleMaxScroll > 0.5F) {
         this.drawScrollbar(var1, var2 + var4 - 4, var62, 4, var63, this.moduleScroll, this.moduleMaxScroll, var23, var6);
      }

   }

   private void renderModuleSettingsView(net.minecraft.client.gui.DrawContext var1, int var2, int var3, int var4, int var5, HudTheme var6, int var7, int var8, float var9, boolean var10) {
      ClientModule var11 = this.editingModule;
      if (var11 != null) {
         byte var12 = 24;
         P20n4kRenderUtil.drawGradientText(var1, this.textRenderer, var11.getName(), (float)var2 + 2.0F, (float)var3 + 3.0F, 0.96F, var6, false);
         P20n4kRenderUtil.drawText(var1, this.textRenderer, "Opcje modułu", (float)var2 + 2.0F, (float)var3 + 14.0F, 0.72F, -8551790, false);
         byte var13 = 16;
         byte var14 = 16;
         int var15 = var2 + var4 - var13;
         int var16 = var3 + 2;
         this.drawPillButton(var1, var15, var16, var13, var14, "X", -2534577, var7, var8, () -> {
            this.editingModule = null;
            this.draggingSlider = null;
         });
         byte var17 = 38;
         byte var18 = 16;
         int var19 = var15 - 5 - var17;
         float var21 = var11.updateToggleAnim(var9);
         int var22 = P20n4kRenderUtil.lerpColor(-13024681, -14694537, var21);
         P20n4kRenderUtil.fillRoundedRect(var1, (float)var19, (float)var16, (float)var17, (float)var18, (float)var18 * 0.5F, var22);
         P20n4kRenderUtil.drawRoundedBorder(var1, (float)var19, (float)var16, (float)var17, (float)var18, (float)var18 * 0.5F, 0.85F, var11.isEnabled() ? -9637710 : -11708302);
         P20n4kRenderUtil.fillCircle(var1, (float)var19 + 7.5F + var21 * ((float)var17 - 15.0F), (float)var16 + (float)var18 * 0.5F, 5.0F, -657670);
         this.clickZones.add(new ClickableZone(var19, var16, var17, var18, () -> P20n4kClientState.toggleModule(var11, this.client, false)));
         int var23 = var3 + var12 + 4;
         int var24 = var5 - var12 - 4;
         if (var11 == P20n4kClientState.ANTY_KOSTKA) {
            byte var25 = 22;
            int var26 = (var4 - 8) / 2;
            this.drawExtraKeyButton(var1, var2, var23, var26, var25, "Klawisz zapisu EQ", P20n4kClientState.ANTY_KOSTKA_SAVE_KEY, var6, var7, var8);
            this.drawExtraKeyButton(var1, var2 + var26 + 8, var23, var4 - var26 - 8, var25, "Klawisz ułożenia EQ", P20n4kClientState.ANTY_KOSTKA_SORT_KEY, var6, var7, var8);
            var23 += var25 + 6;
            var24 -= var25 + 6;
         }

         List var49 = var11.getSettings();
         byte var50 = 30;
         byte var27 = 4;
         int var28 = var49.size() * var50 + Math.max(0, var49.size() - 1) * var27;
         this.settingMaxScroll = Math.max(0.0F, (float)(var28 - var24));
         this.settingScrollTarget = Math.max(0.0F, Math.min(this.settingMaxScroll, this.settingScrollTarget));
         this.settingScroll = Math.max(0.0F, Math.min(this.settingMaxScroll, this.settingScroll));
         int var29 = this.settingMaxScroll > 0.5F ? var4 - 8 : var4;
         boolean var30 = isInside((double)var7, (double)var8, var2, var23, var29, var24);
         if (var10) {
            var1.enableScissor(var2, var23, var2 + var29, var23 + var24);
         }

         for(int var31 = 0; var31 < var49.size(); ++var31) {
            ModuleSetting var32 = (ModuleSetting)var49.get(var31);
            int var33 = Math.round((float)(var23 + var31 * (var50 + var27)) - this.settingScroll);
            if (var33 + var50 >= var23 && var33 <= var23 + var24) {
               boolean var34 = var30 && isInside((double)var7, (double)var8, var2, var33, var29, var50);
               P20n4kRenderUtil.fillRoundedRect(var1, (float)var2, (float)var33, (float)var29, (float)var50, 7.0F, var34 ? -15000281 : -15592678);
               P20n4kRenderUtil.drawRoundedBorder(var1, (float)var2, (float)var33, (float)var29, (float)var50, 7.0F, 1.0F, var34 ? -11773060 : -14143160);
               P20n4kRenderUtil.drawText(var1, this.textRenderer, var32.getName(), (float)(var2 + 10), (float)var33 + 5.5F, 0.92F, -657670, false);
               String var35 = this.textRenderer.trimToWidth(var32.getDescription(), Math.max(40, Math.round((float)(var29 - 140) / 0.76F)));
               P20n4kRenderUtil.drawText(var1, this.textRenderer, var35, (float)(var2 + 10), (float)var33 + 17.0F, 0.76F, -8551790, false);
               if (var32 instanceof BooleanSetting) {
                  BooleanSetting var36 = (BooleanSetting)var32;
                  boolean var40 = var36.getValue();
                  byte var41 = 44;
                  byte var42 = 16;
                  int var43 = var2 + var29 - 10 - var41;
                  int var44 = var33 + (var50 - var42) / 2;
                  P20n4kRenderUtil.fillRoundedRect(var1, (float)var43, (float)var44, (float)var41, (float)var42, (float)var42 * 0.5F, var40 ? -14694537 : -13024681);
                  if (var40) {
                     P20n4kRenderUtil.drawText(var1, this.textRenderer, "ON", (float)var43 + 7.0F, (float)var44 + 4.5F, 0.8F, -657670, false);
                  } else {
                     P20n4kRenderUtil.drawText(var1, this.textRenderer, "OFF", (float)var43 + 18.0F, (float)var44 + 4.5F, 0.8F, -2827029, false);
                  }

                  P20n4kRenderUtil.fillCircle(var1, var40 ? (float)(var43 + var41) - 8.0F : (float)var43 + 8.0F, (float)var44 + (float)var42 * 0.5F, 5.0F, -657670);
                  if (var30) {
                     this.addClippedZone(var2, var23, var29, var24, var2, var33, var29, var50, () -> {
                        var36.toggle();
                        P20n4kConfig.save();
                     });
                  }
               } else if (var32 instanceof EnumSetting) {
                  EnumSetting var37 = (EnumSetting)var32;
                  String var51 = var37.getDisplayLabel();
                  int var54 = Math.max(66, P20n4kRenderUtil.getTextWidth(this.textRenderer, var51, 0.84F) + 18);
                  byte var57 = 18;
                  int var60 = var2 + var29 - 10 - var54;
                  int var63 = var33 + (var50 - var57) / 2;
                  P20n4kRenderUtil.fillRoundedRect(var1, (float)var60, (float)var63, (float)var54, (float)var57, 6.0F, -14670021);
                  P20n4kRenderUtil.drawRoundedBorder(var1, (float)var60, (float)var63, (float)var54, (float)var57, 6.0F, 1.0F, var6.getSecondaryColor());
                  P20n4kRenderUtil.drawCenteredText(var1, this.textRenderer, var51, (float)var60 + (float)var54 * 0.5F, (float)var63 + 5.5F, 0.84F, var6.getSecondaryColor(), false);
                  if (var30) {
                     this.addClippedZone(var2, var23, var29, var24, var2, var33, var29, var50, () -> {
                        var37.cycle();
                        P20n4kConfig.save();
                     });
                  }
               } else if (var32 instanceof FloatSetting) {
                  FloatSetting var38 = (FloatSetting)var32;
                  String var52 = var38.formatValue();
                  int var55 = P20n4kRenderUtil.getTextWidth(this.textRenderer, var52, 0.86F);
                  byte var58 = 112;
                  byte var61 = 6;
                  int var64 = var2 + var29 - 10 - var58;
                  int var45 = var33 + 17;
                  P20n4kRenderUtil.drawText(var1, this.textRenderer, var52, (float)(var2 + var29 - 10 - var55), (float)var33 + 5.5F, 0.86F, var6.getSecondaryColor(), false);
                  P20n4kRenderUtil.fillRoundedRect(var1, (float)var64, (float)var45, (float)var58, (float)var61, 3.0F, -13946041);
                  float var46 = var38.getNormalized();
                  float var47 = Math.max(6.0F, (float)var58 * var46);
                  P20n4kRenderUtil.fillRoundedRectGradientH(var1, (float)var64, (float)var45, var47, (float)var61, 3.0F, var6.getPrimaryColor(), var6.getSecondaryColor());
                  float var48 = (float)var64 + var46 * (float)var58;
                  P20n4kRenderUtil.fillCircle(var1, var48, (float)var45 + (float)var61 * 0.5F, 5.2F, -657670);
                  if (var30) {
                     this.addClippedZone(var2, var23, var29, var24, var64 - 6, var33, var58 + 12, var50, () -> {
                        this.draggingSlider = var38;
                        this.draggingSliderX = var64;
                        this.draggingSliderW = var58;
                        var38.setFromNormalized((float)(var7 - var64) / (float)var58);
                        P20n4kConfig.save();
                     });
                  }
               } else if (var32 instanceof ActionSetting) {
                  ActionSetting var39 = (ActionSetting)var32;
                  String var53 = var39.getButtonLabel();
                  int var56 = Math.max(72, P20n4kRenderUtil.getTextWidth(this.textRenderer, var53, 0.84F) + 18);
                  byte var59 = 18;
                  int var62 = var2 + var29 - 10 - var56;
                  int var65 = var33 + (var50 - var59) / 2;
                  P20n4kRenderUtil.fillRoundedRect(var1, (float)var62, (float)var65, (float)var56, (float)var59, 6.0F, var34 ? P20n4kRenderUtil.lerpColor(-14670021, var6.getPrimaryColor(), 0.45F) : -14670021);
                  P20n4kRenderUtil.drawRoundedBorder(var1, (float)var62, (float)var65, (float)var56, (float)var59, 6.0F, 1.0F, var6.getSecondaryColor());
                  P20n4kRenderUtil.drawCenteredText(var1, this.textRenderer, var53, (float)var62 + (float)var56 * 0.5F, (float)var65 + 5.5F, 0.84F, -657670, false);
                  if (var30) {
                     this.addClippedZone(var2, var23, var29, var24, var2, var33, var29, var50, () -> {
                        var39.trigger();
                        this.showNotice("Wykonano: " + var39.getName());
                     });
                  }
               }
            }
         }

         if (var10) {
            var1.disableScissor();
         }

         if (this.settingMaxScroll > 0.5F) {
            this.drawScrollbar(var1, var2 + var4 - 4, var23, 4, var24, this.settingScroll, this.settingMaxScroll, var28, var6);
         }

      }
   }

   private void drawScrollbar(net.minecraft.client.gui.DrawContext var1, int var2, int var3, int var4, int var5, float var6, float var7, int var8, HudTheme var9) {
      P20n4kRenderUtil.fillRoundedRect(var1, (float)var2, (float)var3, (float)var4, (float)var5, 2.0F, -15065040);
      float var10 = Math.min(1.0F, (float)var5 / (float)Math.max(1, var8));
      int var11 = Math.max(20, Math.round((float)var5 * var10));
      float var12 = var7 > 0.0F ? var6 / var7 : 0.0F;
      int var13 = var3 + Math.round((float)(var5 - var11) * var12);
      P20n4kRenderUtil.fillRoundedRect(var1, (float)var2, (float)var13, (float)var4, (float)var11, 2.0F, var9.getSecondaryColor());
   }

   private void renderHudTab(net.minecraft.client.gui.DrawContext var1, int var2, int var3, int var4, HudTheme var5, int var6, int var7) {
      byte var8 = 8;
      int var9 = (var4 - var8) / 2;
      byte var10 = 22;
      byte var11 = 4;
      this.renderHudToggleCard(var1, var2, var3, var9, var10, "Pokaż HUD", P20n4kClientState.hudEnabled, var6, var7, () -> {
         P20n4kClientState.hudEnabled = !P20n4kClientState.hudEnabled;
         P20n4kConfig.save();
      });
      this.renderHudToggleCard(var1, var2 + var9 + var8, var3, var9, var10, "Watermark p20n4k", P20n4kClientState.showWatermark, var6, var7, () -> {
         P20n4kClientState.showWatermark = !P20n4kClientState.showWatermark;
         P20n4kConfig.save();
      });
      int var12 = var3 + var10 + var11;
      this.renderHudToggleCard(var1, var2, var12, var9, var10, "Lista modułów (HUD)", P20n4kClientState.showArrayList, var6, var7, () -> {
         P20n4kClientState.showArrayList = !P20n4kClientState.showArrayList;
         P20n4kConfig.save();
      });
      this.renderHudToggleCard(var1, var2 + var9 + var8, var12, var9, var10, "Pokaż wyłączone", P20n4kClientState.showDisabledInHud, var6, var7, () -> {
         P20n4kClientState.showDisabledInHud = !P20n4kClientState.showDisabledInHud;
         P20n4kConfig.save();
      });
      int var13 = var12 + var10 + var11;
      this.renderHudToggleCard(var1, var2, var13, var9, var10, "Sociale na HUD", P20n4kClientState.showSocialsOnHud, var6, var7, () -> {
         P20n4kClientState.showSocialsOnHud = !P20n4kClientState.showSocialsOnHud;
         P20n4kConfig.save();
      });
      this.renderHudToggleCard(var1, var2 + var9 + var8, var13, var9, var10, "FPS i Kordy XYZ", P20n4kClientState.showStatsOnHud, var6, var7, () -> {
         P20n4kClientState.showStatsOnHud = !P20n4kClientState.showStatsOnHud;
         P20n4kConfig.save();
      });
      int var14 = var13 + var10 + var11;
      this.renderHudToggleCard(var1, var2, var14, var9, var10, "Spotify na HUD", P20n4kClientState.SPOTIFY_HUD.isRawEnabled(), var6, var7, () -> P20n4kClientState.toggleModule(P20n4kClientState.SPOTIFY_HUD, this.client, false));
      this.renderHudToggleCard(var1, var2 + var9 + var8, var14, var9, var10, "Alerty ActionBar", P20n4kClientState.actionBarNotifications, var6, var7, () -> {
         P20n4kClientState.actionBarNotifications = !P20n4kClientState.actionBarNotifications;
         P20n4kConfig.save();
      });
      int var15 = var14 + var10 + var11;
      boolean var16 = isInside((double)var6, (double)var7, var2, var15, var9, var10);
      P20n4kRenderUtil.fillRoundedRect(var1, (float)var2, (float)var15, (float)var9, (float)var10, 7.0F, var16 ? -15000281 : -15592678);
      P20n4kRenderUtil.drawRoundedBorder(var1, (float)var2, (float)var15, (float)var9, (float)var10, 7.0F, 1.0F, var16 ? -11575939 : -14143160);
      P20n4kRenderUtil.drawText(var1, this.textRenderer, "Styl czcionki", (float)(var2 + 10), (float)(var15 + 7), 0.88F, -657670, false);
      String var17 = P20n4kClientState.fontStyle.getDisplayName();
      int var18 = P20n4kRenderUtil.getTextWidth(this.textRenderer, var17, 0.84F);
      P20n4kRenderUtil.drawText(var1, this.textRenderer, var17, (float)(var2 + var9 - 10 - var18), (float)var15 + 7.5F, 0.84F, var5.getSecondaryColor(), false);
      this.clickZones.add(new ClickableZone(var2, var15, var9, var10, () -> {
         P20n4kClientState.fontStyle = P20n4kClientState.fontStyle.next();
         P20n4kConfig.save();
      }));
      int var19 = var2 + var9 + var8;
      boolean var20 = isInside((double)var6, (double)var7, var19, var15, var9, var10);
      P20n4kRenderUtil.fillRoundedRect(var1, (float)var19, (float)var15, (float)var9, (float)var10, 7.0F, var20 ? -15000281 : -15592678);
      P20n4kRenderUtil.drawRoundedBorder(var1, (float)var19, (float)var15, (float)var9, (float)var10, 7.0F, 1.0F, var20 ? -11575939 : -14143160);
      P20n4kRenderUtil.fillCircle(var1, (float)var19 + 11.0F, (float)var15 + (float)var10 * 0.5F, 3.5F, var5.getPrimaryColor());
      P20n4kRenderUtil.fillCircle(var1, (float)var19 + 17.0F, (float)var15 + (float)var10 * 0.5F, 3.5F, var5.getSecondaryColor());
      P20n4kRenderUtil.drawText(var1, this.textRenderer, "Motyw", (float)(var19 + 25), (float)(var15 + 7), 0.88F, -657670, false);
      String var21 = var5.getDisplayName();
      int var22 = P20n4kRenderUtil.getTextWidth(this.textRenderer, var21, 0.84F);
      P20n4kRenderUtil.drawText(var1, this.textRenderer, var21, (float)(var19 + var9 - 10 - var22), (float)var15 + 7.5F, 0.84F, var5.getSecondaryColor(), false);
      this.clickZones.add(new ClickableZone(var19, var15, var9, var10, () -> {
         P20n4kClientState.hudTheme = P20n4kClientState.hudTheme.next();
         P20n4kConfig.save();
      }));
      int var23 = var15 + var10 + var11;
      boolean var24 = isInside((double)var6, (double)var7, var2, var23, var9, var10);
      P20n4kRenderUtil.fillRoundedRect(var1, (float)var2, (float)var23, (float)var9, (float)var10, 7.0F, var24 ? -15000281 : -15592678);
      P20n4kRenderUtil.drawRoundedBorder(var1, (float)var2, (float)var23, (float)var9, (float)var10, 7.0F, 1.0F, var24 ? -11575939 : -14143160);
      P20n4kRenderUtil.drawText(var1, this.textRenderer, "Skala HUD", (float)(var2 + 10), (float)(var23 + 5), 0.84F, -657670, false);
      String var25 = P20n4kClientState.HUD_SCALE.formatValue();
      int var26 = P20n4kRenderUtil.getTextWidth(this.textRenderer, var25, 0.82F);
      P20n4kRenderUtil.drawText(var1, this.textRenderer, var25, (float)(var2 + var9 - 10 - var26), (float)(var23 + 5), 0.82F, var5.getSecondaryColor(), false);
      int var27 = var2 + 10;
      int var28 = var9 - 20;
      int var29 = var23 + 15;
      byte var30 = 4;
      P20n4kRenderUtil.fillRoundedRect(var1, (float)var27, (float)var29, (float)var28, (float)var30, 2.0F, -13946041);
      float var31 = P20n4kClientState.HUD_SCALE.getNormalized();
      P20n4kRenderUtil.fillRoundedRectGradientH(var1, (float)var27, (float)var29, Math.max(4.0F, (float)var28 * var31), (float)var30, 2.0F, var5.getPrimaryColor(), var5.getSecondaryColor());
      P20n4kRenderUtil.fillCircle(var1, (float)var27 + var31 * (float)var28, (float)var29 + (float)var30 * 0.5F, 4.2F, -657670);
      this.clickZones.add(new ClickableZone(var2, var23, var9, var10, () -> {
         this.draggingSlider = P20n4kClientState.HUD_SCALE;
         this.draggingSliderX = var27;
         this.draggingSliderW = var28;
         P20n4kClientState.HUD_SCALE.setFromNormalized((float)(var6 - var27) / (float)var28);
         P20n4kConfig.save();
      }));
      int var32 = var2 + var9 + var8;
      boolean var33 = isInside((double)var6, (double)var7, var32, var23, var9, var10);
      P20n4kRenderUtil.fillRoundedRect(var1, (float)var32, (float)var23, (float)var9, (float)var10, 7.0F, var33 ? -15000281 : -15592678);
      P20n4kRenderUtil.drawRoundedBorder(var1, (float)var32, (float)var23, (float)var9, (float)var10, 7.0F, 1.0F, var33 ? -14829228 : -14143160);
      P20n4kRenderUtil.drawText(var1, this.textRenderer, "Połącz Spotify", (float)(var32 + 10), (float)var23 + 4.5F, 0.84F, -14829228, false);
      P20n4kRenderUtil.drawText(var1, this.textRenderer, SpotifyLogic.getConnectionStatusLabel(), (float)(var32 + 10), (float)var23 + 14.0F, 0.72F, -4933436, false);
      this.clickZones.add(new ClickableZone(var32, var23, var9, var10, () -> {
         P20n4kClientState.SPOTIFY_HUD.setEnabled(true);
         P20n4kConfig.save();
         SpotifyLogic.reconnect();
         this.showNotice("Synchronizuję Spotify...");
      }));
      int var34 = var23 + var10 + var11;
      byte var35 = 22;
      boolean var36 = isInside((double)var6, (double)var7, var2, var34, var4, var35);
      int var37 = var36 ? P20n4kRenderUtil.lerpColor(-14734780, var5.getPrimaryColor(), 0.55F) : P20n4kRenderUtil.lerpColor(-15064522, var5.getPrimaryColor(), 0.35F);
      P20n4kRenderUtil.fillRoundedRect(var1, (float)var2, (float)var34, (float)var4, (float)var35, 7.0F, var37);
      P20n4kRenderUtil.drawRoundedBorder(var1, (float)var2, (float)var34, (float)var4, (float)var35, 7.0F, 1.0F, var5.getSecondaryColor());
      P20n4kRenderUtil.drawCenteredText(var1, this.textRenderer, "Przesuń HUD i Spotify myszką (Edytor pozycji)", (float)var2 + (float)var4 * 0.5F, (float)(var34 + 7), 0.88F, -657670, false);
      this.clickZones.add(new ClickableZone(var2, var34, var4, var35, () -> {
         if (this.client != null) {
            this.client.setScreen(new P20n4kHudEditorScreen(this));
         }

      }));
   }

   private void drawExtraKeyButton(net.minecraft.client.gui.DrawContext var1, int var2, int var3, int var4, int var5, String var6, net.minecraft.client.option.KeyBinding var7, HudTheme var8, int var9, int var10) {
      boolean var11 = this.listeningExtraKey == var7;
      String var12 = var7.isUnbound() ? "BRAK" : var7.getBoundKeyLocalizedText().getString().toUpperCase();
      String var13 = var11 ? "Naciśnij klawisz..." : var6 + ": [" + var12 + "]";
      boolean var14 = isInside((double)var9, (double)var10, var2, var3, var4, var5);
      int var15 = var11 ? var8.getPrimaryColor() : (var14 ? -15000281 : -15592678);
      int var16 = var11 ? var8.getSecondaryColor() : -12958110;
      P20n4kRenderUtil.fillRoundedRect(var1, (float)var2, (float)var3, (float)var4, (float)var5, 6.0F, var15);
      P20n4kRenderUtil.drawRoundedBorder(var1, (float)var2, (float)var3, (float)var4, (float)var5, 6.0F, 1.0F, var16);
      P20n4kRenderUtil.drawCenteredText(var1, this.textRenderer, var13, (float)var2 + (float)var4 * 0.5F, (float)var3 + 7.0F, 0.82F, var11 ? -657670 : -4933436, false);
      this.clickZones.add(new ClickableZone(var2, var3, var4, var5, () -> {
         this.listeningModule = null;
         if (this.listeningExtraKey == var7) {
            this.listeningExtraKey = null;
            this.listeningExtraLabel = null;
         } else {
            this.listeningExtraKey = var7;
            this.listeningExtraLabel = var6;
            this.showNotice("Naciśnij klawisz dla: " + var6 + " (ESC = wyczyść)");
         }

      }));
   }

   private void renderModsCfgTab(net.minecraft.client.gui.DrawContext var1, int var2, int var3, int var4, int var5, HudTheme var6, int var7, int var8) {
      byte var9 = 8;
      int var10 = (var4 - var9) / 2;
      int var11 = var2;
      int var12 = var2 + var10 + var9;
      P20n4kRenderUtil.fillRoundedRect(var1, (float)var2, (float)var3, (float)var10, (float)var5, 8.0F, -15592678);
      P20n4kRenderUtil.drawRoundedBorder(var1, (float)var2, (float)var3, (float)var10, (float)var5, 8.0F, 1.0F, -13813936);
      P20n4kRenderUtil.drawText(var1, this.textRenderer, "Własne Configi (.json)", (float)(var2 + 10), (float)(var3 + 8), 0.94F, -657670, false);
      int var13 = var3 + 24;
      if (this.configNameField != null) {
         this.configNameField.setX(var2 + 10);
         this.configNameField.setY(var13);
         this.configNameField.setWidth(Math.max(60, var10 - 88));
      }

      this.drawPillButton(var1, var2 + var10 - 72, var13, 62, 16, "Zapisz", -14694537, var7, var8, () -> {
         String p20name = this.configNameField != null ? this.configNameField.getText() : "";
         if (ModsConfigManager.saveConfigProfile(p20name)) {
            if (this.configNameField != null) {
               this.configNameField.setText("");
            }

            this.showNotice("Zapisano profil configu!");
         } else {
            this.showNotice("Nie udało się zapisać configu");
         }

      });
      this.drawPillButton(var1, var2 + 10, var13 + 21, var10 - 20, 16, "Otwórz folder configów", var6.getPrimaryColor(), var7, var8, () -> {
         ModsConfigManager.openConfigsFolder();
         this.showNotice("Otwarto folder p20n4k-configs");
      });
      List var14 = ModsConfigManager.listConfigs();
      int var15 = var13 + 42;
      int var16 = Math.max(1, (var3 + var5 - 8 - var15) / 21);
      if (var14.isEmpty()) {
         P20n4kRenderUtil.drawText(var1, this.textRenderer, "Brak zapisanych configów.", (float)(var2 + 10), (float)(var15 + 6), 0.8F, -8551790, false);
      } else {
         for(int var17 = 0; var17 < Math.min(var14.size(), var16); ++var17) {
            String var18 = (String)var14.get(var17);
            int var19 = var15 + var17 * 21;
            P20n4kRenderUtil.fillRoundedRect(var1, (float)(var11 + 8), (float)var19, (float)(var10 - 16), 18.0F, 5.0F, -15723230);
            String var20 = var18.length() > 18 ? var18.substring(0, 16) + ".." : var18;
            P20n4kRenderUtil.drawText(var1, this.textRenderer, var20, (float)(var11 + 13), (float)(var19 + 5), 0.78F, -657670, false);
            this.drawPillButton(var1, var11 + var10 - 68, var19 + 2, 42, 14, "Wczytaj", var6.getSecondaryColor(), var7, var8, () -> {
               if (ModsConfigManager.loadConfigProfile(var18)) {
                  this.showNotice("Wczytano config: " + var18);
               }

            });
            this.drawPillButton(var1, var11 + var10 - 23, var19 + 2, 13, 14, "X", -2534577, var7, var8, () -> {
               ModsConfigManager.deleteConfigProfile(var18);
               this.showNotice("Usunięto: " + var18);
            });
         }
      }

      P20n4kRenderUtil.fillRoundedRect(var1, (float)var12, (float)var3, (float)var10, (float)var5, 8.0F, -15592678);
      P20n4kRenderUtil.drawRoundedBorder(var1, (float)var12, (float)var3, (float)var10, (float)var5, 8.0F, 1.0F, -13813936);
      P20n4kRenderUtil.drawText(var1, this.textRenderer, "Mody (.minecraft/mods)", (float)(var12 + 10), (float)(var3 + 8), 0.94F, -657670, false);
      P20n4kRenderUtil.drawText(var1, this.textRenderer, "Wrzuć .jar do folderu (zmiany po restarcie MC)", (float)(var12 + 10), (float)(var3 + 18), 0.72F, -8551790, false);
      this.drawPillButton(var1, var12 + 10, var3 + 30, var10 - 20, 17, "Dodaj mody (Otwórz folder mods)", var6.getPrimaryColor(), var7, var8, () -> {
         ModsConfigManager.openModsFolder();
         this.showNotice("Otwarto folder mods — wrzuć tam pliki .jar");
      });
      List var25 = ModsConfigManager.listMods();
      int var26 = var3 + 53;
      int var27 = Math.max(1, (var3 + var5 - 8 - var26) / 21);
      if (var25.isEmpty()) {
         P20n4kRenderUtil.drawText(var1, this.textRenderer, "Brak modów w folderze.", (float)(var12 + 10), (float)(var26 + 6), 0.8F, -8551790, false);
      } else {
         for(int var28 = 0; var28 < Math.min(var25.size(), var27); ++var28) {
            ModsConfigManager.ModEntry var21 = (ModsConfigManager.ModEntry)var25.get(var28);
            int var22 = var26 + var28 * 21;
            P20n4kRenderUtil.fillRoundedRect(var1, (float)(var12 + 8), (float)var22, (float)(var10 - 16), 18.0F, 5.0F, -15723230);
            String var23 = var21.displayName();
            if (var23.length() > 20) {
               var23 = var23.substring(0, 18) + "..";
            }

            P20n4kRenderUtil.drawText(var1, this.textRenderer, var23, (float)(var12 + 13), (float)(var22 + 5), 0.76F, var21.enabled() ? -657670 : -8551790, false);
            boolean var24 = var21.fileName().toLowerCase().contains("p20n4k-client");
            if (!var24) {
               this.drawPillButton(var1, var12 + var10 - 46, var22 + 2, 36, 14, var21.enabled() ? "ON" : "OFF", var21.enabled() ? -14694537 : -13024681, var7, var8, () -> {
                  if (ModsConfigManager.toggleMod(var21)) {
                     String var10001 = var21.enabled() ? "Wyłączono: " : "Włączono: ";
                     this.showNotice(var10001 + var21.displayName() + " (wymaga restartu)");
                  }

               });
            } else {
               P20n4kRenderUtil.drawText(var1, this.textRenderer, "CORE", (float)(var12 + var10 - 36), (float)(var22 + 5), 0.72F, var6.getSecondaryColor(), false);
            }
         }
      }

   }

   private void renderAboutTab(net.minecraft.client.gui.DrawContext var1, int var2, int var3, int var4, HudTheme var5, int var6, int var7) {
      byte var8 = 84;
      P20n4kRenderUtil.fillRoundedRect(var1, (float)var2, (float)var3, (float)var4, (float)var8, 8.0F, -15592678);
      P20n4kRenderUtil.drawRoundedBorder(var1, (float)var2, (float)var3, (float)var4, (float)var8, 8.0F, 1.0F, -13813936);
      P20n4kRenderUtil.drawText(var1, this.textRenderer, "Self Description (Opis klienta)", (float)(var2 + 10), (float)(var3 + 7), 0.95F, -657670, false);
      P20n4kRenderUtil.drawText(var1, this.textRenderer, "Twój opis widoczny w profilu klienta (zapisywany w configu):", (float)(var2 + 10), (float)(var3 + 18), 0.78F, -8551790, false);
      int var9 = var3 + 59;
      this.drawPillButton(var1, var2 + 10, var9, 78, 17, "Zapisz opis", var5.getPrimaryColor(), var6, var7, () -> {
         this.saveBioFromField();
         P20n4kConfig.save();
         this.showNotice("Zapisano Self Description!");
      });
      this.drawPillButton(var1, var2 + 92, var9, 66, 17, "Domyślny", -11840149, var6, var7, () -> {
         P20n4kClientState.selfDescription = "p20n4k client 1.20.1 — autorski klient PvP by p20n4k. Cobweb, Auto Lever, FastPlace, FastBreak, NameTags, Tracers i Freecam.";
         if (this.bioField != null) {
            this.bioField.setText(P20n4kClientState.selfDescription);
         }

         P20n4kConfig.save();
         this.showNotice("Przywrócono domyślny opis");
      });
      String var10000 = P20n4kClientState.rememberActivation ? "ON" : "OFF";
      String var10 = "Zapamiętaj: " + var10000;
      this.drawPillButton(var1, var2 + 162, var9, 114, 17, var10, P20n4kClientState.rememberActivation ? -14694537 : -11840149, var6, var7, () -> {
         P20n4kClientState.rememberActivation = !P20n4kClientState.rememberActivation;
         P20n4kConfig.save();
         this.showNotice(P20n4kClientState.rememberActivation ? "Kod zostanie zapamiętany" : "Kod wymagany przy każdym starcie");
      });
      this.drawPillButton(var1, var2 + var4 - 82, var9, 72, 17, "Zablokuj", -2534577, var6, var7, () -> {
         P20n4kClientState.setActivated(false);
         P20n4kConfig.save();
         if (this.client != null) {
            this.client.setScreen(new P20n4kActivationScreen());
         }

      });
      int var11 = var3 + var8 + 6;
      byte var12 = 8;
      int var13 = (var4 - var12) / 2;
      byte var14 = 44;
      this.renderSocialCard(var1, var2, var11, var13, var14, "TikTok", "@p20n4k", "Kliknij, aby otworzyć lub skopiować", -14289682, var6, var7, () -> this.openSocialLink("https://www.tiktok.com/@p20n4k", "Skopiowano/otwarto TikTok: p20n4k"));
      this.renderSocialCard(var1, var2 + var13 + var12, var11, var13, var14, "YouTube", "@p20n4k", "Kliknij, aby otworzyć lub skopiować", -46244, var6, var7, () -> this.openSocialLink("https://www.youtube.com/@p20n4k", "Skopiowano/otwarto YouTube: p20n4k"));
      int var15 = var11 + var14 + 6;
      this.renderSocialCard(var1, var2, var15, var13, var14, "Discord Tierlista", "discord.gg/ADApRnpm5k", "Kliknij, aby otworzyć lub skopiować", -10983950, var6, var7, () -> this.openSocialLink("https://discord.gg/ADApRnpm5k", "Skopiowano/otwarto DC Tierlista"));
      this.renderSocialCard(var1, var2 + var13 + var12, var15, var13, var14, "Discord p20n4k", "discord.gg/tA7GqNjG7y", "Kliknij, aby otworzyć lub skopiować", -10983950, var6, var7, () -> this.openSocialLink("https://discord.gg/tA7GqNjG7y", "Skopiowano/otwarto DC p20n4k"));
   }

   private void renderFriendsTab(net.minecraft.client.gui.DrawContext var1, int var2, int var3, int var4, int var5, HudTheme var6, int var7, int var8, boolean var9) {
      byte var10 = 44;
      P20n4kRenderUtil.fillRoundedRect(var1, (float)var2, (float)var3, (float)var4, (float)var10, 8.0F, -15592678);
      P20n4kRenderUtil.drawRoundedBorder(var1, (float)var2, (float)var3, (float)var4, (float)var10, 8.0F, 1.0F, -13813936);
      P20n4kRenderUtil.drawText(var1, this.textRenderer, "Znajomi (Friends) - ŚPM na graczu lub wpisz nick:", (float)(var2 + 10), (float)(var3 + 7), 0.84F, -657670, false);
      boolean var11 = P20n4kClientState.FRIENDS_PROTECT.getValue();
      this.drawPillButton(var1, var2 + var4 - 178, var3 + 4, 82, 15, "Chroń: " + (var11 ? "ON" : "OFF"), var11 ? -14694537 : -11840149, var7, var8, () -> {
         P20n4kClientState.FRIENDS_PROTECT.setValue(!P20n4kClientState.FRIENDS_PROTECT.getValue());
         P20n4kConfig.save();
      });
      boolean var12 = P20n4kClientState.FRIENDS_GREEN.getValue();
      this.drawPillButton(var1, var2 + var4 - 92, var3 + 4, 82, 15, "Zielony: " + (var12 ? "ON" : "OFF"), var12 ? -12976248 : -11840149, var7, var8, () -> {
         P20n4kClientState.FRIENDS_GREEN.setValue(!P20n4kClientState.FRIENDS_GREEN.getValue());
         P20n4kConfig.save();
      });
      this.drawPillButton(var1, var2 + var4 - 94, var3 + 23, 84, 17, "+ Dodaj", -14694537, var7, var8, this::addFriendFromField);
      int var13 = var3 + var10 + 6;
      int var14 = Math.max(20, var5 - var10 - 6);
      LinkedHashSet<String> var15 = new LinkedHashSet<>();
      if (this.client != null) {
         String var16 = this.client.player != null ? this.client.player.getGameProfile().getName() : "";
         if (this.client.getNetworkHandler() != null) {
            for(net.minecraft.client.network.PlayerListEntry var18 : this.client.getNetworkHandler().getPlayerList()) {
               String var19 = var18.getProfile().getName();
               if (var19 != null && !var19.isBlank() && !var19.equalsIgnoreCase(var16)) {
                  var15.add(var19);
               }
            }
         }

         if (this.client.world != null) {
            for(net.minecraft.client.network.AbstractClientPlayerEntity var42 : this.client.world.getPlayers()) {
               String var45 = var42.getGameProfile().getName();
               if (var45 != null && !var45.isBlank() && !var45.equalsIgnoreCase(var16)) {
                  var15.add(var45);
               }
            }
         }
      }

      List var39 = FriendManager.getFriends();
      ArrayList var41 = new ArrayList();

      for(String var46 : var15) {
         if (!FriendManager.isFriend(var46)) {
            var41.add(var46);
         }
      }

      var41.sort(String.CASE_INSENSITIVE_ORDER);
      int var44 = var39.size() + var41.size();
      if (var44 == 0) {
         this.friendMaxScroll = 0.0F;
         this.friendScrollTarget = 0.0F;
         this.friendScroll = 0.0F;
         P20n4kRenderUtil.drawCenteredText(var1, this.textRenderer, "Brak znajomych • Wpisz nick wyżej lub kliknij ŚPM na graczu", (float)var2 + (float)var4 * 0.5F, (float)var13 + (float)var14 * 0.45F, 0.84F, -8551790, false);
      } else {
         byte var47 = 22;
         byte var20 = 3;
         int var21 = var44 * var47 + Math.max(0, var44 - 1) * var20;
         this.friendMaxScroll = Math.max(0.0F, (float)(var21 - var14));
         this.friendScrollTarget = Math.max(0.0F, Math.min(this.friendMaxScroll, this.friendScrollTarget));
         this.friendScroll = Math.max(0.0F, Math.min(this.friendMaxScroll, this.friendScroll));
         int var22 = this.friendMaxScroll > 0.5F ? var4 - 8 : var4;
         if (var9) {
            var1.enableScissor(var2, var13, var2 + var22, var13 + var14);
         }

         for(int var23 = 0; var23 < var44; ++var23) {
            boolean var24 = var23 < var39.size();
            String var25 = var24 ? (String)var39.get(var23) : (String)var41.get(var23 - var39.size());
            int var26 = Math.round((float)(var13 + var23 * (var47 + var20)) - this.friendScroll);
            if (var26 + var47 >= var13 && var26 <= var13 + var14) {
               boolean var27 = isInside((double)var7, (double)var8, var2, var13, var22, var14) && isInside((double)var7, (double)var8, var2, var26, var22, var47);
               int var28 = var24 ? -1439039608 : (var27 ? -11575939 : -14143160);
               P20n4kRenderUtil.fillRoundedRect(var1, (float)var2, (float)var26, (float)var22, (float)var47, 6.0F, var27 ? -15000281 : -15592678);
               P20n4kRenderUtil.drawRoundedBorder(var1, (float)var2, (float)var26, (float)var22, (float)var47, 6.0F, 1.0F, var28);
               String var29 = (var24 ? "★ " : "") + var25;
               P20n4kRenderUtil.drawText(var1, this.textRenderer, var29, (float)(var2 + 9), (float)(var26 + 7), 0.88F, var24 ? -12976248 : -657670, false);
               boolean var30 = false;

               for(String var32 : var15) {
                  if (var32.equalsIgnoreCase(var25)) {
                     var30 = true;
                     break;
                  }
               }

               String var48 = var30 ? "ONLINE" : "OFFLINE";
               int var49 = P20n4kRenderUtil.getTextWidth(this.textRenderer, var48, 0.75F);
               int var33 = var24 ? 48 : 56;
               int var34 = var2 + var22 - 6 - var33;
               P20n4kRenderUtil.drawText(var1, this.textRenderer, var48, (float)(var34 - 8 - var49), (float)var26 + 7.5F, 0.75F, var30 ? -14694537 : -8551790, false);
               int var35 = var26 + 3;
               int var36 = var47 - 6;
               boolean var37 = isInside((double)var7, (double)var8, var2, var13, var22, var14) && isInside((double)var7, (double)var8, var34, var35, var33, var36);
               int var38 = var24 ? -2534577 : -14694537;
               P20n4kRenderUtil.fillRoundedRect(var1, (float)var34, (float)var35, (float)var33, (float)var36, 5.0F, var37 ? brighten(var38) : var38);
               P20n4kRenderUtil.drawCenteredText(var1, this.textRenderer, var24 ? "Usuń" : "+ Dodaj", (float)var34 + (float)var33 * 0.5F, (float)var35 + 4.5F, 0.78F, -657670, false);
               this.addClippedZone(var2, var13, var22, var14, var34, var35, var33, var36, () -> {
                  if (var24) {
                     FriendManager.removeFriend(var25);
                     P20n4kConfig.save();
                     this.showNotice("Usunięto znajomego: " + var25);
                  } else {
                     FriendManager.addFriend(var25);
                     P20n4kConfig.save();
                     this.showNotice("Dodano znajomego: " + var25);
                  }

               });
            }
         }

         if (var9) {
            var1.disableScissor();
         }

         if (this.friendMaxScroll > 0.5F) {
            this.drawScrollbar(var1, var2 + var4 - 4, var13, 4, var14, this.friendScroll, this.friendMaxScroll, var21, var6);
         }

      }
   }

   private void addFriendFromField() {
      if (this.friendField != null) {
         String var1 = this.friendField.getText().trim();
         if (var1.isEmpty()) {
            this.showNotice("Wpisz nick gracza!");
         } else {
            if (FriendManager.addFriend(var1)) {
               P20n4kConfig.save();
               this.showNotice("Dodano znajomego: " + var1);
            } else {
               this.showNotice(var1 + " jest już na liście Friends");
            }

            this.friendField.setText("");
         }
      }
   }

   private void renderSocialCard(net.minecraft.client.gui.DrawContext var1, int var2, int var3, int var4, int var5, String var6, String var7, String var8, int var9, int var10, int var11, Runnable var12) {
      boolean var13 = isInside((double)var10, (double)var11, var2, var3, var4, var5);
      P20n4kRenderUtil.fillRoundedRect(var1, (float)var2, (float)var3, (float)var4, (float)var5, 8.0F, var13 ? -15000281 : -15592678);
      P20n4kRenderUtil.drawRoundedBorder(var1, (float)var2, (float)var3, (float)var4, (float)var5, 8.0F, 1.0F, var13 ? var9 : P20n4kRenderUtil.lerpColor(-14143160, var9, 0.45F));
      P20n4kRenderUtil.fillCircle(var1, (float)var2 + 14.0F, (float)var3 + 16.0F, 4.0F, var9);
      P20n4kRenderUtil.drawText(var1, this.textRenderer, var6, (float)(var2 + 23), (float)(var3 + 12), 1.0F, -657670, false);
      P20n4kRenderUtil.drawText(var1, this.textRenderer, var7, (float)(var2 + 10), (float)(var3 + 26), 0.95F, var9, false);
      P20n4kRenderUtil.drawText(var1, this.textRenderer, var8, (float)(var2 + 10), (float)(var3 + 40), 0.78F, -8551790, false);
      this.clickZones.add(new ClickableZone(var2, var3, var4, var5, var12));
   }

   private void renderHudToggleCard(net.minecraft.client.gui.DrawContext var1, int var2, int var3, int var4, int var5, String var6, boolean var7, int var8, int var9, Runnable var10) {
      boolean var11 = isInside((double)var8, (double)var9, var2, var3, var4, var5);
      P20n4kRenderUtil.fillRoundedRect(var1, (float)var2, (float)var3, (float)var4, (float)var5, 7.0F, var11 ? -15000281 : -15592678);
      P20n4kRenderUtil.drawRoundedBorder(var1, (float)var2, (float)var3, (float)var4, (float)var5, 7.0F, 1.0F, var11 ? -11575939 : -14143160);
      P20n4kRenderUtil.drawText(var1, this.textRenderer, var6, (float)(var2 + 10), (float)(var3 + 8), 0.88F, var7 ? -657670 : -4933436, false);
      byte var12 = 44;
      byte var13 = 16;
      int var14 = var2 + var4 - 9 - var12;
      int var15 = var3 + (var5 - var13) / 2;
      P20n4kRenderUtil.fillRoundedRect(var1, (float)var14, (float)var15, (float)var12, (float)var13, (float)var13 * 0.5F, var7 ? -14694537 : -13024681);
      if (var7) {
         P20n4kRenderUtil.drawText(var1, this.textRenderer, "ON", (float)var14 + 7.0F, (float)var15 + 4.5F, 0.8F, -657670, false);
      } else {
         P20n4kRenderUtil.drawText(var1, this.textRenderer, "OFF", (float)var14 + 18.0F, (float)var15 + 4.5F, 0.8F, -2827029, false);
      }

      float var16 = var7 ? (float)(var14 + var12) - 8.0F : (float)var14 + 8.0F;
      P20n4kRenderUtil.fillCircle(var1, var16, (float)var15 + (float)var13 * 0.5F, 5.0F, -657670);
      this.clickZones.add(new ClickableZone(var2, var3, var4, var5, var10));
   }

   private void drawTabBackground(net.minecraft.client.gui.DrawContext var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      boolean var8 = isInside((double)var6, (double)var7, var2, var3, var4, var5);
      P20n4kRenderUtil.fillRoundedRect(var1, (float)var2, (float)var3, (float)var4, (float)var5, 6.0F, var8 ? -15000281 : -15592678);
      P20n4kRenderUtil.drawRoundedBorder(var1, (float)var2, (float)var3, (float)var4, (float)var5, 6.0F, 0.9F, -13879987);
   }

   private void drawTabLabel(net.minecraft.client.gui.DrawContext var1, int var2, int var3, int var4, int var5, String var6, boolean var7, Runnable var8) {
      P20n4kRenderUtil.drawCenteredText(var1, this.textRenderer, var6, (float)var2 + (float)var4 * 0.5F, (float)var3 + 6.0F, 0.86F, var7 ? -657670 : -4933436, false);
      this.clickZones.add(new ClickableZone(var2, var3, var4, var5, var8));
   }

   private void drawPillButton(net.minecraft.client.gui.DrawContext var1, int var2, int var3, int var4, int var5, String var6, int var7, int var8, int var9, Runnable var10) {
      boolean var11 = isInside((double)var8, (double)var9, var2, var3, var4, var5);
      int var12 = var11 ? -15000281 : -15592678;
      P20n4kRenderUtil.fillRoundedRect(var1, (float)var2, (float)var3, (float)var4, (float)var5, 6.0F, var12);
      P20n4kRenderUtil.drawRoundedBorder(var1, (float)var2, (float)var3, (float)var4, (float)var5, 6.0F, 1.0F, var11 ? var7 : P20n4kRenderUtil.lerpColor(-14143160, var7, 0.55F));
      P20n4kRenderUtil.drawCenteredText(var1, this.textRenderer, var6, (float)var2 + (float)var4 * 0.5F, (float)var3 + ((float)var5 - 7.0F) * 0.5F, 0.84F, -657670, false);
      this.clickZones.add(new ClickableZone(var2, var3, var4, var5, var10));
   }

   private void addClippedZone(int var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8, Runnable var9) {
      int var10 = Math.max(var1, var5);
      int var11 = Math.max(var2, var6);
      int var12 = Math.min(var1 + var3, var5 + var7);
      int var13 = Math.min(var2 + var4, var6 + var8);
      if (var12 > var10 && var13 > var11) {
         this.clickZones.add(new ClickableZone(var10, var11, var12 - var10, var13 - var11, var9));
      }

   }

   private void openModuleSettings(ClientModule var1) {
      this.listeningModule = null;
      this.editingModule = var1;
      this.settingScroll = 0.0F;
      this.settingScrollTarget = 0.0F;
      this.draggingSlider = null;
   }

   private void switchTab(Tab var1) {
      this.listeningModule = null;
      this.listeningExtraKey = null;
      this.listeningExtraLabel = null;
      this.editingModule = null;
      this.draggingSlider = null;
      this.activeTab = var1;
      if (this.searchField != null) {
         this.searchField.setVisible(var1 == P20n4kClientScreen.Tab.MODULES);
         if (var1 != P20n4kClientScreen.Tab.MODULES) {
            this.searchField.setFocused(false);
         }
      }

      if (this.bioField != null) {
         this.bioField.setVisible(var1 == P20n4kClientScreen.Tab.ABOUT);
      }

      if (this.friendField != null) {
         this.friendField.setVisible(var1 == P20n4kClientScreen.Tab.FRIENDS);
      }

      if (this.configNameField != null) {
         this.configNameField.setVisible(var1 == P20n4kClientScreen.Tab.MODS_CFG);
      }

   }

   private void saveBioFromField() {
      if (this.bioField != null) {
         String var1 = this.bioField.getText().trim();
         if (!var1.isEmpty()) {
            P20n4kClientState.selfDescription = var1;
         }
      }

   }

   private void openSocialLink(String var1, String var2) {
      if (this.client != null) {
         this.client.keyboard.setClipboard(var1);
         this.showNotice(var2);
         this.client.setScreen(new net.minecraft.client.gui.screen.ConfirmLinkScreen((var2x) -> {
            if (var2x) {
               net.minecraft.util.Util.getOperatingSystem().open(var1);
            }

            if (this.client != null) {
               this.client.setScreen(this);
            }

         }, var1, true));
      }
   }

   private void showNotice(String var1) {
      this.statusNotice = var1;
      this.statusNoticeUntilMs = System.currentTimeMillis() + 3000L;
   }

   private void playClickSound() {
      if (this.client != null) {
         this.client.getSoundManager().play(net.minecraft.client.sound.PositionedSoundInstance.master(net.minecraft.sound.SoundEvents.UI_BUTTON_CLICK, 1.0F));
      }

   }

   public boolean mouseScrolled(double var1, double var3, double p20h, double var5) {
      if (isInside(var1, var3, this.lastBodyX, this.lastBodyY, this.lastBodyW, this.lastBodyH)) {
         float var7 = (float)(-var5 * (double)22.0F);
         if (this.activeTab == P20n4kClientScreen.Tab.MODULES) {
            if (this.editingModule != null) {
               this.settingScrollTarget = Math.max(0.0F, Math.min(this.settingMaxScroll, this.settingScrollTarget + var7));
               return true;
            }

            for(int var8 = 0; var8 < 3; ++var8) {
               if (isInside(var1, var3, this.colBounds[var8][0], this.colBounds[var8][1], this.colBounds[var8][2], this.colBounds[var8][3])) {
                  this.colScrollTarget[var8] = Math.max(0.0F, Math.min(this.colMaxScroll[var8], this.colScrollTarget[var8] + var7));
                  return true;
               }
            }

            return true;
         }

         if (this.activeTab == P20n4kClientScreen.Tab.FRIENDS) {
            this.friendScrollTarget = Math.max(0.0F, Math.min(this.friendMaxScroll, this.friendScrollTarget + var7));
            return true;
         }
      }

      return super.mouseScrolled(var1, var3, p20h, var5);
   }

   public boolean mouseClicked(double var1, double var3, int var5) {
      if (this.listeningExtraKey != null && var5 != 0) {
         this.listeningExtraKey.setBoundKey(net.minecraft.client.util.InputUtil.Type.MOUSE.createFromCode(var5));
         net.minecraft.client.option.KeyBinding.updateKeysByCode();
         if (this.client != null) {
            this.client.options.write();
         }

         String var9 = this.listeningExtraKey.getBoundKeyLocalizedText().getString().toUpperCase();
         this.showNotice("Przypisano [" + var9 + "] do " + this.listeningExtraLabel);
         this.playClickSound();
         this.listeningExtraKey = null;
         this.listeningExtraLabel = null;
         return true;
      } else if (this.listeningModule != null && var5 != 0) {
         this.listeningModule.getKeyBinding().setBoundKey(net.minecraft.client.util.InputUtil.Type.MOUSE.createFromCode(var5));
         if (this.listeningModule == P20n4kClientState.AUTO_CLICKER) {
            this.listeningModule.setEnabled(true);
            P20n4kConfig.save();
         }

         net.minecraft.client.option.KeyBinding.updateKeysByCode();
         if (this.client != null) {
            this.client.options.write();
         }

         String var10001 = this.listeningModule.getBoundKeyShortLabel();
         this.showNotice("Przypisano [" + var10001 + "] do " + this.listeningModule.getName());
         this.playClickSound();
         this.listeningModule = null;
         return true;
      } else {
         if (var5 == 0) {
            if (this.searchField != null && !this.searchField.isMouseOver(var1, var3)) {
               this.searchField.setFocused(false);
            }

            for(ClickableZone var7 : this.clickZones) {
               if (isInside(var1, var3, var7.x, var7.y, var7.width, var7.height)) {
                  this.playClickSound();
                  var7.action.run();
                  return true;
               }
            }
         } else if (var5 == 1 && this.activeTab == P20n4kClientScreen.Tab.MODULES && this.editingModule == null) {
            for(ClickableZone var10 : this.rightClickZones) {
               if (isInside(var1, var3, var10.x, var10.y, var10.width, var10.height)) {
                  this.playClickSound();
                  var10.action.run();
                  return true;
               }
            }
         }

         this.listeningModule = null;
         return super.mouseClicked(var1, var3, var5);
      }
   }

   public boolean mouseDragged(double var1, double var3, int var5, double var6, double var8) {
      if (var5 == 0 && this.draggingSlider != null && this.draggingSliderW > 0) {
         this.draggingSlider.setFromNormalized((float)((var1 - (double)this.draggingSliderX) / (double)this.draggingSliderW));
         return true;
      } else {
         return super.mouseDragged(var1, var3, var5, var6, var8);
      }
   }

   public boolean mouseReleased(double var1, double var3, int var5) {
      if (var5 == 0 && this.draggingSlider != null) {
         this.draggingSlider = null;
         P20n4kConfig.save();
         return true;
      } else {
         return super.mouseReleased(var1, var3, var5);
      }
   }

   public boolean keyPressed(int var1, int var2, int var3) {
      if (this.listeningExtraKey != null) {
         if (var1 != 256 && var1 != 261 && var1 != 259) {
            this.listeningExtraKey.setBoundKey(net.minecraft.client.util.InputUtil.fromKeyCode(var1, var2));
            String var4 = this.listeningExtraKey.getBoundKeyLocalizedText().getString().toUpperCase();
            this.showNotice("Przypisano [" + var4 + "] do " + this.listeningExtraLabel);
         } else {
            this.listeningExtraKey.setBoundKey(net.minecraft.client.util.InputUtil.UNKNOWN_KEY);
            this.showNotice("Wyczyszczono klawisz: " + this.listeningExtraLabel);
         }

         net.minecraft.client.option.KeyBinding.updateKeysByCode();
         if (this.client != null) {
            this.client.options.write();
         }

         this.playClickSound();
         this.listeningExtraKey = null;
         this.listeningExtraLabel = null;
         return true;
      } else if (this.listeningModule == null) {
         if (this.searchField != null && this.searchField.isFocused()) {
            if (var1 == 256) {
               this.searchField.setFocused(false);
               return true;
            } else {
               return super.keyPressed(var1, var2, var3);
            }
         } else if (this.bioField != null && this.bioField.isFocused()) {
            if (var1 == 257) {
               this.saveBioFromField();
               P20n4kConfig.save();
               this.showNotice("Zapisano Self Description!");
               return true;
            } else if (var1 == 256) {
               this.close();
               return true;
            } else {
               return super.keyPressed(var1, var2, var3);
            }
         } else if (this.friendField != null && this.friendField.isFocused()) {
            if (var1 == 257) {
               this.addFriendFromField();
               return true;
            } else if (var1 == 256) {
               this.close();
               return true;
            } else {
               return super.keyPressed(var1, var2, var3);
            }
         } else if (var1 == 256 && this.editingModule != null) {
            this.editingModule = null;
            this.draggingSlider = null;
            this.playClickSound();
            return true;
         } else if (P20n4kClientState.OPEN_MENU_KEY.matchesKey(var1, var2)) {
            this.close();
            return true;
         } else {
            return super.keyPressed(var1, var2, var3);
         }
      } else {
         if (var1 != 256 && var1 != 261 && var1 != 259) {
            this.listeningModule.getKeyBinding().setBoundKey(net.minecraft.client.util.InputUtil.fromKeyCode(var1, var2));
            if (this.listeningModule == P20n4kClientState.AUTO_CLICKER) {
               this.listeningModule.setEnabled(true);
               P20n4kConfig.save();
            }

            String var10001 = this.listeningModule.getBoundKeyShortLabel();
            this.showNotice("Przypisano [" + var10001 + "] do " + this.listeningModule.getName());
         } else {
            this.listeningModule.getKeyBinding().setBoundKey(net.minecraft.client.util.InputUtil.UNKNOWN_KEY);
            this.showNotice("Wyczyszczono klawisz dla " + this.listeningModule.getName());
         }

         net.minecraft.client.option.KeyBinding.updateKeysByCode();
         if (this.client != null) {
            this.client.options.write();
         }

         this.playClickSound();
         this.listeningModule = null;
         return true;
      }
   }

   private static boolean isInside(double var0, double var2, int var4, int var5, int var6, int var7) {
      return var0 >= (double)var4 && var0 < (double)(var4 + var6) && var2 >= (double)var5 && var2 < (double)(var5 + var7);
   }

   private static int brighten(int var0) {
      int var1 = var0 >>> 24 & 255;
      int var2 = Math.min(255, (var0 >>> 16 & 255) + 22);
      int var3 = Math.min(255, (var0 >>> 8 & 255) + 22);
      int var4 = Math.min(255, (var0 & 255) + 22);
      return var1 << 24 | var2 << 16 | var3 << 8 | var4;
   }

   private static record ClickableZone(int x, int y, int width, int height, Runnable action) {
   }

   private static enum ModuleCategory {
      ALL("Wszystkie"),
      COMBAT("Walka"),
      VISUAL("Visuals & Audio"),
      UTILITY("Utility");

      private final String label;

      private ModuleCategory(String var3) {
         this.label = var3;
      }

      public String getLabel() {
         return this.label;
      }

      // $FF: synthetic method
      private static ModuleCategory[] $values() {
         return new ModuleCategory[]{ALL, COMBAT, VISUAL, UTILITY};
      }
   }

   private static enum Tab {
      MODULES,
      HUD,
      FRIENDS,
      MODS_CFG,
      ABOUT;

      // $FF: synthetic method
      private static Tab[] $values() {
         return new Tab[]{MODULES, HUD, FRIENDS, MODS_CFG, ABOUT};
      }
   }
}
