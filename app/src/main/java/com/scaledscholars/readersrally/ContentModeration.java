
package com.scaledscholars.readersrally;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class ContentModeration
{

    //Global blacklist - applies to every group and is deliberately not configurable by users/admins
    private static final List<String> globalBlacklist = Arrays.asList(
            "testblacklistword",
            "TESTBLACKLISTCAPITAL",
            "test blacklist phrase",
            "I will kill you",
            "Test blacklist PHRASE mixed CaPiTaLiZaTiOn",
            "SPOILERS"
    );

    public static boolean containsBlacklistedPhrase(String content, List<String> blacklist)
    {
        if (content == null
         || blacklist == null) { return false; }

        String text = content.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();

        for (String phrase : blacklist)
        {

            if (phrase == null
             || phrase.trim().isEmpty()) { continue; }

            String blockedPhrase = phrase.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();

            String regex = "(?<![\\p{L}\\p{N}])" + Pattern.quote(blockedPhrase) + "(?![\\p{L}\\p{N}])";

            if (Pattern.compile(regex).matcher(text).find()) { return true; }
        }

        return false;
    }

    public static boolean isAllowed(String content, List<String> groupBlacklist)
    {
        if (containsBlacklistedPhrase(content, globalBlacklist)) { return false; }
        if (containsBlacklistedPhrase(content, groupBlacklist)) { return false; }

        return true;
    }

    public static boolean canUserPost(String userId, List<String> restrictedUserIds)
    {
        if (userId == null
         || userId.isEmpty()) { return false; }

        if (restrictedUserIds != null
         && restrictedUserIds.contains(userId)) { return false; }

        return true;
    }
}
