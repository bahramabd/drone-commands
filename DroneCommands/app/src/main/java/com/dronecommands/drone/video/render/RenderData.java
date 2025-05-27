package com.dronecommands.drone.video.render;

/// All data (except `texture` and `type`) MUST be in \[0,1) range, not in pixels.
///
/// Texture is float because why not
public record RenderData(
        float x,
        float y,
        float width,
        float height,

        float textureX,
        float textureY,
        float textureWidth,
        float textureHeight,

        float borderWidthX,
        float borderWidthY,
        float texture,
        float type
) {
    public static final int RECT_COMPONENT_COUNT = 4;
    public static final int TEXTURE_COMPONENT_COUNT = 4;
    public static final int DETAIL_COMPONENT_COUNT = 4;
    public static final int TOTAL_COMPONENT_COUNT = RECT_COMPONENT_COUNT + TEXTURE_COMPONENT_COUNT + DETAIL_COMPONENT_COUNT;

    public static final int TEXT = 0;
    public static final int SCREEN = 1;
    public static final int FRAME = 2;
}
