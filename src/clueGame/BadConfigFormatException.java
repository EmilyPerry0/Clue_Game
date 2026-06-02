package clueGame;

// CLASS (BadConfigFormatException): Exception Handling For
// Invalid Config Files
// AUTHORS: Emily Perry and Ethan Leuthauser
// DATE: 2/29/2024
// COLLABORATORS: NONE
// SOURCES: NONE
public class BadConfigFormatException extends Exception {
	private final String message;
	
	// Default constructor
	public BadConfigFormatException(){
		this.message = "Format incorrect. Please check your config files and try again.";
	}
	
	// Parameterized constructor
	public BadConfigFormatException(String message) {
		this.message = message;
	}

	@Override
	public String toString() {
		return message;
	}
	
	
	
}
