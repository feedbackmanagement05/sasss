package com.yunus.georift.client;

import com.yunus.georift.GeoRiftClient;
import com.yunus.georift.GeoRiftMod;
import com.yunus.georift.entity.OreElementalEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class OreElementalRenderer extends MobEntityRenderer<OreElementalEntity, OreElementalModel> {
    private static final Identifier IRON_TEX = new Identifier(GeoRiftMod.MOD_ID, "textures/entity/ore_elemental_iron.png");
    private static final Identifier GOLD_TEX = new Identifier(GeoRiftMod.MOD_ID, "textures/entity/ore_elemental_gold.png");
    private static final Identifier DIAMOND_TEX = new Identifier(GeoRiftMod.MOD_ID, "textures/entity/ore_elemental_diamond.png");

    public OreElementalRenderer(EntityRendererFactory.Context context) {
        super(context, new OreElementalModel(context.getPart(GeoRiftClient.ORE_ELEMENTAL_LAYER)), 0.5f);
    }

    @Override
    public Identifier getTexture(OreElementalEntity entity) {
        return switch (entity.getOreType()) {
            case 1 -> GOLD_TEX;
            case 2 -> DIAMOND_TEX;
            default -> IRON_TEX;
        };
    }
}
