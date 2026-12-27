package pl.p20n4kclient.modules;

import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1802;
import net.minecraft.class_239;
import net.minecraft.class_2533;
import net.minecraft.class_2680;
import net.minecraft.class_2848;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_746;
import net.minecraft.class_239.class_240;
import net.minecraft.class_2848.class_2849;
import pl.p20n4kclient.P20n4kClientState;

public final class AutoDripLogic {
   private AutoDripLogic() {
   }

   public static boolean tryPlaceAndOpenTrapdoor(class_310 var0) {
      if (P20n4kClientState.isActivated() && P20n4kClientState.AUTO_DRIP.isEnabled()) {
         if (var0 != null && var0.field_1724 != null && var0.field_1687 != null && var0.field_1761 != null) {
            class_239 var2 = var0.field_1765;
            if (var2 instanceof class_3965) {
               class_3965 var1 = (class_3965)var2;
               if (var1.method_17783() == class_240.field_1332) {
                  class_2680 var10 = var0.field_1687.method_8320(var1.method_17777());
                  if (!(var10.method_26204() instanceof class_2533)) {
                     return false;
                  }

                  class_746 var3 = var0.field_1724;
                  class_1268 var4 = null;
                  if (var3.method_6047().method_31574(class_1802.field_28042)) {
                     var4 = class_1268.field_5808;
                  } else if (var3.method_6079().method_31574(class_1802.field_28042) && var3.method_6047().method_7960()) {
                     var4 = class_1268.field_5810;
                  }

                  if (var4 == null) {
                     return false;
                  }

                  boolean var5 = var3.method_5715();
                  if (!var5) {
                     var3.method_5660(true);
                     if (var3.field_3944 != null) {
                        var3.field_3944.method_2883(new class_2848(var3, class_2849.field_12979));
                     }
                  }

                  class_1269 var6 = var0.field_1761.method_2896(var3, var4, var1);
                  if (var6.method_23665()) {
                     var3.method_6104(var4);
                  }

                  var3.method_5660(false);
                  if (var3.field_3944 != null) {
                     var3.field_3944.method_2883(new class_2848(var3, class_2849.field_12984));
                  }

                  class_2680 var7 = var0.field_1687.method_8320(var1.method_17777());
                  if (var7.method_26204() instanceof class_2533) {
                     boolean var8 = (Boolean)var7.method_11654(class_2533.field_11631);
                     if (!P20n4kClientState.AUTO_DRIP_ONLY_OPEN.getValue() || !var8) {
                        class_1269 var9 = var0.field_1761.method_2896(var3, var4, var1);
                        if (var9.method_23665()) {
                           var3.method_6104(var4);
                        }
                     }
                  }

                  if (var5) {
                     var3.method_5660(true);
                     if (var3.field_3944 != null) {
                        var3.field_3944.method_2883(new class_2848(var3, class_2849.field_12979));
                     }
                  }

                  return true;
               }
            }

            return false;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }
}
