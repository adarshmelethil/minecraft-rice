package com.adarshmelethil.ricecraft.registry;

import com.adarshmelethil.ricecraft.RiceCraftMod;
import com.adarshmelethil.ricecraft.block.CookingPotBlock;
import com.adarshmelethil.ricecraft.block.RiceCropBlock;
import com.adarshmelethil.ricecraft.block.RiceStrawBaleBlock;
import com.adarshmelethil.ricecraft.block.WildRiceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    private ModBlocks() {}

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(RiceCraftMod.MOD_ID);

    public static final DeferredBlock<RiceCropBlock> RICE_CROP = BLOCKS.registerBlock(
            "rice_crop",
            RiceCropBlock::new,
            () -> BlockBehaviour.Properties.of()
                    .mapColor(state -> state.getValue(RiceCropBlock.AGE) >= 6 ? MapColor.COLOR_YELLOW : MapColor.PLANT)
                    .noCollision()
                    .randomTicks()
                    .instabreak()
                    .sound(SoundType.CROP)
                    .pushReaction(PushReaction.POPPED)
    );

    public static final DeferredBlock<WildRiceBlock> WILD_RICE = BLOCKS.registerBlock(
            "wild_rice",
            WildRiceBlock::new,
            () -> BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .noCollision()
                    .instabreak()
                    .sound(SoundType.GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ)
                    .ignitedByLava()
                    .pushReaction(PushReaction.POPPED)
    );

    public static final DeferredBlock<CookingPotBlock> COOKING_POT = BLOCKS.registerBlock(
            "cooking_pot",
            CookingPotBlock::new,
            () -> BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_RED)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(2.0F, 6.0F)
                    .sound(SoundType.DECORATED_POT)
                    .noOcclusion()
    );

    public static final DeferredBlock<RiceStrawBaleBlock> RICE_STRAW_BALE = BLOCKS.registerBlock(
            "rice_straw_bale",
            RiceStrawBaleBlock::new,
            () -> BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .instrument(NoteBlockInstrument.BANJO)
                    .strength(0.5F)
                    .sound(SoundType.GRASS)
                    .ignitedByLava()
    );

    public static final DeferredBlock<Block> RICE_BAG = BLOCKS.registerSimpleBlock(
            "rice_bag",
            () -> BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.6F)
                    .sound(SoundType.WOOL)
                    .ignitedByLava()
    );
}
