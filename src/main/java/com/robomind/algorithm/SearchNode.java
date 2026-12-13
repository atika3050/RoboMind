package com.robomind.algorithm;

import com.robomind.model.Position;

/**
 * SearchNode = a cell waiting in the priority queue, with its "priority".
 * A SMALLER priority number means it is taken out of the queue EARLIER.
 *
 * OOP: INTERFACE - Comparable tells Java how to sort two SearchNode objects.
 * The class has no "public", so only classes in the algorithm package can
 * use it (ACCESS CONTROL / encapsulation).
 */
class SearchNode implements Comparable<SearchNode> {

    private final Position position;
    private final int priority;

    SearchNode(Position position, int priority) {
        this.position = position;
        this.priority = priority;
    }

    Position getPosition() {
        return position;
    }

    @Override
    public int compareTo(SearchNode other) {
        return Integer.compare(this.priority, other.priority);
    }
}