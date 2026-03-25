package com.app.controller;

import lombok.extern.log4j.Log4j2;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Log4j2
public class UserMessageController {

    @PostMapping("/user-message")
    public String processUserMessage(String message) {
       log.info("received user message {}", message);
       return "done";
    }
}
