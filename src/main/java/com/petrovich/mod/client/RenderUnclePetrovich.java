package com.petrovich.mod.client;

import com.petrovich.mod.UnclePetrovichMod;
import com.petrovich.mod.entity.EntityUnclePetrovich;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

public class RenderUnclePetrovich extends RenderBiped<EntityUnclePetrovich> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(
        UnclePetrovichMod.MODID, "textures/entity/uncle_petrovich.png"
    );

    public RenderUnclePetrovich(RenderManager renderManagerIn) {
        super(renderManagerIn, new ModelBiped(0.0F), 0.6F);
    }

    @Override
    protected void preRenderCallback(EntityUnclePetrovich entity, float partialTickTime) {
        GlStateManager.scale(1.25F, 1.25F, 1.25F);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityUnclePetrovich entity) {
        return TEXTURE;
    }
}
