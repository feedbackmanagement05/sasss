package com.yunus.georift;

import com.yunus.georift.entity.OreElementalEntity;
import com.yunus.georift.event.MeteorEventHandler;
import com.yunus.georift.item.SeismicScannerItem;
import com.yunus.georift.item.ThermalDrillItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.command.CommandManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import net.minecraft.world.Heightmap;

public class GeoRiftMod implements ModInitializer {
    public static final String MOD_ID = "georift";

    public static final Item THERMAL_DRILL = Registry.register(
            Registries.ITEM,
            new Identifier(MOD_ID, "thermal_drill"),
            new ThermalDrillItem(new FabricItemSettings().maxCount(1).rarity(Rarity.EPIC).fireproof())
    );

    public static final Item SEISMIC_SCANNER = Registry.register(
            Registries.ITEM,
            new Identifier(MOD_ID, "seismic_scanner"),
            new SeismicScannerItem(new FabricItemSettings().maxCount(1).rarity(Rarity.RARE))
    );

    public static final EntityType<OreElementalEntity> ORE_ELEMENTAL = Registry.register(
            Registries.ENTITY_TYPE,
            new Identifier(MOD_ID, "ore_elemental"),
            FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, OreElementalEntity::new)
                    .dimensions(EntityDimensions.fixed(0.9f, 1.8f))
                    .build()
    );

    public static final Item ORE_ELEMENTAL_SPAWN_EGG = Registry.register(
            Registries.ITEM,
            new Identifier(MOD_ID, "ore_elemental_spawn_egg"),
            new SpawnEggItem(ORE_ELEMENTAL, 0x4A4A4A, 0x3CE6E6, new FabricItemSettings())
    );

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(ORE_ELEMENTAL, OreElementalEntity.createElementalAttributes());

        // Dışarıda ve mağaralarda doğal olarak doğmasını sağlar
        SpawnRestriction.register(
                ORE_ELEMENTAL,
                SpawnRestriction.Location.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                HostileEntity::canSpawnInDark
        );

        BiomeModifications.addSpawn(
                BiomeSelectors.foundInOverworld(),
                SpawnGroup.MONSTER,
                ORE_ELEMENTAL,
                35, // Spawn ağırlığı
                1,
                2
        );

        // Yaratıcı envanter sekmelerine eşyaları ekle
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> {
            entries.add(THERMAL_DRILL);
            entries.add(SEISMIC_SCANNER);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(entries -> {
            entries.add(ORE_ELEMENTAL_SPAWN_EGG);
        });

        // Meteor düşme sistemini başlat
        MeteorEventHandler.register();

        // Anında test etmek için /meteor komutu
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(CommandManager.literal("meteor")
                    .requires(source -> source.hasPermissionLevel(2))
                    .executes(context -> {
                        if (context.getSource().getPlayer() != null) {
                            MeteorEventHandler.spawnMeteorNear(context.getSource().getWorld(), context.getSource().getPlayer());
                        }
                        return 1;
                    }));
        });
    }
}
