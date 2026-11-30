package me.ichun.mods.glass.common.packet;

import me.ichun.mods.glass.common.tileentity.TileEntityGlassMaster;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassWireless;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record PacketSetProjector(BlockPos wirelessPos, BlockPos masterPos) implements CustomPacketPayload {
   public static final CustomPacketPayload.Type<PacketSetProjector> TYPE = new CustomPacketPayload.Type(Identifier.fromNamespaceAndPath("generallaymansaestheticspyingscreen", "set_projector"));
   public static final StreamCodec<FriendlyByteBuf, PacketSetProjector> STREAM_CODEC;

   public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(PacketSetProjector msg, IPayloadContext ctx) {
      Player player = ctx.player();
      if (player.level().isLoaded(msg.wirelessPos) && player.level().isLoaded(msg.masterPos)) {
         BlockEntity te = player.level().getBlockEntity(msg.masterPos);
         if (player.level().getBlockEntity(msg.wirelessPos) instanceof TileEntityGlassWireless && te instanceof TileEntityGlassMaster) {
            TileEntityGlassMaster master = (TileEntityGlassMaster)te;
            master.wirelessPos.add(msg.wirelessPos);
            master.setChanged();
            player.level().sendBlockUpdated(msg.masterPos, player.level().getBlockState(msg.masterPos), player.level().getBlockState(msg.masterPos), 3);
         }

      }
   }

   static {
      STREAM_CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, PacketSetProjector::wirelessPos, BlockPos.STREAM_CODEC, PacketSetProjector::masterPos, PacketSetProjector::new);
   }
}
