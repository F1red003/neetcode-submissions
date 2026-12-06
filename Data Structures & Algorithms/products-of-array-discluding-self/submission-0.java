class Solution {
    public int[] productExceptSelf(int[] nums) {
        int[] product = new int[nums.length];
		int[] leftproduct = new int[nums.length];
		int[] rightproduct = new int[nums.length];
		leftproduct[0]=1;
		rightproduct[nums.length-1] =1;
		
		
		for(int i =1; i < nums.length; i++) {
			leftproduct[i]= leftproduct[i-1]*nums[i-1];
		}
		for(int i = nums.length -2; i>=0; i--) {
			rightproduct[i] = rightproduct[i+1]*nums[i+1];
			
		}
		for (int i=0;i<nums.length;i++) {
			product[i]=leftproduct[i]*rightproduct[i];
		}
		return product;
        
    }
}  
