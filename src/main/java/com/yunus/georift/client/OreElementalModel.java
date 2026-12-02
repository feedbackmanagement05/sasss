package com.yunus.georift.client;

import com.yunus.georift.entity.OreElementalEntity;
import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.math.MathHelper;

public class OreElementalModel extends SinglePartEntityModel<OreElementalEntity> {
    private final ModelPart root;
    private final ModelPart core;
    private final ModelPart orbitRing;

    public OreElementalModel(ModelPart root) {
        this.root = root;
        this.core = root.getChild("core");
        this.orbitRing = root.getChild("orbit_ring");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();

        // Merkez parlayan maden çekirdeği
        root.addChild("core",
                ModelPartBuilder.create().uv(0, 0).cuboid(-5.0F, -14.0F, -5.0F, 10.0F, 10.0F, 10.0F),
                ModelTransform.pivot(0.0F, 24.0F, 0.0F));

        // Etrafında dönen 4 kristal kaya parçası
        ModelPartData orbit = root.addChild("orbit_ring",
                ModelPartBuilder.create()
                        .uv(0, 20).cuboid(-11.0F, -12.0F, -2.0F, 4.0F, 6.0F, 4.0F)
                        .uv(16, 20).cuboid(7.0F, -12.0F, -2.0F, 4.0F, 6.0F, 4.0F)
                        .uv(32, 20).cuboid(-2.0F, -12.0F, -11.0F, 4.0F, 6.0F, 4.0F)
                        .uv(48, 20).cuboid(-2.0F, -12.0F, 7.0F, 4.0F, 6.0F, 4.0F),
                ModelTransform.pivot(0.0F, 24.0F, 0.0F));

        return TexturedModelData.of(modelData, 64, 32);
    }

    @Override
    public ModelPart getPart() {
        return root;
    }

    @Override
    public void setAngles(OreElementalEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        // Çekirdek havada süzülür ve döner
        this.core.yaw = animationProgress * 0.06F;
        this.core.pivotY = 23.0F + MathHelper.sin(animationProgress * 0.15F) * 1.5F;

        // Dış kristaller ters yönde hızlıca yörüngede döner
        this.orbitRing.yaw = -animationProgress * 0.14F;
        this.orbitRing.pitch = MathHelper.cos(animationProgress * 0.1F) * 0.15F;
    }
}
