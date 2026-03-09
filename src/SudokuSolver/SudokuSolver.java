package SudokuSolver;

import java.util.Scanner;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SudokuSolver {

	public static void main(String[] args) {
		/*
		String inputGroupingName = "First Try";
		int[] inputGroupingValues = {1, 2, 3, 4, 5, 6, 7, 8, 9};
		int[][] inputGroupingPositions = {{0, 0}, {0, 1}, {0, 2}, {0, 3}, {0, 4}, {0, 5}, {0, 6}, {0, 7}, {0, 8}};
		NumberGrouping firstTry = new NumberGrouping(inputGroupingName, inputGroupingValues, inputGroupingPositions);
		System.out.println(firstTry.groupingName);
		*/
		
		// Initialize variables
		final int TOTALVALUES = 81;
		final Pattern pattern = Pattern.compile("^\\d{1}(\\s\\d{1}){8}$", Pattern.CASE_INSENSITIVE);
		boolean solveable = true;
		boolean allPossibleSolutionsTried = false;
		boolean findAllPossibleSolutions = false;
		boolean bifurcationMode = false;
		int knownValues = 0;
		int oldKnownValues = -1;
		int bifuractionKnownValues = 0;
		int bifuractionoldKnownValues = -1;
		int[][] boardTree; // Holds a tree where the root is first board using no guesses, branches are guesses, and leafs are solved boards.
						   // - If a branch has no leafs, then the guess didn't lead to any solutions
		
		// Create Scanners
		Scanner intScan = new Scanner(System.in);
		Scanner stringScan = new Scanner(System.in);
		
		// Get sudoku board values from user
		int[][] testBoard = {
			    {0, 1, 0, 0, 4, 9, 8, 0, 0}, // 0
			    {0, 8, 0, 0, 0, 2, 5, 0, 1}, // 1
			    {2, 0, 0, 8, 0, 0, 6, 4, 9}, // 2
			    {0, 0, 0, 1, 5, 0, 0, 0, 0}, // 3
			    {7, 4, 0, 3, 0, 0, 2, 1, 0}, // 4
			    {0, 0, 6, 0, 8, 4, 7, 5, 0}, // 5
			    {3, 7, 0, 0, 0, 0, 9, 6, 2}, // 6
			    {4, 0, 0, 0, 6, 0, 1, 0, 5}, // 7
			    {0, 0, 0, 9, 0, 8, 0, 7, 4}  // 8
		//	     0  1  2  3  4  5  6  7  8
		};
		String[] inputList = new String[9];
		System.out.println("Enter each line of the sudoku puzzle in a space seperate list with ");
		System.out.println("spaces and use 0 for unknown spaces | 1 0 3 2 0 0 8 4 0 |");
		int[][] board = new int[9][9]; 
		for (int i = 0; i < 9; i++) {
			// Prompt user for string
			System.out.print("-> ");
			String userInput = stringScan.nextLine();
			Scanner lineScan = new Scanner(userInput);
			inputList[i] = userInput;
			// Display the values inputed back to the user
			for (int j = 0; j < i + 1; j++) {
				System.out.println(j + ": " + inputList[j]);
			}
			// Place the given values into the board
			int tempCount = 0;
			while (lineScan.hasNextInt()) {
				int inputedValue = lineScan.nextInt();
				board[i][tempCount] = inputedValue;
				tempCount++;
			}
			// Close the temp lineScanner
			lineScan.close();
			System.out.println();
		}
		
		for (int y = 0 ; y<9; y++) {
			System.out.println(board[y][0] + " " + board[y][1] + " " + board[y][2] + " " + board[y][3] + " " + board[y][4] + " " + board[y][5] + " " + board[y][6] + " " + board[y][7] + " " + board[y][8]);		
			}

		// Create first board and groupings
		FullBoard ArrayOfArrayOfGroupings = createAndAssignGroupings(board);
		/*
		for (int y = 0; y < 9; y++) {
			for (int x = 0; x < 9; x++) {
				System.out.println(ArrayOfArrayOfGroupings.getSpace(x, y));
			}
		}
		*/
		// Determine potential values for each position.
		// Create ordered list for holding spaces (least possible combinations at top)
		Space[] OrderedUnfilledSpaceList = null;
		for (int y = 0; y < 9; y++) {
			for (int x = 0; x < 9; x++) {
				System.out.println("Run: " + (x + (y*9)));
				if (OrderedUnfilledSpaceList == null) {
					OrderedUnfilledSpaceList = addSpace(OrderedUnfilledSpaceList, ArrayOfArrayOfGroupings.getSpace(x, y));
				}
				else {
					OrderedUnfilledSpaceList = sortSpaceIntoOrderedList(ArrayOfArrayOfGroupings.getSpace(x, y), OrderedUnfilledSpaceList);
				}
			}
		}
		
		
		/*
		Space[] OrderedUnfilledSpaceList = null; 
		for (int y = 0; y < 9; y++) {
			for (int x = 0; x < 9; x++) {
				System.out.println("\n"+x + ", " + y + ": ");
				
				int val = ArrayOfArrayOfGroupings.getSpace(x, y).recheckPossibleValues();
				//System.out.println(val);
				// Conditional for recheck return
				if (val == 0) {
					// Something has gone wrong
					System.out.println("Oh no bro" + ArrayOfArrayOfGroupings.getSpace(x, y));
				}
				else if (val == -1){
					// A filled space has been checked
					System.out.print("Nothing changed: " );
					if (OrderedUnfilledSpaceList == null) {
						System.out.println("0");
					}
					else {
						System.out.println(OrderedUnfilledSpaceList.length);
					}
				}
				else {
					// A unfilled space with possible answers has been checked
					System.out.print("Sort into list: ");
					if (OrderedUnfilledSpaceList == null) {
						System.out.println("OrderedUnfilledSpaceList.length <- 0");
					}
					else {
						System.out.println("OrderedUnfilledSpaceList.length <- " + OrderedUnfilledSpaceList.length);
					}
					// While loop to loop through ordered list
					if (OrderedUnfilledSpaceList == null) {
						OrderedUnfilledSpaceList = new Space[] {ArrayOfArrayOfGroupings.getSpace(x, y)};
					}
					else {
						boolean inserted = false;
						for (int i = 0; i < OrderedUnfilledSpaceList.length; i++) {
							if (val <= OrderedUnfilledSpaceList[i].getPossibleValues().length) {
								System.out.println("Inserted");
								inserted = true;
								OrderedUnfilledSpaceList = insertSpace(OrderedUnfilledSpaceList, i, ArrayOfArrayOfGroupings.getSpace(x, y));
								break;
							}
						}
						if (inserted == false) {
							System.out.println("Added");
							OrderedUnfilledSpaceList = addSpace(OrderedUnfilledSpaceList, ArrayOfArrayOfGroupings.getSpace(x, y));
						}
					}
					System.out.println("AfterSort: " + OrderedUnfilledSpaceList.length);
				}
			}
		}
		*/
		
		
		//System.out.print(OrderedUnfilledSpaceList.length + ": ");
		//for (Space space : OrderedUnfilledSpaceList) {
		//	System.out.print(space.possibleValues.length + " ");
		//}
		//System.out.println();
		//System.out.println(Arrays.toString(OrderedUnfilledSpaceList));
		//System.out.println();
		for (int[] coordinates : OrderedUnfilledSpaceList[0].getRelatedCoordinates()) {
			//System.out.println(Arrays.toString(coordinates) + ": " + ArrayOfArrayOfGroupings.getSpace(coordinates[0], coordinates[1]));
		}
		
		System.out.println(SolveThePuzzle(ArrayOfArrayOfGroupings, OrderedUnfilledSpaceList));
		/*
		// Start Main Loop - Ends after puzzle is solved to specifications or found to be unsolveable
		while(solveable == true && (knownValues < 40 || (allPossibleSolutionsTried == false && findAllPossibleSolutions == true))) {
			// Start secondary loop - Attempts to fill out board, the loop will be rerun multiple times only if guesses have to be made.
			while (knownValues != oldKnownValues || (bifurcationMode == true && bifuractionKnownValues != bifuractionoldKnownValues)) {
				// Find spaces with only one possible solution
				// If they exist
					// Fill in spaces with value
					// Update known value
					// Update affected groupings
					// Resort ordered array of spaces by number of possible solutions
			}
			// If puzzle not completed, or there are possibly multiple solutions and user wants to find them
				// change mode of loop, if its not changed
				// If at leaf, or end of branch
					// Go down tree until more branches can be made
				// Create fork in tree
				// Using list of possible solutions, find the most likely possible solution -
				// - determined by the amount of possible solutions then the amount of possible solutions in its respective groupings, -
				// - and not in the list of - known incorrect guesses or known correct guesses (if findAllPossibleSolutions == true) -
				// - Create bifurcation with assumed solution for a space, create a new board with new groupings and array of possible solutions 
			// elif puzzle was completed but guesses were made, so other solutions might exist and findAllPossibleSolutions == false
				// Display that a solution was found
				// ask user if they want to search for other solutions
				// If user says yes
					// findAllPossibleSolutions == true, the main loop will rerun, pass over the secondary loop then turn on bifurcation
			// else Puzzle was completed without guesses
				// Display that the solution was found
				
			
		}
		*/
		
		// Close Scanners
		intScan.close();
		stringScan.close();
		
	}
	
	private static FullBoard createAndAssignGroupings(int[][] argBoardValues) {
		///////////////////////////////////////////////////// Create Groupings
	    NumberGrouping[][] localArrayOfArrayOfGroupings = new NumberGrouping[3][];
	    NumberGrouping[] rowArray = new NumberGrouping[9];
	    NumberGrouping[] columnArray = new NumberGrouping[9];
	    NumberGrouping[] boxArray = new NumberGrouping[9];
	    
	    // Create rows
	    for (int rowAmount = 0; rowAmount < 9; rowAmount++) {
	    	int[][] rowCoordinateCollector = new int[9][2];
	    	for (int positionInRow = 0; positionInRow < 9; positionInRow++) {
	    		rowCoordinateCollector[positionInRow] = new int[] {positionInRow, rowAmount};
	    	}
	        rowArray[rowAmount] = new NumberGrouping("Row" + rowAmount, argBoardValues[rowAmount], rowCoordinateCollector);
	    }
	    //System.out.println(Arrays.toString(rowArray));
	    //System.out.println(Arrays.toString(rowArray[0].getUntakenValues()));
	    
	    // Create columns
	    for (int columnAmount = 0; columnAmount < 9; columnAmount++) {
	        int[] columnValues = new int[9];  // Create a new array for each column
	        int[][] columnCoordinateCollector = new int[9][2]; // Collect the positions
	        for (int positionInColumn = 0; positionInColumn < 9; positionInColumn++) {
	            columnValues[positionInColumn] = argBoardValues[positionInColumn][columnAmount];
	            columnCoordinateCollector[positionInColumn] = new int[] {columnAmount, positionInColumn};
	            
	        }
	        columnArray[columnAmount] = new NumberGrouping("Column" + columnAmount, columnValues, columnCoordinateCollector);
	    }
	    //System.out.println(Arrays.toString(columnArray));
	    
	    // Create boxes
	    for (int boxAmount = 0; boxAmount < 9; boxAmount++) {
	    	//System.out.println();
	        int[] boxValues = new int[9];  // Create a new array for each box
	        int[][] boxCoordinateCollector = new int[9][2]; // Collect the positions
	        for (int positionInBox = 0; positionInBox < 9; positionInBox++) {
	            int rowOffset = (boxAmount / 3) * 3;
	            int colOffset = (boxAmount % 3) * 3;
	            int rowIndex = rowOffset + (positionInBox / 3);
	            int colIndex = colOffset + (positionInBox % 3);
	            //System.out.println("X, y: " + colIndex + ", " + rowOffset);
	            boxValues[positionInBox] = argBoardValues[rowIndex][colIndex];
	            boxCoordinateCollector[positionInBox] = new int[] {colIndex, rowIndex};
	        }
	        boxArray[boxAmount] = new NumberGrouping("Box" + boxAmount, boxValues, boxCoordinateCollector);
	    }
	    
	    ///////////////////////////////////////////////////// Assign Groupings
	    // Create board
	    FullBoard boardObject = new FullBoard();
	    
	    // Loop through Each coordinate
	    for (int y = 0; y < 9; y++) {
	    	for (int x = 0; x < 9; x++) {
	    		// Set Var to collect NumberGroupings
	    		NumberGrouping[] arrNumberGroupings = new NumberGrouping[3];
	    		// Give the row object
	    		arrNumberGroupings[0] = rowArray[y];
	    		// Give the column object
	    		arrNumberGroupings[1] = columnArray[x];
	    		// Give the box object
	    		int levelOffset = Math.floorDiv(y, 3) * 3;
	    		int columnOffset = Math.floorDiv(x, 3);
	    		arrNumberGroupings[2] = boxArray[levelOffset + columnOffset];
	    		//System.out.println(x + " " + y + "| levelOffset + columnOffset: " + (levelOffset + columnOffset));	    		// Creates space value for the space
	    		int[] coordinate = new int[] {x,y};
	    		int[] possibleVal = new int[] {1,2,3,4,5,6,7,8,9};
	    		Space newSpace = new Space(coordinate, possibleVal, argBoardValues[y][x], arrNumberGroupings);
	    		// Set values in boardObject
	    		boardObject.setSpace(x, y, newSpace);
	    	}
	    	//System.out.println();
	    }
	    //TEST 
	    /*
	    System.out.println("Test");
	    System.out.println(Arrays.toString(argBoard.getGroupingObjects2DArray(0, 0)));
	    rowArray[0].setGroupingValues(0, 1);
		// Give the column object
		columnArray[0].setGroupingValues(0, 1);
		// Give the box object
		int levelOffset = (0 % 3) * 3;
		int columnOffset = (0 % 3);
		boxArray[levelOffset + columnOffset].setGroupingValues(0, 1);
		System.out.println(Arrays.toString(argBoard.getGroupingObjects2DArray(0, 0)));
	    */
	    
	    ///////////////////////////////////////////////////// Return the Groupings
	    /*
	    localArrayOfArrayOfGroupings[0] = rowArray;
	    localArrayOfArrayOfGroupings[1] = columnArray;
	    localArrayOfArrayOfGroupings[2] = boxArray;
	    */
	    return boardObject;
	}
	
	public static FullBoard SolveThePuzzle (FullBoard argFullBoard, Space[]argOrderedSpaceList) {
		// If Board is Finished; end
		for (Space space : argOrderedSpaceList) {
			System.out.print(space.possibleValues.length + " ");
		}
		System.out.println()
;		if (argFullBoard.IsComplete() == true) {
			return argFullBoard;
		} 
		
		// else Work Should Be Done
		else {
			System.out.println("Went Here");
			// Check the highest value in argOrderedSpaceList
			if (argOrderedSpaceList[0].getPossibleValues().length == 1) {
				// Set the correct value of the top value to its only possible value
				argOrderedSpaceList[0].setCorrectValue(argOrderedSpaceList[0].getPossibleValues()[0]);
				argFullBoard.addToFilledSpaceCount();
				argOrderedSpaceList[0].setPossibleValues(new int[0]);
				// Gather Effected Spaces and groupings
				NumberGrouping[] associatedGroupings = argOrderedSpaceList[0].getRelatedNumberGroupings().clone();
				// Update the related number groupings
				for (NumberGrouping numberGroupToUpdate : associatedGroupings) {
					numberGroupToUpdate.UpdateGroupingValue(argOrderedSpaceList[0].correctValue, argOrderedSpaceList[0].coordinates);
				}
				// Remove the first element from argOrderedSpaceList
				System.out.println("\nValue being evaluated: " + argOrderedSpaceList[0]);
				argOrderedSpaceList = removeSpace(argOrderedSpaceList, 0);
				// Update possible values of effected spaces, and resort into list
				for (NumberGrouping grouping : associatedGroupings) {
					int [][] coordinateList = grouping.getGroupingPositions();
					for (int[] coordinate : coordinateList) {
						// Sorts and Updates
						//System.out.println("\nHERE ##################################################################################################");
						for (Space space : argOrderedSpaceList) {
							if (space == null) {
								System.out.println(space);
							}
						}
						//System.out.println("argOrderedSpaceList.length: " + argOrderedSpaceList.length);
						//System.out.println(argFullBoard.getSpace(coordinate[0], coordinate[1]));
						argOrderedSpaceList = sortSpaceIntoOrderedList(argFullBoard.getSpace(coordinate[0], coordinate[1]), argOrderedSpaceList);
						//System.out.println("argOrderedSpaceList.length: " + argOrderedSpaceList.length);
					}
				}
				//System.out.println("argOrderedSpaceList.length: " + argOrderedSpaceList.length);
				// Run Function Again
				return SolveThePuzzle(argFullBoard, argOrderedSpaceList);
			}
			// If > 1; guesses must be made
			else {
				System.out.println("Guesses must be made");
				return argFullBoard;
			}
		}
	}
	
	/*
	// Start Main Loop - Ends after puzzle is solved to specifications or found to be unsolveable
	while(solveable == true && (knownValues < 40 || (allPossibleSolutionsTried == false && findAllPossibleSolutions == true))) {
		// Start secondary loop - Attempts to fill out board, the loop will be rerun multiple times only if guesses have to be made.
		while (knownValues != oldKnownValues || (bifurcationMode == true && bifuractionKnownValues != bifuractionoldKnownValues)) {
			// Find spaces with only one possible solution
			// If they exist
				// Fill in spaces with value
				// Update known value
				// Update affected groupings
				// Resort ordered array of spaces by number of possible solutions
		}
		// If puzzle not completed, or there are possibly multiple solutions and user wants to find them
			// change mode of loop, if its not changed
			// If at leaf, or end of branch
				// Go down tree until more branches can be made
			// Create fork in tree
			// Using list of possible solutions, find the most likely possible solution -
			// - determined by the amount of possible solutions then the amount of possible solutions in its respective groupings, -
			// - and not in the list of - known incorrect guesses or known correct guesses (if findAllPossibleSolutions == true) -
			// - Create bifurcation with assumed solution for a space, create a new board with new groupings and array of possible solutions 
		// elif puzzle was completed but guesses were made, so other solutions might exist and findAllPossibleSolutions == false
			// Display that a solution was found
			// ask user if they want to search for other solutions
			// If user says yes
				// findAllPossibleSolutions == true, the main loop will rerun, pass over the secondary loop then turn on bifurcation
		// else Puzzle was completed without guesses
			// Display that the solution was found
			
		
	}
	*/
	/*
	public static int binarySearchSpace(Space[] toSearch, Space searchFor) {
		int craneClawHead = toSearch.length;
		int craneClawBase = 0;
		Space find = searchFor;
		int index;
		for (int i = 0; i < toSearch.length; i++) {
			int searchAt = (craneClawBase + craneClawHead) / 2;
			System.out.print(toSearch[searchAt]  + " ");
			if (toSearch[searchAt] == find) {
				index = searchAt;
				System.out.println("\nFound: " + index);
				break;
			}
			else {
				// need to move to higher grouping
				if (toSearch[searchAt].possibleValues.length < find.possibleValues.length) {
					craneClawBase = searchAt + 1;
				}
				// need to move to lower grouping
				else {
					craneClawHead = searchAt - 1;
				}
			}
		}
	} */
	
	public static Space[] sortSpaceIntoOrderedList (Space argSpace, Space[] argOrderedList) {
		// if space has possible values
		// check the space to see if its value has been updated
		int val = -1;
		if (argSpace.correctValue == 0) {
			System.out.println(Arrays.toString(argSpace.possibleValues));
			val = argSpace.recheckPossibleValues();
			System.out.println(Arrays.toString(argSpace.possibleValues));
			System.out.println();
		
		
		//System.out.println("SortSpaceIntoOrderedList is being run | " + argSpace);
		Boolean IsAlreadyInList = false;
		// If the space is in the ordered list
		int index = 0;
		
		for (Space thisSpace : argOrderedList) {
			if (thisSpace == argSpace) {
				IsAlreadyInList = true;
				break;
			}
			else {
				index++;
			}
		
			}
			if (IsAlreadyInList == true) {
				argOrderedList = removeSpace(argOrderedList, index);
				//System.out.println("Index: " + index + " | argOrdered length: " + argOrderedList.length);
			}
		}
		
		// Conditional for recheck return
		if (val == 0) {
			// Something has gone wrong
			System.out.println("Oh no bro: " + argSpace.correctValue);
		}
		else if (val == -1){
			// A filled space has been checked
			//System.out.println("Huh: " + argSpace.correctValue);
		}
		else {
			//System.out.println("Else: unfilledspace");
			// A unfilled space with possible answers has been checked
			//System.out.println("Sort into list");
			// While loop to loop through ordered list
			if (argOrderedList == null) {
				argOrderedList = new Space[] {argSpace};
			}
			else {
				boolean inserted = false;
				for (int i = 0; i < argOrderedList.length; i++) {
					if (val <= argOrderedList[i].getPossibleValues().length) {
						argOrderedList = insertSpace(argOrderedList, i, argSpace);
						inserted = true;
						break;
					}
				}
				if (inserted == false) {
					argOrderedList = addSpace(argOrderedList, argSpace);
				}
			}
		}
		return argOrderedList;
	}
	
	public static Space[] addSpace(Space[] srcArray, Space elementToAdd) {
		
		if (srcArray != null) {
			//System.out.println(srcArray.length);
		    Space[] destArray = new Space[srcArray.length+1];
	
		    for(int i = 0; i < srcArray.length; i++) {
		        destArray[i] = srcArray[i];
		    }
	
		    destArray[destArray.length - 1] = elementToAdd;
		    //System.out.println(destArray.length);
		    
		    //Return destArray
			return destArray;
		}
		else {
			// Create destination array with 1 element
			Space[] destArray = new Space[1];
			// Assign the space to be the only element
			destArray[0] = elementToAdd;
			//Return destArray
			return destArray;
		}
	}
	
	public static Space[] insertSpace(Space[] srcArray, int index, Space newElement) {
	    Space[] destArray = new Space[srcArray.length+1];
	    int j = 0;
	    for(int i = 0; i < destArray.length; i++) {

	        if(i == index) {
	            destArray[i] = newElement;
	        } else {
	            destArray[i] = srcArray[j];
	            j++;
	        }
	    }
	    return destArray;
	}
	
	public static Space[] removeSpace(Space[] srcArray, int index) {
	    Space[] destArray = new Space[srcArray.length-1];
	    int j = 0;
	    for(int i = 0; i < destArray.length; i++) {

	        if(i == index) {
	        	j++;
	        	destArray[i] = srcArray[j];
	            j++;
	        } else {
	            destArray[i] = srcArray[j];
	            j++;
	        }
	    }
	    for (Space i:destArray) {
	    	if (i == null) {
	    		System.out.println("Shits Fucked");
	    	}
	    }
	    return destArray;
	    
	}


}
