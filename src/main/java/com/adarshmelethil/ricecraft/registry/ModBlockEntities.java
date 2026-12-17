package com.adarshmelethil.ricecraft.registry;

import com.adarshmelethil.ricecraft.RiceCraftMod;
import com.adarshmelethil.ricecraft.block.entity.CookingPotBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    private ModBlockEntities() {}

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, RiceCraftMod.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CookingPotBlockEntity>> COOKING_POT =
            BLOCK_ENTITIES.register(
                    "cooking_pot",
                    () -> new BlockEntityType<>(CookingPotBlockEntity::new, ModBlocks.COOKING_POT.get())
            );
}
