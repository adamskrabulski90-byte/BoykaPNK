package pl.p20n4kclient.modules;

import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1890;
import net.minecraft.class_1893;
import net.minecraft.class_2828;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_746;
import pl.p20n4kclient.P20n4kClientState;
import pl.p20n4kclient.mixin.ClientPlayerEntityAccessor;

public final class BackKnockLogic {
   private BackKnockLogic() {
   }

   public static boolean hasKnockbackEnchant(class_1799 var0) {
      return var0 != null && !var0.method_7960() && class_1890.method_8225(class_1893.field_9121, var0) > 0;
   }

   public static void onBeforeAttack(class_310 var0, class_1657 var1, class_1297 var2) {
      if (P20n4kClientState.BACK_KNOCK.isEnabled() && var0 != null && var1 instanceof class_746 var3) {
         if (var2 != null && var2 != var3 && var2 instanceof class_1309) {
            if (!FriendManager.shouldProtect(var2)) {
               if (!P20n4kClientState.BACK_KNOCK_ONLY_ENCHANT.getValue() || hasKnockbackEnchant(var3.method_6047())) {
                  if (var3.field_3944 != null) {
                     float var4 = P20n4kClientState.BACK_KNOCK_ANGLE.getValue();
                     float var5 = class_3532.method_15393(var3.method_36454() + var4);
                     float var6 = var3.method_36455();
                     if (!P20n4kClientState.BACK_KNOCK_SILENT.getValue()) {
                        var3.method_36456(var5);
                     }

                     var3.field_3944.method_2883(new class_2828.class_2831(var5, var6, var3.method_24828()));
                     ((ClientPlayerEntityAccessor)var3).p20n4k$setLastYaw(var5);
                  }
               }
            }
         }
      }
   }
}
