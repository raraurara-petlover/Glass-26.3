package me.ichun.mods.glass.client.sound;

import me.ichun.mods.glass.client.core.EventHandlerClient;
import me.ichun.mods.glass.client.portal.TerminalPlacement;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;

public class SoundGlassAmbience extends AbstractTickableSoundInstance {
   public final TerminalPlacement placement;

   public SoundGlassAmbience(SoundEvent soundIn, SoundSource categoryIn, float volume, float pitch, TerminalPlacement placement) {
      super(soundIn, categoryIn, SoundInstance.createUnseededRandom());
      this.volume = volume;
      this.pitch = pitch;
      this.looping = true;
      this.delay = 0;
      this.x = (double)placement.master.getBlockPos().getX();
      this.y = (double)placement.master.getBlockPos().getY();
      this.z = (double)placement.master.getBlockPos().getZ();
      this.placement = placement;
   }

   public void tick() {
      if (!EventHandlerClient.terminalPlacements.containsValue(this.placement)) {
         this.stop();
      } else {
         Entity ent = Minecraft.getInstance().getCameraEntity();
         if (ent != null) {
            BlockPos closest = null;
            double dist = Double.MAX_VALUE;

            for(TileEntityGlassBase base : this.placement.activeBlocks) {
               double d0 = ent.getX() - ((double)base.getBlockPos().getX() + (double)0.5F);
               double d1 = ent.getY() + (double)ent.getEyeHeight() - ((double)base.getBlockPos().getY() + (double)0.5F);
               double d2 = ent.getZ() - ((double)base.getBlockPos().getZ() + (double)0.5F);
               double dista = Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
               if (dista < dist) {
                  dist = dista;
                  closest = base.getBlockPos();
               }
            }

            if (closest != null) {
               this.x = (double)closest.getX() + (double)0.5F;
               this.y = (double)closest.getY() + (double)0.5F;
               this.z = (double)closest.getZ() + (double)0.5F;
            }
         }

      }
   }
}
