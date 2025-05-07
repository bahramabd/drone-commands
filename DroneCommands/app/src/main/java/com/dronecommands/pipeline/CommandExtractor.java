package com.dronecommands.pipeline;

import dev.langchain4j.service.UserMessage;

public interface CommandExtractor {
    @UserMessage("""
            Call the right tools given to you from given text.
            At the end, output the tools you have called in such format:
            
            Called 1: tool1()
            Called 2: tool2()
            ...
            
            Call the tools in the order it is written.
            If you are unsure what to call, just don't. Explain which text(s) you are confused with.
            Here is the text: {{it}}
            """)
    public String extractCommands(String text);


    @UserMessage("""
            Call the related tools given to you in order. Here is an example input and how you should execute it:
            
            
            [{"actionName": "takeoff"},{"actionName": "move", "parameters": {"direction": "left", "cm": 5}}]
            
            
            Given this string, you should call these tools IN ORDER: takeoff(), move(MovementDirection.LEFT, 5).
            
            At the end simply output "Custom command call successful".
            
            Here is the text: {{it}}
            """)
    public String extractCommandFromJson(String json);


}

