package com.company.tempo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FilterTest {
    @Test
    void testFilter() {
        Hierarchy unfiltered = new ArrayBasedHierarchy(
                new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11},
                new int[]{0, 1, 2, 3, 1, 0, 1, 0, 1, 1, 2}
        );
        Hierarchy filteredActual = HierarchyFilter.filter(unfiltered, nodeId -> nodeId % 3 != 0);
        Hierarchy filteredExpected = new ArrayBasedHierarchy(
                new int[]{1, 2, 5, 8, 10, 11},
                new int[]{0, 1, 1, 0, 1, 2}
        );
        assertEquals(filteredExpected.formatString(), filteredActual.formatString());
    }

    @Test
    void filterThrowsWhenNodeIdsAndDepthsHaveDifferentLengths() {
        Hierarchy invalid = new ArrayBasedHierarchy(
                new int[]{1, 2, 3},
                new int[]{0, 1}
        );

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> HierarchyFilter.filter(invalid, nodeId -> true)
        );
        assertEquals(
                "Invalid hierarchy: parallel arrays must have equal length and depths must form a valid DFS forest",
                ex.getMessage()
        );
    }

    @Test
    void filterThrowsWhenDepthSequenceIsInvalid() {
        Hierarchy invalid = new ArrayBasedHierarchy(
                new int[]{1, 2},
                new int[]{0, 2}
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> HierarchyFilter.filter(invalid, nodeId -> true)
        );
    }

    @Test
    void filterEmptyHierarchy() {
        Hierarchy empty = new ArrayBasedHierarchy(new int[0], new int[0]);
        Hierarchy result = HierarchyFilter.filter(empty, nodeId -> false);
        assertEquals("[]", result.formatString());
    }

    @Test
    void filterRootRemovedRemovesEntireTree() {
        Hierarchy hierarchy = new ArrayBasedHierarchy(new int[]{1, 2, 3}, new int[]{0, 1, 2});
        Hierarchy result = HierarchyFilter.filter(hierarchy, nodeId -> nodeId != 1);
        assertEquals("[]", result.formatString());
    }

    @Test
    void filterInternalNodeRemovedPrunesDescendants() {
        Hierarchy hierarchy = new ArrayBasedHierarchy(new int[]{1, 2, 3}, new int[]{0, 1, 2});
        Hierarchy result = HierarchyFilter.filter(hierarchy, nodeId -> nodeId != 2);
        assertEquals("[1:0]", result.formatString());
    }

    @Test
    void filterKeepsAllWhenPredicatePasses() {
        Hierarchy hierarchy = new ArrayBasedHierarchy(new int[]{1, 2}, new int[]{0, 1});
        Hierarchy result = HierarchyFilter.filter(hierarchy, nodeId -> true);
        assertEquals(hierarchy.formatString(), result.formatString());
    }

    @Test
    void filterRemovesAllWhenPredicateFails() {
        Hierarchy hierarchy = new ArrayBasedHierarchy(new int[]{1, 2}, new int[]{0, 1});
        Hierarchy result = HierarchyFilter.filter(hierarchy, nodeId -> false);
        assertEquals("[]", result.formatString());
    }

    @Test
    void filterAppliesIndependentlyPerTree() {
        Hierarchy hierarchy = new ArrayBasedHierarchy(new int[]{1, 2, 3, 4}, new int[]{0, 1, 0, 1});
        Hierarchy result = HierarchyFilter.filter(hierarchy, nodeId -> nodeId != 1);
        assertEquals("[3:0, 4:1]", result.formatString());
    }

    @Test
    void filterThrowsWhenFirstDepthIsNotZero() {
        Hierarchy invalid = new ArrayBasedHierarchy(new int[]{1, 2}, new int[]{1, 1});
        assertThrows(
                IllegalArgumentException.class,
                () -> HierarchyFilter.filter(invalid, nodeId -> true)
        );
    }
}
