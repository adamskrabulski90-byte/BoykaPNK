package pl.p20n4kclient.modules;

import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1810;
import net.minecraft.class_239;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_239.class_240;
import pl.p20n4kclient.P20n4kClientState;

public final class BreakThroughPlayersLogic {
   private BreakThroughPlayersLogic() {
   }

   public static class_3965 raycastBlockThroughPlayer(class_310 var0, float var1) {
      if (!P20n4kClientState.BREAK_THROUGH.isEnabled()) {
         return null;
      } else if (var0 != null && var0.field_1724 != null && var0.field_1687 != null && !var0.field_1724.method_7325()) {
         if (!(var0.field_1724.method_6047().method_7909() instanceof class_1810)) {
            return null;
         } else {
            class_239 var3 = var0.field_1765;
            if (var3 instanceof class_3966) {
               class_3966 var2 = (class_3966)var3;
               Object var9 = var0.method_1560();
               if (var9 == null) {
                  var9 = var0.field_1724;
               }

               class_1297 var4 = var2.method_17782();
               if (var4 instanceof class_1657 && var4 != var9) {
                  double var5 = var0.field_1761 != null ? (double)var0.field_1761.method_2904() : (double)4.5F;
                  class_239 var7 = ((class_1297)var9).method_5745(var5, var1, false);
                  if (var7 instanceof class_3965) {
                     class_3965 var8 = (class_3965)var7;
                     if (var7.method_17783() == class_240.field_1332) {
                        return var8;
                     }
                  }

                  return null;
               } else {
                  return null;
               }
            } else {
               return null;
            }
         }
      } else {
         return null;
      }
   }
}
