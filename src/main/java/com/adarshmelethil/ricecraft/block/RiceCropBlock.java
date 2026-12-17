package com.adarshmelethil.ricecraft.block;

import com.adarshmelethil.ricecraft.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.CommonHooks;
import org.jspecify.annotations.Nullable;

/**
 * Realistic rice paddy crop:
 * - Stages 0-3 grow as a single block (can be submerged in shallow 1-block waterlogged paddy soil).
 * - Stages 4-7 emerge above the water as a 2-block-tall rice stalk with golden panicles.
 * - Flooded mud/farmland grows significantly faster than dry upland farmland.
 * - Right-clicking a mature (age 7) plant performs ratoon harvesting, collecting panicles and straw
 *   while leaving the stubble at age 2 to regrow.
 */
public class RiceCropBlock extends DoublePlantBlock implements SimpleWaterloggedBlock, BonemealableBlock {
    public static final int MAX_AGE = 7;
    public static final int DOUBLE_PLANT_AGE = 4;
    public static final int RATOON_RESET_AGE = 2;

    public static final IntegerProperty AGE = BlockStateProperties.AGE_7;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private static final VoxelShape[] LOWER_SHAPES = new VoxelShape[] {
            Block.box(2.0, 0.0, 2.0, 14.0, 4.0, 14.0),
            Block.box(2.0, 0.0, 2.0, 14.0, 8.0, 14.0),
            Block.box(1.5, 0.0, 1.5, 14.5, 12.0, 14.5),
            Block.box(1.5, 0.0, 1.5, 14.5, 16.0, 14.5),
            Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0),
            Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0),
            Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0),
            Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0)
    };

    private static final VoxelShape[] UPPER_SHAPES = new VoxelShape[] {
            Block.box(2.0, 0.0, 2.0, 14.0, 6.0, 14.0),
            Block.box(1.5, 0.0, 1.5, 14.5, 10.0, 14.5),
            Block.box(1.5, 0.0, 1.5, 14.5, 13.0, 14.5),
            Block.box(1.0, 0.0, 1.0, 15.0, 15.0, 15.0)
    };

    public RiceCropBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(
                this.stateDefinition.any()
                        .setValue(AGE, 0)
                        .setValue(HALF, DoubleBlockHalf.LOWER)
                        .setValue(WATERLOGGED, false)
        );
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(AGE, WATERLOGGED);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int age = Mth.clamp(state.getValue(AGE), 0, MAX_AGE);
        if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
            int upperIdx = Mth.clamp(age - DOUBLE_PLANT_AGE, 0, UPPER_SHAPES.length - 1);
            return UPPER_SHAPES[upperIdx];
        }
        return LOWER_SHAPES[age];
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        FluidState fluidState = level.getFluidState(pos);
        boolean submerged = fluidState.is(FluidTags.WATER) && fluidState.isSource();

        if (!submerged && !fluidState.isEmpty()) {
            return null;
        }
        if (pos.getY() >= level.getMaxY()) {
            return null;
        }
        // Submerged rice emerges into the air block above; ensure the air space isn't blocked by deep water.
        if (submerged && !level.getFluidState(pos.above()).isEmpty()) {
            return null;
        }

        BlockState candidate = this.defaultBlockState()
                .setValue(AGE, 0)
                .setValue(HALF, DoubleBlockHalf.LOWER)
                .setValue(WATERLOGGED, submerged);
        return candidate.canSurvive(level, pos) ? candidate : null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, net.minecraft.world.entity.@Nullable LivingEntity by, ItemStack itemStack) {
        // Intentionally do not place an upper half on initial planting (stages 0-3 are single-block).
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return isFloodablePaddySoil(state) || state.is(Blocks.FARMLAND);
    }

    private static boolean isFloodablePaddySoil(BlockState soil) {
        return soil.is(Blocks.MUD)
                || soil.is(Blocks.MUDDY_MANGROVE_ROOTS)
                || soil.is(Blocks.CLAY)
                || soil.is(Blocks.FARMLAND)
                || soil.is(BlockTags.DIRT);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
            if (state.getBlock() != this) {
                return super.canSurvive(state, level, pos);
            }
            BlockState below = level.getBlockState(pos.below());
            return below.is(this)
                    && below.getValue(HALF) == DoubleBlockHalf.LOWER
                    && below.getValue(AGE) >= DOUBLE_PLANT_AGE
                    && state.getFluidState().isEmpty();
        }

        BlockPos belowPos = pos.below();
        BlockState soil = level.getBlockState(belowPos);
        boolean submerged = state.getValue(WATERLOGGED);

        if (submerged) {
            if (!isFloodablePaddySoil(soil)) {
                return false;
            }
            // Rice cannot grow under deep water; the block above must be air or our own upper half.
            BlockState above = level.getBlockState(pos.above());
            if (!above.getFluidState().isEmpty() && !above.is(this)) {
                return false;
            }
        } else {
            if (!soil.is(Blocks.FARMLAND)) {
                return false;
            }
        }

        if (state.getValue(AGE) >= DOUBLE_PLANT_AGE) {
            BlockState above = level.getBlockState(pos.above());
            if (!above.is(this) || above.getValue(HALF) != DoubleBlockHalf.UPPER) {
                return false;
            }
        }

        return hasSufficientLight(level, pos);
    }

    private static boolean hasSufficientLight(LevelReader level, BlockPos pos) {
        return level.getRawBrightness(pos, 0) >= 8 || level.getRawBrightness(pos.above(), 0) >= 8;
    }

    @Override
    protected BlockState updateShape(
            BlockState state,
            LevelReader level,
            ScheduledTickAccess ticks,
            BlockPos pos,
            Direction directionToNeighbour,
            BlockPos neighbourPos,
            BlockState neighbourState,
            RandomSource random
    ) {
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }

        DoubleBlockHalf half = state.getValue(HALF);
        int age = state.getValue(AGE);

        if (half == DoubleBlockHalf.LOWER) {
            if (age >= DOUBLE_PLANT_AGE && directionToNeighbour == Direction.UP) {
                if (!neighbourState.is(this) || neighbourState.getValue(HALF) != DoubleBlockHalf.UPPER) {
                    return emptyReplacement(state);
                }
            }
            if (!state.canSurvive(level, pos)) {
                return emptyReplacement(state);
            }
            return state;
        } else {
            if (directionToNeighbour == Direction.DOWN) {
                if (!neighbourState.is(this)
                        || neighbourState.getValue(HALF) != DoubleBlockHalf.LOWER
                        || neighbourState.getValue(AGE) < DOUBLE_PLANT_AGE) {
                    return Blocks.AIR.defaultBlockState();
                }
                if (neighbourState.getValue(AGE) != age) {
                    return state.setValue(AGE, neighbourState.getValue(AGE));
                }
            }
            return state;
        }
    }

    private static BlockState emptyReplacement(BlockState state) {
        return state.getValue(WATERLOGGED) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER && state.getValue(AGE) < MAX_AGE;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.isAreaLoaded(pos, 1)) {
            return;
        }
        if (state.getValue(HALF) != DoubleBlockHalf.LOWER) {
            return;
        }

        int age = state.getValue(AGE);
        if (age >= MAX_AGE) {
            return;
        }

        BlockPos lightPos = age < DOUBLE_PLANT_AGE ? pos.above() : pos.above(2);
        if (level.getRawBrightness(lightPos, 0) < 9 && level.getRawBrightness(pos.above(), 0) < 9) {
            return;
        }

        float growthSpeed = computeRiceGrowthSpeed(state, level, pos);
        if (CommonHooks.canCropGrow(level, pos, state, random.nextInt((int) (25.0F / growthSpeed) + 1) == 0)) {
            setAge(level, pos, state, age + 1);
            CommonHooks.fireCropGrowPost(level, pos, state);
        }
    }

    private static float computeRiceGrowthSpeed(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState soil = level.getBlockState(below);
        boolean submerged = state.getValue(WATERLOGGED);

        float baseSpeed;
        if (submerged) {
            // Flooded paddy cultivation is optimal: Mud is ideal paddy substrate.
            baseSpeed = soil.is(Blocks.MUD) || soil.is(Blocks.MUDDY_MANGROVE_ROOTS) ? 6.5F : 5.0F;
            // Bonus if adjacent blocks are also flooded paddy tiles.
            int floodedNeighbors = 0;
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                BlockState neighbor = level.getBlockState(pos.relative(dir));
                if (neighbor.getFluidState().is(FluidTags.WATER)) {
                    floodedNeighbors++;
                }
            }
            baseSpeed += floodedNeighbors * 0.45F;
        } else {
            // Dry upland rice grows noticeably slower, especially on unmoisturized farmland.
            int moisture = soil.hasProperty(FarmlandBlock.MOISTURE) ? soil.getValue(FarmlandBlock.MOISTURE) : 0;
            baseSpeed = moisture > 0 ? 2.4F : 1.1F;
        }

        return Math.max(0.8F, baseSpeed);
    }

    private void setAge(Level level, BlockPos lowerPos, BlockState lowerState, int newAge) {
        int clamped = Mth.clamp(newAge, 0, MAX_AGE);
        if (clamped >= DOUBLE_PLANT_AGE) {
            BlockPos upperPos = lowerPos.above();
            BlockState aboveState = level.getBlockState(upperPos);
            if (!aboveState.isAir() && !aboveState.is(this)) {
                return;
            }
            level.setBlock(lowerPos, lowerState.setValue(AGE, clamped).setValue(HALF, DoubleBlockHalf.LOWER), Block.UPDATE_CLIENTS);
            level.setBlock(
                    upperPos,
                    this.defaultBlockState()
                            .setValue(AGE, clamped)
                            .setValue(HALF, DoubleBlockHalf.UPPER)
                            .setValue(WATERLOGGED, false),
                    Block.UPDATE_ALL
            );
        } else {
            level.setBlock(lowerPos, lowerState.setValue(AGE, clamped).setValue(HALF, DoubleBlockHalf.LOWER), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        BlockPos lowerPos = state.getValue(HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
        BlockState lowerState = level.getBlockState(lowerPos);

        if (!lowerState.is(this) || lowerState.getValue(AGE) < MAX_AGE) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide()) {
            RandomSource random = level.getRandom();
            int panicles = 2 + (random.nextFloat() < 0.45F ? 1 : 0);
            int straw = 1 + (random.nextFloat() < 0.5F ? 1 : 0);
            popResource(level, lowerPos.above(), new ItemStack(ModItems.RICE_PANICLE.get(), panicles));
            popResource(level, lowerPos.above(), new ItemStack(ModItems.RICE_STRAW.get(), straw));
            if (lowerState.getValue(WATERLOGGED)) {
                // Flooded paddies yield an extra seed kernel on harvest.
                popResource(level, lowerPos.above(), new ItemStack(ModItems.PADDY_RICE.get(), 1));
            }

            level.playSound(null, lowerPos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 1.0F, 0.9F + random.nextFloat() * 0.2F);

            // Ratoon regrowth: trim back to stubble at age 2 (preserving paddy waterlogging).
            BlockPos upperPos = lowerPos.above();
            if (level.getBlockState(upperPos).is(this)) {
                level.setBlock(upperPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
            level.setBlock(lowerPos, lowerState.setValue(AGE, RATOON_RESET_AGE).setValue(HALF, DoubleBlockHalf.LOWER), Block.UPDATE_ALL);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && state.getValue(HALF) == DoubleBlockHalf.UPPER && !player.preventsBlockDrops()) {
            BlockPos lowerPos = pos.below();
            BlockState lowerState = level.getBlockState(lowerPos);
            if (lowerState.is(this) && lowerState.getValue(HALF) == DoubleBlockHalf.LOWER) {
                dropResources(lowerState, level, lowerPos, null, player, player.getMainHandItem());
                BlockState replacement = lowerState.getValue(WATERLOGGED) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
                level.setBlock(lowerPos, replacement, Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier applier, boolean pastMovement) {
        if (level instanceof ServerLevel serverLevel && entity instanceof Ravager && serverLevel.getGameRules().get(GameRules.MOB_GRIEFING)) {
            serverLevel.destroyBlock(pos, true, entity);
        }
        super.entityInside(state, level, pos, entity, applier, pastMovement);
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return new ItemStack(ModItems.PADDY_RICE.get());
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        BlockPos lowerPos = state.getValue(HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
        BlockState lowerState = level.getBlockState(lowerPos);
        return lowerState.is(this) && lowerState.getValue(AGE) < MAX_AGE;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        BlockPos lowerPos = state.getValue(HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
        BlockState lowerState = level.getBlockState(lowerPos);
        if (!lowerState.is(this)) {
            return;
        }
        int currentAge = lowerState.getValue(AGE);
        int increase = Mth.nextInt(random, 1, 2);
        setAge(level, lowerPos, lowerState, Math.min(MAX_AGE, currentAge + increase));
    }
}
