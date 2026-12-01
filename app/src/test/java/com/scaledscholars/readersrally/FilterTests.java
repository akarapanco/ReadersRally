package com.scaledscholars.readersrally;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

public class FilterTests
{
    private List<Group> clubs;

    //DATA
    //=========================================================
    @Before
    public void setUp()
    {
        clubs = new ArrayList<>();

        clubs.add(new Group("fantasy-readers", "Fantasy Group", "Fantasy", "Fantasy Book", 450, "Online", 15));

        clubs.add(new Group("mystery_book_club", "Mystery Group", "Mystery", "Mystery Book", 320, "In Person", 8));

        clubs.add(new Group("large_fantasy_group", "Fantasy Group", "Fantasy", "Fantasy Book", 700, "In Person", 25));

        clubs.add(new Group("small_fantasy_group", "Small Fantasy Group", "Fantasy", "Fantasy Book", 280, "Online", 6));

        clubs.add(new Group("scifi-night", "Sci-Fi Group", "Sci-Fi", "Sci-Fi Book", 500, "Online", 12));

        clubs.add(new Group("romance_group", "Romance Group", "Romance", "Romance Book", 350, "In Person", 10));

        clubs.add(new Group("history_group", "History Group", "History", "History Book", 600, "Online", 30));

        clubs.add(new Group("short_story_group", "Short Story Group", "Fiction", "Fiction Book", 150, "In Person", 5));

        clubs.add(new Group("horror_group", "Horror Group", "Horror", "Horror Book", 400, "Online", 20));

        clubs.add(new Group("young_adult_group", "Young Adult Group", "Young Adult", "Young Adult Book", 300, "Online", 18));

        clubs.add(new Group("religious_studies_group", "Religious Studies Group", "Religion", "Religion Book", 550, "In Person", 14));

        clubs.add(new Group("small_mystery_online", "Small Mystery Group", "Mystery", "Mystery Book", 250, "Online", 4));

        //Deliberately duplicate name, but unique Group ID
        clubs.add(new Group("small_mystery_in_person", "Small Mystery Group", "Mystery", "Mystery Book", 500, "In Person", 20));

        //Additional group for report test case 16
        clubs.add(new Group("small_young_adult_group", "Small Young Adult Group", "Young Adult", "Young Adult Book", 350, "Online", 8));
    }


    //=========================================================
    //TEST 1: Genre only
    //Report Test Case 12 - Selecting a Genre Filter option populates ONLY groups which have that genre listed
    //=========================================================
    @Test
    public void testGenreFilter()
    {
        GroupFilter filter = new GroupFilter("Fantasy", null, null, null, null, null);
        List<Group> resultList = Filter.filterGroups(clubs, filter);

        assertEquals(3, resultList.size());

        for (Group club : resultList)   { assertEquals("Fantasy", club.getGenre()); }
    }


    //=========================================================
    //TEST 2: Communication method only
    //Report Test Case 13 - Selecting a communication method filter populates ONLY groups which have that method listed
    //=========================================================
    @Test
    public void testOnlineFilter()
    {
        GroupFilter filter = new GroupFilter(null, null, null, "Online", null, null);
        List<Group> resultList = Filter.filterGroups(clubs, filter);

        assertEquals(8, resultList.size());

        for (Group club : resultList)   { assertEquals("Online", club.getCommunicationMethod()); }
    }


    //=========================================================
    //TEST 3: In-Person only
    //Report Test Case 13 - Selecting a communication method filter populates ONLY groups which have that method listed
    //=========================================================
    @Test
    public void testInPersonFilter()
    {
        GroupFilter filter = new GroupFilter(null, null, null, "In Person", null, null);
        List<Group> resultList = Filter.filterGroups(clubs, filter);

        assertEquals(6, resultList.size());

        for (Group club : resultList)   { assertEquals("In Person", club.getCommunicationMethod()); }
    }


    //=========================================================
    //TEST 4: Minimum book length
    //Report Test Case 14 - Selecting a minimum book length populates ONLY groups which have an average book length within that interval
    //=========================================================
    @Test
    public void testMinimumBookLength()
    {
        GroupFilter filter = new GroupFilter(null, 500, null, null, null, null);
        List<Group> resultList = Filter.filterGroups(clubs, filter);

        assertEquals(5, resultList.size());

        for (Group club : resultList)   { assertTrue(club.getBookLength() >= 500); }
    }


    //=========================================================
    //TEST 5: Maximum book length
    //Report Test Case 14 - Selecting a maximum book length populates ONLY groups which have an average book length within that interval
    //=========================================================
    @Test
    public void testMaximumBookLength()
    {
        GroupFilter filter = new GroupFilter(null, null, 300, null, null, null);
        List<Group> resultList = Filter.filterGroups(clubs, filter);

        assertEquals(4, resultList.size());

        for (Group club : resultList)   { assertTrue(club.getBookLength() <= 300); }
    }


    //=========================================================
    //TEST 6: Book length range
    //Report Test Case 14 - Selecting a minimum and maximum book length populates ONLY groups which have an average book length within that interval
    //=========================================================
    @Test
    public void testBookLengthRange()
    {
        GroupFilter filter = new GroupFilter(null, 300, 500, null, null, null);
        List<Group> resultList = Filter.filterGroups(clubs, filter);

        assertEquals(8, resultList.size());

        for (Group club : resultList)
        {
            assertTrue(club.getBookLength() >= 300);
            assertTrue(club.getBookLength() <= 500);
        }
    }


    //=========================================================
    //TEST 7: Group size range
    //Report Test Case 15 - Selecting a specific range of group sizes populates ONLY groups whose max group size falls within that interval
    //=========================================================
    @Test
    public void testGroupSizeRange()
    {
        GroupFilter filter = new GroupFilter(null, null, null, null, 5, 15);
        List<Group> resultList = Filter.filterGroups(clubs, filter);

        assertEquals(8, resultList.size());

        for (Group club : resultList)
        {
            assertTrue(club.getGroupSize() >= 5);
            assertTrue(club.getGroupSize() <= 15);
        }
    }


    //=========================================================
    //TEST 8: Genre + communication
    //Report Test Case 16 - Testing a combination of filters yields only groups that satisfy all conditions
    //=========================================================
    @Test
    public void testFantasyAndOnline()
    {
        GroupFilter filter = new GroupFilter("Fantasy", null, null, "Online", null, null);
        List<Group> resultList = Filter.filterGroups(clubs, filter);

        assertEquals(2, resultList.size());

        for (Group club : resultList)
        {
            assertEquals("Fantasy", club.getGenre());
            assertEquals("Online", club.getCommunicationMethod());
        }
    }

    //=========================================================
    //TEST 9: Genre + book length
    //Report Test Case 16 - Testing a combination of filters yields only groups that satisfy all conditions
    //=========================================================
    @Test
    public void testFantasyBookLengthRange()
    {
        GroupFilter filter = new GroupFilter("Fantasy", 200, 500, null, null, null);
        List<Group> resultList = Filter.filterGroups(clubs, filter);

        assertEquals(2, resultList.size());

        for (Group club : resultList)
        {
            assertEquals("Fantasy", club.getGenre());
            assertTrue(club.getBookLength() >= 200);
            assertTrue(club.getBookLength() <= 500);
        }
    }


    //=========================================================
    //TEST 10: Communication + group size
    //Report Test Case 16 - Testing a combination of filters yields only groups that satisfy all conditions
    //=========================================================
    @Test
    public void testOnlineSmallGroups()
    {
        GroupFilter filter = new GroupFilter(null, null, null, "Online", 1, 10);
        List<Group> resultList = Filter.filterGroups(clubs, filter);

        assertEquals(3, resultList.size());

        for (Group club : resultList)
        {
            assertEquals("Online", club.getCommunicationMethod());
            assertTrue(club.getGroupSize() >= 1);
            assertTrue(club.getGroupSize() <= 10);
        }
    }

    //=========================================================
    //TEST 11: All filters
    //Report Test Case 16 - Testing a combination of filters  yields only groups that satisfy all conditions
    //=========================================================
    @Test
    public void testAllFilters()
    {
        GroupFilter filter = new GroupFilter("Fantasy", 200, 500, "Online", 5, 20);
        List<Group> resultList = Filter.filterGroups(clubs, filter);

        assertEquals(2, resultList.size());

        for (Group club : resultList)
        {
            assertEquals("Fantasy", club.getGenre());
            assertEquals("Online", club.getCommunicationMethod());

            assertTrue(club.getBookLength() >= 200);
            assertTrue(club.getBookLength() <= 500);

            assertTrue(club.getGroupSize() >= 5);
            assertTrue(club.getGroupSize() <= 20);
        }
    }


    //=========================================================
    //TEST 12: No matching clubs
    //Report Test Case 16 - Testing a combination of filters that does not match any group in the list
    //=========================================================
    @Test
    public void testNoMatches()
    {
        GroupFilter filter = new GroupFilter("Fantasy", 800, 1000, "Online", 1, 10);

        List<Group> resultList = Filter.filterGroups(clubs, filter);

        assertEquals(0, resultList.size());
        assertTrue(resultList.isEmpty());
    }

    //=========================================================
    //TEST 13: No filters selected; all groups populate
    //Report Test Case 11 + 16 - A scrollable list of firebase groups populates upon clicking the Browse Groups Button
    //=========================================================
    @Test
    public void testNoFilters()
    {
        GroupFilter filter = new GroupFilter(null, null, null, null, null, null);
        List<Group> resultList = Filter.filterGroups(clubs, filter);

        //All 14 clubs should be returned
        assertEquals(14, resultList.size());

        for (Group club : clubs)    { assertTrue(resultList.contains(club)); }
    }


    //=========================================================
    //TEST 14: Exact book length of 500
    //Report Test Case 14 - Selecting a minimum and maximum book length populates ONLY groups which have an average book length within that interval
    //=========================================================
    @Test
    public void testExactBookLengthBoundary()
    {
        GroupFilter filter = new GroupFilter(null, 500, 500, null, null, null);
        List<Group> resultList = Filter.filterGroups(clubs, filter);

        assertEquals(2, resultList.size());

        for (Group club : resultList)   { assertEquals(500, club.getBookLength().intValue()); }
    }


    //=========================================================
    //TEST 15: Exact group size boundary
    //Report Test Case 15 - Selecting a specific range of group sizes populates ONLY groups whose max group size falls within that interval
    //=========================================================
    @Test
    public void testExactGroupSizeBoundary()
    {
        GroupFilter filter = new GroupFilter(null, null, null, null, 20, 20);
        List<Group> resultList = Filter.filterGroups(clubs, filter);

        assertEquals(2, resultList.size());

        for (Group club : resultList)   { assertEquals(20, club.getGroupSize().intValue()); }
    }


    //=========================================================
    //TEST 17: Duplicate club names
    //Report Test Case 16/18 - Testing a combination of filters yields only groups that satisfy all conditions
    //=========================================================
    @Test
    public void testDuplicateClubs()
    {
        GroupFilter filter = new GroupFilter("Mystery", 250, 1000, "Online", 1, 10);
        List<Group> resultList = Filter.filterGroups(clubs, filter);

        //Only the online Small Mystery Group should match
        assertEquals(1, resultList.size());

        assertEquals("small_mystery_online", resultList.get(0).getId());

        assertEquals("Small Mystery Group", resultList.get(0).getName());
    }


    //=========================================================
    //TEST 18 Specific combined filter configuration
    //Report Test Case 16 - Testing a combination of filters
    //(Genre: Young Adult; Communication Method: Online; Book length: 200 < x < 600; Group Size: 5 < x < 10) yields only groups that satisfy all conditions
    //=========================================================
    @Test
    public void testReportCombinedFilters()
    {
        GroupFilter filter = new GroupFilter("Young Adult", 200, 600, "Online", 5, 10);
        List<Group> resultList = Filter.filterGroups(clubs, filter);

        assertEquals(1, resultList.size());

        assertEquals("small_young_adult_group", resultList.get(0).getId());

        for (Group club : resultList)
        {
            assertEquals("Young Adult", club.getGenre());
            assertEquals("Online", club.getCommunicationMethod());

            assertTrue(club.getBookLength() >= 200);
            assertTrue(club.getBookLength() <= 600);

            assertTrue(club.getGroupSize() >= 5);
            assertTrue(club.getGroupSize() <= 10);
        }
    }
}