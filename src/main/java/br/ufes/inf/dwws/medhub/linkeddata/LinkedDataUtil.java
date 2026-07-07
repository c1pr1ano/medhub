package br.ufes.inf.dwws.medhub.linkeddata;

import java.text.Normalizer;

public final class LinkedDataUtil {

    private LinkedDataUtil() {}

    public static String escapeJson(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    public static String defaultValue(String value) {
        return value == null || value.isBlank() ? "--" : value;
    }

    public static String slug(String value) {
        if (value == null || value.isBlank()) return "unknown";

        String normalized = Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");

        return normalized.toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
    }

    public static String baseUrl(StringBuffer requestUrl) {
        String url = requestUrl.toString();
        int apiIndex = url.indexOf("/api/");
        return apiIndex > 0 ? url.substring(0, apiIndex) : url;
    }
}