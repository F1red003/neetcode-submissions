# NeetCode Progress Tracker

This tracker records the Java submissions currently saved in this repository and provides a place to revisit the ideas behind them. A saved file is evidence that a solution was synced, not that it has been reviewed, reimplemented from memory, or mastered.

## Current progress

| Problem | Saved submission path | Acceptance status | Key pattern | Review | Reimplementation | Mastery |
|---|---|---|---|---|---|---|
| Contains Duplicate | [`Data Structures & Algorithms/duplicate-integer/submission-2.java`](Data%20Structures%20%26%20Algorithms/duplicate-integer/submission-2.java) | Unverified | HashSet membership / duplicate detection | [ ] | [ ] | [ ] |
| Valid Anagram | [`Data Structures & Algorithms/is-anagram/submission-1.java`](Data%20Structures%20%26%20Algorithms/is-anagram/submission-1.java) | Unverified | Character frequency maps | [ ] | [ ] | [ ] |
| Two Sum | [`Data Structures & Algorithms/two-integer-sum/submission-6.java`](Data%20Structures%20%26%20Algorithms/two-integer-sum/submission-6.java) | Unverified | Sort value-index pairs, then two pointers | [ ] | [ ] | [ ] |
| Group Anagrams | [`Data Structures & Algorithms/anagram-groups/submission-6.java`](Data%20Structures%20%26%20Algorithms/anagram-groups/submission-6.java) | Unverified | Sorted-character canonical key | [ ] | [ ] | [ ] |
| Top K Frequent Elements | [`Data Structures & Algorithms/top-k-elements-in-list/submission-5.java`](Data%20Structures%20%26%20Algorithms/top-k-elements-in-list/submission-5.java) | Unverified | Frequency map and max-heap | [ ] | [ ] | [ ] |
| Product of Array Except Self | [`Data Structures & Algorithms/products-of-array-discluding-self/submission-0.java`](Data%20Structures%20%26%20Algorithms/products-of-array-discluding-self/submission-0.java) | Unverified | Prefix and suffix products | [ ] | [ ] | [ ] |
| Encode and Decode Strings | [`Data Structures & Algorithms/string-encode-and-decode/submission-5.java`](Data%20Structures%20%26%20Algorithms/string-encode-and-decode/submission-5.java) | Unverified | Length-prefixed serialization | [ ] | [ ] | [ ] |

**Why acceptance is unverified:** the repository README says NeetCode GitHub Sync can include either accepted-only or all submissions, depending on the configured status filter. Submission filenames do not include acceptance metadata. The paths above identify the highest-numbered saved file found for each problem; that is not an independent verification of accepted versions or submission status.

### How to use the checkboxes

- **Review:** Re-read the saved implementation and explain its invariant and edge cases without relying on comments.
- **Reimplementation:** Solve it again from a blank file, preferably without looking at the saved submission.
- **Mastery:** Mark only after being able to explain correctness, complexity, trade-offs, and relevant edge cases, and reproduce the approach later.

## Problem notes

### 1. Contains Duplicate

**Saved approach:** `submission-2.java` creates a `HashSet<Integer>` and scans the array from left to right. For each value, it checks `contains`; if the value is already present, it returns `true` immediately. Otherwise it adds the value and continues. If the scan finishes, it returns `false`.

**Why it works:** after processing each prefix, the set contains exactly the values seen in that prefix. A repeated value is therefore detected at the first point where it appears for the second time. Early return avoids processing the rest of the array once a duplicate is known.

**Complexity:** expected **O(n)** time and **O(n)** extra space, where `n` is the number of array elements. Hash set operations are expected constant time under typical hash distribution; pathological collisions can make individual operations slower.

**Useful API:** `HashSet.add(value)` returns `false` when the set already contained the value. The loop can therefore combine lookup and insertion:

```java
if (!seen.add(value)) {
    return true;
}
```

This removes the separate `contains` lookup while preserving the same behavior.

**Edge cases and improvement notes:**
- An empty or one-element array contains no duplicate and returns `false`.
- Negative values and zero work naturally; the set tracks values, not array positions.
- The current variable name `nodups` is understandable but could be clearer as `seen`.
- The current version performs a membership check and then an insertion for new values; `add`-as-test is a compact alternative.

**Problem:** [LeetCode — Contains Duplicate](https://leetcode.com/problems/contains-duplicate/)

### 2. Valid Anagram

**Saved approach:** `submission-1.java` converts both strings to character arrays, rejects unequal lengths, and builds one `HashMap<Character, Integer>` per string. `getOrDefault` increments each character's count. Finally, `Map.equals` checks whether both frequency maps contain the same keys with the same counts.

**Why it works:** two strings are anagrams exactly when each character occurs the same number of times in both. The length check is a fast necessary-condition check, and map equality compares the complete frequency distributions.

**Complexity:** expected **O(n)** time and **O(k)** extra space, where `n` is the string length and `k` is the number of distinct characters. Character hashing and map operations are expected constant time per character.

**Useful APIs:** `Map.getOrDefault(key, defaultValue)` supports concise frequency updates; `Map.equals` compares mappings rather than iteration order.

**Alternative:** when the input is guaranteed to contain only lowercase English letters, an `int[26]` can count frequencies in one array: increment for the first string and decrement for the second. This uses **O(1)** extra space relative to input length and avoids boxed `Character`/`Integer` map entries.

**Edge cases and improvement notes:**
- Unequal lengths immediately imply `false`; two empty strings are anagrams.
- A frequency-based algorithm handles repeated letters, unlike a set comparison.
- This implementation processes Java `char` values (UTF-16 code units). That is appropriate for common lowercase-English problem constraints. For general Unicode text, code points may be needed because one visible character can be represented by multiple UTF-16 code units; normalization may also matter if canonically equivalent spellings should compare equal.

**Problem:** [LeetCode — Valid Anagram](https://leetcode.com/problems/valid-anagram/)

### 3. Two Sum

**Saved approach:** `submission-6.java` creates a two-column array containing each number and its original index. It sorts these rows by value with `Arrays.sort` and `Comparator.comparingInt`, then uses left and right pointers to search for a pair. When it finds a target sum, it returns the original indices in ascending order.

**Why it works:** after sorting, moving the left pointer right increases the sum, while moving the right pointer left decreases it. Each pointer movement eliminates values that cannot form the target with the current opposite endpoint. Storing original indices preserves the answer after sorting.

**Complexity:** **O(n log n)** time for sorting plus **O(n)** for the scan; **O(n)** extra space for the value-index rows. The two-pointer scan itself is **O(n)**.

**Alternative:** a one-pass `HashMap<Integer, Integer>` approach stores each value's index and checks whether `target - value` has already been seen. It is expected **O(n)** time and **O(n)** extra space. The sorting approach is useful when practicing two pointers, while the hash map is usually the simpler linear-time solution for the original unsorted-input problem.

**Edge cases and improvement notes:**
- Duplicate values must retain separate original indices; the index column handles this.
- The current return normalizes the two indices with `Math.min` and `Math.max`.
- Adding two `int` values can overflow in Java, but the problem's numeric constraints are assumed to keep the sum in range. For unconstrained input, widen before adding, for example `(long) a + b`.
- If no pair exists, the code returns an empty array; the problem normally guarantees one valid answer.

**Problem:** [LeetCode — Two Sum](https://leetcode.com/problems/two-sum/)

### 4. Group Anagrams

**Saved approach:** `submission-6.java` turns each word into a `char[]`, sorts the characters, and uses the resulting string as a canonical key in a `HashMap<String, List<String>>`. Words with the same sorted key are appended to the same group.

**Why it works:** anagrams contain the same characters with the same multiplicities, so sorting their characters produces the same key. Non-anagrams produce different sorted sequences.

**Complexity:** let `L_i` be the length of the `i`th string and `S` the total number of input characters. Sorting each word costs **O(sum(L_i log L_i))** time; map/grouping work is expected linear in total input size. Space is **O(S)** for stored output and keys, excluding small per-group/map overhead.

**Alternative:** for lowercase-English-only inputs, a 26-element frequency vector can be encoded as the key. Building such a key is **O(L_i)** per word and avoids sorting each word, at the cost of constructing a stable representation of the count array.

**Edge cases and improvement notes:**
- The saved special case for `strs.length <= 1` returns `[[]]` for an empty input array and a single one-word group for a one-element input. The empty case is unusual: a conventional grouping contract returns `[]`. The stated problem constraints require at least one string, so this special-case discrepancy is outside those constraints.
- For more than one input string, groups are returned from `map.values()`, whose order is not guaranteed. The problem generally permits any group order.
- `containsKey` followed by `get` performs an extra lookup. `computeIfAbsent(sortedKey, key -> new ArrayList<>()).add(word)` is a common concise alternative.

**Problem:** [LeetCode — Group Anagrams](https://leetcode.com/problems/group-anagrams/)

### 5. Top K Frequent Elements

**Saved approach:** `submission-5.java` counts each number with a `HashMap<Integer, Integer>`, then inserts all distinct map entries into a `PriorityQueue`. The comparator reverses the value/frequency order so the highest-frequency entry is polled first. It polls `k` entries and copies their keys into the result array.

**Why it works:** the map reduces the input to one entry per distinct number. A max-heap exposes the currently highest frequency at its head, so repeating `poll` returns the top `k` values.

**Complexity:** for `n` input elements and `m` distinct values, frequency counting is expected **O(n)**. Adding all entries individually costs **O(m log m)**, and polling `k` entries costs **O(k log m)**, so total time is **O(n + m log m)**. Space is **O(m + k)** for the map/heap and result.

**Alternatives:**
- A bounded min-heap of size `k` keeps only the best candidates: **O(n + m log k)** time and **O(m + k)** space when retaining the frequency map. It is useful when `k` is much smaller than `m`.
- Bucket sorting by frequency can achieve **O(n)** time because a value's frequency is between 1 and `n`; it uses buckets indexed by frequency and stops after collecting `k` values.

**Java heap details:** `PriorityQueue` is a min-heap by default: its head is the least element under the comparator. The reversed frequency comparator makes the highest frequency the head. Iterating over a `PriorityQueue` does **not** produce sorted order; use repeated `poll` when ordered extraction is required.

**Edge cases and improvement notes:**
- The problem constraints are assumed to guarantee `1 <= k <= m`; otherwise `poll()` can return `null` and accessing its key would fail.
- Equal-frequency values may appear in any relative order unless a tie-breaker is explicitly required.
- Building a heap from a collection via an appropriate constructor can heapify in linear time; the current `addAll` approach has a typical **O(m log m)** bound.

**Problem:** [LeetCode — Top K Frequent Elements](https://leetcode.com/problems/top-k-frequent-elements/)

### 6. Product of Array Except Self

**Saved approach:** `submission-0.java` builds a left-products array and a right-products array. The left product at index `i` is the product of values strictly before `i`; the right product at `i` is the product strictly after `i`. Both boundary products start at the multiplicative identity `1`. A final pass multiplies the two arrays into the result.

**Why it works:** the product of all values except `nums[i]` is exactly the product before `i` times the product after `i`. Starting the boundary values at `1` correctly represents an empty prefix or suffix, without a division operation.

**Complexity:** **O(n)** time and **O(n)** auxiliary space for the left and right arrays, plus the output array.

**Space improvement:** use the output array to store prefix products, then scan from right to left with one rolling suffix product and multiply it into each output position. This takes **O(1)** extra space excluding the required output array.

**Edge cases and improvement notes:**
- Zero values require no special case because the method does not divide. With one zero, only the zero's output position can be nonzero; with multiple zeros, all products are zero.
- The saved code initializes `leftproduct[0]` and `rightproduct[nums.length - 1]`, so it assumes a nonempty array. This matches the problem constraints.
- Products must fit the problem's result type under the stated constraints; unconstrained multiplication can overflow an `int`.

**Problem:** [LeetCode — Product of Array Except Self](https://leetcode.com/problems/product-of-array-except-self/)

### 7. Encode and Decode Strings

**Saved approach:** `submission-5.java` serializes every string as `length#payload`, concatenating records without an extra separator. The decoder finds the next `#`, parses the prefix as a length, extracts exactly that many characters, and advances to the next record.

**Why it works:** the delimiter separates the numeric length from the payload, and the length tells the decoder exactly where the payload ends. The payload itself can safely contain `#` or digits because the decoder does not search for a delimiter inside the payload.

**Complexity:** for total input/output size `S`, encoding and decoding take **O(S)** time and require **O(S)** serialized/output storage, excluding the returned list's per-element overhead. Each input character is appended, scanned, or copied only a constant number of times.

**Useful APIs:** `StringBuilder.append` builds the serialized text; `String.indexOf('#', fromIndex)` locates the next prefix delimiter; `substring` extracts the prefix or payload; `Integer.parseInt` converts the length.

**Edge cases and improvement notes:**
- An empty list encodes as `""` and decodes to an empty list. A list containing one empty string encodes as `"0#"` and decodes to a one-element list containing `""`; these cases remain distinct.
- Empty strings and payloads containing `#` are supported by the length-prefix format.
- The decoder assumes well-formed input. A missing delimiter, invalid numeric prefix, negative length, or truncated payload is not explicitly validated and can cause parsing or substring exceptions. That is acceptable only if the input contract guarantees data came from the matching encoder.
- Java `String.length()` counts UTF-16 code units, not Unicode code points or encoded bytes. Since both encoder and decoder use the same unit, they remain consistent for Java strings.

**Problem:** [NeetCode — Encode and Decode Strings](https://neetcode.io/solutions/encode-and-decode-strings)

## Java API quick reference

| API | Relevant behavior | Used for |
|---|---|---|
| [`HashMap`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/HashMap.html) | Key-value mappings; `getOrDefault`, `put`, `containsKey`, `entrySet`, and `equals` are common operations. Iteration order is not guaranteed. | Character frequencies, grouping keys, number frequencies |
| [`HashSet`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/HashSet.html) | Unique elements; `add` reports whether an element was newly inserted, and `contains` checks membership. | Duplicate detection |
| [`PriorityQueue`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/PriorityQueue.html) | Head is the least element under the comparator; default ordering is min-first. `offer`/`add` and `poll` are heap operations; iteration is not sorted. | Top-k frequency ranking |
| [`Arrays`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Arrays.html) | Static helpers including array sorting. Object arrays can be sorted using a comparator. | Sorting characters and value-index rows |
| [`Comparator`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Comparator.html) | Defines ordering; `comparingInt` avoids boxing an integer sort key, and `reversed` reverses an order. | Sorting rows and ordering heap entries |
| [`StringBuilder`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/StringBuilder.html) | Mutable character sequence with efficient repeated appends. | String serialization |

### Complexity conventions

- **Expected O(1)** hash operations are average-case assumptions, not unconditional worst-case guarantees.
- **O(n)** means work scales linearly with the input element or character count; identify the relevant count when it differs (for example, `m` distinct values).
- State output space separately when an algorithm must return a collection or array. “O(1) extra space” for Product of Array Except Self excludes the required output array.
- For heaps, inserting `m` individual elements is typically **O(m log m)**; polling `k` elements is **O(k log m)**. A bounded heap can reduce ranking work when `k` is small.

## Further references

### NeetCode

- [Group Anagrams](https://neetcode.io/solutions/group-anagrams)
- [Product of Array Except Self](https://neetcode.io/solutions/products-of-array-discluding-self)
- [Encode and Decode Strings](https://neetcode.io/solutions/encode-and-decode-strings)
- [Top K Frequent Elements](https://neetcode.io/solutions/top-k-frequent-elements)

### LeetCode statements

- [Contains Duplicate](https://leetcode.com/problems/contains-duplicate/)
- [Valid Anagram](https://leetcode.com/problems/valid-anagram/)
- [Two Sum](https://leetcode.com/problems/two-sum/)
- [Group Anagrams](https://leetcode.com/problems/group-anagrams/)
- [Top K Frequent Elements](https://leetcode.com/problems/top-k-frequent-elements/)
- [Product of Array Except Self](https://leetcode.com/problems/product-of-array-except-self/)
