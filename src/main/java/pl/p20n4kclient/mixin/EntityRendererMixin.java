package pl.p20n4kclient.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.p20n4kclient.P20n4kClientState;

@Mixin({net.minecraft.client.render.entity.EntityRenderer.class})
public class EntityRendererMixin<T extends net.minecraft.entity.Entity> {
   @Inject(
      method = {"renderLabelIfPresent(Lnet/minecraft/entity/Entity;Lnet/minecraft/text/Text;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void p20n4k$hideVanillaPlayerLabels(T var1, net.minecraft.text.Text var2, net.minecraft.client.util.math.MatrixStack var3, net.minecraft.client.render.VertexConsumerProvider var4, int var5, CallbackInfo var6) {
      if (P20n4kClientState.NAME_TAGS.isEnabled() && var1 instanceof net.minecraft.entity.player.PlayerEntity) {
         var6.cancel();
      }

   }
}
