package dev.echoabyss;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.VillagerRenderer;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.resources.Identifier;

/** A villager drawn with its own robe texture. */
public class EchoVillagerRenderer extends VillagerRenderer {
    private final Identifier texture;

    public EchoVillagerRenderer(EntityRendererProvider.Context context, String name) {
        super(context);
        this.texture = EchoAbyss.id("textures/entity/villager/" + name + ".png");
    }

    @Override
    public Identifier getTextureLocation(VillagerRenderState state) {
        return this.texture;
    }
}
