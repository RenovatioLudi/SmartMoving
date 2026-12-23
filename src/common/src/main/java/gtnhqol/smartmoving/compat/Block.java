package gtnhqol.smartmoving.compat;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.BasePressurePlateBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraft.world.level.material.Fluids;

/**
 * A modern block state seen the way 1.7.10 saw blocks: which family it belongs to ({@link #kind}, the 1.7.10 registry
 * name), its material, and its metadata value. The ported climbing code reads only these, so its rules stay as
 * written.
 */
public class Block {

    private static final Map<BlockState, Block> CACHE = new IdentityHashMap<>();

    public final BlockState state;
    /** The 1.7.10 registry name of the family this state belongs to, or the modern id for blocks without one. */
    public final String kind;
    public final int metadata;
    private final Material material;
    public final float slipperiness;

    Block(BlockState state, String kind, int metadata, Material material) {
        this.state = state;
        this.kind = kind;
        this.metadata = metadata;
        this.material = material;
        this.slipperiness = state.getBlock().getFriction();
    }

    public Material getMaterial() {
        return material;
    }

    public boolean isOpaqueCube() {
        return state.canOcclude() && !(this instanceof BlockSlab) && !(this instanceof BlockStairs);
    }

    /** A block's step sound: the event's id with the block's volume and pitch. */
    public record StepSound(String id, float volume, float pitch) {}

    public StepSound getStepSound(World world) {
        //#if <=26.3
        net.minecraft.world.level.block.SoundType type = state.getSoundType();
        return new StepSound(World.soundId(type.getStepSound()), type.getVolume(), type.getPitch());
        //#else
        net.minecraft.world.level.block.sounds.BlockSoundSet set = state.getSounds(world.level);
        String id = set.stepSound().map(sound -> World.soundId(sound.value())).orElse("");
        return new StepSound(id, set.volume(), set.pitch());
        //#endif
    }

    /** Forge's climbable hook: ladders, vines and every other block the game lets you climb. */
    public boolean isLadder() {
        return state.is(BlockTags.CLIMBABLE);
    }

    /** Whether a fence, wall or pane reaches out towards the neighbour in this horizontal direction. */
    public boolean connects(int dx, int dz) {
        if (dx != 0 && dz != 0) return false;
        BooleanProperty side = dz < 0 ? BlockStateProperties.NORTH : dz > 0 ? BlockStateProperties.SOUTH
                : dx < 0 ? BlockStateProperties.WEST : BlockStateProperties.EAST;
        if (state.hasProperty(side)) return state.getValue(side);
        EnumProperty<WallSide> wall = dz < 0 ? BlockStateProperties.NORTH_WALL : dz > 0 ? BlockStateProperties.SOUTH_WALL
                : dx < 0 ? BlockStateProperties.WEST_WALL : BlockStateProperties.EAST_WALL;
        return state.hasProperty(wall) && state.getValue(wall) != WallSide.NONE;
    }

    public static boolean is(Block block, String kind) {
        return block != null && block.kind.equals(kind);
    }

    public String getUnlocalizedName() {
        return switch (kind) {
            case "iron_bars" -> "tile.fenceIron";
            case "trapdoor" -> "tile.trapdoor";
            case "iron_trapdoor" -> "tile.trapdoor_iron";
            default -> kind;
        };
    }

    public static synchronized Block of(BlockState state) {
        Block block = CACHE.get(state);
        if (block == null) {
            block = create(state);
            CACHE.put(state, block);
        }
        return block;
    }

    /** The few blocks the sources name directly, in their default state. */
    public static Block getBlockFromName(String name) {
        return switch (name) {
            case "cobblestone" -> of(Blocks.COBBLESTONE.defaultBlockState());
            case "vine" -> of(Blocks.VINE.defaultBlockState());
            case "ladder" -> of(Blocks.LADDER.defaultBlockState());
            case "iron_bars" -> of(Blocks.IRON_BARS.defaultBlockState());
            case "cobblestone_wall" -> of(Blocks.COBBLESTONE_WALL.defaultBlockState());
            case "water" -> of(Blocks.WATER.defaultBlockState());
            case "lava" -> of(Blocks.LAVA.defaultBlockState());
            default -> throw new IllegalArgumentException(name);
        };
    }

    public String getRegistryId() {
        return BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
    }

    private static int horizontal(BlockState state) {
        return state.getValue(BlockStateProperties.HORIZONTAL_FACING).get2DDataValue();
    }

    private static Block create(BlockState state) {
        net.minecraft.world.level.block.Block b = state.getBlock();
        if (state.isAir()) return new Block(state, "air", 0, Material.air);
        if (b instanceof LiquidBlock) {
            //#if <=26.3
            boolean lava = state.getFluidState().is(Fluids.LAVA) || state.getFluidState().is(Fluids.FLOWING_LAVA);
            //#else
            boolean lava = state.getFluidState().is(Fluids.LAVA);
            //#endif
            return new BlockLiquid(state, lava ? "lava" : "water", state.getValue(BlockStateProperties.LEVEL),
                    lava ? Material.lava : Material.water);
        }
        //#if <=26.2
        boolean blocks = state.blocksMotion();
        //#else
        boolean blocks = state.isSolid() && b != net.minecraft.world.level.block.Blocks.COBWEB
                && b != net.minecraft.world.level.block.Blocks.BAMBOO_SAPLING;
        //#endif
        Material solid = blocks && !(b instanceof SnowLayerBlock) ? Material.rock : Material.plants;
        if (b instanceof LadderBlock) {
            // 1.7.10 ladder metadata: 2 faces north, 3 south, 4 west, 5 east
            int meta = switch (state.getValue(BlockStateProperties.HORIZONTAL_FACING)) {
                case NORTH -> 2;
                case SOUTH -> 3;
                case WEST -> 4;
                default -> 5;
            };
            return new Block(state, "ladder", meta, Material.plants);
        }
        if (b instanceof VineBlock) {
            int meta = (state.getValue(VineBlock.SOUTH) ? 1 : 0) | (state.getValue(VineBlock.WEST) ? 2 : 0)
                    | (state.getValue(VineBlock.NORTH) ? 4 : 0) | (state.getValue(VineBlock.EAST) ? 8 : 0);
            return new Block(state, "vine", meta, Material.plants);
        }
        if (b instanceof IronBarsBlock) {
            //#if <=26.3
            boolean metal = state.getSoundType() != net.minecraft.world.level.block.SoundType.GLASS;
            //#else
            boolean metal = !state.getSounds().map(net.minecraft.world.level.block.sounds.BlockSoundSets.GLASS::equals)
                    .orElse(false);
            //#endif
            return new BlockPane(state, metal ? "iron_bars" : "glass_pane", 0, solid);
        }
        if (b instanceof WallBlock) return new BlockWall(state, "cobblestone_wall", 0, solid);
        if (b instanceof FenceGateBlock) {
            int meta = horizontal(state) | (state.getValue(BlockStateProperties.OPEN) ? 4 : 0);
            return new BlockFenceGate(state, "fence_gate", meta, state.getValue(BlockStateProperties.OPEN) ? Material.plants : solid);
        }
        if (b instanceof FenceBlock) return new BlockFence(state, "fence", 0, solid);
        if (b instanceof SlabBlock) {
            SlabType type = state.getValue(BlockStateProperties.SLAB_TYPE);
            if (type == SlabType.DOUBLE) return new Block(state, "double_stone_slab", 0, solid);
            return new BlockSlab(state, "stone_slab", type == SlabType.TOP ? 8 : 0, solid);
        }
        if (b instanceof StairBlock) {
            // 1.7.10 stair metadata: the side it rises towards (east, west, south, north), plus 4 upside down
            int meta = switch (state.getValue(BlockStateProperties.HORIZONTAL_FACING)) {
                case EAST -> 0;
                case WEST -> 1;
                case SOUTH -> 2;
                default -> 3;
            };
            if (state.getValue(BlockStateProperties.HALF) == Half.TOP) meta |= 4;
            return new BlockStairs(state, "stone_stairs", meta, solid);
        }
        if (b instanceof TrapDoorBlock) {
            // 1.7.10: bits 0-1 give the side the open door stands on, 4 open, 8 upper half
            int meta = switch (state.getValue(BlockStateProperties.HORIZONTAL_FACING)) {
                case NORTH -> 0;
                case SOUTH -> 1;
                case WEST -> 2;
                default -> 3;
            };
            if (state.getValue(BlockStateProperties.OPEN)) meta |= 4;
            if (state.getValue(BlockStateProperties.HALF) == Half.TOP) meta |= 8;
            boolean wooden = state.is(BlockTags.WOODEN_TRAPDOORS);
            return new BlockTrapDoor(state, wooden ? "trapdoor" : "iron_trapdoor", meta, solid);
        }
        if (b instanceof DoorBlock) {
            int meta;
            if (state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER) {
                meta = 8 | (state.getValue(BlockStateProperties.DOOR_HINGE) == DoorHingeSide.RIGHT ? 1 : 0);
            } else {
                meta = switch (state.getValue(BlockStateProperties.HORIZONTAL_FACING)) {
                    case EAST -> 0;
                    case SOUTH -> 1;
                    case WEST -> 2;
                    default -> 3;
                };
                if (state.getValue(BlockStateProperties.OPEN)) meta |= 4;
            }
            return new Block(state, state.is(BlockTags.WOODEN_DOORS) ? "wooden_door" : "iron_door", meta, solid);
        }
        if (b instanceof BedBlock) return new Block(state, "bed", 0, solid);
        if (b instanceof WallSignBlock) return new Block(state, "wall_sign", 0, solid);
        if (b instanceof SignBlock) return new Block(state, "standing_sign", 0, solid);
        if (b instanceof BasePressurePlateBlock) return new BlockPressurePlate(state, "pressure_plate", 0, solid);
        if (b instanceof SnowLayerBlock) {
            return new Block(state, "snow_layer", state.getValue(BlockStateProperties.LAYERS) - 1, solid);
        }
        return new Block(state, BuiltInRegistries.BLOCK.getKey(b).toString(), 0, solid);
    }
}
