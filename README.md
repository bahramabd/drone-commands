# DroneCommands

DroneCommands is a voice-controlled Android application for operating a DJI Tello drone using natural-language commands.

The project was developed as a METU CENG 491/492 Senior Design Project. It combines speech recognition, natural-language processing, drone communication, live video, object detection, and session-based command management.

## Key Features

- Voice-based drone control
- Natural-language command interpretation
- Online and offline command processing
- Support for predefined and custom voice commands
- Chained and scheduled command execution
- Session-wide state management
- Real-time drone video streaming
- Battery and command-status feedback
- TensorFlow Lite object detection
- Persistent command and session logging
- Support for both a DJI Tello drone and a simulation environment
- Multilingual speech-recognition support

## Workflow

1. The user records a voice command through the Android application.
2. The audio is converted into text using a speech-to-text engine.
3. The application selects an online or offline command-processing method.
4. The recognized text is converted into a structured drone command.
5. The command is sent to the DJI Tello over Wi-Fi using UDP and the Tello SDK.
6. The drone executes the command and sends status information back to the application.
7. Video, battery information, command results, and session logs are displayed or stored.

```text
Voice Input
    ↓
Speech-to-Text
    ↓
Online LLM or Offline Parser
    ↓
Structured Drone Command
    ↓
DJI Tello SDK over UDP
    ↓
Drone Execution and Feedback
```

## Online and Offline Processing

### Online Mode

Online mode uses LangChain with an OpenAI/GPT-based tool-calling pipeline. It interprets conversational instructions and converts them into supported drone actions.

### Offline Mode

Offline mode uses local command definitions, regular expressions, and JSON-based mappings. It allows essential drone commands to work without an internet connection.

## Technologies

| Area | Technology |
|---|---|
| Mobile application | Android, Java |
| Drone platform | DJI Tello |
| Drone communication | Tello SDK, Wi-Fi, UDP |
| Offline speech recognition | Vosk |
| Online speech recognition | Gladia |
| Online command processing | LangChain, OpenAI/GPT |
| Offline command processing | Regular expressions, Python, JSON mappings |
| Object detection | TensorFlow Lite |
| Simulation and graphics | OpenGL |
| State management | Session-based application state |
| Logging | Persistent session logs and cloud-upload support |


## Academic Context

Developed at the Middle East Technical University, Department of Computer Engineering, as part of the CENG 491/492 Senior Design Project.
