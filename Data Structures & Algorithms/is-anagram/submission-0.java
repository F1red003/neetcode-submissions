class Solution {
    public boolean isAnagram(String s, String t) {
        char[] sArray = s.toCharArray();
		char[] tArray = t.toCharArray();
		HashMap<Character, Integer> sMap = new HashMap<>();
		HashMap<Character, Integer> tMap = new HashMap<>();
		
		if(sArray.length == tArray.length) {
			for(int i=0; i< sArray.length; i++) {
				sMap.put(sArray[i], sMap.getOrDefault(sArray[i],0) + 1);
				tMap.put(sArray[i], tMap.getOrDefault(tArray[i],0) + 1);
				
				
			}
			return sMap.equals(tMap);
		} else return false;

    }
}
