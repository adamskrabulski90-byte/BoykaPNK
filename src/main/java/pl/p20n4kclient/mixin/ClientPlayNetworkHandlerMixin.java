package pl.p20n4kclient.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.HealthUpdateS2CPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.s2c.play.DeathMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.OverlayMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.p20n4kclient.modules.AutoTotemLogic;
import pl.p20n4kclient.modules.DeathClownLogic;
import pl.p20n4kclient.modules.KillAnimationLogic;
import pl.p20n4kclient.modules.KillSoundLogic;
import pl.p20n4kclient.modules.ServerJoinLogic;

@Mixin({net.minecraft.client.network.ClientPlayNetworkHandler.class})
public class ClientPlayNetworkHandlerMixin {
   @Inject(
      method = {"onGameJoin(Lnet/minecraft/network/packet/s2c/play/GameJoinS2CPacket;)V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$onGameJoin(net.minecraft.network.packet.s2c.play.GameJoinS2CPacket var1, CallbackInfo var2) {
      net.minecraft.client.MinecraftClient var3 = net.minecraft.client.MinecraftClient.getInstance();
      if (var3 != null && var3.isOnThread()) {
         ServerJoinLogic.onGameJoin(var3);
      }

   }

   @Inject(
      method = {"onEntityStatus(Lnet/minecraft/network/packet/s2c/play/EntityStatusS2CPacket;)V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$onEntityStatus(net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket var1, CallbackInfo var2) {
      net.minecraft.client.MinecraftClient var3 = net.minecraft.client.MinecraftClient.getInstance();
      if (var3 != null && var3.isOnThread() && var3.world != null) {
         if (var1.getStatus() == 3) {
            net.minecraft.entity.Entity var4 = var1.getEntity(var3.world);
            if (var4 == var3.player) {
               DeathClownLogic.onSelfDeathDetected();
            } else if (var4 != null) {
               KillSoundLogic.onDeathStatus(var3, var4);
               KillAnimationLogic.onDeathStatus(var3, var4);
            }
         } else if (var1.getStatus() == 35) {
            net.minecraft.entity.Entity var5 = var1.getEntity(var3.world);
            if (var5 == var3.player) {
               AutoTotemLogic.onSelfTotemPop(var3);
            }
         }

      }
   }

   @Inject(
      method = {"onHealthUpdate(Lnet/minecraft/network/packet/s2c/play/HealthUpdateS2CPacket;)V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$onHealthUpdate(net.minecraft.network.packet.s2c.play.HealthUpdateS2CPacket var1, CallbackInfo var2) {
      net.minecraft.client.MinecraftClient var3 = net.minecraft.client.MinecraftClient.getInstance();
      if (var3 != null && var3.isOnThread() && var1 != null && var1.getHealth() <= 0.0F) {
         DeathClownLogic.onSelfDeathDetected();
      }

   }

   @Inject(
      method = {"onDeathMessage(Lnet/minecraft/network/packet/s2c/play/DeathMessageS2CPacket;)V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$onDeathMessage(net.minecraft.network.packet.s2c.play.DeathMessageS2CPacket var1, CallbackInfo var2) {
      net.minecraft.client.MinecraftClient var3 = net.minecraft.client.MinecraftClient.getInstance();
      if (var3 != null && var3.isOnThread()) {
         DeathClownLogic.onSelfDeathDetected();
      }

   }

   @Inject(
      method = {"onGameMessage(Lnet/minecraft/network/packet/s2c/play/GameMessageS2CPacket;)V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$onGameMessage(net.minecraft.network.packet.s2c.play.GameMessageS2CPacket var1, CallbackInfo var2) {
      net.minecraft.client.MinecraftClient var3 = net.minecraft.client.MinecraftClient.getInstance();
      if (var3 != null && var3.isOnThread() && var1 != null && var1.content() != null) {
         KillSoundLogic.onChatMessage(var3, var1.content().getString());
      }
   }

   @Inject(
      method = {"onOverlayMessage(Lnet/minecraft/network/packet/s2c/play/OverlayMessageS2CPacket;)V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$onOverlayMessage(net.minecraft.network.packet.s2c.play.OverlayMessageS2CPacket var1, CallbackInfo var2) {
      net.minecraft.client.MinecraftClient var3 = net.minecraft.client.MinecraftClient.getInstance();
      if (var3 != null && var3.isOnThread() && var1 != null && var1.content() != null) {
         KillSoundLogic.onChatMessage(var3, var1.content().getString());
      }
   }

   @Inject(
      method = {"onTitle(Lnet/minecraft/network/packet/s2c/play/TitleS2CPacket;)V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$onTitle(net.minecraft.network.packet.s2c.play.TitleS2CPacket var1, CallbackInfo var2) {
      net.minecraft.client.MinecraftClient var3 = net.minecraft.client.MinecraftClient.getInstance();
      if (var3 != null && var3.isOnThread() && var1 != null && var1.text() != null) {
         KillSoundLogic.onChatMessage(var3, var1.text().getString());
      }
   }

   @Inject(
      method = {"onSubtitle(Lnet/minecraft/network/packet/s2c/play/SubtitleS2CPacket;)V"},
      at = {@At("TAIL")}
   )
   private void p20n4k$onSubtitle(net.minecraft.network.packet.s2c.play.SubtitleS2CPacket var1, CallbackInfo var2) {
      net.minecraft.client.MinecraftClient var3 = net.minecraft.client.MinecraftClient.getInstance();
      if (var3 != null && var3.isOnThread() && var1 != null && var1.text() != null) {
         KillSoundLogic.onChatMessage(var3, var1.text().getString());
      }
   }
}
