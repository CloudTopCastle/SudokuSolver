package SudokuSolver;

import java.util.Arrays;

public class Space {
	// initialize Attributes
	int[] coordinates;
	int[] possibleValues;
	int correctValue;
	NumberGrouping[] relatedNumberGroupings;
	
	// Main constructor
	public Space (int[] argCoordinates, int[] argPossibleValues, int argCorrectValues, NumberGrouping[] argRelatedNumberGroupings) {
		this.coordinates = argCoordinates;
		this.possibleValues = argPossibleValues;
		this.correctValue = argCorrectValues;
		this.relatedNumberGroupings = argRelatedNumberGroupings;
	}
	
	// secondary constructor
	public Space () {
		this.coordinates = new int[2];
		this.possibleValues = new int[9];
		this.correctValue = 0;
		this.relatedNumberGroupings = new NumberGrouping[3];
	}

	// Determine Possible Values
	public int recheckPossibleValues() {
		int count = 0;
		int[] potentialPossibleValuesArrayUnsized = new int[] {0, 0, 0, 0, 0, 0 ,0, 0, 0};
		int[][] getUntakenHolder = new int[][] {relatedNumberGroupings[0].getUntakenValues(), relatedNumberGroupings[1].getUntakenValues(), relatedNumberGroupings[2].getUntakenValues()};
		//System.out.println(Arrays.toString(getUntakenHolder[0]));
		if (correctValue != 0) {
			this.possibleValues = new int[0];
			return -1;
		}
		else {
			for (int firstElement : getUntakenHolder[0]) {
				if (firstElement != 0) {
					//System.out.print(firstElement + " ");
					for (int secondElement : getUntakenHolder[1]) {
						if (firstElement == secondElement) {
							for (int thirdElement : getUntakenHolder[2]) {
								if (secondElement == thirdElement) {
									//System.out.println("Third Element: " + thirdElement);
									//System.out.println(thirdElement + ", " + count);
									potentialPossibleValuesArrayUnsized[count] = firstElement;
									count++;
								}
							}
						}
					}
				}
			}
		}
		int newCount = 0;
		for (int element : potentialPossibleValuesArrayUnsized) {
			if (element != 0) {
				newCount++;
			}
			else {
				break;
			}
		}
		int[] sizedElementArray = new int[newCount];
		for (int i = 0; i < newCount; i++) {
			sizedElementArray[i] = potentialPossibleValuesArrayUnsized[i];
		}
		this.possibleValues = sizedElementArray;
		return newCount;
	}
	
	public int[] getCoordinates() {
		return coordinates;
	}

	public void setCoordinates(int[] coordinates) {
		this.coordinates = coordinates;
	}

	public int[] getPossibleValues() {
		return possibleValues;
	}

	public void setPossibleValues(int[] possibleValues) {
		this.possibleValues = possibleValues;
	}

	public int getCorrectValue() {
		return correctValue;
	}

	public void setCorrectValue(int correctValue) {
		this.correctValue = correctValue;
	}

	public NumberGrouping[] getRelatedNumberGroupings() {
		return relatedNumberGroupings;
	}

	public void setRelatedNumberGroupings(NumberGrouping[] relatedNumberGroupings) {
		this.relatedNumberGroupings = relatedNumberGroupings;
	}
	
	public int[][] getRelatedCoordinates (){
		 int [][] relatedCoordinates = new int[27][2];
		 int count = 0;
		 for (NumberGrouping NG : relatedNumberGroupings) {
			 int[][] groupingPositions = NG.getGroupingPositions();
			 for (int i = 0; i < groupingPositions.length; i++) {
				 relatedCoordinates[count] = groupingPositions[i];
				 count += 1;
		 	}
		 }
		 return relatedCoordinates;
	}
	
	public String toString() {
		return ("Space(Coordinate: " + Arrays.toString(coordinates) + ", Possible Values: " + Arrays.toString(possibleValues) + ", Correct Value: " + correctValue + ", Related Number Groupings: " + Arrays.toString(relatedNumberGroupings) +  ")");
	}
}
