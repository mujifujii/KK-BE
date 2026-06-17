package kkbe.kkbe.chat.dto;

/** JSON-Body zum Senden einer Chat-Nachricht. */
public record SendMessageRequest(String from, String to, String text) {
}
