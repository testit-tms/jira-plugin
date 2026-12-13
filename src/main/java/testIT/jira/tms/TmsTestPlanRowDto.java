package testIT.jira.tms;

import java.util.ArrayList;
import java.util.List;

public class TmsTestPlanRowDto {
    public String id;
    public Long globalId;
    public Long projectGlobalId;
    public String name;
    /** Canonical Test IT URL of this test plan (not the release issue). */
    public String url;
    public String build;
    public String productName;
    public String startDate;
    public String endDate;
    public String statusLabel;
    public String statusType;
    /** True when TMS TestPlanModel includes the release {@code url} property. */
    public boolean releaseLinkSupported;
    /** External release-issue URL from TMS, if any. */
    public String releaseIssueUrl;
    public String releaseIssueKey;
    /** True when TMS release url points at the current Jira issue. */
    public boolean isReleaseForCurrentIssue;
    public TmsTestPlanCountsDto tests;
    public List<TmsPlanAttributeDto> attributes = new ArrayList<>();
    public List<TmsPlanBugDto> bugs = new ArrayList<>();
    public List<TmsPlanPointDto> points = new ArrayList<>();
    /** True when some statuses have more tests than {@code points} carries. */
    public boolean pointsTruncated;
}
