package com.yunus.georift;

import com.yunus.georift.client.OreElementalModel;
import com.yunus.georift.client.OreElementalRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;

public class GeoRiftClient implements ClientModInitializer {
    public static final EntityModelLayer ORE_ELEMENTAL_LAYER =
            new EntityModelLayer(new Identifier(GeoRiftMod.MOD_ID, "ore_elemental"), "main");

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(ORE_ELEMENTAL_LAYER, OreElementalModel::getTexturedModelData);
        EntityRendererRegistry.register(GeoRiftMod.ORE_ELEMENTAL, OreElementalRenderer::new);
    }
}
