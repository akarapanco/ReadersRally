package com.scaledscholars.readersrally;

import org.junit.Test;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.*;

public class ModerationTests
{
    //Test group blacklist, global blacklist draws from the hardcoded list in ContentModeration.java
    private final List<String> groupBlacklist = Arrays.asList("spoiler", "buy my book");

    //=========================================================
    //TEST 1: Global blacklisted word present in a Post
    //Report Test Case 21 - Testing a post including a blacklisted word from the global hardcoded list will prevent a user from posting
    @Test
    public void testGlobalBlacklistPost()
    {
        String postContent = "This contains testblacklistword.";

        assertFalse(ContentModeration.isAllowed(postContent, groupBlacklist));
    }


    //=========================================================
    //TEST 2: Global blacklisted word present in a Reply
    //Report Test Case 22 - Testing a reply including a blacklisted word from the global hardcoded list will prevent a user from replying
    @Test
    public void testGlobalBlacklistReply()
    {
        String replyContent = "This reply contains testblacklistword.";

        assertFalse(ContentModeration.isAllowed(replyContent, groupBlacklist));
    }


    //=========================================================
    //TEST 3: Global blacklisted word present when editing a Post
    //Report Test Case 23 - Testing editing a post including a blacklisted word from the global hardcoded list will prevent a user from posting
    @Test
    public void testGlobalBlacklistEditPost()
    {
        String originalContent = "I really liked this book.";
        String editedContent = "This contains a test blacklist phrase.";

        assertTrue(ContentModeration.isAllowed(originalContent, groupBlacklist));
        assertFalse(ContentModeration.isAllowed(editedContent, groupBlacklist));
    }


    //=========================================================
    //TEST 4: Global blacklisted word present when editing a Reply
    //Report Test Case 24 - Testing editing a reply including a blacklisted word from the global hardcoded list will prevent a user from replying
    @Test
    public void testGlobalBlacklistEditReply()
    {
        String originalContent = "I agree with your review.";
        String editedContent = "This contains a test blacklist phrase.";

        assertTrue(ContentModeration.isAllowed(originalContent, groupBlacklist));
        assertFalse(ContentModeration.isAllowed(editedContent, groupBlacklist));
    }


    //=========================================================
    //TEST 5: Group blacklisted word present when Posting
    //Report Test Case 25 - Testing a post including a blacklisted word from the group configured list will prevent a user from posting
    @Test
    public void testGroupBlacklistPost()
    {
        String postContent = "Here is a spoiler.";

        assertFalse(ContentModeration.isAllowed(postContent, groupBlacklist));
    }


    //=========================================================
    //TEST 6: Group blacklisted word present when Replying
    //Report Test Case 26 - Testing a reply including a blacklisted word from the group configured list will prevent a user from replying
    @Test
    public void testGroupBlacklistReply()
    {
        String replyContent = "My reply contains a spoiler.";

        assertFalse(ContentModeration.isAllowed(replyContent, groupBlacklist));
    }


    //=========================================================
    //TEST 7: Group blacklisted word present when editing a Post
    //Report Test Case 27 - Testing editing a post including a blacklisted word from the group configured list will prevent a user from posting
    @Test
    public void testGroupBlacklistEditPost()
    {
        String originalContent = "I enjoyed reading this book.";
        String editedContent = "Please buy my book!";

        assertTrue(ContentModeration.isAllowed(originalContent, groupBlacklist));
        assertFalse(ContentModeration.isAllowed(editedContent, groupBlacklist));
    }

    //=========================================================
    //TEST 8: Group blacklisted word present when editing a Reply
    //Report Test Case 28 - Testing editing a reply including a blacklisted word from the group configured list will prevent a user from replying
    @Test
    public void testGroupBlacklistEditReply()
    {
        String originalContent = "Thanks for the recommendation.";
        String editedContent = "Buy my book!";

        assertTrue(ContentModeration.isAllowed(originalContent, groupBlacklist));
        assertFalse(ContentModeration.isAllowed(editedContent, groupBlacklist));
    }
}
