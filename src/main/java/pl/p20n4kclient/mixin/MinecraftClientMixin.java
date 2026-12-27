package pl.p20n4kclient.mixin;

import java.util.ArrayList;
import net.minecraft.util.Formatting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.hit.HitResult.Type;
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

@Mixin({net.minecraft.client.MinecraftClient.class})
public abstract class MinecraftClientMixin implements FastPlaceClientAccess {
   @Shadow
   private int itemUseCooldown;
   @Shadow
   protected int attackCooldown;
   @Shadow
   public @Nullable net.minecraft.util.hit.HitResult crosshairTarget;
   @Shadow
   public @Nullable net.minecraft.entity.Entity targetedEntity;
   @Unique
   private boolean p20n4k$swappedTarget;
   @Unique
   private net.minecraft.util.hit.HitResult p20n4k$savedCrosshairTarget;
   @Unique
   private net.minecraft.entity.Entity p20n4k$savedTargetedEntity;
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
   protected abstract void doItemUse();

   @Shadow
   protected abstract boolean doAttack();

   @Inject(
      method = {"tick()V"},
      at = {@At("HEAD")}
   )
   private void p20n4k$onTickHead(CallbackInfo var1) {
      net.minecraft.client.MinecraftClient var2 = (net.minecraft.client.MinecraftClient)(Object)this;
      boolean var3 = var2.currentScreen == null && var2.options != null && AutoClickerLogic.isBindingDown(var2, var2.options.useKey);
      FastPlaceState.onNewTick(var3);
   }

   @Inject(
      method = {"tick()V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$onTickTail(CallbackInfo var1) {
      net.minecraft.client.MinecraftClient var2 = (net.minecraft.client.MinecraftClient)(Object)this;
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
      method = {"handleInputEvents()V"},
      at = {@At("HEAD")}
   )
   private void p20n4k$onHandleInputEvents(CallbackInfo var1) {
      net.minecraft.client.MinecraftClient var2 = (net.minecraft.client.MinecraftClient)(Object)this;

      while(P20n4kClientState.OPEN_MENU_KEY.wasPressed()) {
      }

      while(P20n4kClientState.ANTY_KOSTKA_SAVE_KEY.wasPressed()) {
      }

      while(P20n4kClientState.ANTY_KOSTKA_SORT_KEY.wasPressed()) {
      }

      for(ClientModule var4 : P20n4kClientState.getModules()) {
         while(var4.getKeyBinding().wasPressed()) {
         }
      }

      boolean var12 = AutoClickerLogic.isBindingDown(var2, P20n4kClientState.ANTY_KOSTKA_SAVE_KEY);
      if (P20n4kClientState.isActivated() && P20n4kClientState.ANTY_KOSTKA.isEnabled() && var2.currentScreen == null && var12 && !this.p20n4k$antySaveWasDown) {
         AntyKostkaLogic.saveCurrentLayout(var2);
      }

      this.p20n4k$antySaveWasDown = var12;
      boolean var13 = AutoClickerLogic.isBindingDown(var2, P20n4kClientState.ANTY_KOSTKA_SORT_KEY);
      if (P20n4kClientState.isActivated() && P20n4kClientState.ANTY_KOSTKA.isEnabled() && var2.currentScreen == null && var13 && !this.p20n4k$antySortWasDown) {
         AntyKostkaLogic.startSort(var2);
      }

      this.p20n4k$antySortWasDown = var13;
      boolean var5 = AutoClickerLogic.isBindingDown(var2, P20n4kClientState.OPEN_MENU_KEY);
      if (var2.currentScreen == null && var5 && !this.p20n4k$menuKeyWasDown) {
         if (P20n4kClientState.isActivated()) {
            var2.setScreen(new P20n4kClientScreen((net.minecraft.client.gui.screen.Screen)null));
         } else {
            var2.setScreen(new P20n4kActivationScreen());
         }
      }

      this.p20n4k$menuKeyWasDown = var5;
      boolean var6 = var2.getWindow() != null && GLFW.glfwGetMouseButton(var2.getWindow().getHandle(), 2) == 1;
      if (var2.currentScreen == null && P20n4kClientState.isActivated() && P20n4kClientState.FRIENDS.isEnabled() && P20n4kClientState.FRIENDS_MIDCLICK.getValue() && var6 && !this.p20n4k$midClickWasDown) {
         net.minecraft.entity.Entity var8 = var2.targetedEntity;
         if (var8 instanceof net.minecraft.entity.player.PlayerEntity) {
            net.minecraft.entity.player.PlayerEntity var7 = (net.minecraft.entity.player.PlayerEntity)var8;
            if (var7 != var2.player) {
               String var15 = var7.getGameProfile().getName();
               boolean var9 = FriendManager.toggleFriend(var15);
               P20n4kConfig.save();
               if (var2.player != null) {
                  var2.player.sendMessage(net.minecraft.text.Text.literal("p20n4k » ").formatted(new net.minecraft.util.Formatting[]{net.minecraft.util.Formatting.DARK_AQUA, net.minecraft.util.Formatting.BOLD}).append(net.minecraft.text.Text.literal((var9 ? "Dodano znajomego: " : "Usunieto znajomego: ") + var15).formatted(var9 ? net.minecraft.util.Formatting.GREEN : net.minecraft.util.Formatting.RED)), true);
               }
            }
         }
      }

      this.p20n4k$midClickWasDown = var6;
      ArrayList var14 = null;

      for(ClientModule var18 : P20n4kClientState.getModules()) {
         boolean var10 = AutoClickerLogic.isBindingDown(var2, var18.getKeyBinding());
         if (var18 == P20n4kClientState.AUTO_CLICKER && AutoClickerLogic.isHoldMode()) {
            if (!P20n4kClientState.AUTO_CLICKER.isEnabled() && var2.currentScreen == null && var2.player != null && !var2.player.isSpectator() && var10 && !var18.isKeyWasDown()) {
               int var11 = AutoClickerLogic.findHotbarSlotForBinding(var2, var18.getKeyBinding());
               if (var11 >= 0) {
                  var2.player.getInventory().selectedSlot = var11;
               }
            }

            var18.setKeyWasDown(var10);
         } else {
            if (P20n4kClientState.isActivated() && var2.currentScreen == null && var10 && !var18.isKeyWasDown()) {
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

      boolean var17 = !P20n4kClientState.FAST_PLACE_LEVERS.getValue() && FastPlaceLogic.isHoldingLever(var2.player) && FastPlaceLogic.isTargetLever(var2.world, var2.crosshairTarget);
      boolean var19 = var2.currentScreen == null && AutoClickerLogic.isBindingDown(var2, var2.options.useKey);
      if (var19 && FastPlaceState.isActiveFor(var2) && !var17) {
         if (!var2.options.useKey.isPressed()) {
            var2.options.useKey.setPressed(true);
         }

         boolean var20 = FastPlaceLogic.isLeverContext(var2.player, var2.world, var2.crosshairTarget);
         if (FastPlaceState.isTimerReady(var20, System.nanoTime())) {
            if (this.itemUseCooldown > 0) {
               this.itemUseCooldown = 0;
            }
         } else if (this.itemUseCooldown == 0) {
            this.itemUseCooldown = 1;
         }
      }

   }

   @Inject(
      method = {"doItemUse()V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void p20n4k$beforeDoItemUse(CallbackInfo var1) {
      net.minecraft.client.MinecraftClient var2 = (net.minecraft.client.MinecraftClient)(Object)this;
      if (FastPlaceState.shouldSuppressLeverToggle(var2)) {
         var1.cancel();
      } else if (AutoDripLogic.tryPlaceAndOpenTrapdoor(var2)) {
         var1.cancel();
      } else if (WaterThroughCobwebLogic.tryUseEmptyBucketThroughCobweb(var2)) {
         var1.cancel();
      } else {
         this.p20n4k$swappedTarget = false;
         if (CobwebPlacerLogic.isHoldingCobwebForUse(var2.player)) {
            net.minecraft.util.hit.BlockHitResult var3 = CobwebPlacerLogic.raycastBlockThroughPlayer(var2, 1.0F);
            if (var3 != null) {
               this.p20n4k$savedCrosshairTarget = this.crosshairTarget;
               this.p20n4k$savedTargetedEntity = this.targetedEntity;
               this.p20n4k$swappedTarget = true;
               this.crosshairTarget = var3;
               this.targetedEntity = null;
            }
         } else if (PaintThroughLogic.isHoldingPaintingForUse(var2.player)) {
            net.minecraft.util.hit.BlockHitResult var4 = PaintThroughLogic.raycastBlockForPainting(var2, 1.0F, true);
            if (var4 != null) {
               this.p20n4k$savedCrosshairTarget = this.crosshairTarget;
               this.p20n4k$savedTargetedEntity = this.targetedEntity;
               this.p20n4k$swappedTarget = true;
               this.crosshairTarget = var4;
               this.targetedEntity = null;
            }
         }

      }
   }

   @Inject(
      method = {"doItemUse()V"},
      at = {@At("RETURN")}
   )
   private void p20n4k$afterDoItemUse(CallbackInfo var1) {
      if (this.p20n4k$swappedTarget) {
         this.crosshairTarget = this.p20n4k$savedCrosshairTarget;
         this.targetedEntity = this.p20n4k$savedTargetedEntity;
         this.p20n4k$savedCrosshairTarget = null;
         this.p20n4k$savedTargetedEntity = null;
         this.p20n4k$swappedTarget = false;
      }

      net.minecraft.client.MinecraftClient var2 = (net.minecraft.client.MinecraftClient)(Object)this;
      if (FastPlaceState.isActiveFor(var2)) {
         if (!this.p20n4k$inFramePlace) {
            PacketSafety.tryConsumeAction(false);
         }

         boolean var3 = FastPlaceLogic.isLeverContext(var2.player, var2.world, var2.crosshairTarget);
         long var4 = System.nanoTime();
         FastPlaceState.markUsed(var3, var4);
         this.itemUseCooldown = FastPlaceState.isTimerReady(var3, var4) ? 0 : 1;
         if (var2.options.useKey.isPressed()) {
            FastPlaceState.markPlacedWhileHolding();
         }

         net.minecraft.util.hit.HitResult var7 = var2.crosshairTarget;
         if (var7 instanceof net.minecraft.util.hit.BlockHitResult) {
            net.minecraft.util.hit.BlockHitResult var6 = (net.minecraft.util.hit.BlockHitResult)var7;
            if (var6.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
               FastPlaceState.recordPlacement(var6);
            }
         }

      }
   }

   public void p20n4k$tryFramePlace() {
      net.minecraft.client.MinecraftClient var1 = (net.minecraft.client.MinecraftClient)(Object)this;
      if (var1.currentScreen == null && var1.player != null && var1.world != null && var1.interactionManager != null && AutoClickerLogic.isBindingDown(var1, var1.options.useKey) && FastPlaceState.isActiveFor(var1)) {
         net.minecraft.util.hit.HitResult var3 = var1.crosshairTarget;
         if (var3 instanceof net.minecraft.util.hit.BlockHitResult) {
            net.minecraft.util.hit.BlockHitResult var2 = (net.minecraft.util.hit.BlockHitResult)var3;
            if (var2.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
               if (!P20n4kClientState.FAST_PLACE_LEVERS.getValue() && FastPlaceLogic.isHoldingLever(var1.player) && FastPlaceLogic.isTargetLever(var1.world, var2)) {
                  return;
               }

               if (!FastPlaceState.canFramePlace(var1, var2)) {
                  return;
               }

               if (!PacketSafety.tryConsumeAction(P20n4kClientState.FAST_PLACE_ANTI_KICK.getValue())) {
                  return;
               }

               FastPlaceState.incrementFramePlacements();
               var1.options.useKey.wasPressed();
               this.itemUseCooldown = 0;
               this.p20n4k$inFramePlace = true;

               try {
                  this.doItemUse();
               } finally {
                  this.p20n4k$inFramePlace = false;
               }

               return;
            }
         }

      }
   }

   public void p20n4k$tryAutoClickFrame() {
      net.minecraft.client.MinecraftClient var1 = (net.minecraft.client.MinecraftClient)(Object)this;
      int var2 = AutoClickerLogic.pollClicksForFrame(var1);
      AhkScriptLogic.FrameClickCounts var3 = AhkScriptLogic.pollFrame(var1);
      if (var1.player != null && !var1.player.isDead() && !var1.player.isSpectator()) {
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
            if (!var1.player.isUsingItem() && PacketSafety.tryConsumeAction(var8)) {
               this.attackCooldown = 0;
               this.doAttack();
            }
         }

         for(int var9 = 0; var9 < var5; ++var9) {
            if (PacketSafety.tryConsumeAction(var8)) {
               this.itemUseCooldown = 0;
               this.doItemUse();
            }
         }

      }
   }
}
