package testIT.jira.tms;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Locale;

/**
 * TMS test-plan release-issue field ({@code url} + {@code bindDefectsToExternalIssueEnabled}).
 * Missing {@code url} property means an older TMS without the feature.
 */
final class TmsTestPlanReleaseLink {
    private TmsTestPlanReleaseLink() {
    }

    static boolean supportsReleaseUrl(JsonObject plan) {
        return plan != null && plan.has("url");
    }

    static String currentReleaseUrl(JsonObject plan) {
        if (!supportsReleaseUrl(plan)) {
            return null;
        }
        if (plan.get("url").isJsonNull()) {
            return null;
        }
        String value = plan.get("url").getAsString();
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    static String releaseIssueKey(String releaseUrl) {
        if (releaseUrl == null) {
            return null;
        }
        String fromPattern = TmsPlanBugs.extractKey(releaseUrl);
        if (fromPattern != null) {
            return fromPattern;
        }
        return extractBrowseKey(releaseUrl);
    }

    static boolean pointsToIssue(String releaseUrl, String issueKey) {
        if (releaseUrl == null || issueKey == null || issueKey.trim().isEmpty()) {
            return false;
        }
        String key = issueKey.trim().toUpperCase(Locale.ROOT);
        String fromUrl = releaseIssueKey(releaseUrl);
        return fromUrl != null && key.equals(fromUrl);
    }

    static void applyToRow(TmsTestPlanRowDto row, JsonObject plan, String currentIssueKey) {
        if (row == null) {
            return;
        }
        if (!supportsReleaseUrl(plan)) {
            row.releaseLinkSupported = false;
            row.releaseIssueUrl = null;
            row.releaseIssueKey = null;
            row.isReleaseForCurrentIssue = false;
            return;
        }
        row.releaseLinkSupported = true;
        String releaseUrl = currentReleaseUrl(plan);
        row.releaseIssueUrl = releaseUrl;
        row.releaseIssueKey = releaseIssueKey(releaseUrl);
        row.isReleaseForCurrentIssue = pointsToIssue(releaseUrl, currentIssueKey);
    }

    /** Bind current issue as release: set url + bindDefectsToExternalIssueEnabled=true. */
    static JsonObject buildBindPayload(JsonObject plan, String issueBrowseUrl) {
        JsonObject payload = copyUpdateFields(plan);
        payload.addProperty("url", issueBrowseUrl);
        payload.addProperty("bindDefectsToExternalIssueEnabled", true);
        return payload;
    }

    /**
     * Clear release link: bindDefectsToExternalIssueEnabled=false without url
     * (swagger: removes relation and linked issue Url).
     */
    static JsonObject buildClearPayload(JsonObject plan) {
        JsonObject payload = copyUpdateFields(plan);
        payload.addProperty("bindDefectsToExternalIssueEnabled", false);
        return payload;
    }

    private static JsonObject copyUpdateFields(JsonObject plan) {
        JsonObject payload = new JsonObject();
        copyProperty(plan, payload, "id");
        copyProperty(plan, payload, "name");
        copyProperty(plan, payload, "projectId");
        copyProperty(plan, payload, "lockedById");
        copyProperty(plan, payload, "startDate");
        copyProperty(plan, payload, "endDate");
        copyProperty(plan, payload, "description");
        copyProperty(plan, payload, "build");
        copyProperty(plan, payload, "productName");
        copyProperty(plan, payload, "hasAutomaticDurationTimer");
        copyProperty(plan, payload, "attributes");
        copyProperty(plan, payload, "tags");
        return payload;
    }

    private static void copyProperty(JsonObject source, JsonObject target, String key) {
        if (source == null || !source.has(key)) {
            return;
        }
        JsonElement value = source.get(key);
        if (value == null || value.isJsonNull()) {
            return;
        }
        target.add(key, value);
    }

    private static String extractBrowseKey(String url) {
        if (url == null) {
            return null;
        }
        String lower = url.toLowerCase(Locale.ROOT);
        int idx = lower.lastIndexOf("/browse/");
        if (idx < 0) {
            return null;
        }
        String rest = url.substring(idx + "/browse/".length()).trim();
        if (rest.isEmpty()) {
            return null;
        }
        int slash = rest.indexOf('/');
        if (slash >= 0) {
            rest = rest.substring(0, slash);
        }
        int query = rest.indexOf('?');
        if (query >= 0) {
            rest = rest.substring(0, query);
        }
        int hash = rest.indexOf('#');
        if (hash >= 0) {
            rest = rest.substring(0, hash);
        }
        rest = rest.trim();
        return rest.isEmpty() ? null : rest.toUpperCase(Locale.ROOT);
    }
}
