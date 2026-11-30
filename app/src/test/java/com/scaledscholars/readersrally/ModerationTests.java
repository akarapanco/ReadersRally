
package com.scaledscholars.readersrally;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Collections;

import static org.junit.Assert.*;

public class ModerationTests
{
    private final List<String> groupBlacklist = Arrays.asList("spoiler", "buy my book");

    private final List<String> restrictedUserIds = Arrays.asList("user123", "user456");

    @Test
    public void testAllowedPost()   { assertTrue(ContentModeration.isAllowed("I really liked this book.", groupBlacklist)); }

    @Test
    public void testGlobalBlacklist()   { assertFalse(ContentModeration.isAllowed("This contains a test.", groupBlacklist)); }

    @Test
    public void testGroupBlacklist()    { assertFalse(ContentModeration.isAllowed("Here is a spoiler.", groupBlacklist)); }

    @Test
    public void testCapitalization()    { assertFalse(ContentModeration.isAllowed("This contains a TEST.", groupBlacklist)); }

    @Test
    public void testBlacklistedPhrase()     { assertFalse(ContentModeration.isAllowed("Please buy my book!", groupBlacklist)); }

    @Test
    public void testExtraSpaces()   { assertFalse(ContentModeration.isAllowed("Please buy    my    book!", groupBlacklist)); }

    @Test
    public void testPartialWord()   { assertTrue(ContentModeration.isAllowed("I am testing the application.", groupBlacklist)); }

    @Test
    public void testEmptyGroupBlacklist()   { assertFalse(ContentModeration.isAllowed("This contains a test.", Collections.emptyList())); }

    @Test
    public void testRestrictedUser()    { assertFalse(ContentModeration.canUserPost("user123", restrictedUserIds)); }

    @Test
    public void testUnrestrictedUser()  { assertTrue(ContentModeration.canUserPost("user789", restrictedUserIds)); }

    @Test
    public void testGlobalBlacklistedPhrase()   { assertFalse(ContentModeration.isAllowed("I will kill you.", groupBlacklist)); }
}
