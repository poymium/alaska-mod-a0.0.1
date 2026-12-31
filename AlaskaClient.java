package com.poymium.alaska.client;

import com.poymium.alaska.Alaska;
import com.poymium.alaska.DeerEntity;
import com.poymium.alaska.DryingRackBlockEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.CowEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class AlaskaClient implements ClientModInitializer {
    private static final Identifier DEER_TEXTURE = Alaska.id("textures/entity/deer.png");

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(Alaska.DEER, ctx ->
                new MobEntityRenderer<DeerEntity, CowEntityModel<DeerEntity>>(
                        ctx, new CowEntityModel<>(ctx.getPart(EntityModelLayers.COW)), 0.6f) {
                    @Override
                    public Identifier getTexture(DeerEntity entity) { return DEER_TEXTURE; }
                });
        BlockEntityRendererFactories.register(Alaska.DRYING_RACK_ENTITY, ctx -> new RackRenderer());
    }

    private static class RackRenderer implements BlockEntityRenderer<DryingRackBlockEntity> {
        @Override
        public void render(DryingRackBlockEntity rack, float delta, MatrixStack matrices,
                           VertexConsumerProvider consumers, int light, int overlay) {
            for (int i = 0; i < rack.items.size(); i++) {
                if (rack.items.get(i).isEmpty()) continue;
                matrices.push();
                matrices.translate(0.2 + i * 0.2, 0.62, 0.5);
                matrices.scale(0.4f, 0.4f, 0.4f);
                MinecraftClient.getInstance().getItemRenderer().renderItem(rack.items.get(i),
                        ModelTransformationMode.FIXED, light, overlay, matrices, consumers, rack.getWorld(), 0);
                matrices.pop();
            }
        }
    }
}
