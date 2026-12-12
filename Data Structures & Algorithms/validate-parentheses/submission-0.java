class Solution {
    public boolean isValid(String s) {
        ArrayDeque<Character> q = new ArrayDeque<>();
        for (char i :s.toCharArray()){
            if(i=='(') q.push(')');
            else if (i=='[') q.push(']');
            else if (i=='{') q.push('}');
            else if (q.isEmpty() || q.pop() != i){
                return false;
            }
            
        }
        return q.isEmpty();
    }
}
