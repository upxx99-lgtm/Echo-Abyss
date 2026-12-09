package dev.echoabyss;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

/** Draws the Echo Dragon with its own model and its own texture (the vanilla dragon is left alone). */
public class EchoDragonRenderer extends MobRenderer<EchoDragon, FloaterRenderState, EchoDragonModel> {
    private static final Identifier TEXTURE = EchoAbyss.id("textures/entity/echo_dragon.png");

    public EchoDragonRenderer(EntityRendererProvider.Context context) {
        super(context, new EchoDragonModel(context.bakeLayer(ModModelLayers.ECHO_DRAGON)), 4.0F);
    }

    @Override
    public FloaterRenderState createRenderState() {
        return new FloaterRenderState();
    }

    @Override
    public Identifier getTextureLocation(FloaterRenderState state) {
        return TEXTURE;
    }
}
