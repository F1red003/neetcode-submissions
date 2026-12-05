class Solution {
    public boolean hasDuplicate(int[] nums) {
        HashSet<Integer> nodups = new HashSet<>();
    	for(int i=0; i<nums.length ; i++) {
    		if (!nodups.contains(nums[i])) {
    			nodups.add(nums[i]);
    			
    		}else {
    			return true;
    		}
    	}
    	return false;
        
    }
}