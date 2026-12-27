package pl.p20n4kclient.modules;

import net.minecraft.class_1297;
import net.minecraft.class_310;
import pl.p20n4kclient.P20n4kClientState;

public final class NoPushLogic {
   private NoPushLogic() {
   }

   public static boolean shouldCancelEntityPush(class_1297 var0) {
      class_310 var1 = class_310.method_1551();
      return var1 != null && var0 == var1.field_1724 && P20n4kClientState.NO_PUSH.isEnabled() && P20n4kClientState.NO_PUSH_ENTITIES.getValue();
   }

   public static boolean shouldCancelFluidPush(class_1297 var0) {
      class_310 var1 = class_310.method_1551();
      return var1 != null && var0 == var1.field_1724 && P20n4kClientState.NO_PUSH.isEnabled() && P20n4kClientState.NO_PUSH_FLUIDS.getValue();
   }

   public static boolean shouldCancelBlockPush(class_1297 var0) {
      class_310 var1 = class_310.method_1551();
      return var1 != null && var0 == var1.field_1724 && P20n4kClientState.NO_PUSH.isEnabled() && P20n4kClientState.NO_PUSH_BLOCKS.getValue();
   }
}
