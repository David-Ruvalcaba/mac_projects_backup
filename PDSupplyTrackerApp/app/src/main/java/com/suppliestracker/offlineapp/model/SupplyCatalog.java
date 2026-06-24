package com.suppliestracker.offlineapp.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SupplyCatalog {

    private static final String DEFAULT_UNIT = "bag";

    private static final String[] TYPES = {
            "1.5%",
            "2.5%",
            "7.5%"
    };

    private static final Map<String, List<String>> TYPE_TO_SUBTYPES;

    static {
        TYPE_TO_SUBTYPES = new LinkedHashMap<>();
        TYPE_TO_SUBTYPES.put("1.5%", Arrays.asList("3L", "5L/6L"));
        TYPE_TO_SUBTYPES.put("2.5%", Arrays.asList("3L", "5L/6L"));
        TYPE_TO_SUBTYPES.put("7.5%", Collections.singletonList("2L"));
    }

    private SupplyCatalog() {
        // Utility class
    }

    public static String[] getTypes() {
        return TYPES.clone();
    }

    public static List<String> getSubtypesFor(String type) {
        List<String> subtypes = TYPE_TO_SUBTYPES.get(type);
        if (subtypes == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(subtypes);
    }

    public static boolean isValidType(String type) {
        return type != null && TYPE_TO_SUBTYPES.containsKey(type);
    }

    public static boolean isValidSubtype(String type, String subtype) {
        if (!isValidType(type) || subtype == null) {
            return false;
        }
        List<String> options = TYPE_TO_SUBTYPES.get(type);
        return options != null && options.contains(subtype);
    }

    public static String getDefaultUnit() {
        return DEFAULT_UNIT;
    }
}
