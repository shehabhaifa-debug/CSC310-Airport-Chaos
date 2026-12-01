package airport;

import java.util.ArrayList;
//The FlightHashTable class is responsible for storing, managing and efficiently retrieving 
//flights using their unique flight IDs.

public class FlightHashTable {

    private Flight[] table;//Array containing Flight references
    private boolean[] tombstone;//Identifies previously occupied, deleted positions

    private int size;//Number of currently stored records
    private int used;//Number of occupied positions plus tombstones
    private long probes;//Number of positions examined
    private long collisions;//Number of occupied positions encountered during placement

    private static final long P = 1000000007L;//Large prime number for hashing
    private static final long A = 314159L;//Universal hash multiplier
    private static final long B = 271828L;//Universal hash offset

    boolean trace = false;

    public FlightHashTable() {
        this(16);//This calls the second constructor with an initial capacity of 16.
                 //It is called constructor chaining.
    }

    public FlightHashTable(int capacity) {
        table = new Flight[Math.max(4, capacity)];
        tombstone = new boolean[table.length];
    }

    public static long encode(String id) {
        long key = 0;

        for (int i = 0; i < id.length(); i++) {
            key = (key * 31 + id.charAt(i)) % P;
            //Our flight IDs are alphanumeric strings.
            //However, the universal hashing formula operates on numerical keys.
            //Therefore, we first convert the String into a deterministic numerical representation.
        }

        return key;
    }

    private int hash(String id) {
        long key = encode(id);
        return (int) (((A * key + B) % P)
                % table.length);
    }

    public boolean insert(Flight flight) {

        if (find(flight.flightId) != null)
            return false;

        if ((used + 1.0) / table.length > 0.7)
            resize();//This checks whether adding another used position could exceed 70% of the table's capacity.

        return place(flight);
    }

    private boolean place(Flight flight) {

        int index = hash(flight.flightId);

        for (int i = 0; i < table.length; i++) {

            int pos = (index + i) % table.length;//Calculate the current probe position
            probes++;

            if (trace)
                System.out.println("Insert probe: " + pos);

            if (table[pos] == null) {

                if (!tombstone[pos])
                    used++;

                table[pos] = flight;
                tombstone[pos] = false;
                size++;

                return true;
            }

            collisions++;
        }

        return false;
    }

    public Flight find(String id) {

        int index = hash(id);

        for (int i = 0; i < table.length; i++) {

            int pos = (index + i) % table.length;
            probes++;

            if (trace)
                System.out.println("Search probe: " + pos);

            if (table[pos] == null && !tombstone[pos])
                return null;

            if (table[pos] != null &&
                table[pos].flightId.equals(id))
                return table[pos];
        }

        return null;
    }

    public boolean delete(String id) {

        int index = hash(id);

        for (int i = 0; i < table.length; i++) {

            int pos = (index + i) % table.length;
            probes++;

            if (table[pos] == null && !tombstone[pos])
                return false;

            if (table[pos] != null &&
                table[pos].flightId.equals(id)) {

                table[pos] = null;
                tombstone[pos] = true;
                size--;

                return true;
            }
        }

        return false;
    }

    private void resize() {

        Flight[] oldTable = table;

        table = new Flight[oldTable.length * 2];
        tombstone = new boolean[table.length];

        size = 0;
        used = 0;

        for (Flight flight : oldTable) {
            if (flight != null)
                place(flight);
        }
    }

    public ArrayList<Flight> getAllFlights() {

        ArrayList<Flight> flights = new ArrayList<>();

        for (Flight flight : table) {
            if (flight != null)
                flights.add(flight);
        }

        return flights;
    }

    public int size() {
        return size;
    }

    public int capacity() {
        return table.length;
    }

    public double loadFactor() {
        return (double) size / table.length;
    }

    public long getProbes() {
        return probes;
    }

    public long getCollisions() {
        return collisions;
    }

    public void resetCounters() {
        probes = 0;
        collisions = 0;
    }

    public void printStats() {

        System.out.println("Flights: " + size);
        System.out.println("Capacity: " + capacity());
        System.out.printf("Load factor: %.3f%n",
                          loadFactor());
        System.out.println("Probes: " + probes);
        System.out.println("Collisions: " + collisions);
    }
}