
package com.scaledscholars.readersrally;

import org.junit.Test;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ReportTests
{
    private final List<String> adminIds = Arrays.asList("admin123", "leader456");

    private final List<String> restrictedUserIds = new ArrayList<>();

    @Test
    public void testActivePost() { assertTrue(Report.isVisible("active")); }

    @Test
    public void testLegacyPost() { assertTrue(Report.isVisible(null)); }

    @Test
    public void testReportPost() { assertEquals("reported", Report.report("active")); }

    @Test
    public void testReportedPostHidden() { assertFalse(Report.isVisible("reported")); }

    @Test
    public void testReportedPostInQueue() { assertTrue(Report.isReported("reported")); }

    @Test
    public void testAdminReactivation() { assertEquals("active", Report.reactivate("reported", "admin123", adminIds)); }

    @Test
    public void testMemberReactivation() { assertEquals("reported", Report.reactivate("reported", "user123", adminIds)); }

    @Test
    public void testAdminRemoval() { assertEquals("removed", Report.remove("reported", "admin123", adminIds)); }

    @Test
    public void testMemberRemoval() { assertEquals("reported", Report.remove("reported", "user123", adminIds)); }

    @Test
    public void testRemovedPostHidden() { assertFalse(Report.isVisible("removed")); }

    @Test
    public void testRemovedPostNotInQueue() { assertFalse(Report.isReported("removed")); }

    @Test
    public void testAdminRestrictsUser()
    {
        assertTrue(Report.restrictUser("user123", "admin123", adminIds, restrictedUserIds));
        assertFalse(ContentModeration.canUserPost("user123", restrictedUserIds));
    }

    @Test
    public void testMemberRestrictsUser() { assertFalse(Report.restrictUser("user123", "user789", adminIds, restrictedUserIds)); }

    @Test
    public void testRestrictAdmin() { assertFalse(Report.restrictUser("leader456", "admin123", adminIds, restrictedUserIds)); }

    @Test
    public void testDuplicateRestriction() {
        assertTrue(Report.restrictUser("user123", "admin123", adminIds, restrictedUserIds));
        assertFalse(Report.restrictUser("user123", "admin123", adminIds, restrictedUserIds));
        assertEquals(1, restrictedUserIds.size());
    }
}
