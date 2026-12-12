package threatdetector.service.ai;


public final class AiConfig {

    public final boolean enabled;
    public final String url;
    public final String model;
    public final String apiKey;
    public final int timeoutMs;

    public AiConfig(boolean enabled, String url, String model, String apiKey, int timeoutMs) {
        this.enabled = enabled;
        this.url = url;
        this.model = model;
        this.apiKey = apiKey == null ? "" : apiKey;
        this.timeoutMs = timeoutMs;
    }

    public static AiConfig fromEnvironment() {
        String enabled = read("AI_ENABLED", "true");
        int timeout = 8000;
        try {
            timeout = Integer.parseInt(read("AI_TIMEOUT_MS", "8000").trim());
        } catch (NumberFormatException ignored) {
        }
        return new AiConfig(
                !"false".equalsIgnoreCase(enabled.trim()),
                read("AI_API_URL", "http://localhost:11434/v1/chat/completions"),
                read("AI_MODEL", "llama3.2"),
                read("AI_API_KEY", ""),
                timeout);
    }

    private static String read(String name, String def) {
        String v = System.getProperty(name);
        if (v == null || v.isBlank()) v = System.getenv(name);
        return v == null || v.isBlank() ? def : v;
    }
}
