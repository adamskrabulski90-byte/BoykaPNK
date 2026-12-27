package pl.p20n4kclient.mixin;

import java.util.ArrayList;
import net.minecraft.class_124;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_239;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_437;
import net.minecraft.class_239.class_240;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.p20n4kclient.ClientModule;
import pl.p20n4kclient.FastPlaceClientAccess;
import pl.p20n4kclient.P20n4kClientState;
import pl.p20n4kclient.P20n4kConfig;
import pl.p20n4kclient.modules.AhkScriptLogic;
import pl.p20n4kclient.modules.AntiDuelowkaLogic;
import pl.p20n4kclient.modules.AntyKostkaLogic;
import pl.p20n4kclient.modules.ArmorDuraLogic;
import pl.p20n4kclient.modules.AutoClickerLogic;
import pl.p20n4kclient.modules.AutoDripLogic;
import pl.p20n4kclient.modules.AutoPaintLogic;
import pl.p20n4kclient.modules.AutoTotemLogic;
import pl.p20n4kclient.modules.CobwebPlacerLogic;
import pl.p20n4kclient.modules.DeathClownLogic;
import pl.p20n4kclient.modules.ElytraAlertLogic;
import pl.p20n4kclient.modules.FastPlaceLogic;
import pl.p20n4kclient.modules.FastPlaceState;
import pl.p20n4kclient.modules.FreecamLogic;
import pl.p20n4kclient.modules.FriendManager;
import pl.p20n4kclient.modules.KillAnimationLogic;
import pl.p20n4kclient.modules.KillSoundLogic;
import pl.p20n4kclient.modules.KoparkaLeverLogic;
import pl.p20n4kclient.modules.PacketSafety;
import pl.p20n4kclient.modules.PaintThroughLogic;
import pl.p20n4kclient.modules.SpotifyLogic;
import pl.p20n4kclient.modules.TrapDetectorLogic;
import pl.p20n4kclient.modules.WaterStealerLogic;
import pl.p20n4kclient.modules.WaterThroughCobwebLogic;
import pl.p20n4kclient.ui.P20n4kActivationScreen;
import pl.p20n4kclient.ui.P20n4kClientScreen;

@Mixin({class_310.class})
public abstract class MinecraftClientMixin implements FastPlaceClientAccess {
   @Shadow
   private int field_1752;
   @Shadow
   protected int field_1771;
   @Shadow
   public @Nullable class_239 field_1765;
   @Shadow
   public @Nullable class_1297 field_1692;
   @Unique
   private boolean p20n4k$swappedTarget;
   @Unique
   private class_239 p20n4k$savedCrosshairTarget;
   @Unique
   private class_1297 p20n4k$savedTargetedEntity;
   @Unique
   private boolean p20n4k$menuKeyWasDown;
   @Unique
   private boolean p20n4k$midClickWasDown;
   @Unique
   private boolean p20n4k$antySaveWasDown;
   @Unique
   private boolean p20n4k$antySortWasDown;
   @Unique
   private boolean p20n4k$inFramePlace;

   @Shadow
   protected abstract void method_1583();

   @Shadow
   protected abstract boolean method_1536();

   @Inject(
      method = {"method_1574()V"},
      at = {@At("HEAD")}
   )
   private void p20n4k$onTickHead(CallbackInfo var1) {
      class_310 var2 = (class_310)this;
      boolean var3 = var2.field_1755 == null && var2.field_1690 != null && AutoClickerLogic.isBindingDown(var2, var2.field_1690.field_1904);
      FastPlaceState.onNewTick(var3);
   }

   @Inject(
      method = {"method_1574()V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$onTickTail(CallbackInfo var1) {
      class_310 var2 = (class_310)this;
      KoparkaLeverLogic.onClientTick(var2);
      AutoPaintLogic.onClientTick(var2);
      AutoClickerLogic.onClientTick(var2);
      FreecamLogic.onTick(var2);
      KillSoundLogic.onClientTick(var2);
      KillAnimationLogic.onClientTick(var2);
      SpotifyLogic.onClientTick();
      TrapDetectorLogic.onClientTick(var2);
      ElytraAlertLogic.onClientTick(var2);
      WaterStealerLogic.onClientTick(var2);
      AntiDuelowkaLogic.onClientTick(var2);
      AutoTotemLogic.onClientTick(var2);
      AntyKostkaLogic.onClientTick(var2);
      DeathClownLogic.onClientTick(var2);
      ArmorDuraLogic.onClientTick(var2);
   }

   @Inject(
      method = {"method_1508()V"},
      at = {@At("HEAD")}
   )
   private void p20n4k$onHandleInputEvents(CallbackInfo var1) {
      class_310 var2 = (class_310)this;

      while(P20n4kClientState.OPEN_MENU_KEY.method_1436()) {
      }

      while(P20n4kClientState.ANTY_KOSTKA_SAVE_KEY.method_1436()) {
      }

      while(P20n4kClientState.ANTY_KOSTKA_SORT_KEY.method_1436()) {
      }

      for(ClientModule var4 : P20n4kClientState.getModules()) {
         while(var4.getKeyBinding().method_1436()) {
         }
      }

      boolean var12 = AutoClickerLogic.isBindingDown(var2, P20n4kClientState.ANTY_KOSTKA_SAVE_KEY);
      if (P20n4kClientState.isActivated() && P20n4kClientState.ANTY_KOSTKA.isEnabled() && var2.field_1755 == null && var12 && !this.p20n4k$antySaveWasDown) {
         AntyKostkaLogic.saveCurrentLayout(var2);
      }

      this.p20n4k$antySaveWasDown = var12;
      boolean var13 = AutoClickerLogic.isBindingDown(var2, P20n4kClientState.ANTY_KOSTKA_SORT_KEY);
      if (P20n4kClientState.isActivated() && P20n4kClientState.ANTY_KOSTKA.isEnabled() && var2.field_1755 == null && var13 && !this.p20n4k$antySortWasDown) {
         AntyKostkaLogic.startSort(var2);
      }

      this.p20n4k$antySortWasDown = var13;
      boolean var5 = AutoClickerLogic.isBindingDown(var2, P20n4kClientState.OPEN_MENU_KEY);
      if (var2.field_1755 == null && var5 && !this.p20n4k$menuKeyWasDown) {
         if (P20n4kClientState.isActivated()) {
            var2.method_1507(new P20n4kClientScreen((class_437)null));
         } else {
            var2.method_1507(new P20n4kActivationScreen());
         }
      }

      this.p20n4k$menuKeyWasDown = var5;
      boolean var6 = var2.method_22683() != null && GLFW.glfwGetMouseButton(var2.method_22683().method_4490(), 2) == 1;
      if (var2.field_1755 == null && P20n4kClientState.isActivated() && P20n4kClientState.FRIENDS.isEnabled() && P20n4kClientState.FRIENDS_MIDCLICK.getValue() && var6 && !this.p20n4k$midClickWasDown) {
         class_1297 var8 = var2.field_1692;
         if (var8 instanceof class_1657) {
            class_1657 var7 = (class_1657)var8;
            if (var7 != var2.field_1724) {
               String var15 = var7.method_7334().getName();
               boolean var9 = FriendManager.toggleFriend(var15);
               P20n4kConfig.save();
               if (var2.field_1724 != null) {
                  var2.field_1724.method_7353(class_2561.method_43470("p20n4k » ").method_27695(new class_124[]{class_124.field_1062, class_124.field_1067}).method_10852(class_2561.method_43470((var9 ? "Dodano znajomego: " : "Usunieto znajomego: ") + var15).method_27692(var9 ? class_124.field_1060 : class_124.field_1061)), true);
               }
            }
         }
      }

      this.p20n4k$midClickWasDown = var6;
      ArrayList var14 = null;

      for(ClientModule var18 : P20n4kClientState.getModules()) {
         boolean var10 = AutoClickerLogic.isBindingDown(var2, var18.getKeyBinding());
         if (var18 == P20n4kClientState.AUTO_CLICKER && AutoClickerLogic.isHoldMode()) {
            if (!P20n4kClientState.AUTO_CLICKER.isEnabled() && var2.field_1755 == null && var2.field_1724 != null && !var2.field_1724.method_7325() && var10 && !var18.isKeyWasDown()) {
               int var11 = AutoClickerLogic.findHotbarSlotForBinding(var2, var18.getKeyBinding());
               if (var11 >= 0) {
                  var2.field_1724.method_31548().field_7545 = var11;
               }
            }

            var18.setKeyWasDown(var10);
         } else {
            if (P20n4kClientState.isActivated() && var2.field_1755 == null && var10 && !var18.isKeyWasDown()) {
               var18.toggle();
               if (var14 == null) {
                  var14 = new ArrayList(2);
               }

               var14.add(var18);
            }

            var18.setKeyWasDown(var10);
         }
      }

      if (var14 != null) {
         P20n4kConfig.save();
         P20n4kClientState.sendCombinedToggleNotice(var14, var2);
      }

      boolean var17 = !P20n4kClientState.FAST_PLACE_LEVERS.getValue() && FastPlaceLogic.isHoldingLever(var2.field_1724) && FastPlaceLogic.isTargetLever(var2.field_1687, var2.field_1765);
      boolean var19 = var2.field_1755 == null && AutoClickerLogic.isBindingDown(var2, var2.field_1690.field_1904);
      if (var19 && FastPlaceState.isActiveFor(var2) && !var17) {
         if (!var2.field_1690.field_1904.method_1434()) {
            var2.field_1690.field_1904.method_23481(true);
         }

         boolean var20 = FastPlaceLogic.isLeverContext(var2.field_1724, var2.field_1687, var2.field_1765);
         if (FastPlaceState.isTimerReady(var20, System.nanoTime())) {
            if (this.field_1752 > 0) {
               this.field_1752 = 0;
            }
         } else if (this.field_1752 == 0) {
            this.field_1752 = 1;
         }
      }

   }

   @Inject(
      method = {"method_1583()V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void p20n4k$beforeDoItemUse(CallbackInfo var1) {
      class_310 var2 = (class_310)this;
      if (FastPlaceState.shouldSuppressLeverToggle(var2)) {
         var1.cancel();
      } else if (AutoDripLogic.tryPlaceAndOpenTrapdoor(var2)) {
         var1.cancel();
      } else if (WaterThroughCobwebLogic.tryUseEmptyBucketThroughCobweb(var2)) {
         var1.cancel();
      } else {
         this.p20n4k$swappedTarget = false;
         if (CobwebPlacerLogic.isHoldingCobwebForUse(var2.field_1724)) {
            class_3965 var3 = CobwebPlacerLogic.raycastBlockThroughPlayer(var2, 1.0F);
            if (var3 != null) {
               this.p20n4k$savedCrosshairTarget = this.field_1765;
               this.p20n4k$savedTargetedEntity = this.field_1692;
               this.p20n4k$swappedTarget = true;
               this.field_1765 = var3;
               this.field_1692 = null;
            }
         } else if (PaintThroughLogic.isHoldingPaintingForUse(var2.field_1724)) {
            class_3965 var4 = PaintThroughLogic.raycastBlockForPainting(var2, 1.0F, true);
            if (var4 != null) {
               this.p20n4k$savedCrosshairTarget = this.field_1765;
               this.p20n4k$savedTargetedEntity = this.field_1692;
               this.p20n4k$swappedTarget = true;
               this.field_1765 = var4;
               this.field_1692 = null;
            }
         }

      }
   }

   @Inject(
      method = {"method_1583()V"},
      at = {@At("RETURN")}
   )
   private void p20n4k$afterDoItemUse(CallbackInfo var1) {
      if (this.p20n4k$swappedTarget) {
         this.field_1765 = this.p20n4k$savedCrosshairTarget;
         this.field_1692 = this.p20n4k$savedTargetedEntity;
         this.p20n4k$savedCrosshairTarget = null;
         this.p20n4k$savedTargetedEntity = null;
         this.p20n4k$swappedTarget = false;
      }

      class_310 var2 = (class_310)this;
      if (FastPlaceState.isActiveFor(var2)) {
         if (!this.p20n4k$inFramePlace) {
            PacketSafety.tryConsumeAction(false);
         }

         boolean var3 = FastPlaceLogic.isLeverContext(var2.field_1724, var2.field_1687, var2.field_1765);
         long var4 = System.nanoTime();
         FastPlaceState.markUsed(var3, var4);
         this.field_1752 = FastPlaceState.isTimerReady(var3, var4) ? 0 : 1;
         if (var2.field_1690.field_1904.method_1434()) {
            FastPlaceState.markPlacedWhileHolding();
         }

         class_239 var7 = var2.field_1765;
         if (var7 instanceof class_3965) {
            class_3965 var6 = (class_3965)var7;
            if (var6.method_17783() == class_240.field_1332) {
               FastPlaceState.recordPlacement(var6);
            }
         }

      }
   }

   public void p20n4k$tryFramePlace() {
      class_310 var1 = (class_310)this;
      if (var1.field_1755 == null && var1.field_1724 != null && var1.field_1687 != null && var1.field_1761 != null && AutoClickerLogic.isBindingDown(var1, var1.field_1690.field_1904) && FastPlaceState.isActiveFor(var1)) {
         class_239 var3 = var1.field_1765;
         if (var3 instanceof class_3965) {
            class_3965 var2 = (class_3965)var3;
            if (var2.method_17783() == class_240.field_1332) {
               if (!P20n4kClientState.FAST_PLACE_LEVERS.getValue() && FastPlaceLogic.isHoldingLever(var1.field_1724) && FastPlaceLogic.isTargetLever(var1.field_1687, var2)) {
                  return;
               }

               if (!FastPlaceState.canFramePlace(var1, var2)) {
                  return;
               }

               if (!PacketSafety.tryConsumeAction(P20n4kClientState.FAST_PLACE_ANTI_KICK.getValue())) {
                  return;
               }

               FastPlaceState.incrementFramePlacements();
               var1.field_1690.field_1904.method_1436();
               this.field_1752 = 0;
               this.p20n4k$inFramePlace = true;

               try {
                  this.method_1583();
               } finally {
                  this.p20n4k$inFramePlace = false;
               }

               return;
            }
         }

      }
   }

   public void p20n4k$tryAutoClickFrame() {
      class_310 var1 = (class_310)this;
      int var2 = AutoClickerLogic.pollClicksForFrame(var1);
      AhkScriptLogic.FrameClickCounts var3 = AhkScriptLogic.pollFrame(var1);
      if (var1.field_1724 != null && !var1.field_1724.method_29504() && !var1.field_1724.method_7325()) {
         int var4 = var3.leftClicks();
         int var5 = var3.rightClicks();
         if (var2 > 0) {
            AutoClickerLogic.AutoClickMouseButton var6 = P20n4kClientState.AUTO_CLICKER_BUTTON.getValue();
            if (var6 == AutoClickerLogic.AutoClickMouseButton.LEFT || var6 == AutoClickerLogic.AutoClickMouseButton.BOTH) {
               var4 += var2;
            }

            if (var6 == AutoClickerLogic.AutoClickMouseButton.RIGHT || var6 == AutoClickerLogic.AutoClickMouseButton.BOTH) {
               var5 += var2;
            }
         }

         boolean var8 = P20n4kClientState.AUTO_CLICKER_ANTI_KICK.getValue();
         if (var8) {
            var4 = Math.min(1, var4);
            var5 = Math.min(1, var5);
         }

         for(int var7 = 0; var7 < var4; ++var7) {
            if (!var1.field_1724.method_6115() && PacketSafety.tryConsumeAction(var8)) {
               this.field_1771 = 0;
               this.method_1536();
            }
         }

         for(int var9 = 0; var9 < var5; ++var9) {
            if (PacketSafety.tryConsumeAction(var8)) {
               this.field_1752 = 0;
               this.method_1583();
            }
         }

      }
   }
}
