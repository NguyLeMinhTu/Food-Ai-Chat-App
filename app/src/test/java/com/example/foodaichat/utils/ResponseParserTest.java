package com.example.foodaichat.utils;

import org.junit.Test;
import static org.junit.Assert.*;

public class ResponseParserTest {
    @Test
    public void parseAssistantText_choicesMessageContent() {
        String json = "{\"choices\":[{\"message\":{\"content\":\"Hello user\"}}]}";
        String out = ResponseParser.parseAssistantText(json);
        assertEquals("Hello user", out);
    }

    @Test
    public void parseAssistantText_choicesTextField() {
        String json = "{\"choices\":[{\"text\":\"Direct text\"}]}";
        String out = ResponseParser.parseAssistantText(json);
        assertEquals("Direct text", out);
    }

    @Test
    public void parseAssistantText_fallback() {
        String raw = "unexpected format";
        String out = ResponseParser.parseAssistantText(raw);
        assertEquals(raw, out);
    }
}

