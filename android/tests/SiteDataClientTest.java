package com.doudou.wxq;

import org.json.JSONObject;

public final class SiteDataClientTest {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        String oldDesktop = "const versions=[{value:\"v261022\",label:\"v261022\"},"
            + "{value:\"v1\",label:\"v260910\"}],current=versions[0].value;";
        String newShared = "const versions=[{value:\"v261119\",label:\"v1.11.1\"},"
            + "{value:\"v261106a\",label:\"v1.9.4\"}],current=versions[0].value;";

        check("v261119".equals(SiteDataClient.statisticsVersion("", newShared)),
            "Read the shared bundle and pass the API ID, not the display label");
        check("v261119".equals(SiteDataClient.statisticsVersion(oldDesktop, newShared)),
            "Prefer the shared version list over an older desktop copy");
        check("v261022".equals(SiteDataClient.statisticsVersion(oldDesktop, "")),
            "Keep compatibility with the old desktop version list");
        String candidate = "[{value:'v261231',label:'unrelated'},{value:'not-a-version',label:'v1.2.3'}]";
        String suffix = "[{\"value\":\"v261106a\",\"label\":\"v1.9.4\"}]";
        String version = SiteDataClient.statisticsVersion(oldDesktop, candidate + ";" + suffix);
        check("v261106a".equals(version), "Skip unrelated options and retain API ID suffixes");
        JSONObject request = SiteDataClient.payload(new JSONObject().put("commanderId", "commander-r11"), version, 1);
        check(version.equals(request.getString("version")), "Recommendation requests must send the selected API ID unchanged");
        try {
            SiteDataClient.statisticsVersion("", candidate);
            throw new AssertionError("Unrecognized data must fail to refresh the cache");
        } catch (IllegalArgumentException expected) {
            // Repository keeps the last valid catalog when refresh fails.
        }
        System.out.println("Shared and legacy statistics versions, patch labels, ID suffixes and request payload passed.");
    }
}
