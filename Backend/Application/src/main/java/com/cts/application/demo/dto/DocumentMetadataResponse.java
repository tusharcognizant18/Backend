package com.cts.application.demo.dto;

public record DocumentMetadataResponse(
    String name,
    Long size,
    String type,
    String content
) {
}
