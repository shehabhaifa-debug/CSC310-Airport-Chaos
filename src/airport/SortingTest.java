package airport;

import java.util.ArrayList;

public class SortingTest {

    public static void main(String[] args) {

        try {

            AirportSystem airport = new AirportSystem();

            airport.load("airport_flights.csv");

            ArrayList<Flight> original =
                airport.registry.getAllFlights();

            System.out.println("\n=== COUNTING SORT ===");

            ArrayList<Flight> prioritySorted =
                SortingAlgorithms.countingSort(original, true);

            for (int i = 0;
                 i < Math.min(10, prioritySorted.size()); i++) {

                System.out.println(prioritySorted.get(i));
            }

            System.out.println(
                "Priority sorting: " +
                (SortingAlgorithms.isPrioritySorted(prioritySorted)
                 ? "PASS" : "FAIL"));

            System.out.println(
                "Counting sort stability: " +
                (checkStability(original, prioritySorted)
                 ? "PASS" : "FAIL"));

            System.out.println("\n=== RADIX SORT ===");

            ArrayList<Flight> idSorted =
                SortingAlgorithms.radixSort(original, true);

            for (int i = 0;
                 i < Math.min(10, idSorted.size()); i++) {

                System.out.println(idSorted.get(i));
            }

            System.out.println(
                "ID sorting: " +
                (SortingAlgorithms.isIdSorted(idSorted)
                 ? "PASS" : "FAIL"));

            System.out.println(
                "All records preserved: " +
                (original.size() == prioritySorted.size()
                 && original.size() == idSorted.size()
                 ? "PASS" : "FAIL"));

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    private static boolean checkStability(
            ArrayList<Flight> original,
            ArrayList<Flight> sorted) {

        if (original.size() != sorted.size())
            return false;

        for (int priority = 1; priority <= 3; priority++) {

            ArrayList<Flight> before = new ArrayList<>();
            ArrayList<Flight> after = new ArrayList<>();

            for (Flight f : original) {
                if (f.priority == priority)
                    before.add(f);
            }

            for (Flight f : sorted) {
                if (f.priority == priority)
                    after.add(f);
            }

            if (!before.equals(after))
                return false;
        }

        return true;
    }
}