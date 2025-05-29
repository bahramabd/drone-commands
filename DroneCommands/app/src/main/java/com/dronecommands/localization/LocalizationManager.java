package com.dronecommands.localization;

import android.content.Context;

import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class LocalizationManager {

    private static Map<String, String> strings = new HashMap<>();

    public static void loadLanguage(Context context, String langCode) {
        strings.clear();
        try {
            String fileName = "locale/locale_" + langCode + ".json";
            InputStream is = context.getAssets().open(fileName);
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            String json = new String(buffer, "UTF-8");
            JSONObject jsonObject = new JSONObject(json);

            Iterator<String> keys1 = jsonObject.keys();
            while (keys1.hasNext()) {
                String key = keys1.next();
                JSONObject innerJson = jsonObject.getJSONObject(key);
                Iterator<String> keys2 = innerJson.keys();
                while (keys2.hasNext()) {
                    String key2 = keys2.next();
                    strings.put(key2, innerJson.getString(key2));
                }

            }
        } catch (IOException e) {
            loadLanguage(context, "en");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String getString(String key) {
        return strings.getOrDefault(key, key);
    }
}
