import java.io.Serializable;
import java.util.Locale;

/**
 * Stores one boat and applies the maintenance spending limit.
 * Implements Serializable so boats can be saved with the fleet.
 */
public class Boat implements Serializable {
    private static final double CENTS_PER_DOLLAR = 100.0;

    private BoatType boatType;
    private String name;
    private short manufactureYear;
    private String makeModel;
    private byte lengthInFeet;
    private double purchasePrice;
    private double maintenanceExpenses;

    /**
     * Creates a boat from six comma-separated values.
     * The order is type, name, year, make/model, length, and price.
     * A newly created boat has no maintenance expenses.
     *
     * @param boatData one correctly formatted line of boat data
     */
    public Boat(String boatData) {
        String[] boatDetails;

        boatDetails = boatData.split(",");
        boatType = BoatType.valueOf(boatDetails[0].trim().toUpperCase(Locale.ROOT));
        name = boatDetails[1].trim();
        manufactureYear = Short.parseShort(boatDetails[2].trim());
        makeModel = boatDetails[3].trim();
        lengthInFeet = Byte.parseByte(boatDetails[4].trim());
        purchasePrice = Double.parseDouble(boatDetails[5].trim());
        maintenanceExpenses = 0.0;
    }

    /**
     * Gets the boat's name.
     *
     * @return the boat's name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the original purchase price.
     *
     * @return the purchase price in dollars
     */
    public double getPurchasePrice() {
        return purchasePrice;
    }

    /**
     * Gets the total authorized maintenance expenses.
     *
     * @return the cumulative maintenance expenses in dollars
     */
    public double getMaintenanceExpenses() {
        return maintenanceExpenses;
    }

    /**
     * Records an expense only when the cumulative total stays within the price.
     * Dollar amounts are rounded to cents when they are added.
     *
     * @param requestedExpense the proposed expense in dollars
     * @return true if the expense is authorized, or false otherwise
     */
    public boolean authorizeExpense(double requestedExpense) {
        double proposedExpenses;

        proposedExpenses = Math.round((maintenanceExpenses + requestedExpense)
                * CENTS_PER_DOLLAR) / CENTS_PER_DOLLAR;

        if (requestedExpense >= 0.0 && proposedExpenses <= purchasePrice) {
            maintenanceExpenses = proposedExpenses;
            return true;
        }
        return false;
    }

    /**
     * Formats the boat as one inventory row.
     *
     * @return the boat's details, purchase price, and expenses
     */
    @Override
    public String toString() {
        return String.format(Locale.US,
                "    %-7s %-20s %4d %-12s %3d' : Paid $%10.2f : Spent $%10.2f",
                boatType, name, manufactureYear, makeModel, lengthInFeet,
                purchasePrice, maintenanceExpenses);
    }
}