package testIT.jira.tms;

/** Result of set/clear release-issue operations for a test plan. */
public class TmsReleaseLinkResultDto {
    public boolean ok;
    public boolean needsConfirmation;
    public String existingIssueUrl;
    public String existingIssueKey;
    public boolean releaseLinkUpdated;
    public String message;
    public TmsTestPlanRowDto testPlan;
}
