package me.ichun.mods.glass.common.packet;

import me.ichun.mods.glass.common.tileentity.TileEntityGlassMaster;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassTerminal;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record PacketSetChannel(BlockPos pos, String channel) implements CustomPacketPayload {
   public static final CustomPacketPayload.Type<PacketSetChannel> TYPE = new CustomPacketPayload.Type(Identifier.fromNamespaceAndPath("generallaymansaestheticspyingscreen", "set_channel"));
   public static final StreamCodec<FriendlyByteBuf, PacketSetChannel> STREAM_CODEC;

   public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(PacketSetChannel msg, IPayloadContext ctx) {
      Player player = ctx.player();
      if (player.level().isLoaded(msg.pos)) {
         BlockEntity te = player.level().getBlockEntity(msg.pos);
         if (te instanceof TileEntityGlassTerminal) {
            TileEntityGlassTerminal terminal = (TileEntityGlassTerminal)te;
            terminal.channelName = msg.channel;
            terminal.setChanged();
            player.level().sendBlockUpdated(msg.pos, player.level().getBlockState(msg.pos), player.level().getBlockState(msg.pos), 3);
         } else if (te instanceof TileEntityGlassMaster) {
            TileEntityGlassMaster master = (TileEntityGlassMaster)te;
            if (!master.active) {
               master.setChannel = msg.channel;
               master.setChanged();
               player.level().sendBlockUpdated(msg.pos, player.level().getBlockState(msg.pos), player.level().getBlockState(msg.pos), 3);
            }
         }

      }
   }

   static {
      STREAM_CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, PacketSetChannel::pos, ByteBufCodecs.stringUtf8(64), PacketSetChannel::channel, PacketSetChannel::new);
   }
}
