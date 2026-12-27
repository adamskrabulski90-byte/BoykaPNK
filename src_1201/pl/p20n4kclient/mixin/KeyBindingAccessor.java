package pl.p20n4kclient.mixin;

import java.util.Map;
import net.minecraft.class_304;
import net.minecraft.class_3675;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_304.class})
public interface KeyBindingAccessor {
   @Accessor("field_1656")
   static Map<String, Integer> getCategoryOrderMap() {
      throw new AssertionError();
   }

   @Accessor("field_1655")
   class_3675.class_306 p20n4k$getBoundKey();
}
