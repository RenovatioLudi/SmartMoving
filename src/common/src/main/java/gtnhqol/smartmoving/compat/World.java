package gtnhqol.smartmoving.compat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A level seen through the 1.7.10 World calls the ported sources make. */
public final class World {

    public final Level level;
    public final boolean isRemote;

    private World(Level level) {
        this.level = level;
        this.isRemote = level.isClientSide();
    }

    private static World last;

    public static World of(Level level) {
        World world = last;
        if (world == null || world.level != level) last = world = new World(level);
        return world;
    }

    public BlockState getState(int x, int y, int z) {
        return level.getBlockState(new BlockPos(x, y, z));
    }

    public Block getBlock(int x, int y, int z) {
        return Block.of(getState(x, y, z));
    }

    public int getBlockMetadata(int x, int y, int z) {
        return getBlock(x, y, z).metadata;
    }

    public boolean isAirBlock(int x, int y, int z) {
        return getState(x, y, z).isAir();
    }

    public boolean isBlockNormalCubeDefault(int x, int y, int z, boolean unloaded) {
        BlockPos pos = new BlockPos(x, y, z);
        if (!level.hasChunkAt(pos)) return unloaded;
        return level.getBlockState(pos).isRedstoneConductor(level, pos);
    }

    /**
     * The liquid in a block space, whether it is the block itself or water held by a waterlogged block or plant:
     * {@link Material#water}, {@link Material#lava} or null.
     */
    public Material getLiquid(int x, int y, int z) {
        FluidState fluid = level.getFluidState(new BlockPos(x, y, z));
        if (fluid.isEmpty()) return null;
        //#if <=26.3
        if (fluid.is(Fluids.LAVA) || fluid.is(Fluids.FLOWING_LAVA)) return Material.lava;
        if (fluid.is(Fluids.WATER) || fluid.is(Fluids.FLOWING_WATER)) return Material.water;
        //#else
        if (fluid.is(Fluids.LAVA)) return Material.lava;
        if (fluid.is(Fluids.WATER)) return Material.water;
        //#endif
        return null;
    }

    /** The 1.7.10 liquid metadata: 0 source, 1 to 7 flowing and thinner, 8 and up falling. */
    public int getLiquidMetadata(int x, int y, int z) {
        FluidState fluid = level.getFluidState(new BlockPos(x, y, z));
        if (fluid.isEmpty() || fluid.isSource()) return 0;
        //#if <=26.3
        boolean falling = fluid.getValue(net.minecraft.world.level.material.FlowingFluid.FALLING);
        //#else
        boolean falling = fluid.isFalling();
        //#endif
        return falling ? 8 : 8 - fluid.getAmount();
    }

    public List<AxisAlignedBB> getCollidingBoundingBoxes(Entity entity, AxisAlignedBB box) {
        List<AxisAlignedBB> boxes = new ArrayList<>();
        AABB area = box.toAABB();
        for (VoxelShape shape : level.getCollisions(entity, area)) {
            for (AABB part : shape.toAabbs()) {
                if (part.intersects(area)) boxes.add(AxisAlignedBB.of(part));
            }
        }
        return boxes;
    }

    /** Crack particles of the block under a slide. */
    /** A sound event's registry id. */
    public static String soundId(SoundEvent sound) {
        Object key = BuiltInRegistries.SOUND_EVENT.getKey(sound);
        return key == null ? "" : key.toString();
    }

    /** 1.7.10's playSound at a position, heard on this client only. */
    public void playLocalSound(double x, double y, double z, String id, float volume, float pitch) {
        SoundEvent sound = sound(id);
        if (sound != null) level.playLocalSound(x, y, z, sound, SoundSource.PLAYERS, volume, pitch, false);
    }

    /** The registered sound of an id, or null. */
    public static SoundEvent sound(String id) {
        //#if <=1.21.1
        return BuiltInRegistries.SOUND_EVENT.get(net.minecraft.resources.ResourceLocation.tryParse(id));
        //#else
        return BuiltInRegistries.SOUND_EVENT.getOptional(net.minecraft.resources.Identifier.tryParse(id)).orElse(null);
        //#endif
    }

    public void spawnBlockCrack(Block block, double x, double y, double z, double mx, double my, double mz) {
        if (block.state.isAir()) return;
        spawnParticle(new BlockParticleOption(ParticleTypes.BLOCK, block.state), x, y, z, mx, my, mz);
    }

    public void spawnParticle(ParticleOptions options, double x, double y, double z, double mx, double my, double mz) {
        level.addParticle(options, x, y, z, mx, my, mz);
    }
}
