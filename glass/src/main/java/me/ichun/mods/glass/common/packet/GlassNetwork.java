package me.ichun.mods.glass.common.packet;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class GlassNetwork {
   public static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar registrar = event.registrar("1");
      registrar.playToServer(PacketSetChannel.TYPE, PacketSetChannel.STREAM_CODEC, PacketSetChannel::handle);
      registrar.playToServer(PacketSetProjector.TYPE, PacketSetProjector.STREAM_CODEC, PacketSetProjector::handle);
      registrar.playToServer(PacketWirelessOrder.TYPE, PacketWirelessOrder.STREAM_CODEC, PacketWirelessOrder::handle);
   }

   public static void sendToServer(CustomPacketPayload packet) {
      ClientPacketDistributor.sendToServer(packet);
   }
}
