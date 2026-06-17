package com.company.tempo;

import java.util.Arrays;

// The task:
// 1. Read and understand the Hierarchy data structure described in this file.
// 2. Implement filter() method.
// 3. Implement more test cases.
//
// The task should take 30-90 minutes.
//
// When assessing the submission, we will pay attention to:
// - correctness, efficiency, and clarity of the code;
// - the test cases.

/**
 * A {@code Hierarchy} stores an arbitrary <i>forest</i> (an ordered collection of ordered trees)
 * as an array of node IDs in the order of DFS traversal, combined with a parallel array of node depths.
 *
 * <p>Parent-child relationships are identified by the position in the array and the associated depth.
 * Each tree root has depth 0, its children have depth 1 and follow it in the array, their children have depth 2 and follow them, etc.
 *
 * <p>Example:
 * <pre>
 * nodeIds: 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11
 * depths:  0, 1, 2, 3, 1, 0, 1, 0, 1, 1, 2
 * </pre>
 *
 * <p>the forest can be visualized as follows:
 * <pre>
 * 1
 * - 2
 * - - 3
 * - - - 4
 * - 5
 * 6
 * - 7
 * 8
 * - 9
 * - 10
 * - - 11
 * </pre>
 * 1 is a parent of 2 and 5, 2 is a parent of 3, etc. Note that depth is equal to the number of hyphens for each node.
 *
 * <p>Invariants on the depths array:
 * <ul>
 *   <li>Depth of the first element is 0.</li>
 *   <li>If the depth of a node is {@code D}, the depth of the next node in the array can be:
 *     <ul>
 *       <li>{@code D + 1} if the next node is a child of this node;</li>
 *       <li>{@code D} if the next node is a sibling of this node;</li>
 *       <li>{@code d < D} - in this case the next node is not related to this node.</li>
 *     </ul>
 *   </li>
 * </ul>
 */
interface Hierarchy {
    /** The number of nodes in the hierarchy. */
    int size();

    /**
     * Returns the unique ID of the node identified by the hierarchy index. The depth for this node will be {@code depth(index)}.
     * @param index must be non-negative and less than {@link #size()}
     */
    int nodeId(int index);

    /**
     * Returns the depth of the node identified by the hierarchy index. The unique ID for this node will be {@code nodeId(index)}.
     * @param index must be non-negative and less than {@link #size()}
     */
    int depth(int index);

    default String formatString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(nodeId(i)).append(":").append(depth(i));
        }
        sb.append("]");
        return sb.toString();
    }

    default boolean isInputValid() {
        return validateDepthSequence(this);
    }

    private static boolean validateDepthSequence(Hierarchy hierarchy) {
        int size = hierarchy.size();
        if (size == 0) {
            return true;
        }
        if (hierarchy.depth(0) != 0) {
            return false;
        }
        for (int i = 0; i < size - 1; i++) {
            int depth = hierarchy.depth(i);
            int nextDepth = hierarchy.depth(i + 1);
            if (nextDepth < 0 || nextDepth > depth + 1) {
                return false;
            }
        }
        return true;
    }
}

/**
 * A node is present in the filtered hierarchy iff its node ID passes the predicate and all of its ancestors pass it as well.
 *
 * <p>Assumptions:
 * <ul>
 *   <li>{@code Hierarchy} input is not mutated concurrently during {@code filter()}.</li>
 *   <li>{@code IntPredicate} is stateless and safe to call from a single filter invocation.</li>
 *   <li>{@code ArrayBasedHierarchy} arrays are not modified externally after construction.</li>
 *   <li>{@code filter()} is thread-safe for concurrent calls on distinct or immutable hierarchies.</li>
 * </ul>
 */
class HierarchyFilter {
    public static Hierarchy filter(Hierarchy hierarchy, java.util.function.IntPredicate nodeIdPredicate) {
        if (!hierarchy.isInputValid()) {
            throw new IllegalArgumentException("Invalid hierarchy: parallel arrays must have equal length and depths must form a valid DFS forest");
        }

        int size = hierarchy.size();
        if (size == 0) {
            return new ArrayBasedHierarchy(new int[0], new int[0]);
        }

        int[] filteredIds = new int[size];
        int[] filteredDepths = new int[size];
        int count = 0;

        // includedAtDepth[d] is true if the current node at depth d on the DFS path is kept
        boolean[] includedAtDepth = new boolean[size];

        for (int i = 0; i < size; i++) {
            int nodeId = hierarchy.nodeId(i);
            int depth = hierarchy.depth(i);

            boolean passesPredicate = nodeIdPredicate.test(nodeId);
            boolean ancestorsIncluded = depth == 0 || includedAtDepth[depth - 1];
            boolean included = passesPredicate && ancestorsIncluded;

            includedAtDepth[depth] = included;

            if (included) {
                filteredIds[count] = nodeId;
                filteredDepths[count] = depth;
                count++;
            }
        }

        return new ArrayBasedHierarchy(
                Arrays.copyOf(filteredIds, count),
                Arrays.copyOf(filteredDepths, count)
        );
    }
}

class ArrayBasedHierarchy implements Hierarchy {
    private final int[] nodeIds;
    private final int[] depths;

    public ArrayBasedHierarchy(int[] nodeIds, int[] depths) {
        this.nodeIds = nodeIds;
        this.depths = depths;
    }

    @Override
    public int size() {
        return depths.length;
    }

    @Override
    public int nodeId(int index) {
        return nodeIds[index];
    }

    @Override
    public int depth(int index) {
        return depths[index];
    }

    @Override
    public boolean isInputValid() {
        if (nodeIds.length != depths.length) {
            return false;
        }
        return Hierarchy.super.isInputValid();
    }
}
