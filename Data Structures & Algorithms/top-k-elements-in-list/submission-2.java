class Solution {
    public int[] topKFrequent(int[] nums, int k) {
        HashMap<Integer,Integer> map = new HashMap<>();
		
		for(int i : nums) {
			if(!map.containsKey(i)) {
				map.put(i,1);
			}else {
				map.put(i,map.get(i)+1);
			}
		}
		PriorityQueue<Map.Entry<Integer, Integer>> maxHeap = new PriorityQueue<>(Map.Entry.comparingByValue(Comparator.reverseOrder()));
		maxHeap.addAll(map.entrySet());
		int[] result = new int[k];
		for (int i=0; i<= k-1;i++){
			result[i]= maxHeap.poll().getKey();
			
		}
		return result;
    }
}
