package com.rag.implementation.controller;

import com.rag.implementation.service.RagService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RagController {

    private final RagService service;

    public RagController(RagService service){
        this.service = service;
    }

    @GetMapping("/chat")
    public String getResponse(@RequestParam String input){
        return service.callModel(input);
    }
}
