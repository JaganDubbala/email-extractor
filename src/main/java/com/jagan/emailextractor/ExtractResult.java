package com.jagan.emailextractor;
import java.time.LocalDateTime;
import java.util.List;
public record ExtractResult(Long id, String sourceName, LocalDateTime createdAt, List<String> emails) {

}
