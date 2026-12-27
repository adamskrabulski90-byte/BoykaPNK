package pl.p20n4kclient.mixin;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_304;
import net.minecraft.class_315;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.p20n4kclient.P20n4kClientState;

@Mixin({class_315.class})
public class GameOptionsMixin {
   @Shadow
   @Final
   @Mutable
   public class_304[] field_1839;

   @Inject(
      method = {"method_1636()V"},
      at = {@At("HEAD")}
   )
   private void p20n4k$registerKeyBindings(CallbackInfo var1) {
      ArrayList var2 = new ArrayList(List.of(this.field_1839));
      boolean var3 = false;

      for(class_304 var5 : P20n4kClientState.getAllKeyBindings()) {
         if (!var2.contains(var5)) {
            var2.add(var5);
            var3 = true;
         }
      }

      if (var3) {
         this.field_1839 = (class_304[])var2.toArray(new class_304[0]);
      }

   }
}
