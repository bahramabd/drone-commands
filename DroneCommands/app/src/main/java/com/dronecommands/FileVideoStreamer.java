package com.dronecommands;

import android.view.TextureView;

public class FileVideoStreamer implements VideoStreamer {
    static final private class Flag {
        boolean value;
        
        Flag(boolean initialValue) {
            value = initialValue;
        }
        
        final Boolean flag = false;
        boolean get() {
            synchronized (flag) {
                return value;
            }
        }
        
        void set(boolean val) {
            synchronized (flag) {
                value = val;
            }
        }
    }
    
    Flag stopFlag = new Flag(false);
    
    
    
    @Override
    public void startVideoStream(TextureView videoTextureView) {
        new Thread(
            () -> {
                
            }
        ).start();
    }

    @Override
    public void stopVideoStream() {
        
    }
}
