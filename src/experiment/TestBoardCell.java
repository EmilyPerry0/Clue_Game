package experiment;
import java.util.*; 

//CLASS (TestBoardCell): Initial Experiments on a Generic Board Cell to Test
//Getters, Setters, Initial Setup and Adding Adjacencies to The Adjacency List.
//AUTHORS: Emily Perry and Ethan Leuthauser
//DATE: 2/29/2024
//COLLABORATORS: NONE
//SOURCES: NONE
public class TestBoardCell {
	
	private Set<TestBoardCell> boardCellSet= new HashSet<TestBoardCell>();
	private int row;
	private int col;
	private Set<TestBoardCell> adjList;
	private Boolean isRoom;
	private Boolean isOccupied;
	

	public TestBoardCell(int row, int col) {
		this.row = row;
		this.col = col;
		adjList = new HashSet<TestBoardCell>();
		this.isRoom = false;
		this.isOccupied = false;
	}
	
	public void addAdjacency(TestBoardCell cell) {
		this.adjList.add(cell);
	}
	
	// Getters and Setters
	public Set<TestBoardCell> getAdjList() {
		return this.adjList;
	}
	
	public void setRoom(boolean roomStatus) {
		this.isRoom = roomStatus;
	}
	
	public boolean isRoom() {
		return this.isRoom;
	}
	
	public void setOccupied(boolean occStatus) {
		this.isOccupied = occStatus;
	}
	
	public boolean getOccupied() {
		return this.isOccupied;
	}
}