package com.dronecommands.drone.video.render;

import java.util.ArrayList;

public interface Renderable {
    int SCREEN_TEXTURE = 0;
    int FONT_TEXTURE = 1;

    void render(ArrayList<RenderData> renderData);
}
