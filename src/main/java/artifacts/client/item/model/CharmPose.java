package artifacts.client.item.model;

public record CharmPose(float xOffset, float zOffset, float rotation) {

    public static final CharmPose ANTIDOTE_VESSEL = new CharmPose(4, -3, -0.5F);
    public static final CharmPose CLOUD_IN_A_BOTTLE = new CharmPose(3, -3, -0.5F);

}
