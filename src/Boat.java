
import java.io.Serializable;
import java.util.Locale;

//=============================================================================
/**
 * Represents a boat owned by the Coconut Grove Sailing Club.
 * @author Sofia Garcia
 * @version 1.0
 * @see Boat.BoatType
 */
public class Boat implements Serializable {

    //-----------------------------------------------------------------------------
    /**
     * Serialization version identifier.
     */
    private static final long serialVersionUID = 1L;

    //-----------------------------------------------------------------------------
    /**
     * The possible types of boats.
     */
    public enum BoatType {
        SAILING, POWER
    }

    //-----------------------------------------------------------------------------
    /**
     * The type of boat.
     */
    private BoatType type;

    /**
     * The name of the boat.
     */
    private String name;

    /**
     * The year the boat was manufactured.
     */
    private int year;

    /**
     * The make and model of the boat.
     */
    private String makeModel;

    /**
     * The length of the boat in feet.
     */
    private int length;

    /**
     * The original purchase price of the boat.
     */
    private double purchasePrice;

    /**
     * The accumulated maintenance expenses for the boat.
     */
    private double expenses;

    //-----------------------------------------------------------------------------
    /**
     * Initial value constructor.
     * @param type The type of boat.
     * @param name The name of the boat.
     * @param year The year the boat was manufactured.
     * @param makeModel The make and model of the boat.
     * @param length The length of the boat in feet.
     * @param purchasePrice The original purchase price of the boat.
     */
    public Boat(BoatType type, String name, int year,
                String makeModel, int length, double purchasePrice) {

        this.type = type;
        this.name = name;
        this.year = year;
        this.makeModel = makeModel;
        this.length = length;
        this.purchasePrice = purchasePrice;
        expenses = 0.0;
    }

    //-----------------------------------------------------------------------------
    /**
     * Return the type of boat.
     * @return BoatType.
     */
    public BoatType getType() {
        return type;
    }

    //-----------------------------------------------------------------------------
    /**
     * Return the name of the boat.
     * @return String.
     */
    public String getName() {
        return name;
    }

    //-----------------------------------------------------------------------------
    /**
     * Return the original purchase price of the boat.
     * @return double.
     */
    public double getPurchasePrice() {
        return purchasePrice;
    }

    //-----------------------------------------------------------------------------
    /**
     * Return the accumulated maintenance expenses.
     * @return double.
     */
    public double getExpenses() {
        return expenses;
    }

    //-----------------------------------------------------------------------------
    /**
     * Calculate the remaining amount permitted for expenses.
     * @return double.
     */
    public double getRemainingBudget() {
        return purchasePrice - expenses;
    }

    //-----------------------------------------------------------------------------
    /**
     * Attempt to add a maintenance expense to the boat.
     * The expense is only added if it does not exceed the remaining budget.
     * @param amount The requested expense.
     * @return true if the expense is authorized, false otherwise.
     */
    public boolean addExpense(double amount) {
        if (amount <= getRemainingBudget()) {
            expenses += amount;
            return true;
        }

        return false;
    }

    //-----------------------------------------------------------------------------
    /**
     * Produce printable information about the boat.
     * @return String containing the boat information.
     */
    @Override
    public String toString() {
        return String.format(Locale.US,
                "    %-8s%-20s%4d %-12s%3d' : Paid $ %8.2f"
                        + " : Spent $ %8.2f",
                type, name, year, makeModel, length,
                purchasePrice, expenses);
    }

    //-----------------------------------------------------------------------------
}
//=============================================================================
