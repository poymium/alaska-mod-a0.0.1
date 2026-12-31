package com.poymium.alaska;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.BiomeKeys;

public class Alaska implements ModInitializer {
    public static final String ID = "alaska";

    public static Identifier id(String path) { return new Identifier(ID, path); }

    public static final EntityType<DeerEntity> DEER = Registry.register(Registries.ENTITY_TYPE, id("deer"),
            FabricEntityTypeBuilder.createMob()
                    .entityFactory(DeerEntity::new)
                    .spawnGroup(SpawnGroup.CREATURE)
                    .dimensions(EntityDimensions.changing(0.9f, 1.5f))
                    .spawnRestriction(SpawnRestriction.Location.ON_GROUND,
                            Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::isValidNaturalSpawn)
                    .build());

    public static final Item RAW_VENISON = food("raw_venison", 3, 0.3f);
    public static final Item COOKED_VENISON = food("cooked_venison", 8, 0.8f);
    public static final Item MARINATED_VENISON = food("marinated_venison", 4, 0.4f);
    public static final Item COOKED_MARINATED_VENISON = food("cooked_marinated_venison", 10, 0.9f);
    public static final Item DRIED_VENISON = food("dried_venison", 6, 1.0f);
    public static final Item DEER_HIDE = item("deer_hide", new Item(new Item.Settings()));
    public static final Item DEER_SPAWN_EGG = item("deer_spawn_egg",
            new SpawnEggItem(DEER, 0x7a5230, 0xe8dcc8, new Item.Settings()));

    public static final Block DRYING_RACK = Registry.register(Registries.BLOCK, id("drying_rack"),
            new DryingRackBlock(AbstractBlock.Settings.copy(Blocks.OAK_FENCE).nonOpaque()));
    public static final Item DRYING_RACK_ITEM = item("drying_rack", new BlockItem(DRYING_RACK, new Item.Settings()));
    public static final BlockEntityType<DryingRackBlockEntity> DRYING_RACK_ENTITY = Registry.register(
            Registries.BLOCK_ENTITY_TYPE, id("drying_rack"),
            FabricBlockEntityTypeBuilder.create(DryingRackBlockEntity::new, DRYING_RACK).build());

    private static Item item(String name, Item item) {
        return Registry.register(Registries.ITEM, id(name), item);
    }

    private static Item food(String name, int hunger, float saturation) {
        FoodComponent food = new FoodComponent.Builder().hunger(hunger).saturationModifier(saturation).meat().build();
        return item(name, new Item(new Item.Settings().food(food)));
    }

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(DEER, DeerEntity.createDeerAttributes());
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(BiomeKeys.TAIGA, BiomeKeys.SNOWY_TAIGA,
                BiomeKeys.SNOWY_PLAINS, BiomeKeys.OLD_GROWTH_PINE_TAIGA, BiomeKeys.OLD_GROWTH_SPRUCE_TAIGA,
                BiomeKeys.GROVE), SpawnGroup.CREATURE, DEER, 12, 2, 4);
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FOOD_AND_DRINK).register(e -> {
            e.add(RAW_VENISON); e.add(COOKED_VENISON); e.add(MARINATED_VENISON);
            e.add(COOKED_MARINATED_VENISON); e.add(DRIED_VENISON);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(e -> e.add(DEER_HIDE));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(e -> e.add(DRYING_RACK_ITEM));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(e -> e.add(DEER_SPAWN_EGG));
    }
}
