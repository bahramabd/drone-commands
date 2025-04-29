package com.dronecommands.algorithm;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.RectF;

import com.dronecommands.ml.EfficientdetLite2;

import org.tensorflow.lite.support.image.TensorImage;

import java.io.IOException;
import java.util.ArrayList;

public class ObjectDetection {
    static final float CONFIDENCE_THRESHOLD = 0.5f;
    EfficientdetLite2 model;

    public ObjectDetection(Context context) throws IOException {
        model = EfficientdetLite2.newInstance(context);
    }

    public ArrayList<Result> detectHuman(Bitmap frame) {
        final var image = TensorImage.fromBitmap(frame);
        final EfficientdetLite2.Outputs outputs = model.process(image);
        final var detectionResults = outputs.getDetectionResultList();
        final var detections = new ArrayList<Result>();
        detections.ensureCapacity(detectionResults.size());
        for (final var result : detectionResults) {
            final var score = result.getScoreAsFloat();
            final var category = result.getCategoryAsString();
            if (score < CONFIDENCE_THRESHOLD) {
                continue;
            }

            final var location = result.getLocationAsRectF();
            if (category.equals("person")) {
                detections.add(new Result(location, category));
            }
        }
        return detections;
    }

    public record Result(RectF location, String category) {
    }
}
