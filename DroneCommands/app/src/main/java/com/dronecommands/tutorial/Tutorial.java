package com.dronecommands.tutorial;

import android.graphics.Typeface;

import com.dronecommands.R;
import com.dronecommands.application.Application;
import com.getkeepsafe.taptargetview.TapTarget;

public class Tutorial {
    protected TapTarget customTarget(int id, String title, String text) {
        return TapTarget.forView(Application.currentActivity.get().findViewById(id), title, text)
                // All options below are optional
                .outerCircleColor(R.color.colorPrimary)             // Specify a color for the outer circle
                .outerCircleAlpha(0.96f)                            // Specify the alpha amount for the outer circle
                .targetCircleColor(R.color.colorTutorialBackground) // Specify a color for the target circle
                .titleTextSize(30)                              // Specify the size (in sp) of the title text
                .titleTextColor(R.color.colorHighlight)             // Specify the color of the title text
                .descriptionTextSize(20)                        // Specify the size (in sp) of the description text
                .descriptionTextColor(R.color.colorHighlight)       // Specify the color of the description text
                .textColor(R.color.white)                           // Specify a color for both the title and description text
                .textTypeface(Typeface.SANS_SERIF)                  // Specify a typeface for the text
                .dimColor(R.color.colorTutorialBackground)          // If set, will dim behind the view with 30% opacity of the given color
                .drawShadow(true)                                   // Whether to draw a drop shadow or not
                .cancelable(false)                            // Whether tapping outside the outer circle dismisses the view
                .tintTarget(true)                                   // Whether to tint the target view's color
                .transparentTarget(true)                            // Specify whether the target is transparent (displays the content underneath)
                // .icon(Drawable)                                  // Specify a custom drawable to draw as the target
                .targetRadius(50);
    }
}
