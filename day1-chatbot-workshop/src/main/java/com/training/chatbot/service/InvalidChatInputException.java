package com.training.chatbot.service;

public class InvalidChatInputException extends RuntimeException {

    public InvalidChatInputException(String message) {
        super(message);
    }
}
