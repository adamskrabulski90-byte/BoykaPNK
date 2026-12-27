package pl.p20n4kclient.modules;

import net.minecraft.class_1268;
import net.minecraft.class_1750;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_3965;
import net.minecraft.class_746;
import net.minecraft.class_239.class_240;
import pl.p20n4kclient.P20n4kClientState;

public final class NoSelfCobwebLogic {
   private static final double HITBOX_EPSILON = 1.0E-7;

   private NoSelfCobwebLogic() {
   }

   public static boolean shouldBlockCobwebPlacement(class_746 var0, class_1268 var1, class_3965 var2) {
      if (!P20n4kClientState.NO_SELF_COBWEB.isEnabled()) {
         return false;
      } else if (var0 != null && var1 != null && var2 != null && !var0.method_7325()) {
         if (var2.method_17783() != class_240.field_1332) {
            return false;
         } else {
            class_1799 var3 = var0.method_5998(var1);
            if (!var3.method_31574(class_1802.field_8786)) {
               return false;
            } else {
               class_1750 var4 = new class_1750(var0, var1, var3, var2);
               class_2338 var5 = var4.method_8037();
               class_238 var6 = var0.method_5829().method_1011(1.0E-7);
               return var6.method_994(new class_238(var5));
            }
         }
      } else {
         return false;
      }
   }
}
