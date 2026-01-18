package com.sql.executor.util;

public class EnvironmentUtil {

    private static final String DEV_PROFILES = "dev,development,test";
    private static final String PROD_PROFILES = "prod,production";

    public static boolean isDevelopmentEnvironment() {
        String[] activeProfiles = getActiveProfiles();
        if (activeProfiles == null || activeProfiles.length == 0) {
            return true;
        }

        for (String profile : activeProfiles) {
            if (DEV_PROFILES.contains(profile.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    public static boolean isProductionEnvironment() {
        String[] activeProfiles = getActiveProfiles();
        if (activeProfiles == null || activeProfiles.length == 0) {
            return false;
        }

        for (String profile : activeProfiles) {
            if (PROD_PROFILES.contains(profile.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    private static String[] getActiveProfiles() {
        try {
            return new String[0];
        } catch (Exception e) {
            return new String[0];
        }
    }
}
