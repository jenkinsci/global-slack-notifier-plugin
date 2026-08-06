package org.jenkinsci.plugins.globalslack;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Folder scoping rules for {@link GlobalSlackNotifier#matchesScope(String, String)}.
 */
public class FolderScopeTest {

    private static final String SCOPE = "PROD,PREPROD";

    @Test
    public void matchesJobsDirectlyInsideAnAllowedFolder() {
        assertTrue(GlobalSlackNotifier.matchesScope("PROD/web", SCOPE));
        assertTrue(GlobalSlackNotifier.matchesScope("PREPROD/web", SCOPE));
        assertTrue(GlobalSlackNotifier.matchesScope("PREPROD/api", SCOPE));
    }

    @Test
    public void matchesJobsNestedDeeperInsideAnAllowedFolder() {
        assertTrue(GlobalSlackNotifier.matchesScope("PROD/backend/api", SCOPE));
    }

    @Test
    public void rejectsJobsInOtherFolders() {
        assertFalse(GlobalSlackNotifier.matchesScope("DEV/web", SCOPE));
        assertFalse(GlobalSlackNotifier.matchesScope("QA/web", SCOPE));
        assertFalse(GlobalSlackNotifier.matchesScope("sandbox/experiment", SCOPE));
    }

    @Test
    public void rejectsJobsAtTheRoot() {
        assertFalse(GlobalSlackNotifier.matchesScope("nightly-report", SCOPE));
        assertFalse(GlobalSlackNotifier.matchesScope("housekeeping", SCOPE));
    }

    /** The reason for matching on "prefix + '/'" rather than a bare prefix. */
    @Test
    public void rejectsJobsThatMerelyStartWithAnAllowedName() {
        assertFalse(GlobalSlackNotifier.matchesScope("PRODUCTION-notes", SCOPE));
        assertFalse(GlobalSlackNotifier.matchesScope("PRODdeploy", SCOPE));
        assertFalse(GlobalSlackNotifier.matchesScope("PREPRODUCTION", SCOPE));
    }

    /** A folder of the same name nested elsewhere is a different folder. */
    @Test
    public void rejectsSameNamedFolderNestedUnderAnotherFolder() {
        assertFalse(GlobalSlackNotifier.matchesScope("DEV/PROD/web", SCOPE));
        assertFalse(GlobalSlackNotifier.matchesScope("QA/PREPROD/web", SCOPE));
    }

    @Test
    public void matchingIsCaseSensitive() {
        assertFalse(GlobalSlackNotifier.matchesScope("prod/web", SCOPE));
        assertFalse(GlobalSlackNotifier.matchesScope("Preprod/web", SCOPE));
    }

    @Test
    public void toleratesWhitespaceAndTrailingSlashesInConfiguration() {
        assertTrue(GlobalSlackNotifier.matchesScope("PROD/web", "  PROD , PREPROD  "));
        assertTrue(GlobalSlackNotifier.matchesScope("PROD/web", "PROD/"));
        assertTrue(GlobalSlackNotifier.matchesScope("PREPROD/web", "PROD/,PREPROD/"));
    }

    /** A stray comma or slash must not silently turn into "match everything". */
    @Test
    public void ignoresEmptyEntries() {
        assertFalse(GlobalSlackNotifier.matchesScope("DEV/web", "PROD,,PREPROD"));
        assertFalse(GlobalSlackNotifier.matchesScope("DEV/web", ","));
        assertFalse(GlobalSlackNotifier.matchesScope("DEV/web", "/"));
        assertTrue(GlobalSlackNotifier.matchesScope("PROD/web", "PROD,,PREPROD"));
    }

    /** Nested folders can be named directly. */
    @Test
    public void supportsMultiSegmentScopes() {
        assertTrue(GlobalSlackNotifier.matchesScope("team-a/PROD/web", "team-a/PROD"));
        assertFalse(GlobalSlackNotifier.matchesScope("team-a/DEV/web", "team-a/PROD"));
    }

    /** A job whose full name is exactly the configured entry still matches. */
    @Test
    public void matchesExactEquality() {
        assertTrue(GlobalSlackNotifier.matchesScope("PROD", SCOPE));
    }

    @Test
    public void treatsNullJobNameAsInScopeRatherThanDroppingIt() {
        assertTrue(GlobalSlackNotifier.matchesScope(null, SCOPE));
    }
}
