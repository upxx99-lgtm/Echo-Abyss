package dev.echoabyss;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** The Echo Dragon's own model (the head points to +Z, because the dragon flies opposite to its yaw). */
public class EchoDragonModel extends EntityModel<FloaterRenderState> {
    private final ModelPart leftWing;
    private final ModelPart rightWing;
    private final ModelPart head;

    public EchoDragonModel(ModelPart root) {
        super(root);
        this.leftWing = root.getChild("left_wing");
        this.rightWing = root.getChild("right_wing");
        this.head = root.getChild("head");
    }

    private static CubeListBuilder box(float x, float y, float z, float w, float h, float d) {
        return CubeListBuilder.create().texOffs(0, 0).addBox(x, y, z, w, h, d);
    }

    private static CubeListBuilder boxPurple(float x, float y, float z, float w, float h, float d) {
        return CubeListBuilder.create().texOffs(0, 300).addBox(x, y, z, w, h, d);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        float cy = -40.0F;
        root.addOrReplaceChild("body", box(-20.0F, -14.0F, -48.0F, 40.0F, 28.0F, 96.0F), PartPose.offset(0.0F, cy, 0.0F));
        // neck toward +Z
        root.addOrReplaceChild("neck1", box(-10.0F, -10.0F, -8.0F, 20.0F, 20.0F, 16.0F), PartPose.offset(0.0F, cy - 2.0F, 56.0F));
        root.addOrReplaceChild("neck2", box(-8.0F, -8.0F, -8.0F, 16.0F, 16.0F, 16.0F), PartPose.offset(0.0F, cy - 6.0F, 72.0F));
        root.addOrReplaceChild("neck3", box(-6.0F, -6.0F, -8.0F, 12.0F, 12.0F, 16.0F), PartPose.offset(0.0F, cy - 10.0F, 88.0F));
        // head, jaw and horns
        PartDefinition head = root.addOrReplaceChild("head", box(-12.0F, -9.0F, -8.0F, 24.0F, 18.0F, 28.0F), PartPose.offset(0.0F, cy - 14.0F, 104.0F));
        head.addOrReplaceChild("jaw", box(-10.0F, 0.0F, 0.0F, 20.0F, 5.0F, 24.0F), PartPose.offset(0.0F, 7.0F, -4.0F));
        head.addOrReplaceChild("horn_l", boxPurple(-2.0F, -14.0F, -2.0F, 4.0F, 14.0F, 4.0F), PartPose.offset(8.0F, -8.0F, -4.0F));
        head.addOrReplaceChild("horn_r", boxPurple(-2.0F, -14.0F, -2.0F, 4.0F, 14.0F, 4.0F), PartPose.offset(-8.0F, -8.0F, -4.0F));
        // tail toward -Z
        root.addOrReplaceChild("tail1", box(-10.0F, -10.0F, -12.0F, 20.0F, 20.0F, 24.0F), PartPose.offset(0.0F, cy, -60.0F));
        root.addOrReplaceChild("tail2", box(-8.0F, -8.0F, -12.0F, 16.0F, 16.0F, 24.0F), PartPose.offset(0.0F, cy, -84.0F));
        root.addOrReplaceChild("tail3", box(-6.0F, -6.0F, -12.0F, 12.0F, 12.0F, 24.0F), PartPose.offset(0.0F, cy, -108.0F));
        root.addOrReplaceChild("tail4", box(-4.0F, -4.0F, -12.0F, 8.0F, 8.0F, 24.0F), PartPose.offset(0.0F, cy, -132.0F));
        // legs
        root.addOrReplaceChild("leg_fl", box(-6.0F, 0.0F, -6.0F, 12.0F, 24.0F, 12.0F), PartPose.offset(14.0F, cy + 14.0F, 24.0F));
        root.addOrReplaceChild("leg_fr", box(-6.0F, 0.0F, -6.0F, 12.0F, 24.0F, 12.0F), PartPose.offset(-14.0F, cy + 14.0F, 24.0F));
        root.addOrReplaceChild("leg_bl", box(-6.0F, 0.0F, -6.0F, 12.0F, 24.0F, 12.0F), PartPose.offset(14.0F, cy + 14.0F, -24.0F));
        root.addOrReplaceChild("leg_br", box(-6.0F, 0.0F, -6.0F, 12.0F, 24.0F, 12.0F), PartPose.offset(-14.0F, cy + 14.0F, -24.0F));
        // wings: an arm and a thin membrane trailing behind it
        PartDefinition left = root.addOrReplaceChild("left_wing", box(0.0F, -3.0F, -4.0F, 110.0F, 6.0F, 8.0F), PartPose.offset(18.0F, cy - 10.0F, 20.0F));
        left.addOrReplaceChild("membrane", boxPurple(4.0F, -1.0F, -44.0F, 106.0F, 2.0F, 40.0F), PartPose.ZERO);
        PartDefinition right = root.addOrReplaceChild("right_wing", box(-110.0F, -3.0F, -4.0F, 110.0F, 6.0F, 8.0F), PartPose.offset(-18.0F, cy - 10.0F, 20.0F));
        right.addOrReplaceChild("membrane", boxPurple(-106.0F, -1.0F, -44.0F, 106.0F, 2.0F, 40.0F), PartPose.ZERO);
        root.addOrReplaceChild("spine0", boxPurple(-2.0F, -8.0F, -3.0F, 4.0F, 8.0F, 6.0F), PartPose.offset(0.0F, cy - 14F, 36F));
        root.addOrReplaceChild("spine1", boxPurple(-2.0F, -8.0F, -3.0F, 4.0F, 8.0F, 6.0F), PartPose.offset(0.0F, cy - 14F, 16F));
        root.addOrReplaceChild("spine2", boxPurple(-2.0F, -8.0F, -3.0F, 4.0F, 8.0F, 6.0F), PartPose.offset(0.0F, cy - 14F, -4F));
        root.addOrReplaceChild("spine3", boxPurple(-2.0F, -8.0F, -3.0F, 4.0F, 8.0F, 6.0F), PartPose.offset(0.0F, cy - 14F, -24F));
        root.addOrReplaceChild("spine4", boxPurple(-2.0F, -8.0F, -3.0F, 4.0F, 8.0F, 6.0F), PartPose.offset(0.0F, cy - 14F, -44F));
        root.addOrReplaceChild("spine5", boxPurple(-2.0F, -8.0F, -3.0F, 4.0F, 8.0F, 6.0F), PartPose.offset(0.0F, cy - 10F, -60F));
        root.addOrReplaceChild("spine6", boxPurple(-2.0F, -8.0F, -3.0F, 4.0F, 8.0F, 6.0F), PartPose.offset(0.0F, cy - 8F, -84F));
        root.addOrReplaceChild("spine7", boxPurple(-2.0F, -8.0F, -3.0F, 4.0F, 8.0F, 6.0F), PartPose.offset(0.0F, cy - 6F, -108F));
        root.addOrReplaceChild("spine8", boxPurple(-2.0F, -8.0F, -3.0F, 4.0F, 8.0F, 6.0F), PartPose.offset(0.0F, cy - 12F, 56F));
        root.addOrReplaceChild("spine9", boxPurple(-2.0F, -8.0F, -3.0F, 4.0F, 8.0F, 6.0F), PartPose.offset(0.0F, cy - 14F, 72F));
        root.addOrReplaceChild("spine10", boxPurple(-2.0F, -8.0F, -3.0F, 4.0F, 8.0F, 6.0F), PartPose.offset(0.0F, cy - 16F, 88F));
        return LayerDefinition.create(mesh, 512, 512);
    }

    @Override
    public void setupAnim(FloaterRenderState state) {
        super.setupAnim(state);
        float flap = Mth.sin(state.ageInTicks * 0.22F) * 0.5F;
        this.leftWing.zRot = flap;
        this.rightWing.zRot = -flap;
        this.head.xRot = Mth.sin(state.ageInTicks * 0.11F) * 0.05F;
    }
}
