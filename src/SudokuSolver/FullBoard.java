package SudokuSolver;

public class FullBoard {

	private String boardName;
	private Space[][] space2DArray;
	private int filledSpaceCount = 0;
	
	// Assign basic board properties
	public FullBoard () {
		this.boardName = "Basic Empty Board";
		this.space2DArray = new Space[9][9];
	}
	
	public FullBoard (String argName , Space[][] argSpace2DArray) {
		this.boardName = argName;
		this.space2DArray = argSpace2DArray;
	}
	/*
	public FullBoard (String argName , Space[][] argSpace) {
		this.boardName = argName;
		this.possibleValues2DArray = new int[9][9][9];
		this.knownValues2DArray = new int[9][9];
		this.groupingObjects2DArray = new NumberGrouping[9][9][9];
		for (int y = 0; y < 9; y++) {
			for (int x = 0; x < 9; x++) {
				if (argKnownValues2DArray[y][x] != 0) {
					this.knownValues2DArray[y][x] = argKnownValues2DArray[y][x];
				}
			}
		}
	}
	*/
	
	// Getter for board name
	public String getBoardName() {
		return boardName;
	}
	
	
	// Setter for board name
	public void setBoardName(String boardName) {
		this.boardName = boardName;
	}
	
	// Getter for board spaces
	public Space[][] getSpace2DArray(){
		return space2DArray;
	}
	
	// Setter for board spaces
	public void setSpace2dArray(Space[][] argSpace2dArray) {
		this.space2DArray = argSpace2dArray;
	}
	
	// Getter for a board space\
	public Space getSpace(int x, int y) {
		return space2DArray[y][x];
	}
	// Setter for a board space
	public void setSpace(int x, int y, Space val) {
		this.space2DArray[y][x] = val;
	}
	
	public int getFilledSpaceCount() {
		return filledSpaceCount;
	}

	public void setFilledSpaceCount(int filledSpaceCount) {
		this.filledSpaceCount = filledSpaceCount;
	}

	
	public void addToFilledSpaceCount() {
		this.filledSpaceCount += 1;
	}

	public void setSpace2DArray(Space[][] space2dArray) {
		space2DArray = space2dArray;
	}

	public boolean IsComplete() {
		System.out.println("Runnings: " + filledSpaceCount);
		// Update filledSpaceCount will be done when values are assigned
		int count = 0;
		// If this function hasn't been run for this object before/the object is empty
		if (count == filledSpaceCount) {
			// Loop through all spaces and check if they are filled
			for (int y = 0; y < space2DArray.length; y++) {
				for (int x = 0; x < space2DArray[0].length; x++) {
					if (space2DArray[y][x].getCorrectValue() > 0) {
						count++;
					}
				}
			}
			// Updated Filled Count
			this.filledSpaceCount = count;
		}
		if (filledSpaceCount == 81) {
			System.out.println("Returning True");
			return true;
		}
		else {
			return false;
		}
	}
	
	public String toString() {
		String stringToReturn = "";
		for (int y = 0; y < space2DArray.length; y++) {
			stringToReturn += "[ ";
			for (int x = 0; x < space2DArray[y].length; x++) {
				if (space2DArray[y][x].correctValue != 0) {
					stringToReturn += (space2DArray[y][x].correctValue + " ");
				}
				else {
					stringToReturn += ("? ");
				}
			}
			stringToReturn += "]\n";
		}
		return stringToReturn;
	}
	
	
}