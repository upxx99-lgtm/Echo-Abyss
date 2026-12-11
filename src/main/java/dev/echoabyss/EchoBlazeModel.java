package dev.echoabyss;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** The Resonance Spirit: a floating ghost with long arms and a fading tail. */
public class EchoBlazeModel extends EntityModel<FloaterRenderState> {
    private final ModelPart head;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart tail;

    public EchoBlazeModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.tail = root.getChild("tail2");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -10F, -4F, 8F, 8F, 8F), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(0, 16).addBox(-5F, -2F, -3F, 10F, 10F, 6F), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 0).addBox(0F, -1F, -1.5F, 3F, 14F, 3F), PartPose.offset(5F, -1F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(44, 0).addBox(-3F, -1F, -1.5F, 3F, 14F, 3F), PartPose.offset(-5F, -1F, 0F));
        root.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(32, 18).addBox(-3F, 0F, -2F, 6F, 6F, 4F), PartPose.offset(0F, 8F, 0F));
        root.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(52, 18).addBox(-1.5F, 0F, -1.5F, 3F, 7F, 3F), PartPose.offset(0F, 14F, 0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(FloaterRenderState state) {
        super.setupAnim(state);
        float sway = Mth.sin(state.ageInTicks * 0.1F);
        this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD;
        this.leftArm.zRot = -0.5F - sway * 0.2F;
        this.rightArm.zRot = 0.5F + sway * 0.2F;
        this.tail.zRot = sway * 0.35F;
    }
}
