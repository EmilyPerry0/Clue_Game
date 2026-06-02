package tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import clueGame.Board;
import clueGame.BoardCell;

//CLASS (BoardAdjTargetTest): Tests For The
//- Adjacency Lists For Various Locations & Rolls
//- The Target Calculations
//- Adjacency Calculations Involving
//		Locations with only walkways as adjacent locations
//		Locations within rooms not center. Note, this test is allowed to pass even for failing test.  (Should have empty adjacency list)  
//		Locations that are at each edge of the board
//		Locations that are beside a room cell that is not a doorway
//		Locations that are doorways
//		Locations that are connected by secret passage
//- Target Calcs Involving
//		Targets along walkways, at various distances
//		Targets that allow the user to enter a room
//		Targets calculated when leaving a room without secret passage
//		Targets calculated when leaving a room with secret passage
//		Targets that reflect blocking by other players
//AUTHORS: Emily Perry and Ethan Leuthauser
//DATE: 3/4/2024
//COLLABORATORS: NONE
//SOURCES: NONE

public class BoardAdjTargetTest {
	// We make the Board static because we can load it one time and 
	// then do all the tests. 
	private static Board board;
	
	@BeforeAll
	public static void setUp() {
		// Board is singleton, get the only instance
		board = Board.getInstance();
		// set the file names to use my config files
		board.setConfigFiles("ClueLayout.csv", "ClueSetup.txt");		
		// Initialize will load config files 
		board.initialize();
	}

	// Ensure that player does not move around within room
	// These cells are LIGHT ORANGE on the planning spreadsheet
	@Test
	public void testAdjacenciesRooms()
	{
		// we want to test a couple of different rooms.
		// First, the gym that has two doors and no secret passage
		Set<BoardCell> testList = board.getAdjList(14, 25);
		assertEquals(2, testList.size());
		assertTrue(testList.contains(board.getCell(14, 21)));
		assertTrue(testList.contains(board.getCell(15, 21)));
		
		// test within room (not center, should not have any adjacencies)
		testList = board.getAdjList(4, 26);
		assertEquals(0, testList.size());

		//The mud room that only has a single door but a secret room
		testList = board.getAdjList(3, 1);
		assertEquals(2, testList.size());
		assertTrue(testList.contains(board.getCell(7, 3)));
		assertTrue(testList.contains(board.getCell(25, 25)));
		
		
	}

	
	// Ensure door locations include their rooms and also additional walkways
	// These cells are LIGHT ORANGE on the planning spreadsheet
	@Test
	public void testAdjacencyDoor()
	{
		Set<BoardCell> testList = board.getAdjList(9, 20);
		assertEquals(4, testList.size());
		assertTrue(testList.contains(board.getCell(9, 19)));
		assertTrue(testList.contains(board.getCell(9, 21)));
		assertTrue(testList.contains(board.getCell(10, 20)));
		assertTrue(testList.contains(board.getCell(4, 24)));

		testList = board.getAdjList(14, 21);
		assertEquals(4, testList.size());
		assertTrue(testList.contains(board.getCell(14, 20)));
		assertTrue(testList.contains(board.getCell(13, 21)));
		assertTrue(testList.contains(board.getCell(15, 21)));
		assertTrue(testList.contains(board.getCell(14, 25)));
		
		testList = board.getAdjList(7, 3);
		assertEquals(4, testList.size());
		assertTrue(testList.contains(board.getCell(7, 2)));
		assertTrue(testList.contains(board.getCell(7, 4)));
		assertTrue(testList.contains(board.getCell(8, 3)));
		assertTrue(testList.contains(board.getCell(3, 1)));
	}
	
	// Test a variety of walkway scenarios
	// These tests are Dark Orange on the planning spreadsheet
	@Test
	public void testAdjacencyWalkways()
	{
		// Test on right edge of board, just one walkway piece
		Set<BoardCell> testList = board.getAdjList(10, 28);
		assertEquals(1, testList.size());
		assertTrue(testList.contains(board.getCell(10, 27)));
		
		// Test on top edge of board, just one walkway piece
		testList = board.getAdjList(0, 4);
		assertEquals(1, testList.size());
		assertTrue(testList.contains(board.getCell(1, 4)));
		
		// Test on bottom edge of board, just one walkway piece
		testList = board.getAdjList(29, 19);
		assertEquals(1, testList.size());
		assertTrue(testList.contains(board.getCell(28, 19)));
		
		// Test on left edge of board, just one walkway piece
		testList = board.getAdjList(9, 0);
		assertEquals(1, testList.size());
		assertTrue(testList.contains(board.getCell(9, 1)));
		
		// Test near a door but not adjacent
		testList = board.getAdjList(8, 11);
		assertEquals(3, testList.size());
		assertTrue(testList.contains(board.getCell(8, 10)));
		assertTrue(testList.contains(board.getCell(8, 12)));
		assertTrue(testList.contains(board.getCell(9, 11)));
		
		// Test near a room
		testList = board.getAdjList(24, 7);
		assertEquals(3, testList.size());
		assertTrue(testList.contains(board.getCell(23, 7)));
		assertTrue(testList.contains(board.getCell(25, 7)));
		assertTrue(testList.contains(board.getCell(24, 8)));

		// Test adjacent to walkways
		testList = board.getAdjList(21, 19);
		assertEquals(4, testList.size());
		assertTrue(testList.contains(board.getCell(22, 19)));
		assertTrue(testList.contains(board.getCell(21, 18)));
		assertTrue(testList.contains(board.getCell(21, 20)));
		assertTrue(testList.contains(board.getCell(20, 19)));

		// Test next to closet
		testList = board.getAdjList(23,14);
		assertEquals(3, testList.size());
		assertTrue(testList.contains(board.getCell(23, 13)));
		assertTrue(testList.contains(board.getCell(22, 14)));
		assertTrue(testList.contains(board.getCell(23, 15)));
	
	}
	
	
	// Tests out of room center, 1, 2 and 3 (no secret passage)
	// These are LIGHT BLUE on the planning spreadsheet
	@Test
	public void testTargetsInWineCellar() {
		// test a roll of 1
		board.calcTargets(board.getCell(4, 7), 1);
		Set<BoardCell> targets= board.getTargets();
		assertEquals(1, targets.size());
		assertTrue(targets.contains(board.getCell(9, 7)));
		
		// test a roll of 2
		board.calcTargets(board.getCell(4, 7), 2);
		targets= board.getTargets();
		assertEquals(3, targets.size());
		assertTrue(targets.contains(board.getCell(9, 8)));
		assertTrue(targets.contains(board.getCell(9, 6)));
		assertTrue(targets.contains(board.getCell(10, 7)));
		
		// test a roll of 3
		board.calcTargets(board.getCell(4, 7), 3);
		targets= board.getTargets();
		assertEquals(5, targets.size());
		assertTrue(targets.contains(board.getCell(11, 7)));
		assertTrue(targets.contains(board.getCell(10, 6)));
		assertTrue(targets.contains(board.getCell(10, 8)));
		assertTrue(targets.contains(board.getCell(9, 9)));
		assertTrue(targets.contains(board.getCell(9, 5)));
	
	}
	
	// Tests out of room center, 1, 2 and 3 (secret passage)
	// These are LIGHT BLUE on the planning spreadsheet
	@Test
	public void testTargetsInDiningRoom() {
		// test a roll of 1
		board.calcTargets(board.getCell(4, 24), 1);
		Set<BoardCell> targets= board.getTargets();
		assertEquals(3, targets.size());
		assertTrue(targets.contains(board.getCell(9, 20)));
		assertTrue(targets.contains(board.getCell(9, 21)));
		assertTrue(targets.contains(board.getCell(25, 3)));
		
		// test a roll of 2
		board.calcTargets(board.getCell(4, 24), 2);
		targets= board.getTargets();
		assertEquals(7, targets.size());
		assertTrue(targets.contains(board.getCell(25, 3)));
		assertTrue(targets.contains(board.getCell(9, 21)));
		assertTrue(targets.contains(board.getCell(9, 20)));	
		assertTrue(targets.contains(board.getCell(9, 22)));
		assertTrue(targets.contains(board.getCell(9, 19)));
		assertTrue(targets.contains(board.getCell(10, 20)));
		assertTrue(targets.contains(board.getCell(10, 21)));
		
		// test a roll of 3
		board.calcTargets(board.getCell(4, 24), 3);
		targets= board.getTargets();
		assertEquals(12, targets.size());
		assertTrue(targets.contains(board.getCell(25, 3)));
		assertTrue(targets.contains(board.getCell(8, 19)));
		assertTrue(targets.contains(board.getCell(9, 18)));
		assertTrue(targets.contains(board.getCell(9, 19)));
		assertTrue(targets.contains(board.getCell(9, 22)));
		assertTrue(targets.contains(board.getCell(9, 23)));
		assertTrue(targets.contains(board.getCell(10, 22)));
		assertTrue(targets.contains(board.getCell(10, 21)));
		assertTrue(targets.contains(board.getCell(10, 20)));
		assertTrue(targets.contains(board.getCell(10, 19)));
		assertTrue(targets.contains(board.getCell(11, 20)));
		assertTrue(targets.contains(board.getCell(11, 21)));
	}

	// Tests right outside of a room, 1, 2 and 3
	// These are LIGHT BLUE on the planning spreadsheet
	@Test
	public void testTargetsAtDoor() {
		// test a roll of 1, at door
		board.calcTargets(board.getCell(9, 21), 1);
		Set<BoardCell> targets= board.getTargets();
		assertEquals(4, targets.size());
		assertTrue(targets.contains(board.getCell(9, 20)));
		assertTrue(targets.contains(board.getCell(9, 22)));
		assertTrue(targets.contains(board.getCell(10, 21)));
		assertTrue(targets.contains(board.getCell(4, 24)));
		
		// test a roll of 2
		board.calcTargets(board.getCell(9, 21), 2);
		targets= board.getTargets();
		assertEquals(6, targets.size());
		assertTrue(targets.contains(board.getCell(9, 19)));
		assertTrue(targets.contains(board.getCell(9, 23)));
		assertTrue(targets.contains(board.getCell(10, 22)));
		assertTrue(targets.contains(board.getCell(10, 20)));
		assertTrue(targets.contains(board.getCell(11, 21)));
		assertTrue(targets.contains(board.getCell(4, 24)));
		
		// test a roll of 3
		board.calcTargets(board.getCell(9, 21), 3);
		targets= board.getTargets();
		assertEquals(12, targets.size());
		assertTrue(targets.contains(board.getCell(10, 21)));
		assertTrue(targets.contains(board.getCell(8, 19)));
		assertTrue(targets.contains(board.getCell(9, 18)));
		assertTrue(targets.contains(board.getCell(9, 20)));
		assertTrue(targets.contains(board.getCell(9, 22)));
		assertTrue(targets.contains(board.getCell(9, 24)));
		assertTrue(targets.contains(board.getCell(10, 19)));
		assertTrue(targets.contains(board.getCell(10, 23)));
		assertTrue(targets.contains(board.getCell(12, 21)));
		assertTrue(targets.contains(board.getCell(11, 20)));
		assertTrue(targets.contains(board.getCell(11, 22)));
		assertTrue(targets.contains(board.getCell(4, 24)));
		
	}

	//Tests targets in a wide open space
	//Roll of 1,2 and 3
	@Test
	public void testTargetsInWalkway1() {
		// test a roll of 1
		board.calcTargets(board.getCell(12, 9), 1);
		Set<BoardCell> targets= board.getTargets();
		assertEquals(4, targets.size());
		assertTrue(targets.contains(board.getCell(12, 8)));
		assertTrue(targets.contains(board.getCell(12, 10)));
		assertTrue(targets.contains(board.getCell(13, 9)));
		assertTrue(targets.contains(board.getCell(11, 9)));	
			
		// test a roll of 2
		board.calcTargets(board.getCell(12, 9), 2);
		targets= board.getTargets();
		assertEquals(8, targets.size());
		assertTrue(targets.contains(board.getCell(10, 9)));
		assertTrue(targets.contains(board.getCell(11, 8)));
		assertTrue(targets.contains(board.getCell(11, 10)));
		assertTrue(targets.contains(board.getCell(12, 7)));
		assertTrue(targets.contains(board.getCell(12, 11)));
		assertTrue(targets.contains(board.getCell(13, 10)));
		assertTrue(targets.contains(board.getCell(13, 8)));
		assertTrue(targets.contains(board.getCell(14, 9)));
		
		// test a roll of 3
		board.calcTargets(board.getCell(12, 9), 3);
		targets= board.getTargets();
		assertEquals(16, targets.size());
		assertTrue(targets.contains(board.getCell(9, 9)));
		assertTrue(targets.contains(board.getCell(10, 8)));
		assertTrue(targets.contains(board.getCell(10, 10)));	
		assertTrue(targets.contains(board.getCell(11, 7)));
		assertTrue(targets.contains(board.getCell(11, 9)));
		assertTrue(targets.contains(board.getCell(11, 11)));
		assertTrue(targets.contains(board.getCell(12, 6)));	
		assertTrue(targets.contains(board.getCell(12, 8)));	
		assertTrue(targets.contains(board.getCell(12, 10)));	
		assertTrue(targets.contains(board.getCell(12, 12)));
		assertTrue(targets.contains(board.getCell(13, 7)));
		assertTrue(targets.contains(board.getCell(13, 9)));	
		assertTrue(targets.contains(board.getCell(13, 11)));	
		assertTrue(targets.contains(board.getCell(14, 8)));
		assertTrue(targets.contains(board.getCell(14, 10)));
		assertTrue(targets.contains(board.getCell(15, 9)));
	}

	//Tests targets at the top edge of the board from walkways to walkways
	//roll of 1,2 and 3
	@Test
	public void testTargetsInWalkway2() {
		// test a roll of 1
		board.calcTargets(board.getCell(0, 19), 1);
		Set<BoardCell> targets= board.getTargets();
		assertEquals(1, targets.size());
		assertTrue(targets.contains(board.getCell(1, 19)));
		
		// test a roll of 2
		board.calcTargets(board.getCell(0, 19), 2);
		targets= board.getTargets();
		assertEquals(2, targets.size());
		assertTrue(targets.contains(board.getCell(1, 18)));
		assertTrue(targets.contains(board.getCell(2, 19)));
		
		// test a roll of 3
		board.calcTargets(board.getCell(0, 19), 3);
		targets= board.getTargets();
		assertEquals(2, targets.size());
		assertTrue(targets.contains(board.getCell(3, 19)));
		assertTrue(targets.contains(board.getCell(2, 18)));	
	}

	@Test
	// test to make sure occupied locations do not cause problems
	// specifically going into an occupied room and a direction being blocked
	public void testTargetsOccupied() {
		// test a roll of 1 blocked 1 up
		board.getCell(2, 10).setOccupied(true);
		board.calcTargets(board.getCell(3, 10), 1);
		board.getCell(2, 10).setOccupied(false);
		Set<BoardCell> targets = board.getTargets();
		assertEquals(1, targets.size());
		assertTrue(targets.contains(board.getCell(4, 10)));
		assertFalse( targets.contains(board.getCell(2, 10)));
	
		// we want to make sure we can get into a room, even if flagged as occupied
		board.getCell(25, 25).setOccupied(true);
		board.calcTargets(board.getCell(22, 21), 1);
		board.getCell(25, 25).setOccupied(false);
		targets= board.getTargets();
		assertEquals(4, targets.size());
		assertTrue(targets.contains(board.getCell(22, 20)));
		assertTrue(targets.contains(board.getCell(21, 21)));
		assertTrue(targets.contains(board.getCell(23, 21)));
		assertTrue(targets.contains(board.getCell(25, 25)));
	}
}