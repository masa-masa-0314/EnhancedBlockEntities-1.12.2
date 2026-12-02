package foundationgames.enhancedblockentities.util;

public enum ConvUtil {;
    public static boolean defaultedBool(String val, boolean def) {
        if ("true".equalsIgnoreCase(val)) return true;
        if ("false".equalsIgnoreCase(val)) return false;
        return def;
    }
}
