package com.dronecommands.drone.video;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;

import com.dronecommands.application.Application;
import com.dronecommands.application.ui.VideoSurface;

import java.io.IOException;

public class ImageVideoProvider implements VideoProvider {
    Bitmap image;
    VideoSurface surface;

    public ImageVideoProvider(int width, int height, VideoSurface surface) throws IOException {
        var data = Application.getRawAsset(Application.currentActivity.get(), "mezuniyet.jpg");
        image = BitmapFactory.decodeByteArray(data, 0, data.length);
        image = Bitmap.createScaledBitmap(image, width, height, true);
        Log.d("ImageBitmap", String.valueOf(image.getConfig()));
        this.surface = surface;
    }

    @Override
    public void start() {
        try {
            Thread.sleep(16);
            this.surface.requestRender();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void stop() {
    }

    @Override
    public Bitmap getFrame() {
        return image;
    }
}
