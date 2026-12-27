package pl.p20n4kclient.mixin;

import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.input.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.p20n4kclient.modules.FreecamLogic;

@Mixin({net.minecraft.client.input.KeyboardInput.class})
public abstract class KeyboardInputMixin extends net.minecraft.client.input.Input {
   @Inject(
      method = {"tick()V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$freezePlayerInputInFreecam(CallbackInfo var3) {
      if (FreecamLogic.isActive()) {
         this.movementForward = 0.0F;
         this.movementSideways = 0.0F;
         this.playerInput = net.minecraft.util.PlayerInput.DEFAULT;
      }

   }
}
