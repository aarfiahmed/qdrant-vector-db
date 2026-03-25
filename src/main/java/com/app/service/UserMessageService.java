package com.app.service;

import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

@Service
@Log4j2
public class UserMessageService {

    public String processMessage(String message ){

        return "done";
    }
}
