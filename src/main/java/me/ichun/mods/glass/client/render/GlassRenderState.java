package me.ichun.mods.glass.client.render;

import java.util.ArrayList;
import java.util.List;
import me.ichun.mods.glass.client.portal.ChannelFeed;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Direction;

/**
 * Everything the renderer needs, captured on the extract step. In 26.x the renderer no longer touches the
 * block entity during submit, so all per-frame values (fades, lerped rotations, fog colour...) are baked here.
 */
public class GlassRenderState extends BlockEntityRenderState {
   public enum Kind { BASE, MASTER, WIRELESS }

   public Kind kind = Kind.BASE;
   public Direction placingFace = Direction.NORTH;

   // master: beacon
   public MovingBlockRenderState beacon;
   public float beaconRotation;

   // wireless: crystal
   public float crystalSpin;
   public net.minecraft.client.renderer.entity.state.EndCrystalRenderState crystal;

   /** A set of planes to draw: either one quad per face, or a triangle strip fan towards linked wireless blocks. */
   public static class Planes {
      public float r = 1.0F;
      public float g = 1.0F;
      public float b = 1.0F;
      public double pushback = 0.501;
      /** Quad mode: faces to draw, each with its alpha. */
      public final List<Direction> faces = new ArrayList<>();
      public float alpha = 1.0F;
      /** Strip mode: positions (xyz triples, relative to the block) with per-vertex alpha. */
      public float[] stripPositions;
      public float[] stripAlpha;
   }

   /** Fog-coloured planes drawn when this render is part of a feed pass (so nested glass shows fog, not itself). */
   public Planes feedFogPlanes;
   /** Planes that show the remote feed (only when a ready feed exists and we're not inside a feed pass). */
   public Planes feedPlanes;
   public ChannelFeed feed;
   /** The always-visible outer planes (fade out when the glass turns off). */
   public Planes outerPlanes;
}
