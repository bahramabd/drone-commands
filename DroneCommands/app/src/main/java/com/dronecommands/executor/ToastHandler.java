package com.dronecommands.executor;

import android.content.Context;
import android.widget.Toast;

public class ToastHandler {
    private final Context context;

    public ToastHandler(Context context) {
        this.context = context;
    }

    public void showToast(String message) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }
}
