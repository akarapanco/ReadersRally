package com.scaledscholars.readersrally;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

public class SearchTests
{
    private List<Group> clubs;

    //DATA
    //=========================================================
    @Before
    public void setUp() {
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
    //TEST 1: Search by Group ID
    //Report Test Case 17 - Searching a group by its specific groupID will only show the group with the matching ID
    //=========================================================
    @Test
    public void testSearchByGroupId()
    {
        List<Group> resultList = Search.searchId(clubs, "mystery_book_club");
        assertEquals(1, resultList.size());

        assertEquals("mystery_book_club", resultList.get(0).getId());

        assertEquals("Mystery Group", resultList.get(0).getName());
    }


    //=========================================================
    //TEST 2: Search by Group ID with hyphens
    //Report Test Case 17 - Searching a group by its specific groupID will only show the group with the matching ID
    //=========================================================
    @Test
    public void testHyphenatedGroupId()
    {
        List<Group> resultList = Search.searchId(clubs, "scifi-night");
        assertEquals(1, resultList.size());

        assertEquals("scifi-night", resultList.get(0).getId());

        assertEquals("Sci-Fi Group", resultList.get(0).getName());
    }


    //=========================================================
    //TEST 3: Search by Group ID containing underscores
    //Report Test Case 17 - Searching a group by its specific groupID will only show the group with the matching ID
    //=========================================================
    @Test
    public void testUnderscoreGroupId()
    {
        List<Group> resultList = Search.searchId(clubs, "religious_studies_group");
        assertEquals(1, resultList.size());

        assertEquals("religious_studies_group", resultList.get(0).getId());

        assertEquals("Religious Studies Group", resultList.get(0).getName());
    }


    //=========================================================
    //TEST 4: Search for nonexistent Group ID
    //Report Test Case 17 - Searching a group by its specific groupID will only show the group with the matching ID
    //=========================================================
    @Test
    public void testNonexistentGroupId()
    {
        List<Group> resultList = Search.searchId(clubs, "nonexistent_group");
        assertEquals(0, resultList.size());

        assertTrue(resultList.isEmpty());
    }


    //=========================================================
    //TEST 5: Search by ID with duplicate group names
    //Report Test Case 17 - Searching a group by its specific groupID will only show the group with the matching ID
    //=========================================================
    @Test
    public void testDuplicateNameGroupId()
    {
        List<Group> resultList = Search.searchId(clubs, "small_mystery_online");
        assertEquals(1, resultList.size());

        assertEquals("small_mystery_online", resultList.get(0).getId());

        assertEquals("Small Mystery Group", resultList.get(0).getName());

        assertEquals("Online", resultList.get(0).getCommunicationMethod());
    }


    //=========================================================
    //TEST 6: Search by complete group name
    //Report Test Case 18 - Searching by keyword or club name populates ONLY groups which contain that keyword or have that name
    //=========================================================
    @Test
    public void testSearchByGroupName()
    {
        List<Group> resultList = Search.searchName(clubs, "Romance Group");
        assertEquals(1, resultList.size());

        assertEquals("Romance Group", resultList.get(0).getName());

        assertEquals("romance_group", resultList.get(0).getId());
    }


    //=========================================================
    //TEST 7: Search by keyword
    //Report Test Case 18 - Searching by keyword or club name populates ONLY groups which contain that keyword or have that name
    //=========================================================
    @Test
    public void testSearchByFantasyKeyword()
    {
        List<Group> resultList = Search.searchName(clubs, "Fantasy");
        assertEquals(3, resultList.size());

        for (Group club : resultList)   { assertTrue(club.getName().contains("Fantasy")); }
    }



    //=========================================================
    //TEST 8: Search by partial group name
    //Report Test Case 18 - Searching by keyword or club name populates ONLY groups which contain that keyword or have that name
    //=========================================================
    @Test
    public void testPartialGroupName()
    {
        List<Group> resultList = Search.searchName(clubs, "Young Adult");
        assertEquals(2, resultList.size());

        for (Group club : resultList) { assertTrue(club.getName().contains("Young Adult")); }
    }


    //=========================================================
    //TEST 9: Search with duplicate group name
    //Report Test Case 18 - Searching by keyword or club name populates ONLY groups which contain that keyword or have that name
    //=========================================================
    @Test
    public void testDuplicateGroupNames()
    {
        List<Group> resultList = Search.searchName(clubs, "Small Mystery Group");
        assertEquals(2, resultList.size());

        List<String> resultIds = new ArrayList<>();

        for (Group club : resultList)
        {
            assertEquals("Small Mystery Group", club.getName());
            resultIds.add(club.getId());
        }

        //Both groups have the same name but different IDs
        assertTrue(resultIds.contains("small_mystery_online"));

        assertTrue(resultIds.contains("small_mystery_in_person"));
    }


    //=========================================================
    //TEST 10: Case insensitive search
    //Report Test Case 18 - Searching by keyword or club name populates ONLY groups which contain that keyword or have that name
    //=========================================================
    @Test
    public void testCaseInsensitiveSearch()
    {
        List<Group> resultList = Search.searchName(clubs, "fAnTaSy");
        assertEquals(3, resultList.size());

        for (Group club : resultList)   { assertTrue(club.getName().toLowerCase().contains("fantasy")); }
    }


    //=========================================================
    //TEST 11 Search for group name that is not in the list
    //Report Test Case 18 - Searching by keyword or club name populates ONLY groups which contain that keyword or have that name
    //=========================================================
    @Test
    public void testNonexistentGroupName()
    {
        List<Group> resultList = Search.searchName(clubs, "Extraneous Book Club");
        assertEquals(0, resultList.size());

        assertTrue(resultList.isEmpty());
    }


    //=========================================================
    //TEST 12 Search with empty input
    //Report Test Case 11/18 - Searching by keyword or club name populates ONLY groups which contain that keyword or have that name
    //=========================================================
    @Test
    public void testEmptySearch() {
        List<Group> resultList =
                Search.searchName(clubs, "");

        //All 14 groups should populate
        assertEquals(14, resultList.size());

        for (Group club : clubs) { assertTrue(resultList.contains(club)); }
    }


    //=========================================================
    //TEST 13 Search each individual group name
    //Report Test Case 18 - Searching by keyword or club name populates ONLY groups which contain that keyword or have that name
    //=========================================================
    @Test
    public void testAllGroupNames()
    {
        for (Group club : clubs)
        {
            String searchName = club.getName();

            List<Group> resultList = Search.searchName(clubs, searchName);
            List<Group> expectedList = new ArrayList<>();

            for (Group expectedClub : clubs)
            {
                if (expectedClub.getName().toLowerCase().contains(searchName.toLowerCase())) { expectedList.add(expectedClub); }
            }

            assertEquals("Incorrect num of results - " + searchName, expectedList.size(), resultList.size());

            for (Group expectedClub : expectedList) { assertTrue(resultList.contains(expectedClub)); }
        }
    }


    //=========================================================
    //TEST 14: Search name combined with filters configuration
    //Report Test Cases 16 and 18
    //=========================================================
    @Test
    public void testSearchAndFilter()
    {
        GroupFilter filter = new GroupFilter("Fantasy", 200, 500, "Online", 5, 20);

        List<Group> searchResults = Search.searchName(clubs, "Fantasy");
        assertEquals(3, searchResults.size());

        List<Group> resultList = Filter.filterGroups(searchResults, filter);

        assertEquals(2, resultList.size());

        for (Group club : resultList)
        {
            assertTrue(club.getName().contains("Fantasy"));

            assertEquals("Fantasy", club.getGenre());

            assertEquals("Online", club.getCommunicationMethod());

            assertTrue(club.getBookLength() >= 200);
            assertTrue(club.getBookLength() <= 500);

            assertTrue(club.getGroupSize() >= 5);
            assertTrue(club.getGroupSize() <= 20);
        }
    }
}