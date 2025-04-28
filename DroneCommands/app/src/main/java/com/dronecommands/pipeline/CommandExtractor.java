package com.dronecommands.pipeline;

import dev.langchain4j.service.UserMessage;

public interface CommandExtractor {
    @UserMessage("""
            Extract a list of commands (movements, rotations, and flips) in the order (priority) they appear in the given text. A command's 
            priority value is assigned comparing to ALL commands. The first command's priority is 1 and increases by one for each next command in the text.
            In addition, there might be status and video stream related calls such as get speed, pitch, roll, camera direction etc. Call the right tool.
            
            
            At the end, output the tools you have called in such format:
            
            Called 1: tool1()
            Called 2: tool2()
            ...
            
            
            Call the tools in the order it is written. 
            Here is the text: {{it}}
            """)
    public String extractCommands(String text);


    @UserMessage("""
            Call the related tools given to you in order. Here is an example input and how you should execute it:
            
            {
                commandSequence: [{commandName: "takeoff"},{commandName: "move", direction: "left", "cm": 5}]
            }
            
            Given this string, you should call these tools IN ORDER: takeoff(), land(MovementDirection.LEFT, 5).
            
            At the end simply output "Custom command call successful".
            
            Here is the text: {{it}}
            """)
    public String extractCommandFromJson(String json);


}

