package com.dronecommands;

import java.io.File;
import java.util.function.Consumer;

public interface AudioModel {
    void send(File file, Consumer<String> transcriptionCallback);
    void setLanguage(String new_language);
}
