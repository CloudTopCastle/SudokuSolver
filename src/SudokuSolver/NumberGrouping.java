package SudokuSolver;

import java.util.Arrays;

public class NumberGrouping {
	String groupingName;
	int[] groupingValues;
	int[][] groupingPositions;

	
	public NumberGrouping() {
		this.groupingName = "Empty Base Grouping";
		this.groupingValues = new int[9];
		this.groupingPositions = new int[9][2];
	}

	public NumberGrouping(String argGroupingName, int[] ArgGroupingValues, int[][] GroupingPositionsArg) {
		this.groupingName = argGroupingName;
		this.groupingValues = ArgGroupingValues;
		this.groupingPositions = GroupingPositionsArg;
	}
	
	// Getter for Grouping Name
	public String getGroupingName() {
		return groupingName;
	}

	// Setter for Grouping Name
	public void setGroupingName(String groupingName) {
		this.groupingName = groupingName;
	}
	
	// Return what values are not in the grouping
	public int[] getUntakenValues () {
		// Initialize variables
        boolean[] isValueTaken = new boolean[9];
        int[] valuesNotTaken = new int[9];
        int count = 0;
        
        // Change bool value if of element at valueIsTaken[numberToLog]
        for (int value : groupingValues) {
            if (value > 0) {
            	isValueTaken[value - 1] = true;  
            	//System.out.println(value);
            }
        }

        // Collect the missing numbers
        for (int i = 0; i < isValueTaken.length; i++) {
            if (isValueTaken[i] == false) {
            	//System.out.println(i);
            	valuesNotTaken[count] = i + 1; 
            	count += 1;
            }
        }
        
        return valuesNotTaken;
	}

	public int[][] getGroupingPositions() {
		return groupingPositions;
	}

	public void setGroupingPositions(int[][] groupingPositions) {
		this.groupingPositions = groupingPositions;
	}

	public void setGroupingValues(int[] groupingValues) {
		this.groupingValues = groupingValues;
	}
	
	// Update the grouping values after a value is added
	public void UpdateGroupingValue(int argNewValue, int[] argCoordinates) {
		int index = 0;
		for (int[] position : groupingPositions) {
			if (position[0] == argCoordinates[0] && position[1] == argCoordinates[1]) {
				groupingValues[index] = argNewValue;
				break;
			}
			else {
				index++;
			}
		}
	}

	// Getter for Grouping Name
	public int[] getGroupingValues() {
		return groupingValues;
	}

	// Setter for position in GroupingValues
	public void setGroupingValues(int argPosition, int argValue) {
		this.groupingValues[argPosition] = argValue;
	}
	
	
	
	public String toString() {
		return "Grouping: " + groupingValues[0] + ", " + groupingValues[1] + ", " + groupingValues[2] + ", " + groupingValues[3] + ", " +
				groupingValues[4] + ", " + groupingValues[5] + ", " + groupingValues[6] + ", " + groupingValues[7] + ", " + groupingValues[8];
	}
	
}
