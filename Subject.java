/**
 * A tuition subject and its price. The price belongs to the subject, so every
 * lesson of the same subject costs the same no matter when it runs.
 *
 * @author Chandrakanth Chilukuri
 */
public class Subject {
    private final String name;
    private final double price;

    /**
     * Create a subject.
     *
     * @param name  the subject name (must not be empty)
     * @param price the price per lesson in pounds (must not be negative)
     */
    public Subject(String name, double price) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Subject name must not be empty.");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Subject price must not be negative.");
        }
        this.name = name.trim();
        this.price = price;
    }

    /** @return the subject name */
    public String getName() {
        return name;
    }

    /** @return the price per lesson in pounds */
    public double getPrice() {
        return price;
    }

    /**
     * Two subjects are equal when they have the same name (case-insensitive).
     *
     * @param other the object to compare with
     * @return true if both are subjects with the same name
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Subject)) {
            return false;
        }
        return name.equalsIgnoreCase(((Subject) other).name);
    }

    @Override
    public int hashCode() {
        return name.toLowerCase().hashCode();
    }

    @Override
    public String toString() {
        return name + " (£" + String.format("%.2f", price) + ")";
    }
}
