
package com.scaledscholars.readersrally;

import java.util.List;

public class Report
{
    public static final String ACTIVE = "active";
    public static final String REPORTED = "reported";
    public static final String REMOVED = "removed";

    public static boolean isVisible(String status)  { return status == null || ACTIVE.equals(status); }

    public static boolean isReported(String status)
    {
        return REPORTED.equals(status);
    }

    public static String report(String status)
    {
        if (isVisible(status))  { return REPORTED; }

        return status;
    }

    public static boolean canModerate(String userId, List<String> adminIds)
    {
        if (userId == null
         || adminIds == null)   { return false; }

        return adminIds.contains(userId);
    }

    public static String reactivate(String status,
                                    String userId, List<String> adminIds)
    {
        if (canModerate(userId, adminIds)
         && isReported(status))     { return ACTIVE; }

        return status;
    }

    public static String remove(String status, String userId, List<String> adminIds)
    {
        if (canModerate(userId, adminIds)
         && isReported(status))     { return REMOVED; }

        return status;
    }

    public static boolean restrictUser(String targetUserId, String moderatorId, List<String> adminIds, List<String> restrictedUserIds)
    {
        if (!canModerate(moderatorId, adminIds))    { return false; }

        if (targetUserId == null
         || targetUserId.isEmpty()
         || restrictedUserIds == null)
        { return false; }

        if (adminIds.contains(targetUserId))    { return false; }

        if (restrictedUserIds.contains(targetUserId))   { return false; }

        restrictedUserIds.add(targetUserId);

        return true;
    }
}
