package pl.p20n4kclient.mixin;

import java.util.Map;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({net.minecraft.client.option.KeyBinding.class})
public interface KeyBindingAccessor {
   @Accessor("CATEGORY_ORDER_MAP")
   static Map<String, Integer> getCategoryOrderMap() {
      throw new AssertionError();
   }

   @Accessor("boundKey")
   net.minecraft.client.util.InputUtil.Key p20n4k$getBoundKey();
}
