# NeetCode Progress Tracker

This is a concept-first study guide for the Java solutions saved in this repository. Use the submission list to track practice; use the sections below to review reusable algorithms, data structures, Java APIs, and complexity.

## Saved submissions and practice status

| Problem | Saved submission | Main concept to practice | Acceptance | Review | Reimplement | Master |
|---|---|---|---|---|---|---|
| Contains Duplicate | [submission-2.java](Data%20Structures%20%26%20Algorithms/duplicate-integer/submission-2.java) | HashSet membership | Unverified | [ ] | [ ] | [ ] |
| Valid Anagram | [submission-1.java](Data%20Structures%20%26%20Algorithms/is-anagram/submission-1.java) | Frequency counting | Unverified | [ ] | [ ] | [ ] |
| Two Sum | [submission-6.java](Data%20Structures%20%26%20Algorithms/two-integer-sum/submission-6.java) | Sorting, two pointers, original indices | Unverified | [ ] | [ ] | [ ] |
| Group Anagrams | [submission-6.java](Data%20Structures%20%26%20Algorithms/anagram-groups/submission-6.java) | Canonical keys and grouping | Unverified | [ ] | [ ] | [ ] |
| Top K Frequent Elements | [submission-5.java](Data%20Structures%20%26%20Algorithms/top-k-elements-in-list/submission-5.java) | Frequency map and heap | Unverified | [ ] | [ ] | [ ] |
| Product of Array Except Self | [submission-0.java](Data%20Structures%20%26%20Algorithms/products-of-array-discluding-self/submission-0.java) | Prefix/suffix products | Unverified | [ ] | [ ] | [ ] |
| Encode and Decode Strings | [submission-5.java](Data%20Structures%20%26%20Algorithms/string-encode-and-decode/submission-5.java) | Length-prefixed serialization | Unverified | [ ] | [ ] | [ ] |
| Longest Consecutive Sequence | [submission-4.java](Data%20Structures%20%26%20Algorithms/longest-consecutive-sequence/submission-4.java) | Needs review | Unverified | [ ] | [ ] | [ ] |

**Acceptance status is unverified:** the repository README says NeetCode Sync can include accepted-only or all submissions, depending on settings. Filenames contain no acceptance metadata. The listed file is the highest-numbered saved submission found for each problem, not an independently verified accepted version.

For each row, check **Review** after explaining the approach and its invariants, **Reimplement** after solving again without looking at the saved file, and **Master** only after you can explain correctness, complexity, trade-offs, and edge cases from memory.

## Core concepts and approaches

### 1. Hash-based lookup and counting

Use a **set** when the question is about whether a value has appeared, whether values are unique, or whether membership is fast. Use a **map** when each key needs associated information such as a count, index, or grouped result.

```java
Set<Integer> seen = new HashSet<>();
for (int value : nums) {
    if (!seen.add(value)) { // add returns false if already present
        return true;
    }
}
```

Frequency maps are useful when order does not matter but multiplicity does:

```java
Map<Character, Integer> counts = new HashMap<>();
for (char c : text.toCharArray()) {
    counts.put(c, counts.getOrDefault(c, 0) + 1);
}
```

- **Expected complexity:** `HashSet.contains/add` and `HashMap.get/put` are typically expected O(1), so a full scan is expected O(n). Space is O(u), where `u` is the number of unique keys.
- **Compare frequency maps:** `mapA.equals(mapB)` checks that both maps have the same key-value mappings; iteration order does not matter.
- **Fixed alphabet optimization:** if input is restricted to lowercase English letters, use `int[26]` instead of a map. This is O(1) auxiliary space relative to input size.
- **Unicode note:** Java `char` is a UTF-16 code unit. For unrestricted Unicode text, code points and possibly normalization may be needed.

### 2. Canonical keys for grouping

To group values that are equivalent under a transformation, derive the same **canonical key** for every member of a group, then collect values by key. For anagrams, sorting each word's characters makes equivalent words share a key:

```java
char[] chars = word.toCharArray();
Arrays.sort(chars);
String key = new String(chars);
groups.computeIfAbsent(key, ignored -> new ArrayList<>()).add(word);
```

- Sorting costs O(L log L) per string of length `L`; total cost is O(sum(L log L)).
- A 26-count key can be faster (O(L) per word) when only lowercase English letters are allowed.
- Hash-map iteration order is unspecified; do not rely on group order unless the requirements demand it.
- Include all information needed to uniquely represent the equivalence class in the key. A delimiter or unambiguous encoding is important when composing multi-part keys.

### 3. Sorting and two pointers

Sorting can expose useful order. For a sorted array, two pointers at opposite ends can search for a pair: if the current sum is too small, advance the left pointer; if too large, move the right pointer inward. Each move eliminates impossible pairs, so the scan is O(n).

When sorting changes original positions, sort `(value, originalIndex)` pairs:

```java
int[][] pairs = new int[nums.length][2];
for (int i = 0; i < nums.length; i++) {
    pairs[i] = new int[] { nums[i], i };
}
Arrays.sort(pairs, Comparator.comparingInt(pair -> pair[0]));
```

- Sorting plus scanning is O(n log n) time; storing the pairs costs O(n) extra space.
- If the task only needs a pair in an unsorted array, a one-pass `HashMap<value, index>` complement lookup is expected O(n) time and O(n) space.
- Preserve original indices whenever the required answer refers to the unsorted input.
- Use `Integer.compare(a, b)` rather than subtraction in custom comparators to avoid comparator overflow. Widen values before summing if constraints do not guarantee an `int` sum fits.

### 4. Heaps for top-k selection

A **heap** repeatedly exposes its highest- or lowest-priority item. Java's `PriorityQueue` is a min-heap by default: its head is the least element according to its comparator.

```java
PriorityQueue<Integer> minHeap = new PriorityQueue<>();
PriorityQueue<Integer> maxHeap =
        new PriorityQueue<>(Comparator.reverseOrder());
```

For frequency ranking, count values in a map and order entries by descending count:

```java
PriorityQueue<Map.Entry<Integer, Integer>> maxHeap =
        new PriorityQueue<>((a, b) ->
                Integer.compare(b.getValue(), a.getValue()));
maxHeap.addAll(frequencies.entrySet());
int mostFrequent = maxHeap.poll().getKey();
```

- Count `n` inputs in expected O(n); adding `m` distinct entries and polling `k` entries costs O(m log m + k log m). Space is O(m + k), including map/heap and result.
- If `k` is much smaller than `m`, keep a **bounded min-heap of size k**: O(n + m log k) time after counting and O(k) heap space.
- If frequencies are integers from 1 through n, **bucket by frequency** to achieve O(n) total time.
- Repeated `poll()` gives priority order; iterating over a `PriorityQueue` does not produce sorted order.
- Ensure `k` is valid for the number of candidates before polling.

### 5. Prefix and suffix accumulation

Use a prefix/suffix pattern when each output depends on everything before and/or after an index. Define clearly whether the current element is included. For products excluding the current index:

- `prefix[i]` is the product strictly before `i`.
- `suffix[i]` is the product strictly after `i`.
- `answer[i] = prefix[i] * suffix[i]`.

Initialize an empty prefix or suffix to the multiplicative identity `1`. This handles boundary elements and zeros without division.

- Two prefix/suffix arrays use O(n) time and O(n) auxiliary space.
- To reduce auxiliary space, store prefixes in the required output array and sweep backward with one rolling suffix product: O(1) extra space, excluding output.
- The standard implementation assumes a non-empty array if it initializes index 0 and index n-1.
- Check numeric constraints for multiplication overflow.

### 6. Length-prefixed serialization

When strings may contain delimiters, a delimiter-only format is ambiguous. Prefix each payload with its length, then read the exact number of characters:

```java
StringBuilder encoded = new StringBuilder();
for (String value : values) {
    encoded.append(value.length()).append('#').append(value);
}
```

Decoder outline:

```java
int separator = encoded.indexOf("#", position);
int length = Integer.parseInt(encoded.substring(position, separator));
int start = separator + 1;
result.add(encoded.substring(start, start + length));
position = start + length;
```

- Encoding and decoding are O(S) for total serialized size S; storage is O(S), plus the output collection.
- The payload may contain `#`, digits, or be empty; the length determines where it ends.
- An empty list (`""`) differs from a list containing an empty string (`"0#"`).
- This outline assumes well-formed input. Production decoders should validate missing separators, invalid/negative lengths, and truncated payloads.
- Java `String.length()` counts UTF-16 code units, not bytes or Unicode code points. Using it consistently in both directions keeps this format self-consistent.

## Java collections and methods quick reference

| Type/API | Methods and behavior to remember |
|---|---|
| [`HashMap`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/HashMap.html) | `get(key)`, `getOrDefault(key, default)`, `put(key, value)`, `containsKey(key)`, `entrySet()`, `equals(map)`, and `computeIfAbsent(key, fn)`. No guaranteed iteration order. |
| [`HashSet`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/HashSet.html) | `add(value)` returns whether the value was new; `contains(value)` checks membership; `remove(value)` deletes it. |
| [`PriorityQueue`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/PriorityQueue.html) | `offer`/`add` insert; `peek` reads the head; `poll` removes it. Default is min-first; supply a `Comparator` for other priority. Iteration is not sorted. |
| [`Arrays`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Arrays.html) | `Arrays.sort(array)`; object arrays also support `Arrays.sort(array, comparator)`. |
| [`Comparator`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Comparator.html) | `Comparator.comparingInt(...)`, `Comparator.reverseOrder()`, and `.reversed()` define order. Prefer `Integer.compare` over subtraction in comparator lambdas. |
| [`StringBuilder`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/StringBuilder.html) | `append(...)` efficiently builds strings in loops; `toString()` produces the final immutable string. |
| `String` | `toCharArray()`, `length()`, `indexOf(...)`, and `substring(begin, end)` support character processing and length-prefixed decoding. `Integer.parseInt(...)` parses a numeric prefix. |

## Complexity reminders

- Hash-table operations are **expected** O(1), not unconditional worst-case guarantees.
- Use separate variables for input length `n`, number of unique keys `m`, and selected count `k`.
- Include the required output separately when describing auxiliary space.
- Sorting is generally O(n log n); a scan after sorting is typically O(n).
- Heap insertion/removal is O(log m); reading the head is O(1).

## Problem references

These pages are references for the saved practice set, not detailed problem write-ups:

- [Contains Duplicate](https://leetcode.com/problems/contains-duplicate/) · [Valid Anagram](https://leetcode.com/problems/valid-anagram/) · [Two Sum](https://leetcode.com/problems/two-sum/)
- [Group Anagrams](https://leetcode.com/problems/group-anagrams/) · [NeetCode solution](https://neetcode.io/solutions/group-anagrams)
- [Top K Frequent Elements](https://leetcode.com/problems/top-k-frequent-elements/) · [NeetCode solution](https://neetcode.io/solutions/top-k-frequent-elements)
- [Product of Array Except Self](https://leetcode.com/problems/product-of-array-except-self/) · [NeetCode solution](https://neetcode.io/solutions/products-of-array-discluding-self)
- [Encode and Decode Strings](https://neetcode.io/solutions/encode-and-decode-strings)
