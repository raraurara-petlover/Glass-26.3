package me.ichun.mods.glass.common.packet;

import java.util.List;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassMaster;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record PacketWirelessOrder(BlockPos pos, List<BlockPos> channel) implements CustomPacketPayload {
   public static final CustomPacketPayload.Type<PacketWirelessOrder> TYPE = new CustomPacketPayload.Type(Identifier.fromNamespaceAndPath("generallaymansaestheticspyingscreen", "wireless_order"));
   public static final StreamCodec<FriendlyByteBuf, PacketWirelessOrder> STREAM_CODEC;

   public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(PacketWirelessOrder msg, IPayloadContext ctx) {
      Player player = ctx.player();
      if (player.level().isLoaded(msg.pos)) {
         BlockEntity te = player.level().getBlockEntity(msg.pos);
         if (te instanceof TileEntityGlassMaster) {
            TileEntityGlassMaster master = (TileEntityGlassMaster)te;
            if (!master.active) {
               master.wirelessPos.clear();
               master.wirelessPos.addAll(msg.channel);
               master.setChanged();
               player.level().sendBlockUpdated(msg.pos, player.level().getBlockState(msg.pos), player.level().getBlockState(msg.pos), 3);
            }
         }

      }
   }

   static {
      STREAM_CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, PacketWirelessOrder::pos, BlockPos.STREAM_CODEC.apply(ByteBufCodecs.list(1024)), PacketWirelessOrder::channel, PacketWirelessOrder::new);
   }
}
