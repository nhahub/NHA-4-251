package config;

import io.github.cdimascio.dotenv.Dotenv;

public final class EnvConfig {

    private static final Dotenv dotenv = Dotenv.configure()
            .ignoreIfMissing()
            .load();

    private EnvConfig() {
    }

    public static String getBaseUrl() {
        return get("BASE_URL", "https://www.saucedemo.com/");
    }

    public static String getBrowser() {
        return get("BROWSER", "chrome");
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(get("HEADLESS", "false"));
    }

    public static String getStandardUsername() {
        return get("STANDARD_USER", "standard_user");
    }

    public static String getLockedOutUsername() {
        return get("LOCKED_OUT_USER", "locked_out_user");
    }

    public static String getPerformanceGlitchUsername() {
        return get("PERFORMANCE_GLITCH_USER", "performance_glitch_user");
    }

    public static String getPassword() {
        return get("USER_PASSWORD", "secret_sauce");
    }

    // real environment variables win over .env, so CI can override without touching files
    private static String get(String key, String fallback) {
        String fromEnv = System.getenv(key);
        if (fromEnv != null && !fromEnv.isEmpty()) {
            return fromEnv;
        }
        String fromDotenv = dotenv.get(key);
        if (fromDotenv != null && !fromDotenv.isEmpty()) {
            return fromDotenv;
        }
        return fallback;
    }
}
