package com.example.platform.modules.identity.application.commands;

public record CreateUserCommand(String name, String email, String password) {
}
