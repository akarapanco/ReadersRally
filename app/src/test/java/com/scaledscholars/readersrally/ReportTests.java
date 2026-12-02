package com.scaledscholars.readersrally;

import org.junit.Test;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;

public class ReportTests
{
    //=========================================================
    //TEST 1: Active content remains visible
    //Report Test Cases 3/4 - Post is visible in forum with username after posting, Reply shows in forum with username
    @Test
    public void testActiveContent()
    {
        Map<String, String> posts = new HashMap<>();
        posts.put("post1", "active");
        posts.put("post2", "active");
        posts.put("post3", "active");

        List<String> actualPosts = new ArrayList<>();

        for (String postId : posts.keySet())
        {
            if (Report.isVisible(posts.get(postId))) { actualPosts.add(postId); }
        }

        List<String> expectedPosts = Arrays.asList("post1", "post2", "post3");

        assertEquals(expectedPosts.size(), actualPosts.size());
        assertTrue(actualPosts.containsAll(expectedPosts));
    }


    //=========================================================
    //TEST 2: Reporting a post/reply switches from active to reported status
    //Report Test Cases 19/20 - Post/reply should disappear from Discussion forum and be moved to Group Settings’ Reported Content page, along with all attached replies
    @Test
    public void testReportContent()
    {
        String postStatus = "active";
        String replyStatus = "active";

        postStatus = Report.report(postStatus);
        replyStatus = Report.report(replyStatus);

        assertEquals("reported", postStatus);
        assertEquals("reported", replyStatus);
    }


    //=========================================================
    //TEST 3: Reported post disappears from the Discussion Forum list
    //Report Test Case 19 - Post should disappear from Discussion forum and be moved to Group Settings’ Reported Content page, along with all attached replies
    @Test
    public void testReportedContentHidden()
    {
        Map<String, String> posts = new HashMap<>();
        posts.put("post1", "active");
        posts.put("post2", "active");
        posts.put("post3", "active");

        //Switching post2 to a reported status
        posts.put("post2", Report.report(posts.get("post2")));

        List<String> actualPosts = new ArrayList<>();

        for (String postId : posts.keySet())
        {
            if (Report.isVisible(posts.get(postId)))
            {
                actualPosts.add(postId);
            }
        }

        List<String> expectedPosts = Arrays.asList("post1", "post3");

        assertEquals(expectedPosts.size(), actualPosts.size());
        assertTrue(actualPosts.containsAll(expectedPosts));
        assertFalse(actualPosts.contains("post2"));
    }


    //=========================================================
    //TEST 4: Reported reply disappears from the Discussion Forum list
    //Report Test Case 20 - Reply should disappear from Discussion forum and be moved to Group Settings’ Reported Content page
    @Test
    public void testReportedReplyHidden()
    {
        Map<String, String> replies = new HashMap<>();
        replies.put("reply1", "active");
        replies.put("reply2", "active");
        replies.put("reply3", "active");

        //Switching post2 to a reported status
        replies.put("reply2", Report.report(replies.get("reply2")));

        List<String> actualReplies = new ArrayList<>();

        for (String replyId : replies.keySet())
        {
            if (Report.isVisible(replies.get(replyId)))   { actualReplies.add(replyId); }
        }

        List<String> expectedReplies = Arrays.asList("reply1", "reply3");

        assertEquals(expectedReplies.size(), actualReplies.size());
        assertTrue(actualReplies.containsAll(expectedReplies));
        assertFalse(actualReplies.contains("reply2"));
    }


    //=========================================================
    //TEST 5: Reported posts/replies appear in the Reported queue, and active do not
    //Report Test Cases 19/20 - Post/reply should disappear from Discussion forum and be moved to Group Settings’ Reported Content page, along with all attached replies
    @Test
    public void testReportedContentInQueue()
    {
        Map<String, String> content = new HashMap<>();
        content.put("post1", "active");
        content.put("post2", "active");
        content.put("reply1", "active");
        content.put("reply2", "active");

        //Report a post post2 and a reply reply2
        content.put("post2", Report.report(content.get("post2")));
        content.put("reply2", Report.report(content.get("reply2")));

        List<String> actualReportedContent = new ArrayList<>();

        for (String contentId : content.keySet())
        {
            if (Report.isReported(content.get(contentId)))  { actualReportedContent.add(contentId); }
        }

        List<String> expectedReportedContent = Arrays.asList("post2", "reply2");
        assertEquals(expectedReportedContent.size(), actualReportedContent.size());

        assertTrue(actualReportedContent.containsAll(expectedReportedContent));

        assertFalse(actualReportedContent.contains("post1"));
        assertFalse(actualReportedContent.contains("reply1"));
    }
}