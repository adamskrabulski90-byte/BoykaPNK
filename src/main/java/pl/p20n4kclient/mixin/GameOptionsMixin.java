package pl.p20n4kclient.mixin;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.GameOptions;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.p20n4kclient.P20n4kClientState;

@Mixin({net.minecraft.client.option.GameOptions.class})
public class GameOptionsMixin {
   @Shadow
   @Final
   @Mutable
   public net.minecraft.client.option.KeyBinding[] allKeys;

   @Inject(
      method = {"load()V"},
      at = {@At("HEAD")}
   )
   private void p20n4k$registerKeyBindings(CallbackInfo var1) {
      ArrayList var2 = new ArrayList(List.of(this.allKeys));
      boolean var3 = false;

      for(net.minecraft.client.option.KeyBinding var5 : P20n4kClientState.getAllKeyBindings()) {
         if (!var2.contains(var5)) {
            var2.add(var5);
            var3 = true;
         }
      }

      if (var3) {
         this.allKeys = (net.minecraft.client.option.KeyBinding[])var2.toArray(new net.minecraft.client.option.KeyBinding[0]);
      }

   }
}
