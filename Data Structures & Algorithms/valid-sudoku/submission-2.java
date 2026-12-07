class Solution {
    public boolean isValidSudoku(char[][] board) {
        int n = board.length;
		
//		Map<String, Integer> map = new HashMap<>();
		Set<Character> rowSet = new HashSet<>();
		Set<Character> columnSet = new HashSet<>();
		Set<Character> boxSet = new HashSet<>();
//		boolean res = false;
		for(int i= 0; i<n; i++) {
			int boxRowStart = (i / 3) * 3;
            int boxColStart = (i % 3) * 3;
			for(int j=0; j<n; j++) {
				char rowChar = board[i][j];
				if(rowChar!='.' && !rowSet.add(rowChar)) {
					return false;
					
				}
				char columnChar = board[j][i];
				if(columnChar!='.' && !columnSet.add(columnChar)) {
					return false;
					
				}
				char boxChar = board[boxRowStart + (j / 3)][boxColStart + (j % 3)];
                if (boxChar != '.' && !boxSet.add(boxChar)) {
                    return false;
                }
				
			}
			rowSet.clear();
			columnSet.clear();
			boxSet.clear();
			
		}
		return true;
        
    }
}
