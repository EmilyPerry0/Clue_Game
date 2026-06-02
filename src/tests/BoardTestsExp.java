package tests;

import experiment.*;

import java.util.Set;

import org.junit.Assert;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

//CLASS (BoardTestsExp): Initial Tests For The
//- Adjacency Lists For Various Locations & Rolls
//- The Target Calculations
//- Target Calculations Involving
//		- Singular Occupation
//		- Singular Room
//		- A Board Containing Both Occupation & Room
//		- A Board Testing Max Rolls (Contains Occupation & Room)
//AUTHORS: Emily Perry and Ethan Leuthauser
//DATE: 2/29/2024
//COLLABORATORS: NONE
//SOURCES: NONE
public class BoardTestsExp {
	TestBoard board;
	
	@BeforeEach
	public void setUp() {
		board = new TestBoard();
	}
	
	// Tests Adjacency List for [0,0]
	@Test
	public void testAdjacency0() {
		TestBoardCell cell = board.getCell(0, 0);
		Set<TestBoardCell> testList = cell.getAdjList();
		Assert.assertTrue(testList.contains(board.getCell(1, 0)));
		Assert.assertTrue(testList.contains(board.getCell(0, 1)));
		Assert.assertEquals(2, testList.size());
	}
	
	// Tests Adjacency List for [1,3]
	@Test
	public void testAdjacency1(){
		TestBoardCell cell3 = board.getCell(1,3);
		Set<TestBoardCell> testList3 = cell3.getAdjList();
		Assert.assertTrue(testList3.contains(board.getCell(0, 3)));
		Assert.assertTrue(testList3.contains(board.getCell(2, 3)));
		Assert.assertTrue(testList3.contains(board.getCell(1, 2)));
		Assert.assertEquals(3, testList3.size());
		}
	
	// Tests Adjacency List for [3,0]
	@Test
	public void testAdjacency2(){
		TestBoardCell cell4 = board.getCell(3,0);
		Set<TestBoardCell> testList4 = cell4.getAdjList();
		Assert.assertTrue(testList4.contains(board.getCell(2, 0)));
		Assert.assertTrue(testList4.contains(board.getCell(3, 1)));
		Assert.assertEquals(2, testList4.size());
	}
	
	// Tests Adjacency List for [3,3]
	@Test
	public void testAdjacency3(){
		TestBoardCell cell2 = board.getCell(3,3);
		Set<TestBoardCell> testList2 = cell2.getAdjList();
		Assert.assertTrue(testList2.contains(board.getCell(2, 3)));
		Assert.assertTrue(testList2.contains(board.getCell(3, 2)));
		Assert.assertEquals(2, testList2.size());
	}
	
	// Tests Adjacency List for [2,2]
	@Test
	public void testAdjacency4(){
		TestBoardCell cell4 = board.getCell(2,2);
		Set<TestBoardCell> testList4 = cell4.getAdjList();
		Assert.assertTrue(testList4.contains(board.getCell(1, 2)));
		Assert.assertTrue(testList4.contains(board.getCell(3, 2)));
		Assert.assertTrue(testList4.contains(board.getCell(2, 3)));
		Assert.assertTrue(testList4.contains(board.getCell(2, 1)));
		Assert.assertEquals(4, testList4.size());
	}
	
	// Tests Board Without Rooms or Occupations
	@Test
	public void testTargetsNormal() {
		TestBoardCell cell = board.getCell(1,3);
		board.calcTargets(cell,2);
		Set<TestBoardCell> targets = board.getTargets();
		Assert.assertEquals(4, targets.size());
		Assert.assertTrue(targets.contains(board.getCell(1, 1)));
		Assert.assertTrue(targets.contains(board.getCell(0, 2)));
		Assert.assertTrue(targets.contains(board.getCell(2, 2)));
		Assert.assertTrue(targets.contains(board.getCell(3, 3)));
		
	}
	
	// Tests Board With Rooms But No Occupations
	@Test
	public void testTargetsRoom() {
		board.getCell(2, 3).setRoom(true);
		TestBoardCell cell = board.getCell(3,3);
		board.calcTargets(cell,2);
		Set<TestBoardCell> targets = board.getTargets();
		Assert.assertEquals(3, targets.size());
		Assert.assertTrue(targets.contains(board.getCell(3, 1)));
		Assert.assertTrue(targets.contains(board.getCell(2, 2)));
		Assert.assertTrue(targets.contains(board.getCell(2, 3)));
	}
	
	// Tests Board With Occupations But No Rooms
	@Test
	public void testTargetsOccupied() {
		board.getCell(2, 2).setOccupied(true);
		TestBoardCell cell = board.getCell(1,3);
		board.calcTargets(cell,2);
		Set<TestBoardCell> targets = board.getTargets();
		Assert.assertEquals(3, targets.size());
		Assert.assertTrue(targets.contains(board.getCell(0, 2)));
		Assert.assertTrue(targets.contains(board.getCell(1, 1)));
		Assert.assertTrue(targets.contains(board.getCell(3, 3)));
	}
	
	// Tests Board With Occupations & Rooms
	@Test
	public void testTargetsMixed() {
		board.getCell(2, 3).setRoom(true);
		board.getCell(2, 2).setOccupied(true);
		TestBoardCell cell = board.getCell(1,3);
		board.calcTargets(cell,1);
		Set<TestBoardCell> targets = board.getTargets();
		Assert.assertEquals(3, targets.size());
		Assert.assertTrue(targets.contains(board.getCell(1, 2)));
		Assert.assertTrue(targets.contains(board.getCell(0, 3)));
		Assert.assertTrue(targets.contains(board.getCell(2, 3)));
	}

	// Tests Mixed Board With The Maximum Roll
	@Test
	public void testTargetsMaxRoll() {
		board.getCell(1, 3).setRoom(true);
		board.getCell(2, 2).setOccupied(true);
		TestBoardCell cell = board.getCell(3,3);
		board.calcTargets(cell,6);
		Set<TestBoardCell> targets = board.getTargets();
		Assert.assertEquals(5, targets.size());
		Assert.assertTrue(targets.contains(board.getCell(0, 0)));
		Assert.assertTrue(targets.contains(board.getCell(2, 0)));
		Assert.assertTrue(targets.contains(board.getCell(1, 1)));
		Assert.assertTrue(targets.contains(board.getCell(0, 2)));
		Assert.assertTrue(targets.contains(board.getCell(1, 3)));
	}
}
