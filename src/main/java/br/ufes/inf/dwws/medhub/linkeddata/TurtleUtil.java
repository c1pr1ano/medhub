package br.ufes.inf.dwws.medhub.linkeddata;

public final class TurtleUtil {

    private TurtleUtil() {}

    public static String literal(String value) {
        if (value == null || value.isBlank()) {
            return "\"--\"";
        }

        return "\"" + value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r") + "\"";
    }

    public static String uri(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return "<" + value + ">";
    }

    public static String prefixes() {
        return """
            @prefix schema: <https://schema.org/> .
            @prefix rdf: <http://www.w3.org/1999/02/22-rdf-syntax-ns#> .

            """;
    }
}