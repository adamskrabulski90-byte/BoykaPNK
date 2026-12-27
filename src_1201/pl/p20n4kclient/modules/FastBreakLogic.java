package pl.p20n4kclient.modules;

import net.minecraft.class_1810;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import pl.p20n4kclient.P20n4kClientState;

public final class FastBreakLogic {
   private FastBreakLogic() {
   }

   public static boolean isActive(class_310 var0) {
      if (P20n4kClientState.FAST_BREAK.isEnabled() && var0 != null && var0.field_1724 != null && var0.field_1687 != null) {
         return P20n4kClientState.FAST_BREAK_ONLY_PICKAXE.getValue() ? var0.field_1724.method_6047().method_7909() instanceof class_1810 : true;
      } else {
         return false;
      }
   }

   public static int clampCooldown(int var0) {
      int var1 = Math.round(P20n4kClientState.FAST_BREAK_DELAY.getValue());
      return Math.min(var0, var1);
   }

   public static float adjustBreakingProgress(class_310 var0, class_2338 var1, float var2) {
      if (!isActive(var0)) {
         return var2;
      } else {
         class_2680 var3 = var0.field_1687.method_8320(var1);
         if (var3.method_26215()) {
            return var2;
         } else {
            float var4 = var3.method_26165(var0.field_1724, var0.field_1687, var1);
            FastBreakMode var5 = P20n4kClientState.FAST_BREAK_MODE.getValue();
            float var10000;
            switch (var5.ordinal()) {
               case 0:
                  float var7 = P20n4kClientState.FAST_BREAK_DAMAGE.getValue();
                  var10000 = var2 + var4 >= var7 ? 1.0F : var2;
                  break;
               case 1:
                  if (var2 <= 0.0F) {
                     var10000 = var2;
                  } else {
                     float var6 = Math.max(0.0F, P20n4kClientState.FAST_BREAK_SPEED.getValue() - 1.0F) * var4;
                     var10000 = Math.min(1.0F, var2 + var6);
                  }
                  break;
               case 2:
                  var10000 = 1.0F;
                  break;
               default:
                  throw new IncompatibleClassChangeError();
            }

            return var10000;
         }
      }
   }

   public static enum FastBreakMode {
      DAMAGE("Damage"),
      SPEED("Speed"),
      INSTANT("Instant");

      private final String label;

      private FastBreakMode(String var3) {
         this.label = var3;
      }

      public String getLabel() {
         return this.label;
      }

      // $FF: synthetic method
      private static FastBreakMode[] $values() {
         return new FastBreakMode[]{DAMAGE, SPEED, INSTANT};
      }
   }
}
