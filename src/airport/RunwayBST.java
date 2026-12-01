package airport;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class RunwayBST {

    private static class Node {
        Flight flight;
        Node left;
        Node right;

        Node(Flight flight) {
            this.flight = flight;
        }
    }

    private Node root;
    boolean trace = false;

    private int compare(LocalDateTime time,
                        String id, Flight flight) {

        int result = time.compareTo(flight.startTime);

        if (result == 0)
            return id.compareTo(flight.flightId);

        return result;
    }

    public boolean insert(Flight flight) {

        if (!flight.isActive())
            return false;

        if (hasConflict(flight))
            return false;

        root = insertNode(root, flight);
        return true;
    }

    private Node insertNode(Node node, Flight flight) {

        if (node == null)
            return new Node(flight);

        int cmp = compare(flight.startTime,
                          flight.flightId, node.flight);

        if (cmp < 0)
            node.left = insertNode(node.left, flight);
        else if (cmp > 0)
            node.right = insertNode(node.right, flight);

        return node;
    }

    public Flight search(LocalDateTime time, String id) {

        Node current = root;

        while (current != null) {

            if (trace)
                System.out.println("Visit: "
                        + current.flight.flightId);

            int cmp = compare(time, id, current.flight);

            if (cmp == 0)
                return current.flight;

            if (cmp < 0)
                current = current.left;
            else
                current = current.right;
        }

        return null;
    }

    public boolean delete(Flight flight) {

        if (search(flight.startTime,
                   flight.flightId) == null)
            return false;

        root = deleteNode(root, flight.startTime,
                          flight.flightId);

        return true;
    }

    private Node deleteNode(Node node,
                            LocalDateTime time,
                            String id) {

        if (node == null)
            return null;

        int cmp = compare(time, id, node.flight);

        if (cmp < 0) {

            node.left = deleteNode(node.left, time, id);

        } else if (cmp > 0) {

            node.right = deleteNode(node.right, time, id);

        } else {

            if (node.left == null)
                return node.right;

            if (node.right == null)
                return node.left;

            Node successor = node.right;

            while (successor.left != null)
                successor = successor.left;

            node.flight = successor.flight;

            node.right = deleteNode(
                node.right,
                successor.flight.startTime,
                successor.flight.flightId
            );
        }

        return node;
    }

    public Flight predecessor(LocalDateTime time,
                              String id) {

        Node current = root;
        Flight result = null;

        while (current != null) {

            int cmp = compare(time, id, current.flight);

            if (cmp > 0) {
                result = current.flight;
                current = current.right;
            } else {
                current = current.left;
            }
        }

        return result;
    }

    public Flight successor(LocalDateTime time,
                            String id) {

        Node current = root;
        Flight result = null;

        while (current != null) {

            int cmp = compare(time, id, current.flight);

            if (cmp < 0) {
                result = current.flight;
                current = current.left;
            } else {
                current = current.right;
            }
        }

        return result;
    }

    public boolean hasConflict(Flight flight) {

        return hasConflict(flight.startTime,
                           flight.endTime,
                           flight.flightId);
    }

    public boolean hasConflict(LocalDateTime start,
                               LocalDateTime end,
                               String id) {

        Flight previous = predecessor(start, id);
        Flight next = successor(start, id);

        if (trace) {
            System.out.println("Predecessor: " + previous);
            System.out.println("Successor: " + next);
        }

        if (search(start, id) != null)
            return true;

        if (previous != null &&
            previous.endTime.isAfter(start))
            return true;

        if (next != null &&
            next.startTime.isBefore(end))
            return true;

        return false;
    }

    public ArrayList<Flight> inorder() {

        ArrayList<Flight> result = new ArrayList<>();
        traverse(root, result);
        return result;
    }

    private void traverse(Node node,
                          ArrayList<Flight> result) {

        if (node == null)
            return;

        traverse(node.left, result);
        result.add(node.flight);
        traverse(node.right, result);
    }

    public ArrayList<Flight> rangeSearch(
            LocalDateTime start, LocalDateTime end) {

        ArrayList<Flight> result = new ArrayList<>();

        range(root, start, end, result);

        return result;
    }

    private void range(Node node,
                       LocalDateTime start,
                       LocalDateTime end,
                       ArrayList<Flight> result) {

        if (node == null)
            return;

        LocalDateTime time = node.flight.startTime;

        if (!time.isBefore(start))
            range(node.left, start, end, result);

        if (!time.isBefore(start) && time.isBefore(end))
            result.add(node.flight);

        if (time.isBefore(end))
            range(node.right, start, end, result);
    }

    public ArrayList<Flight> conflicts(
            LocalDateTime start, LocalDateTime end) {

        ArrayList<Flight> result = new ArrayList<>();

        for (Flight flight : inorder()) {

            if (flight.startTime.isBefore(end) &&
                flight.endTime.isAfter(start))
                result.add(flight);
        }

        return result;
    }

    public int size() {
        return count(root);
    }

    private int count(Node node) {

        if (node == null)
            return 0;

        return 1 + count(node.left) + count(node.right);
    }
}