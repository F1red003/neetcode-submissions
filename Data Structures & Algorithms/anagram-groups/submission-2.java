class Solution {
    public List<List<String>> groupAnagrams(String[] strs) {
        // if(strs.length<=1) {
		// 	return List.of(Arrays.asList(strs));
		// }else {
			HashMap<String,List<String>> map = new HashMap<>();
			for(String word : strs) {
				char[] key = word.toCharArray();
				Arrays.sort(key);
				String sortedKey = new String(key);
				if(!map.containsKey(sortedKey)) {
					map.put(sortedKey, new ArrayList<>());
					map.get(sortedKey).add(word);
				}else {
					map.get(sortedKey).add(word);
					}
				}
				
				return new ArrayList<>(map.values());
			}
        
    }

