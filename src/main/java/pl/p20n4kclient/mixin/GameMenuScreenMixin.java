package pl.p20n4kclient.mixin;

import net.minecraft.text.Text;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.p20n4kclient.P20n4kClientState;
import pl.p20n4kclient.ui.P20n4kActivationScreen;
import pl.p20n4kclient.ui.P20n4kClientScreen;

@Mixin({net.minecraft.client.gui.screen.GameMenuScreen.class})
public abstract class GameMenuScreenMixin extends net.minecraft.client.gui.screen.Screen {
   protected GameMenuScreenMixin(net.minecraft.text.Text var1) {
      super(var1);
   }

   @Inject(
      method = {"initWidgets()V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$addClientMenuButton(CallbackInfo var1) {
      this.addDrawableChild(net.minecraft.client.gui.widget.ButtonWidget.builder(net.minecraft.text.Text.literal("p20n4k client"), (var1x) -> {
         if (this.client != null) {
            this.client.setScreen((net.minecraft.client.gui.screen.Screen)(P20n4kClientState.isActivated() ? new P20n4kClientScreen(this) : new P20n4kActivationScreen()));
         }

      }).dimensions(10, 10, 104, 20).build());
   }
}
