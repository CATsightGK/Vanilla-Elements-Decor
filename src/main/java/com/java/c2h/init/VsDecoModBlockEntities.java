package com.java.c2h.init;

import com.java.c2h.VsDecoMod;
import com.java.c2h.blockentity.ConversionTableBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class VsDecoModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> REGISTRY =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, VsDecoMod.MODID);
    public static final RegistryObject<BlockEntityType<ConversionTableBlockEntity>> CONVERSION_TABLE =
            REGISTRY.register("conversion_table", () -> BlockEntityType.Builder.of(
                    ConversionTableBlockEntity::new, VsDecoModBlocks.CONVERSION_TABLE.get()).build(null));

    private VsDecoModBlockEntities() {
    }
}
