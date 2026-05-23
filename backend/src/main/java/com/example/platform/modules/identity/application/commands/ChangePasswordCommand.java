package com.example.platform.modules.identity.application.commands;

public record ChangePasswordCommand(String currentPassword, String newPassword) {
}
