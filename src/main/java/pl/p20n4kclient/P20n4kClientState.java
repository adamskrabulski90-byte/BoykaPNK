package pl.p20n4kclient;

import java.util.List;
import java.util.Map;
import net.minecraft.util.Formatting;
import net.minecraft.text.Text;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.MutableText;
import net.minecraft.client.util.InputUtil.Type;
import pl.p20n4kclient.mixin.KeyBindingAccessor;
import pl.p20n4kclient.modules.AhkScriptLogic;
import pl.p20n4kclient.modules.AntiDuelowkaLogic;
import pl.p20n4kclient.modules.AntyKostkaLogic;
import pl.p20n4kclient.modules.ArmorDuraLogic;
import pl.p20n4kclient.modules.AutoClickerLogic;
import pl.p20n4kclient.modules.AutoPaintLogic;
import pl.p20n4kclient.modules.AutoTotemLogic;
import pl.p20n4kclient.modules.CombatVisualsLogic;
import pl.p20n4kclient.modules.DeathClownLogic;
import pl.p20n4kclient.modules.DuelWinLogic;
import pl.p20n4kclient.modules.ElytraAlertLogic;
import pl.p20n4kclient.modules.FastBreakLogic;
import pl.p20n4kclient.modules.FluidTakenAlertLogic;
import pl.p20n4kclient.modules.FreecamLogic;
import pl.p20n4kclient.modules.KillAnimationLogic;
import pl.p20n4kclient.modules.KillSoundLogic;
import pl.p20n4kclient.modules.KoparkaLeverLogic;
import pl.p20n4kclient.modules.P20n4kAudioUtil;
import pl.p20n4kclient.modules.ServerJoinLogic;
import pl.p20n4kclient.modules.SpotifyLogic;
import pl.p20n4kclient.modules.TracersRenderer;
import pl.p20n4kclient.modules.TrapDetectorLogic;
import pl.p20n4kclient.modules.WaterStealerLogic;
import pl.p20n4kclient.settings.ActionSetting;
import pl.p20n4kclient.settings.BooleanSetting;
import pl.p20n4kclient.settings.EnumSetting;
import pl.p20n4kclient.settings.FloatSetting;
import pl.p20n4kclient.ui.FontStyle;
import pl.p20n4kclient.ui.HudTheme;
import pl.p20n4kclient.ui.P20n4kHudEditorScreen;

public final class P20n4kClientState {
   private static final String CUSTOM_CATEGORY = "key.categories.p20n4kclient";
   public static final String CATEGORY = registerCategory("key.categories.p20n4kclient");
   public static final String DEFAULT_SELF_DESCRIPTION = "p20n4k client 1.20.1 — autorski klient PvP by p20n4k. Cobweb, Auto Lever, FastPlace, FastBreak, NameTags, Tracers i Freecam.";
   public static final net.minecraft.client.option.KeyBinding OPEN_MENU_KEY;
   public static final ClientModule NO_SELF_COBWEB;
   public static final ClientModule BREAK_THROUGH;
   public static final ClientModule LEVER_THROUGH;
   public static final ClientModule WATER_THROUGH_COBWEB;
   public static final ClientModule AUTO_DRIP;
   public static final BooleanSetting AUTO_DRIP_ONLY_OPEN;
   public static final ClientModule COBWEB_PLACER;
   public static final BooleanSetting COBWEB_PLACER_THROUGH_COBWEBS;
   public static final ClientModule KOPARKA_LEVER;
   public static final ClientModule FAST_PLACE;
   public static final FloatSetting FAST_PLACE_BLOCK_SPEED;
   public static final FloatSetting FAST_PLACE_LEVER_SPEED;
   public static final BooleanSetting FAST_PLACE_BLOCKS;
   public static final BooleanSetting FAST_PLACE_LEVERS;
   public static final BooleanSetting FAST_PLACE_FRAME;
   public static final BooleanSetting FAST_PLACE_ANTI_KICK;
   public static final ClientModule NAME_TAGS;
   public static final FloatSetting NAME_TAGS_DISTANCE;
   public static final FloatSetting NAME_TAGS_SCALE;
   public static final BooleanSetting NAME_TAGS_HP;
   public static final BooleanSetting NAME_TAGS_SHOW_DIST;
   public static final BooleanSetting NAME_TAGS_PING;
   public static final BooleanSetting NAME_TAGS_ARMOR;
   public static final BooleanSetting NAME_TAGS_SELF;
   public static final BooleanSetting NAME_TAGS_ROUNDED_BG;
   public static final ClientModule TRACERS;
   public static final FloatSetting TRACERS_DISTANCE;
   public static final FloatSetting TRACERS_THICKNESS;
   public static final FloatSetting TRACERS_OPACITY;
   public static final EnumSetting<TracersRenderer.TracerStyle> TRACERS_STYLE;
   public static final EnumSetting<TracersRenderer.TracerOrigin> TRACERS_ORIGIN;
   public static final EnumSetting<TracersRenderer.TracerTarget> TRACERS_TARGET;
   public static final BooleanSetting TRACERS_DISTANCE_COLOR;
   public static final BooleanSetting TRACERS_INVISIBLES;
   public static final ClientModule NO_PUSH;
   public static final BooleanSetting NO_PUSH_ENTITIES;
   public static final BooleanSetting NO_PUSH_FLUIDS;
   public static final BooleanSetting NO_PUSH_BLOCKS;
   public static final ClientModule FAST_BREAK;
   public static final EnumSetting<FastBreakLogic.FastBreakMode> FAST_BREAK_MODE;
   public static final FloatSetting FAST_BREAK_SPEED;
   public static final FloatSetting FAST_BREAK_DAMAGE;
   public static final FloatSetting FAST_BREAK_DELAY;
   public static final BooleanSetting FAST_BREAK_ONLY_PICKAXE;
   public static final ClientModule FREECAM;
   public static final FloatSetting FREECAM_SPEED;
   public static final FloatSetting FREECAM_SPRINT_MULT;
   public static final BooleanSetting FREECAM_RENDER_SELF;
   public static final BooleanSetting FREECAM_DISABLE_CULLING;
   public static final ClientModule AUTO_PAINT;
   public static final FloatSetting AUTO_PAINT_RANGE;
   public static final EnumSetting<AutoPaintLogic.AutoPaintTargetMode> AUTO_PAINT_MODE;
   public static final FloatSetting AUTO_PAINT_DELAY;
   public static final BooleanSetting AUTO_PAINT_SPAM;
   public static final BooleanSetting AUTO_PAINT_SWAP;
   public static final BooleanSetting AUTO_PAINT_RESTORE_SLOT;
   public static final BooleanSetting AUTO_PAINT_ROTATE;
   public static final BooleanSetting AUTO_PAINT_NO_SELF;
   public static final ClientModule AUTO_CLICKER;
   public static final FloatSetting AUTO_CLICKER_CPS;
   public static final EnumSetting<AutoClickerLogic.AutoClickMouseButton> AUTO_CLICKER_BUTTON;
   public static final EnumSetting<AutoClickerLogic.AutoClickSlot> AUTO_CLICKER_SLOT;
   public static final EnumSetting<AutoClickerLogic.AutoClickTriggerMode> AUTO_CLICKER_TRIGGER;
   public static final BooleanSetting AUTO_CLICKER_RESTORE_SLOT;
   public static final FloatSetting AUTO_CLICKER_JITTER;
   public static final BooleanSetting AUTO_CLICKER_ANTI_KICK;
   public static final ClientModule AHK_SCRIPTS;
   public static final ActionSetting AHK_OPEN_NOTEPAD;
   public static final ActionSetting AHK_RELOAD_SCRIPT;
   public static final BooleanSetting AHK_IN_GAME_ONLY;
   public static final ClientModule PAINT_THROUGH;
   public static final BooleanSetting PAINT_THROUGH_COBWEBS;
   public static final ClientModule BACK_KNOCK;
   public static final BooleanSetting BACK_KNOCK_ONLY_ENCHANT;
   public static final FloatSetting BACK_KNOCK_ANGLE;
   public static final BooleanSetting BACK_KNOCK_SILENT;
   public static final ClientModule FRIENDS;
   public static final BooleanSetting FRIENDS_PROTECT;
   public static final BooleanSetting FRIENDS_GREEN;
   public static final BooleanSetting FRIENDS_MIDCLICK;
   public static final ClientModule TARGET_VISUALS;
   public static final EnumSetting<CombatVisualsLogic.VisualStyle> TARGET_VISUALS_STYLE;
   public static final EnumSetting<CombatVisualsLogic.VisualColorMode> TARGET_VISUALS_COLOR;
   public static final FloatSetting TARGET_VISUALS_SPEED;
   public static final FloatSetting TARGET_VISUALS_RADIUS;
   public static final FloatSetting TARGET_VISUALS_DURATION;
   public static final BooleanSetting TARGET_VISUALS_PARTICLES;
   public static final BooleanSetting TARGET_VISUALS_PLAYERS_ONLY;
   public static final ClientModule KILL_SOUND;
   public static final EnumSetting<KillSoundLogic.KillSoundStyle> KILL_SOUND_STYLE;
   public static final FloatSetting KILL_SOUND_VOLUME;
   public static final BooleanSetting KILL_SOUND_PLAYERS_ONLY;
   public static final BooleanSetting KILL_SOUND_ONLY_MY_HITS;
   public static final BooleanSetting KILL_SOUND_NOTICE;
   public static final ActionSetting KILL_SOUND_TEST;
   public static final ClientModule KILL_ANIMATION;
   public static final EnumSetting<KillAnimationLogic.KillAnimStyle> KILL_ANIMATION_STYLE;
   public static final BooleanSetting KILL_ANIMATION_ONLY_MY_HITS;
   public static final ActionSetting KILL_ANIMATION_TEST;
   public static final ClientModule DUEL_WIN;
   public static final BooleanSetting DUEL_WIN_MUSIC;
   public static final FloatSetting DUEL_WIN_VOLUME;
   public static final FloatSetting DUEL_WIN_START_SEC;
   public static final ActionSetting DUEL_WIN_TEST;
   public static final ClientModule SPOTIFY_HUD;
   public static final EnumSetting<SpotifyLogic.SpotifySource> SPOTIFY_SOURCE;
   public static final EnumSetting<SpotifyLogic.SpotifyColorStyle> SPOTIFY_COLOR_STYLE;
   public static final BooleanSetting SPOTIFY_SHOW_PROGRESS;
   public static final BooleanSetting SPOTIFY_SHOW_PAUSED;
   public static final ActionSetting SPOTIFY_RECONNECT;
   public static final ActionSetting SPOTIFY_OPEN;
   public static final ActionSetting SPOTIFY_MOVE_HUD;
   public static final ClientModule TRAP_DETECTOR;
   public static final FloatSetting TRAP_DETECTOR_RADIUS;
   public static final FloatSetting TRAP_DETECTOR_MIN_BLOCKS;
   public static final BooleanSetting TRAP_DETECTOR_WAYPOINT;
   public static final BooleanSetting TRAP_DETECTOR_VOICE;
   public static final BooleanSetting TRAP_DETECTOR_NOTICE;
   public static final ClientModule ELYTRA_ALERT;
   public static final FloatSetting ELYTRA_ALERT_RADIUS;
   public static final BooleanSetting ELYTRA_ALERT_VOICE;
   public static final BooleanSetting ELYTRA_ALERT_IGNORE_FRIENDS;
   public static final BooleanSetting ELYTRA_ALERT_NOTICE;
   public static final ClientModule WATER_STEALER;
   public static final BooleanSetting WATER_STEALER_AUTO_SWAP;
   public static final FloatSetting WATER_STEALER_RANGE;
   public static final ClientModule ANTI_DUELOWKA;
   public static final BooleanSetting ANTI_DUELOWKA_BLOCK;
   public static final BooleanSetting ANTI_DUELOWKA_BODY_BLOCK;
   public static final BooleanSetting ANTI_DUELOWKA_NOTICE;
   public static final ClientModule AUTO_TOTEM;
   public static final FloatSetting AUTO_TOTEM_HEALTH;
   public static final BooleanSetting AUTO_TOTEM_INCLUDE_ABSORPTION;
   public static final BooleanSetting AUTO_TOTEM_RESTORE;
   public static final net.minecraft.client.option.KeyBinding ANTY_KOSTKA_SAVE_KEY;
   public static final net.minecraft.client.option.KeyBinding ANTY_KOSTKA_SORT_KEY;
   public static final ClientModule ANTY_KOSTKA;
   public static final FloatSetting ANTY_KOSTKA_DELAY;
   public static final ActionSetting ANTY_KOSTKA_SAVE_ACTION;
   public static final ActionSetting ANTY_KOSTKA_SORT_ACTION;
   public static final ClientModule DEATH_CLOWN;
   public static final BooleanSetting DEATH_CLOWN_VOICE;
   public static final ActionSetting DEATH_CLOWN_TEST;
   public static final ClientModule FLUID_TAKEN_ALERT;
   public static final BooleanSetting FLUID_TAKEN_VOICE;
   public static final BooleanSetting FLUID_TAKEN_NOTICE;
   public static final BooleanSetting FLUID_TAKEN_IGNORE_SELF;
   public static final FloatSetting FLUID_TAKEN_VOLUME;
   public static final ActionSetting FLUID_TAKEN_TEST;
   public static final ClientModule SERVER_JOIN_ALERT;
   public static final BooleanSetting SERVER_JOIN_VOICE;
   public static final BooleanSetting SERVER_JOIN_ANIM;
   public static final ActionSetting SERVER_JOIN_TEST;
   public static final ClientModule ARMOR_DURA_ALERT;
   public static final FloatSetting ARMOR_DURA_WARN;
   public static final FloatSetting ARMOR_DURA_CRIT;
   public static final BooleanSetting ARMOR_DURA_RED_HIGHLIGHT;
   public static final BooleanSetting ARMOR_DURA_VOICE;
   public static final BooleanSetting ARMOR_DURA_NOTICE;
   public static final BooleanSetting ARMOR_DURA_IGNORE_FRIENDS;
   public static final FloatSetting ARMOR_DURA_RANGE;
   public static final FloatSetting ARMOR_DURA_VOLUME;
   private static final List<ClientModule> MODULES;
   private static final List<net.minecraft.client.option.KeyBinding> ALL_KEYS;
   public static final FloatSetting HUD_SCALE;
   public static boolean hudEnabled;
   public static boolean showWatermark;
   public static boolean showArrayList;
   public static boolean showDisabledInHud;
   public static boolean showSocialsOnHud;
   public static boolean showStatsOnHud;
   public static boolean actionBarNotifications;
   public static HudTheme hudTheme;
   public static FontStyle fontStyle;
   public static String selfDescription;
   public static boolean rememberActivation;
   private static final long RUNTIME_SEED;
   private static final long UNLOCK_SECRET = 9100413452479851541L;
   private static long unlockState;
   public static float watermarkX;
   public static float watermarkY;
   public static float arrayListX;
   public static float arrayListY;
   public static float spotifyX;
   public static float spotifyY;

   private P20n4kClientState() {
   }

   public static boolean isActivated() {
      return (unlockState ^ RUNTIME_SEED) == 9100413452479851541L;
   }

   public static void setActivated(boolean var0) {
      unlockState = var0 ? RUNTIME_SEED ^ 9100413452479851541L : RUNTIME_SEED;
   }

   private static String registerCategory(String var0) {
      try {
         Map var1 = KeyBindingAccessor.getCategoryOrderMap();
         if (!var1.containsKey(var0)) {
            int var2 = 0;

            for(Integer var4 : (Iterable<Integer>)(Iterable<?>)var1.values()) {
               if (var4 != null && var4 > var2) {
                  var2 = var4;
               }
            }

            var1.put(var0, var2 + 1);
         }

         return var0;
      } catch (Throwable var5) {
         return "key.categories.gameplay";
      }
   }

   public static List<ClientModule> getModules() {
      return MODULES;
   }

   public static List<net.minecraft.client.option.KeyBinding> getAllKeyBindings() {
      return ALL_KEYS;
   }

   public static void resetHudPositions() {
      watermarkX = 0.01F;
      watermarkY = 0.02F;
      arrayListX = 0.99F;
      arrayListY = 0.02F;
      spotifyX = 0.01F;
      spotifyY = 0.22F;
      P20n4kConfig.save();
   }

   public static void toggleModule(ClientModule var0, net.minecraft.client.MinecraftClient var1, boolean var2) {
      boolean var3 = var0.toggle();
      P20n4kConfig.save();
      if (var2 && actionBarNotifications && var1 != null && var1.player != null) {
         net.minecraft.text.MutableText var4 = net.minecraft.text.Text.literal("p20n4k » ").formatted(net.minecraft.util.Formatting.LIGHT_PURPLE).append(net.minecraft.text.Text.literal(var0.getName() + ": ").formatted(net.minecraft.util.Formatting.WHITE)).append(var3 ? net.minecraft.text.Text.literal("ON").formatted(net.minecraft.util.Formatting.GREEN) : net.minecraft.text.Text.literal("OFF").formatted(net.minecraft.util.Formatting.RED));
         var1.player.sendMessage(var4, true);
      }

   }

   public static void sendCombinedToggleNotice(List<ClientModule> var0, net.minecraft.client.MinecraftClient var1) {
      if (actionBarNotifications && var1 != null && var1.player != null && !var0.isEmpty()) {
         if (var0.size() == 1) {
            ClientModule var5 = (ClientModule)var0.get(0);
            net.minecraft.text.MutableText var6 = net.minecraft.text.Text.literal("p20n4k » ").formatted(net.minecraft.util.Formatting.LIGHT_PURPLE).append(net.minecraft.text.Text.literal(var5.getName() + ": ").formatted(net.minecraft.util.Formatting.WHITE)).append(var5.isEnabled() ? net.minecraft.text.Text.literal("ON").formatted(net.minecraft.util.Formatting.GREEN) : net.minecraft.text.Text.literal("OFF").formatted(net.minecraft.util.Formatting.RED));
            var1.player.sendMessage(var6, true);
         } else {
            net.minecraft.text.MutableText var2 = net.minecraft.text.Text.literal("p20n4k » ").formatted(net.minecraft.util.Formatting.LIGHT_PURPLE);

            for(int var3 = 0; var3 < var0.size(); ++var3) {
               ClientModule var4 = (ClientModule)var0.get(var3);
               if (var3 > 0) {
                  var2.append(net.minecraft.text.Text.literal("  |  ").formatted(net.minecraft.util.Formatting.DARK_GRAY));
               }

               var2.append(net.minecraft.text.Text.literal(var4.getName() + ": ").formatted(net.minecraft.util.Formatting.WHITE)).append(var4.isEnabled() ? net.minecraft.text.Text.literal("ON").formatted(net.minecraft.util.Formatting.GREEN) : net.minecraft.text.Text.literal("OFF").formatted(net.minecraft.util.Formatting.RED));
            }

            var1.player.sendMessage(var2, true);
         }
      }
   }

   public static void setAllModulesEnabled(boolean var0) {
      for(ClientModule var2 : MODULES) {
         var2.setEnabled(var0);
      }

      P20n4kConfig.save();
   }

   static {
      OPEN_MENU_KEY = new net.minecraft.client.option.KeyBinding("key.p20n4kclient.menu", net.minecraft.client.util.InputUtil.Type.KEYSYM, 344, CATEGORY);
      NO_SELF_COBWEB = new ClientModule("no_self_cobweb", "No Self Cobweb", "Blokuje stawianie cobweba we własnym hitboxie", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.noselfcobweb", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), true, (Runnable)null);
      BREAK_THROUGH = new ClientModule("break_through", "Break Through", "Kopanie bloków kilofem przez hitboxy graczy", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.breakthrough", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), true, (Runnable)null);
      LEVER_THROUGH = new ClientModule("lever_through", "Przez Dźwignie", "Kopie, stawia i bije przez hitbox dźwigni (z mieczem działa normalnie)", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.leverthrough", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), true, (Runnable)null);
      WATER_THROUGH_COBWEB = new ClientModule("water_through_cobweb", "Woda Przez Cobweb", "Puste wiaderko ignoruje hitbox cobweba i zbiera wodę za nim", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.waterthroughcobweb", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), true, (Runnable)null);
      AUTO_DRIP = new ClientModule("auto_drip", "Auto Drip", "Klikając dripem na trapdoora od razu go stawia i otwiera klapę", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.autodrip", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), true, (Runnable)null);
      AUTO_DRIP_ONLY_OPEN = (BooleanSetting)AUTO_DRIP.addSetting(new BooleanSetting("only_open", "Tylko otwieraj", "Nie zamyka klapy jeśli była już otwarta", true));
      COBWEB_PLACER = new ClientModule("cobweb_placer", "Cobweb Placer", "Stawianie cobwebów przez hitboxy innych graczy", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.cobwebplacer", net.minecraft.client.util.InputUtil.Type.KEYSYM, 71, CATEGORY), true, (Runnable)null);
      COBWEB_PLACER_THROUGH_COBWEBS = (BooleanSetting)COBWEB_PLACER.addSetting(new BooleanSetting("through_cobwebs", "Przez cobweby", "Pozwala stawiać cobweba na ścianie za innym cobwebem", false));
      KOPARKA_LEVER = new ClientModule("koparka_lever", "Auto Lever", "Auto-cobweb na wodę postawioną przez wroga", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.koparkalever", net.minecraft.client.util.InputUtil.Type.KEYSYM, 75, CATEGORY), true, KoparkaLeverLogic::clearPending);
      FAST_PLACE = new ClientModule("fast_place", "FastPlace", "Błyskawiczne stawianie bloków i klikanie dźwigni", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.fastplace", net.minecraft.client.util.InputUtil.Type.KEYSYM, 66, CATEGORY), true, (Runnable)null);
      FAST_PLACE_BLOCK_SPEED = (FloatSetting)FAST_PLACE.addSetting(new FloatSetting("block_speed", "Szybkość: Bloki", "Prędkość stawiania bloków w CPS (Anti-Kick max 24)", 5.0F, 60.0F, 1.0F, 24.0F, " CPS", false, true));
      FAST_PLACE_LEVER_SPEED = (FloatSetting)FAST_PLACE.addSetting(new FloatSetting("lever_speed", "Szybkość: Dźwignie", "Prędkość klikania i stawiania dźwigni w CPS", 1.0F, 60.0F, 1.0F, 15.0F, " CPS", false, true));
      FAST_PLACE_BLOCKS = (BooleanSetting)FAST_PLACE.addSetting(new BooleanSetting("work_on_blocks", "Działaj na bloki", "Przyspiesza stawianie zwykłych bloków", true));
      FAST_PLACE_LEVERS = (BooleanSetting)FAST_PLACE.addSetting(new BooleanSetting("work_on_levers", "Działaj na dźwignie", "Szybkie stawianie i przełączanie dźwigni", true));
      FAST_PLACE_FRAME = (BooleanSetting)FAST_PLACE.addSetting(new BooleanSetting("frame_place", "Ultra Fast (-1)", "Stawianie powyżej 20 CPS na klatkach (OFF = max 20 CPS)", true));
      FAST_PLACE_ANTI_KICK = (BooleanSetting)FAST_PLACE.addSetting(new BooleanSetting("anti_kick", "Anti-Kick (Limit pakietów)", "Limit max 24 CPS na serwerach, żeby nie wywalało za pakiety", true));
      NAME_TAGS = new ClientModule("nametags", "NameTags", "Czytelne nicki graczy z HP, dystansem, pingiem i zbroją", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.nametags", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), false, (Runnable)null);
      NAME_TAGS_DISTANCE = (FloatSetting)NAME_TAGS.addSetting(new FloatSetting("max_distance", "Maks. dystans", "Zasięg renderowania NameTags", 16.0F, 256.0F, 4.0F, 128.0F, "m", false, true));
      NAME_TAGS_SCALE = (FloatSetting)NAME_TAGS.addSetting(new FloatSetting("scale", "Skala", "Rozmiar tabliczek NameTags", 0.6F, 1.8F, 0.05F, 1.0F, "x", false, false));
      NAME_TAGS_HP = (BooleanSetting)NAME_TAGS.addSetting(new BooleanSetting("show_hp", "Pokaż HP", "Wyświetla punkty życia obok nicku", true));
      NAME_TAGS_SHOW_DIST = (BooleanSetting)NAME_TAGS.addSetting(new BooleanSetting("show_distance", "Pokaż dystans", "Wyświetla odległość w metrach", true));
      NAME_TAGS_PING = (BooleanSetting)NAME_TAGS.addSetting(new BooleanSetting("show_ping", "Pokaż ping", "Wyświetla opóźnienie (ms) gracza", true));
      NAME_TAGS_ARMOR = (BooleanSetting)NAME_TAGS.addSetting(new BooleanSetting("show_armor", "Pokaż zbroję i itemy", "Rysuje zbroję oraz itemy w rękach", true));
      NAME_TAGS_SELF = (BooleanSetting)NAME_TAGS.addSetting(new BooleanSetting("show_self", "Pokaż siebie (F5)", "Renderuje NameTag również nad Tobą", false));
      NAME_TAGS_ROUNDED_BG = (BooleanSetting)NAME_TAGS.addSetting(new BooleanSetting("rounded_bg", "Zaokrąglone tło", "Ciemne zaokrąglone tło pod nickiem", true));
      TRACERS = new ClientModule("tracers", "Tracers", "Linie prowadzące do graczy z regulacją zasięgu i wyglądu", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.tracers", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), false, (Runnable)null);
      TRACERS_DISTANCE = (FloatSetting)TRACERS.addSetting(new FloatSetting("max_distance", "Maks. dystans", "Maksymalna odległość wykrywania", 16.0F, 256.0F, 4.0F, 128.0F, "m", false, true));
      TRACERS_THICKNESS = (FloatSetting)TRACERS.addSetting(new FloatSetting("thickness", "Grubość linii", "Szerokość linii (0.2 = bardzo cienka)", 0.2F, 3.5F, 0.05F, 0.65F, "px", false, false));
      TRACERS_OPACITY = (FloatSetting)TRACERS.addSetting(new FloatSetting("opacity", "Przezroczystość", "Widoczność linii tracerów", 0.2F, 1.0F, 0.05F, 0.85F, "%", true, false));
      TRACERS_STYLE = (EnumSetting)TRACERS.addSetting(new EnumSetting<>("style", "Styl linii", "Wygląd linii (Prosta / Gradient / Przerywana)", TracersRenderer.TracerStyle.class, TracersRenderer.TracerStyle.SOLID, TracersRenderer.TracerStyle::getLabel));
      TRACERS_ORIGIN = (EnumSetting)TRACERS.addSetting(new EnumSetting<>("origin", "Punkt startowy", "Skąd wychodzą linie na ekranie", TracersRenderer.TracerOrigin.class, TracersRenderer.TracerOrigin.CENTER, TracersRenderer.TracerOrigin::getLabel));
      TRACERS_TARGET = (EnumSetting)TRACERS.addSetting(new EnumSetting<>("target", "Punkt celu", "Część ciała, na którą wskazuje linia", TracersRenderer.TracerTarget.class, TracersRenderer.TracerTarget.FEET, TracersRenderer.TracerTarget::getLabel));
      TRACERS_DISTANCE_COLOR = (BooleanSetting)TRACERS.addSetting(new BooleanSetting("distance_color", "Kolor wg dystansu", "Czerwony blisko, zielony daleko", true));
      TRACERS_INVISIBLES = (BooleanSetting)TRACERS.addSetting(new BooleanSetting("invisibles", "Niewidzialni", "Pokazuje linie także do niewidzialnych", true));
      NO_PUSH = new ClientModule("no_push", "NoPush", "Blokuje odpychanie przez graczy, wodę i bloki", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.nopush", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), false, (Runnable)null);
      NO_PUSH_ENTITIES = (BooleanSetting)NO_PUSH.addSetting(new BooleanSetting("entities", "Od graczy i mobów", "Gracze i moby nie mogą Cię przepychać", true));
      NO_PUSH_FLUIDS = (BooleanSetting)NO_PUSH.addSetting(new BooleanSetting("fluids", "Od wody i lawy", "Prąd wody/lawy nie przesuwa postaci", true));
      NO_PUSH_BLOCKS = (BooleanSetting)NO_PUSH.addSetting(new BooleanSetting("blocks", "Od bloków", "Blokuje wypychanie ze środka bloków", true));
      FAST_BREAK = new ClientModule("fast_break", "FastBreak", "Szybsze kopanie bloków jak w Doomsday (Mode, Speed, Damage, Delay)", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.fastbreak", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), false, (Runnable)null);
      FAST_BREAK_MODE = (EnumSetting)FAST_BREAK.addSetting(new EnumSetting<>("mode", "Mode", "Damage (próg %), Speed (mnożnik) lub Instant (Packet)", FastBreakLogic.FastBreakMode.class, FastBreakLogic.FastBreakMode.DAMAGE, FastBreakLogic.FastBreakMode::getLabel));
      FAST_BREAK_SPEED = (FloatSetting)FAST_BREAK.addSetting(new FloatSetting("speed", "Speed", "Mnożnik prędkości kopania w trybie Speed", 1.0F, 5.0F, 0.1F, 1.5F, "x", false, false));
      FAST_BREAK_DAMAGE = (FloatSetting)FAST_BREAK.addSetting(new FloatSetting("damage", "Break Damage", "Kończy kopanie przy wybranym % zniszczenia", 0.1F, 1.0F, 0.05F, 0.7F, "%", true, false));
      FAST_BREAK_DELAY = (FloatSetting)FAST_BREAK.addSetting(new FloatSetting("delay", "Delay", "Opóźnienie między kolejnymi blokami w tickach", 0.0F, 5.0F, 1.0F, 0.0F, "t", false, true));
      FAST_BREAK_ONLY_PICKAXE = (BooleanSetting)FAST_BREAK.addSetting(new BooleanSetting("only_pickaxe", "Only Pickaxe", "Przyspiesza kopanie tylko podczas trzymania kilofa", false));
      FREECAM = new ClientModule("freecam", "Freecam", "Swobodne latanie kamerą poza ciałem gracza", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.freecam", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), false, FreecamLogic::onEnable, FreecamLogic::onDisable);
      FREECAM_SPEED = (FloatSetting)FREECAM.addSetting(new FloatSetting("speed", "Prędkość lotu", "Podstawowa szybkość poruszania kamerą", 0.2F, 4.0F, 0.1F, 1.0F, "x", false, false));
      FREECAM_SPRINT_MULT = (FloatSetting)FREECAM.addSetting(new FloatSetting("sprint_mult", "Mnożnik sprintu", "Przyspieszenie przy trzymaniu sprintu", 1.0F, 4.0F, 0.25F, 2.0F, "x", false, false));
      FREECAM_RENDER_SELF = (BooleanSetting)FREECAM.addSetting(new BooleanSetting("render_self", "Pokaż postać", "Renderuje Twoje ciało podczas Freecama", true));
      FREECAM_DISABLE_CULLING = (BooleanSetting)FREECAM.addSetting(new BooleanSetting("disable_culling", "Przenikanie ścian", "Wyłącza cave culling, by widzieć przez ściany", true));
      AUTO_PAINT = new ClientModule("auto_paint", "Auto Paint", "Spamuje obrazy na dolnej i górnej kratce przeciwnika", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.autopaint", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), false, AutoPaintLogic::reset, AutoPaintLogic::reset);
      AUTO_PAINT_RANGE = (FloatSetting)AUTO_PAINT.addSetting(new FloatSetting("range", "Zasięg (Range)", "Maksymalna odległość do celu", 3.0F, 6.0F, 0.25F, 4.5F, "m", false, false));
      AUTO_PAINT_MODE = (EnumSetting)AUTO_PAINT.addSetting(new EnumSetting<>("mode", "Pozycja (Kratki)", "Stawiaj na dole, górze lub obu naraz", AutoPaintLogic.AutoPaintTargetMode.class, AutoPaintLogic.AutoPaintTargetMode.BOTH, AutoPaintLogic.AutoPaintTargetMode::getLabel));
      AUTO_PAINT_DELAY = (FloatSetting)AUTO_PAINT.addSetting(new FloatSetting("delay", "Opóźnienie (Delay)", "Przerwa w tickach (0 = maksymalny spam)", 0.0F, 10.0F, 1.0F, 1.0F, "t", false, true));
      AUTO_PAINT_SPAM = (BooleanSetting)AUTO_PAINT.addSetting(new BooleanSetting("spam", "Spamuj ciągle", "Ciągły spam obrazami na wolne ściany przy wrogu", true));
      AUTO_PAINT_SWAP = (BooleanSetting)AUTO_PAINT.addSetting(new BooleanSetting("auto_swap", "Auto-slot z hotbaru", "Automatycznie bierze obraz z hotbaru", true));
      AUTO_PAINT_RESTORE_SLOT = (BooleanSetting)AUTO_PAINT.addSetting(new BooleanSetting("restore_slot", "Wróć na slot", "Wraca na poprzedni slot po postawieniu (OFF = bez cofki)", true));
      AUTO_PAINT_ROTATE = (BooleanSetting)AUTO_PAINT.addSetting(new BooleanSetting("rotate", "Obrót do celu", "Wysyła obrót w stronę ściany (pomaga na anti-cheat)", false));
      AUTO_PAINT_NO_SELF = (BooleanSetting)AUTO_PAINT.addSetting(new BooleanSetting("no_self", "Nie stawiaj w sobie", "Pomija kratki przecinające Twój hitbox", false));
      AUTO_CLICKER = new ClientModule("auto_clicker", "Auto Clicker", "Spamuje kliknięcia (CPS) + zmiana slota przy trzymaniu binda", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.autoclicker", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), true, AutoClickerLogic::reset, AutoClickerLogic::reset);
      AUTO_CLICKER_CPS = (FloatSetting)AUTO_CLICKER.addSetting(new FloatSetting("cps", "CPS (Prędkość)", "Ile kliknięć na sekundę ma spamić (22 CPS ≈ 45 ms)", 1.0F, 40.0F, 1.0F, 22.0F, " CPS", false, true));
      AUTO_CLICKER_BUTTON = (EnumSetting)AUTO_CLICKER.addSetting(new EnumSetting<>("mouse_button", "Przycisk myszy", "Który przycisk myszy ma spamić (LPM / PPM / Oba)", AutoClickerLogic.AutoClickMouseButton.class, AutoClickerLogic.AutoClickMouseButton.LEFT, AutoClickerLogic.AutoClickMouseButton::getLabel));
      AUTO_CLICKER_SLOT = (EnumSetting)AUTO_CLICKER.addSetting(new EnumSetting<>("target_slot", "Slot po wciśnięciu", "Auto = slot z binda 1-9, lub wybierz Slot 1-9 / Nie zmieniaj", AutoClickerLogic.AutoClickSlot.class, AutoClickerLogic.AutoClickSlot.AUTO, AutoClickerLogic.AutoClickSlot::getLabel));
      AUTO_CLICKER_TRIGGER = (EnumSetting)AUTO_CLICKER.addSetting(new EnumSetting<>("trigger_mode", "Tryb binda", "Trzymaj bind = działa tylko gdy trzymasz klawisz", AutoClickerLogic.AutoClickTriggerMode.class, AutoClickerLogic.AutoClickTriggerMode.HOLD, AutoClickerLogic.AutoClickTriggerMode::getLabel));
      AUTO_CLICKER_RESTORE_SLOT = (BooleanSetting)AUTO_CLICKER.addSetting(new BooleanSetting("restore_slot", "Wróć na poprzedni slot", "Po puszczeniu binda wraca na poprzedni slot", false));
      AUTO_CLICKER_JITTER = (FloatSetting)AUTO_CLICKER.addSetting(new FloatSetting("jitter", "Losowość (Anti-Cheat)", "Dodatkowy rozrzut +/- CPS (0 = stałe CPS)", 0.0F, 6.0F, 0.5F, 0.0F, " CPS", false, false));
      AUTO_CLICKER_ANTI_KICK = (BooleanSetting)AUTO_CLICKER.addSetting(new BooleanSetting("anti_kick", "Anti-Kick (Limit pakietów)", "Ogranicza bursty powyżej 24 CPS na serwerach", true));
      AHK_SCRIPTS = new ClientModule("ahk_scripts", "Skrypty AHK (Notatnik)", "Własne skrypty w stylu AutoHotkey v2 z Notatnika (p20n4k-ahk.txt)", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.ahkscripts", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), false, () -> AhkScriptLogic.reloadFromDisk(false), AhkScriptLogic::reset);
      AHK_OPEN_NOTEPAD = (ActionSetting)AHK_SCRIPTS.addSetting(new ActionSetting("open_notepad", "Edytuj skrypt", "Otwiera p20n4k-ahk.txt w Notatniku (zapis Ctrl+S działa od razu)", "Notatnik", AhkScriptLogic::openInNotepad));
      AHK_RELOAD_SCRIPT = (ActionSetting)AHK_SCRIPTS.addSetting(new ActionSetting("reload_script", "Przeładuj teraz", "Ręcznie odświeża reguły z pliku p20n4k-ahk.txt", "Odśwież", () -> AhkScriptLogic.reloadFromDisk(true)));
      AHK_IN_GAME_ONLY = (BooleanSetting)AHK_SCRIPTS.addSetting(new BooleanSetting("in_game_only", "Tylko w grze (bez GUI)", "Nie uruchamia skryptu w ekwipunku / na czacie", true));
      PAINT_THROUGH = new ClientModule("paint_through", "Paint Through", "Stawianie obrazów przez hitboxy graczy i cobweby", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.paintthrough", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), true, (Runnable)null);
      PAINT_THROUGH_COBWEBS = (BooleanSetting)PAINT_THROUGH.addSetting(new BooleanSetting("through_cobwebs", "Przez cobweby", "Celuje na ścianę przez cobweby (nie zatrzymuje się na sieci)", true));
      BACK_KNOCK = new ClientModule("back_knock", "Back Knock", "Odwraca oś knockbacka (przyciąga wroga do Ciebie przy hicie)", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.backknock", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), false, (Runnable)null);
      BACK_KNOCK_ONLY_ENCHANT = (BooleanSetting)BACK_KNOCK.addSetting(new BooleanSetting("only_knockback", "Tylko z Knockback", "Działa dla miecza, patyka lub dowolnego itemu z Knockback", true));
      BACK_KNOCK_ANGLE = (FloatSetting)BACK_KNOCK.addSetting(new FloatSetting("angle", "Kąt obrotu", "Obrót osi przy hicie (180° = przyciąga prosto do Ciebie)", 90.0F, 180.0F, 5.0F, 180.0F, "°", false, true));
      BACK_KNOCK_SILENT = (BooleanSetting)BACK_KNOCK.addSetting(new BooleanSetting("silent", "Silent (Bez obrotu ekranu)", "Odwraca oś tylko w pakiecie (OFF = obraca kamerę)", true));
      FRIENDS = new ClientModule("friends", "Friends", "Znajomi: zielony nick + ochrona przed modułami (MMB = dodaj)", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.friends", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), true, (Runnable)null);
      FRIENDS_PROTECT = (BooleanSetting)FRIENDS.addSetting(new BooleanSetting("protect", "Chroń znajomych", "Wyłącza Auto Paint, Back Knock i Auto Lever na znajomych", true));
      FRIENDS_GREEN = (BooleanSetting)FRIENDS.addSetting(new BooleanSetting("green_highlight", "Zielony nick i Tracer", "Podświetla znajomych na zielono w NameTags i Tracers", true));
      FRIENDS_MIDCLICK = (BooleanSetting)FRIENDS.addSetting(new BooleanSetting("mid_click", "Środkowy klik (MMB)", "Kliknięcie ŚPM na gracza dodaje/usuwa go ze znajomych", true));
      TARGET_VISUALS = new ClientModule("target_visuals", "Target Visuals", "Animowane efekty 3D i iskry wokół bitego gracza/moba", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.targetvisuals", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), true, CombatVisualsLogic::clear);
      TARGET_VISUALS_STYLE = (EnumSetting)TARGET_VISUALS.addSetting(new EnumSetting<>("style", "Styl animacji", "Rodzaj efektu wokół celu", CombatVisualsLogic.VisualStyle.class, CombatVisualsLogic.VisualStyle.NEON_RING, CombatVisualsLogic.VisualStyle::getLabel));
      TARGET_VISUALS_COLOR = (EnumSetting)TARGET_VISUALS.addSetting(new EnumSetting<>("color", "Kolor efektu", "Kolor animacji wokół przeciwnika", CombatVisualsLogic.VisualColorMode.class, CombatVisualsLogic.VisualColorMode.CLIENT_THEME, CombatVisualsLogic.VisualColorMode::getLabel));
      TARGET_VISUALS_SPEED = (FloatSetting)TARGET_VISUALS.addSetting(new FloatSetting("speed", "Prędkość", "Szybkość obrotu i falowania animacji", 0.5F, 3.0F, 0.1F, 1.2F, "x", false, false));
      TARGET_VISUALS_RADIUS = (FloatSetting)TARGET_VISUALS.addSetting(new FloatSetting("radius", "Rozmiar pierścienia", "Mnożnik promienia wokół postaci", 0.6F, 2.0F, 0.05F, 1.0F, "x", false, false));
      TARGET_VISUALS_DURATION = (FloatSetting)TARGET_VISUALS.addSetting(new FloatSetting("duration", "Czas po hicie", "Jak długo efekt świeci po ostatnim ciosie", 0.5F, 5.0F, 0.25F, 2.5F, " s", false, false));
      TARGET_VISUALS_PARTICLES = (BooleanSetting)TARGET_VISUALS.addSetting(new BooleanSetting("particles", "Iskry przy hicie", "Wyrzuca świecące cząsteczki przy każdym uderzeniu", true));
      TARGET_VISUALS_PLAYERS_ONLY = (BooleanSetting)TARGET_VISUALS.addSetting(new BooleanSetting("players_only", "Tylko gracze", "OFF = działa również na moby", false));
      KILL_SOUND = new ClientModule("kill_sound", "Kill Sound", "Dźwięk eliminacji po zabiciu gracza lub moba", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.killsound", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), true, KillSoundLogic::clear);
      KILL_SOUND_STYLE = (EnumSetting)KILL_SOUND.addSetting(new EnumSetting<>("style", "Dźwięk killa", "Wybierz głos lub efekt po eliminacji", KillSoundLogic.KillSoundStyle.class, KillSoundLogic.KillSoundStyle.PL_VOICE, KillSoundLogic.KillSoundStyle::getLabel));
      KILL_SOUND_VOLUME = (FloatSetting)KILL_SOUND.addSetting(new FloatSetting("volume", "Głośność", "Siła dźwięku eliminacji", 0.1F, 1.0F, 0.05F, 0.85F, "%", true, false));
      KILL_SOUND_PLAYERS_ONLY = (BooleanSetting)KILL_SOUND.addSetting(new BooleanSetting("players_only", "Tylko gracze", "OFF = gra dźwięk także po zabiciu mobów", false));
      KILL_SOUND_ONLY_MY_HITS = (BooleanSetting)KILL_SOUND.addSetting(new BooleanSetting("only_my_hits", "Tylko moje kille", "Odtwarza dźwięk tylko dla celów, które uderzyłeś", true));
      KILL_SOUND_NOTICE = (BooleanSetting)KILL_SOUND.addSetting(new BooleanSetting("notice", "Alert na ActionBar", "Pokazuje napis 'Wyeliminowano' nad paskiem", true));
      KILL_SOUND_TEST = (ActionSetting)KILL_SOUND.addSetting(new ActionSetting("test_sound", "Test dźwięku", "Odtwarza wybrany efekt eliminacji", "Odtwórz", KillSoundLogic::playTestSound));
      KILL_ANIMATION = new ClientModule("kill_animation", "Kill Animacje", "Animacje zabójstwa gracza (kowadło + krew, klaps, ragdoll, piorun)", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.killanim", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), true, KillAnimationLogic::clear);
      KILL_ANIMATION_STYLE = (EnumSetting)KILL_ANIMATION.addSetting(new EnumSetting<>("style", "Styl animacji", "Wybierz animację po zabiciu gracza", KillAnimationLogic.KillAnimStyle.class, KillAnimationLogic.KillAnimStyle.ANVIL_BLOOD, KillAnimationLogic.KillAnimStyle::getLabel));
      KILL_ANIMATION_ONLY_MY_HITS = (BooleanSetting)KILL_ANIMATION.addSetting(new BooleanSetting("only_my_hits", "Tylko moje kille", "Odtwarza animację tylko dla graczy, których uderzyłeś", false));
      KILL_ANIMATION_TEST = (ActionSetting)KILL_ANIMATION.addSetting(new ActionSetting("test_anim", "Test animacji", "Podgląd wybranej animacji przed Tobą", "Testuj", KillAnimationLogic::triggerTest));
      DUEL_WIN = new ClientModule("duel_win", "Duel Win (Taniec)", "Tańczące gówno 3D + 10s muzyki (Toc Toc / duel_win.wav) po pokonaniu gracza", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.duelwin", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), true, DuelWinLogic::clear);
      DUEL_WIN_MUSIC = (BooleanSetting)DUEL_WIN.addSetting(new BooleanSetting("music", "Muzyka (10s)", "Odtwarza 10s muzyki przy wygranej (Toc Toc lub duel_win.wav)", true));
      DUEL_WIN_VOLUME = (FloatSetting)DUEL_WIN.addSetting(new FloatSetting("volume", "Głośność", "Siła dźwięku wygranej", 0.1F, 1.0F, 0.05F, 0.85F, "%", true, false));
      DUEL_WIN_START_SEC = (FloatSetting)DUEL_WIN.addSetting(new FloatSetting("start_sec", "Start (duel_win.wav)", "Od której sekundy gra własny plik duel_win.wav", 0.0F, 120.0F, 0.5F, 13.0F, "s", false, false));
      DUEL_WIN_TEST = (ActionSetting)DUEL_WIN.addSetting(new ActionSetting("test_duel_win", "Test tańca", "Podgląd tańczącego gówna i muzyki 10s", "Testuj", DuelWinLogic::triggerTest));
      SPOTIFY_HUD = new ClientModule("spotify_hud", "Spotify HUD", "Pokazuje aktualnie słuchany utwór ze Spotify na ekranie", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.spotifyhud", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), true, SpotifyLogic::startPoller, SpotifyLogic::stopPoller);
      SPOTIFY_SOURCE = (EnumSetting)SPOTIFY_HUD.addSetting(new EnumSetting<>("source", "Źródło muzyki", "Spotify (priorytet) lub dowolna przeglądarka/media", SpotifyLogic.SpotifySource.class, SpotifyLogic.SpotifySource.ALL_MEDIA, SpotifyLogic.SpotifySource::getLabel));
      SPOTIFY_COLOR_STYLE = (EnumSetting)SPOTIFY_HUD.addSetting(new EnumSetting<>("color_style", "Kolor widgetu", "Spotify Zielony albo aktualny motyw klienta", SpotifyLogic.SpotifyColorStyle.class, SpotifyLogic.SpotifyColorStyle.SPOTIFY_GREEN, SpotifyLogic.SpotifyColorStyle::getLabel));
      SPOTIFY_SHOW_PROGRESS = (BooleanSetting)SPOTIFY_HUD.addSetting(new BooleanSetting("progress_bar", "Pasek czasu utworu", "Wyświetla pasek postępu i czas utworu", true));
      SPOTIFY_SHOW_PAUSED = (BooleanSetting)SPOTIFY_HUD.addSetting(new BooleanSetting("show_paused", "Pokaż podczas pauzy", "Zostawia widget widoczny gdy muzyka jest zatrzymana", true));
      SPOTIFY_RECONNECT = (ActionSetting)SPOTIFY_HUD.addSetting(new ActionSetting("reconnect", "Połącz / Odśwież", "Synchronizuje ponownie połączenie ze Spotify", "Połącz", SpotifyLogic::reconnect));
      SPOTIFY_OPEN = (ActionSetting)SPOTIFY_HUD.addSetting(new ActionSetting("open_spotify", "Uruchom Spotify", "Otwiera aplikację lub odtwarzacz Spotify", "Otwórz", SpotifyLogic::openSpotify));
      SPOTIFY_MOVE_HUD = (ActionSetting)SPOTIFY_HUD.addSetting(new ActionSetting("move_hud", "Pozycja widgetu", "Pozwala przesunąć okienko Spotify w dowolne miejsce", "Przesuń", () -> {
         net.minecraft.client.MinecraftClient var0 = net.minecraft.client.MinecraftClient.getInstance();
         if (var0 != null) {
            var0.execute(() -> var0.setScreen(new P20n4kHudEditorScreen(var0.currentScreen)));
         }

      }));
      TRAP_DETECTOR = new ClientModule("trap_detector", "Trap Detector", "Wykrywa trapy (tabliczki, banery, obrazy, wagoniki) + waypoint + głos", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.trapdetector", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), true, TrapDetectorLogic::clear);
      TRAP_DETECTOR_RADIUS = (FloatSetting)TRAP_DETECTOR.addSetting(new FloatSetting("radius", "Zasięg skanu", "Promień wykrywania trapów w blokach", 10.0F, 48.0F, 2.0F, 24.0F, "m", false, true));
      TRAP_DETECTOR_MIN_BLOCKS = (FloatSetting)TRAP_DETECTOR.addSetting(new FloatSetting("min_blocks", "Min. tabliczek/banerów", "Ile tabliczek/banerów/obrazów wyzwala alert (wagonik zawsze od 1)", 1.0F, 6.0F, 1.0F, 2.0F, "", false, true));
      TRAP_DETECTOR_WAYPOINT = (BooleanSetting)TRAP_DETECTOR.addSetting(new BooleanSetting("waypoint", "Waypoint 3D na trapie", "Pokazuje ramkę i napis przez ściany na trapie", true));
      TRAP_DETECTOR_VOICE = (BooleanSetting)TRAP_DETECTOR.addSetting(new BooleanSetting("voice", "Komunikat głosowy", "Głos: 'Uwaga, możliwy trap w pobliżu!'", true));
      TRAP_DETECTOR_NOTICE = (BooleanSetting)TRAP_DETECTOR.addSetting(new BooleanSetting("notice", "Alert na czat/HUD", "Pokazuje współrzędne trapa na czacie i pasku", true));
      ELYTRA_ALERT = new ClientModule("elytra_alert", "Elytra Alert", "Głosowy alert gdy ktoś w okolicy lata elytrą (możliwa wlota)", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.elytraalert", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), true, ElytraAlertLogic::clear);
      ELYTRA_ALERT_RADIUS = (FloatSetting)ELYTRA_ALERT.addSetting(new FloatSetting("radius", "Zasięg wykrywania", "Odległość wykrywania graczy na elytrze", 20.0F, 128.0F, 4.0F, 64.0F, "m", false, true));
      ELYTRA_ALERT_VOICE = (BooleanSetting)ELYTRA_ALERT.addSetting(new BooleanSetting("voice", "Komunikat głosowy", "Głos: 'Uwaga, możliwa wlota!'", true));
      ELYTRA_ALERT_IGNORE_FRIENDS = (BooleanSetting)ELYTRA_ALERT.addSetting(new BooleanSetting("ignore_friends", "Ignoruj znajomych", "Nie ostrzega o znajomych z listy Friends", true));
      ELYTRA_ALERT_NOTICE = (BooleanSetting)ELYTRA_ALERT.addSetting(new BooleanSetting("notice", "Alert na ActionBar", "Pokazuje nick i dystans gracza na elytrze", true));
      WATER_STEALER = new ClientModule("water_stealer", "Auto Wiaderko", "Zabiera wodę wroga pustym wiaderkiem przez ściany i hitboxy (omija Twoją)", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.waterstealer", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), false, WaterStealerLogic::clear);
      WATER_STEALER_AUTO_SWAP = (BooleanSetting)WATER_STEALER.addSetting(new BooleanSetting("auto_swap", "Auto-slot i wyjmowanie z EQ", "Automatycznie bierze puste wiaderko z hotbaru lub EQ i zabiera wodę", true));
      WATER_STEALER_RANGE = (FloatSetting)WATER_STEALER.addSetting(new FloatSetting("range", "Zasięg", "Maksymalna odległość zabierania wody", 3.0F, 5.5F, 0.25F, 4.5F, "m", false, false));
      ANTI_DUELOWKA = new ClientModule("anti_duelowka", "Anty-Duelówka", "Blokuje wrogie perły lecące w Twoją kratkę (hitbox / blok)", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.antiduelowka", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), false, AntiDuelowkaLogic::clear);
      ANTI_DUELOWKA_BLOCK = (BooleanSetting)ANTI_DUELOWKA.addSetting(new BooleanSetting("place_block", "Stawiaj blok/cobweb", "Stawia cobweb lub blok z hotbaru na drodze perły", true));
      ANTI_DUELOWKA_BODY_BLOCK = (BooleanSetting)ANTI_DUELOWKA.addSetting(new BooleanSetting("body_block", "Body-block (hitbox)", "Delikatnie ustawia hitbox na osi lecącej perły", true));
      ANTI_DUELOWKA_NOTICE = (BooleanSetting)ANTI_DUELOWKA.addSetting(new BooleanSetting("notice", "Alert na ActionBar", "Informuje o zablokowaniu perły", true));
      AUTO_TOTEM = new ClientModule("auto_totem", "Auto Totem", "Zakłada totem przy niskim HP i oddaje poprzedni item (np. dźwignię)", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.autototem", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), false, AutoTotemLogic::reset);
      AUTO_TOTEM_HEALTH = (FloatSetting)AUTO_TOTEM.addSetting(new FloatSetting("health_threshold", "Próg HP (6 = 3 serca)", "Zakłada totem gdy HP spadnie do tej wartości", 2.0F, 14.0F, 1.0F, 6.0F, " HP", false, true));
      AUTO_TOTEM_INCLUDE_ABSORPTION = (BooleanSetting)AUTO_TOTEM.addSetting(new BooleanSetting("include_absorption", "Uwzględnij złote serca", "Liczy absorpcję razem ze zwykłym HP", false));
      AUTO_TOTEM_RESTORE = (BooleanSetting)AUTO_TOTEM.addSetting(new BooleanSetting("restore_offhand", "Przywróć poprzednią łapkę", "Po zużyciu totemu lub uleczeniu wraca np. dźwignia", true));
      ANTY_KOSTKA_SAVE_KEY = new net.minecraft.client.option.KeyBinding("key.p20n4kclient.antykostka_save", net.minecraft.client.util.InputUtil.Type.KEYSYM, 296, CATEGORY);
      ANTY_KOSTKA_SORT_KEY = new net.minecraft.client.option.KeyBinding("key.p20n4kclient.antykostka_sort", net.minecraft.client.util.InputUtil.Type.KEYSYM, 297, CATEGORY);
      ANTY_KOSTKA = new ClientModule("anty_kostka", "Anty-Kostka (Układ EQ)", "Zapisuje układ EQ pod klawiszem i automatycznie go układa", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.antykostka", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), true, AntyKostkaLogic::reset);
      ANTY_KOSTKA_DELAY = (FloatSetting)ANTY_KOSTKA.addSetting(new FloatSetting("swap_delay", "Opóźnienie swapu", "Przerwa w tickach między zamianami slotów", 0.0F, 3.0F, 1.0F, 1.0F, "t", false, true));
      ANTY_KOSTKA_SAVE_ACTION = (ActionSetting)ANTY_KOSTKA.addSetting(new ActionSetting("save_layout", "Zapisz aktualne EQ", "Zapisuje obecne ułożenie przedmiotów w EQ", "Zapisz", () -> AntyKostkaLogic.saveCurrentLayout(net.minecraft.client.MinecraftClient.getInstance())));
      ANTY_KOSTKA_SORT_ACTION = (ActionSetting)ANTY_KOSTKA.addSetting(new ActionSetting("sort_layout", "Ułóż EQ z zapisu", "Automatycznie układa EQ według zapisanego układu", "Ułóż", () -> AntyKostkaLogic.startSort(net.minecraft.client.MinecraftClient.getInstance())));
      DEATH_CLOWN = new ClientModule("death_clown", "Death Clown", "Animacja klauna ze środkowym palcem + głos po Twojej śmierci", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.deathclown", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), true, DeathClownLogic::reset);
      DEATH_CLOWN_VOICE = (BooleanSetting)DEATH_CLOWN.addSetting(new BooleanSetting("voice", "Głos po śmierci", "Głos: 'Zostałeś rozjebany! Witamy na spawnie!'", true));
      DEATH_CLOWN_TEST = (ActionSetting)DEATH_CLOWN.addSetting(new ActionSetting("test", "Test animacji", "Podgląd animacji klauna i głosu", "Testuj", DeathClownLogic::triggerTest));
      FLUID_TAKEN_ALERT = new ClientModule("fluid_taken_alert", "Alert Woda/Lawa", "Głos: 'Zabrałeś wodę/lawę!' gdy usuniesz komuś wodę lub lawę", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.fluidtaken", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), true, FluidTakenAlertLogic::clear);
      FLUID_TAKEN_VOICE = (BooleanSetting)FLUID_TAKEN_ALERT.addSetting(new BooleanSetting("voice", "Komunikat głosowy", "Odtwarza głos po zabraniu wody lub lawy", true));
      FLUID_TAKEN_NOTICE = (BooleanSetting)FLUID_TAKEN_ALERT.addSetting(new BooleanSetting("notice", "Alert na ActionBar", "Pokazuje napis 'Zabrałeś wodę/lawę!' nad paskiem", true));
      FLUID_TAKEN_IGNORE_SELF = (BooleanSetting)FLUID_TAKEN_ALERT.addSetting(new BooleanSetting("ignore_self", "Ignoruj własną wodę", "Nie odzywa się przy zabieraniu własnej wody", true));
      FLUID_TAKEN_VOLUME = (FloatSetting)FLUID_TAKEN_ALERT.addSetting(new FloatSetting("volume", "Głośność", "Siła komunikatu głosowego", 0.1F, 1.0F, 0.05F, 0.92F, "%", true, false));
      FLUID_TAKEN_TEST = (ActionSetting)FLUID_TAKEN_ALERT.addSetting(new ActionSetting("test", "Test głosu", "Odtwarza komunikat 'Zabrałeś wodę!'", "Testuj", () -> P20n4kAudioUtil.playResourceAsync("/assets/p20n4kclient/sounds/water_taken_pl.wav", FLUID_TAKEN_VOLUME.getValue())));
      SERVER_JOIN_ALERT = new ClientModule("server_join_alert", "Alert Wejścia na Serwer", "Animacja powitalna z IP serwera + komunikat głosowy po wejściu", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.serverjoin", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), true, ServerJoinLogic::reset);
      SERVER_JOIN_VOICE = (BooleanSetting)SERVER_JOIN_ALERT.addSetting(new BooleanSetting("voice", "Komunikat głosowy", "Głos: 'Wbiłeś na serwer! Miłej gry na p20n4k client!'", true));
      SERVER_JOIN_ANIM = (BooleanSetting)SERVER_JOIN_ALERT.addSetting(new BooleanSetting("anim", "Animacja z IP serwera", "Wysuwany baner z adresem IP serwera", true));
      SERVER_JOIN_TEST = (ActionSetting)SERVER_JOIN_ALERT.addSetting(new ActionSetting("test", "Testuj powitanie", "Podgląd animacji i głosu wejścia na serwer", "Testuj", ServerJoinLogic::triggerTest));
      ARMOR_DURA_ALERT = new ClientModule("armor_dura_alert", "Dura Seta (Wróg)", "Głos i czerwona bania/set gdy przeciwnik ma mało dura na zbroi", new net.minecraft.client.option.KeyBinding("key.p20n4kclient.armordura", net.minecraft.client.util.InputUtil.Type.KEYSYM, net.minecraft.client.util.InputUtil.UNKNOWN_KEY.getCode(), CATEGORY), true, ArmorDuraLogic::clear);
      ARMOR_DURA_WARN = (FloatSetting)ARMOR_DURA_ALERT.addSetting(new FloatSetting("warn_dura", "Próg 1 (Ostrzeżenie)", "Pierwszy próg dura (np. 100)", 20.0F, 350.0F, 5.0F, 100.0F, " dura", false, true));
      ARMOR_DURA_CRIT = (FloatSetting)ARMOR_DURA_ALERT.addSetting(new FloatSetting("crit_dura", "Próg 2 (Krytyczny)", "Drugi próg dura (np. 50)", 5.0F, 200.0F, 5.0F, 50.0F, " dura", false, true));
      ARMOR_DURA_RED_HIGHLIGHT = (BooleanSetting)ARMOR_DURA_ALERT.addSetting(new BooleanSetting("red_highlight", "Czerwona bania / set 3D", "Podświetla na czerwono uszkodzoną część zbroi wroga", true));
      ARMOR_DURA_VOICE = (BooleanSetting)ARMOR_DURA_ALERT.addSetting(new BooleanSetting("voice", "Komunikat głosowy", "Głosowo ostrzega o niskim dura wroga", true));
      ARMOR_DURA_NOTICE = (BooleanSetting)ARMOR_DURA_ALERT.addSetting(new BooleanSetting("notice", "Alert na ActionBar", "Pokazuje nick, część seta i dokładne dura", true));
      ARMOR_DURA_IGNORE_FRIENDS = (BooleanSetting)ARMOR_DURA_ALERT.addSetting(new BooleanSetting("ignore_friends", "Ignoruj znajomych", "Działa tylko na przeciwników", true));
      ARMOR_DURA_RANGE = (FloatSetting)ARMOR_DURA_ALERT.addSetting(new FloatSetting("range", "Zasięg skanu", "Odległość sprawdzania zbroi wrogów", 12.0F, 96.0F, 4.0F, 48.0F, "m", false, true));
      ARMOR_DURA_VOLUME = (FloatSetting)ARMOR_DURA_ALERT.addSetting(new FloatSetting("volume", "Głośność", "Siła komunikatu głosowego", 0.1F, 1.0F, 0.05F, 0.92F, "%", true, false));
      MODULES = List.of(NO_SELF_COBWEB, BREAK_THROUGH, LEVER_THROUGH, WATER_THROUGH_COBWEB, AUTO_DRIP, COBWEB_PLACER, PAINT_THROUGH, KOPARKA_LEVER, WATER_STEALER, ANTI_DUELOWKA, AUTO_TOTEM, ANTY_KOSTKA, FAST_PLACE, AUTO_CLICKER, AHK_SCRIPTS, BACK_KNOCK, TARGET_VISUALS, KILL_SOUND, KILL_ANIMATION, DUEL_WIN, DEATH_CLOWN, FLUID_TAKEN_ALERT, SERVER_JOIN_ALERT, ARMOR_DURA_ALERT, TRAP_DETECTOR, ELYTRA_ALERT, SPOTIFY_HUD, FRIENDS, NAME_TAGS, TRACERS, NO_PUSH, FAST_BREAK, FREECAM, AUTO_PAINT);
      ALL_KEYS = List.of(OPEN_MENU_KEY, ANTY_KOSTKA_SAVE_KEY, ANTY_KOSTKA_SORT_KEY, NO_SELF_COBWEB.getKeyBinding(), BREAK_THROUGH.getKeyBinding(), LEVER_THROUGH.getKeyBinding(), WATER_THROUGH_COBWEB.getKeyBinding(), AUTO_DRIP.getKeyBinding(), COBWEB_PLACER.getKeyBinding(), PAINT_THROUGH.getKeyBinding(), KOPARKA_LEVER.getKeyBinding(), WATER_STEALER.getKeyBinding(), ANTI_DUELOWKA.getKeyBinding(), AUTO_TOTEM.getKeyBinding(), ANTY_KOSTKA.getKeyBinding(), FAST_PLACE.getKeyBinding(), AUTO_CLICKER.getKeyBinding(), AHK_SCRIPTS.getKeyBinding(), BACK_KNOCK.getKeyBinding(), TARGET_VISUALS.getKeyBinding(), KILL_SOUND.getKeyBinding(), KILL_ANIMATION.getKeyBinding(), DUEL_WIN.getKeyBinding(), DEATH_CLOWN.getKeyBinding(), FLUID_TAKEN_ALERT.getKeyBinding(), SERVER_JOIN_ALERT.getKeyBinding(), ARMOR_DURA_ALERT.getKeyBinding(), TRAP_DETECTOR.getKeyBinding(), ELYTRA_ALERT.getKeyBinding(), SPOTIFY_HUD.getKeyBinding(), FRIENDS.getKeyBinding(), NAME_TAGS.getKeyBinding(), TRACERS.getKeyBinding(), NO_PUSH.getKeyBinding(), FAST_BREAK.getKeyBinding(), FREECAM.getKeyBinding(), AUTO_PAINT.getKeyBinding());
      HUD_SCALE = new FloatSetting("hud_scale", "Skala HUD", "Wielkość Watermarka i listy modułów", 0.5F, 2.0F, 0.05F, 1.0F, "x", false, false);
      hudEnabled = true;
      showWatermark = true;
      showArrayList = true;
      showDisabledInHud = false;
      showSocialsOnHud = true;
      showStatsOnHud = true;
      actionBarNotifications = true;
      hudTheme = HudTheme.PODZIEMIA;
      fontStyle = FontStyle.SMOOTH;
      selfDescription = "p20n4k client 1.20.1 — autorski klient PvP by p20n4k. Cobweb, Auto Lever, FastPlace, FastBreak, NameTags, Tracers i Freecam.";
      rememberActivation = false;
      RUNTIME_SEED = System.nanoTime() ^ 6502246173184921345L;
      unlockState = RUNTIME_SEED;
      watermarkX = 0.01F;
      watermarkY = 0.02F;
      arrayListX = 0.99F;
      arrayListY = 0.02F;
      spotifyX = 0.01F;
      spotifyY = 0.22F;
   }
}
