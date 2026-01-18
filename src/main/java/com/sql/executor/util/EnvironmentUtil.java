package com.sql.executor.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class EnvironmentUtil {

    private static final String DEV_PROFILES = "dev,development,test";
    private static final String PROD_PROFILES = "prod,production";

    private static Environment environment;

    @Autowired
    public void setEnvironment(Environment environment) {
        EnvironmentUtil.environment = environment;
    }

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
        if (environment != null) {
            return environment.getActiveProfiles();
        }
        return new String[0];
    }
}
