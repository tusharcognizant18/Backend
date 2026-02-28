package com.cts.riskguard.auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public final class TestJson {
	private static final ObjectMapper MAPPER = new ObjectMapper();

	private TestJson() {
	}

	public static String extractJsonString(String json, String field) {
		try {
			JsonNode node = MAPPER.readTree(json);
			JsonNode value = node.get(field);
			return value == null ? null : value.asText();
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}
}

