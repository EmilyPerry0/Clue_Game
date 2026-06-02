package experiment;

import java.util.HashSet;
import java.util.Set;

//CLASS (TestBoard): Initial Experiments on a 4x4 Board to Test That The Target
//Calculations, Getters and Setters For a Full Board Will Work
//AUTHORS: Emily Perry and Ethan Leuthauser
//DATE: 2/29/2024
//COLLABORATORS: NONE
//SOURCES: NONE
public class TestBoard {
	
	private TestBoardCell[][] grid;
	private Set<TestBoardCell> targets;
	private Set<TestBoardCell> visited;
	private final static int COLS = 4;
	private final static int ROWS = 4;
	
	public TestBoard() {
		
		// Sets Up The Board Grid
		this.grid = new TestBoardCell[ROWS][COLS];
		for(int row = 0; row < ROWS; row++) {
			for(int col = 0; col < COLS; col++) {
				grid[row][col] = new TestBoardCell(row,col);
			}
		}
		// Creates All Adjacent Locations For Initial Board
		for(int row = 0; row < ROWS; row++) {
			for(int col = 0; col < COLS; col++) {
				if (!(row - 1 < 0)) {
					this.grid[row][col].addAdjacency(grid[row - 1][col]);
				}
				if (!(col - 1 < 0)) {
					this.grid[row][col].addAdjacency(grid[row][col - 1]);
				}
				if (col + 1 != COLS) {
					this.grid[row][col].addAdjacency(grid[row][col + 1]);
				}
				if (row + 1 != ROWS) {
					this.grid[row][col].addAdjacency(grid[row + 1][col]);
				}
			}
		}
	}
	
	public void calcTargets(TestBoardCell startCell, int pathLength) {
		// Instantiates Empty Visited & Target Sets
		this.visited = new HashSet<TestBoardCell>();
		this.targets = new HashSet<TestBoardCell>();
		
		// Adds a Starting Location & Runs Find All Targets
		this.visited.add(startCell);
		this.findAllTargets(startCell, pathLength);
	}
	
	// Finds All Targets For The Provided Cell,
	// Given The Path Length (Roll)
	public void findAllTargets(TestBoardCell thisCell, int numSteps) {
		
		// Initial Case, Creates Adjacency List
		Set<TestBoardCell> adjList = thisCell.getAdjList();
		
		// For Each Cell in The Adjacency List
		for(TestBoardCell adjListCell : adjList){
			// Make Sure It Has Not Been Visited
			// (can be ignored if so) 
			if(!adjListCell.getOccupied() && !this.visited.contains(adjListCell)) {
				this.visited.add(adjListCell);
				// If The Current Cell is a Room
				// It is Added to The Adjacency List
				if(adjListCell.isRoom()) {
					targets.add(adjListCell);
				// If There is Only One Remaining Move...
				// It is Added to The Adjacency List
				// (Valid Move Target)
				} else if(numSteps == 1) {
					targets.add(adjListCell);
				}else {
					// Recursive Call on All Adjacent Cells
					// While There is Still Remaining Movement
					this.findAllTargets(adjListCell, numSteps - 1);
				}
				this.visited.remove(adjListCell);
			}
		}
	}
	
	// Getter For Current Cell
	public TestBoardCell getCell(int row, int col) {
		return this.grid[row][col];
	}
	
	// Getter For Targets List
	public Set<TestBoardCell> getTargets() {
		return this.targets;
	}
}