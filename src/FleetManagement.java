import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Scanner;

/**
 * Manages the sailing club's boat inventory and maintenance expenses.
 * Loads initial comma-separated data or a previously serialized fleet.
 */
public class FleetManagement {
    private static final String DATABASE_FILE_NAME = "FleetData.db";

    private static Scanner keyboard = new Scanner(System.in);
    private static ArrayList<Boat> fleet = new ArrayList<>();

    /**
     * Loads the fleet and runs the menu until the user exits successfully.
     *
     * @param arguments an optional comma-separated data filename
     */
    public static void main(String[] arguments) {
        String menuOption;
        String boatName;
        int boatIndex;

        menuOption = "";
        System.out.println("Welcome to the Fleet Management System");
        System.out.println("--------------------------------------");

        if (!loadFleet(arguments)) {
            keyboard.close();
            return;
        }

        while (!menuOption.equals("X")) {
            System.out.print("\n(P)rint, (A)dd, (R)emove, (E)xpense, e(X)it : ");
            menuOption = keyboard.nextLine().trim().toUpperCase(Locale.ROOT);

            switch (menuOption) {
                case "P":
                    printFleet();
                    break;
                case "A":
                    System.out.print("Please enter the new boat CSV data : ");
                    fleet.add(new Boat(keyboard.nextLine()));
                    break;
                case "R":
                    System.out.print("Which boat do you want to remove? : ");
                    boatName = keyboard.nextLine().trim();
                    boatIndex = findBoat(boatName);
                    if (boatIndex >= 0) {
                        fleet.remove(boatIndex);
                    } else {
                        System.out.println("Cannot find boat " + boatName);
                    }
                    break;
                case "E":
                    requestExpense();
                    break;
                case "X":
                    if (saveFleet()) {
                        System.out.println("\nExiting the Fleet Management System");
                    } else {
                        menuOption = "";
                        System.out.println("Fleet not saved. Please fix the file problem"
                                + " and choose X again.");
                    }
                    break;
                default:
                    System.out.println("Invalid menu option, try again");
                    break;
            }
        }
        keyboard.close();
    }

    /**
     * Loads boat data from the named text file or the saved database.
     * All file input stays in this main class; only the keyboard uses Scanner.
     *
     * @param arguments an optional comma-separated data filename
     * @return true if the fleet was loaded, or false if loading failed
     */
    private static boolean loadFleet(String[] arguments) {
        BufferedReader boatReader;
        ObjectInputStream databaseReader;
        ArrayList<?> savedBoats;
        String boatData;
        int index;

        try {
            if (arguments.length > 0) {
                boatReader = new BufferedReader(new FileReader(arguments[0]));
                try (boatReader) {
                    boatData = boatReader.readLine();
                    while (boatData != null) {
                        if (!boatData.trim().isEmpty()) {
                            fleet.add(new Boat(boatData));
                        }
                        boatData = boatReader.readLine();
                    }
                }
            } else {
                databaseReader = new ObjectInputStream(
                        new FileInputStream(DATABASE_FILE_NAME));
                try (databaseReader) {
                    savedBoats = (ArrayList<?>) databaseReader.readObject();
                    for (index = 0; index < savedBoats.size(); index++) {
                        fleet.add((Boat) savedBoats.get(index));
                    }
                }
            }
            return true;
        } catch (IOException | ClassNotFoundException | ClassCastException exception) {
            System.out.println("Could not load the fleet: " + exception.getMessage());
            System.out.println("For the first run, set Program arguments to FleetData.csv.");
            return false;
        }
    }

    /**
     * Serializes the complete fleet, including its maintenance expenses.
     *
     * @return true if saving succeeded, or false if a file error occurred
     */
    private static boolean saveFleet() {
        ObjectOutputStream databaseWriter;

        try {
            databaseWriter = new ObjectOutputStream(
                    new FileOutputStream(DATABASE_FILE_NAME));
            try (databaseWriter) {
                databaseWriter.writeObject(fleet);
            }
            return true;
        } catch (IOException exception) {
            System.out.println("Could not save the fleet: " + exception.getMessage());
            return false;
        }
    }

    /**
     * Prints every boat and the fleet's total purchase price and expenses.
     */
    private static void printFleet() {
        int index;
        double totalPurchasePrice;
        double totalMaintenanceExpenses;

        totalPurchasePrice = 0.0;
        totalMaintenanceExpenses = 0.0;
        System.out.println("\nFleet report:");

        for (index = 0; index < fleet.size(); index++) {
            System.out.println(fleet.get(index));
            totalPurchasePrice += fleet.get(index).getPurchasePrice();
            totalMaintenanceExpenses += fleet.get(index).getMaintenanceExpenses();
        }
        System.out.printf(Locale.US,
                "    %-52s : Paid $%10.2f : Spent $%10.2f%n",
                "Total", totalPurchasePrice, totalMaintenanceExpenses);
    }

    /**
     * Finds the first boat whose name matches, ignoring upper and lower case.
     *
     * @param boatName the name to find
     * @return the boat's index, or -1 when no matching boat exists
     */
    private static int findBoat(String boatName) {
        int index;

        for (index = 0; index < fleet.size(); index++) {
            if (fleet.get(index).getName().equalsIgnoreCase(boatName)) {
                return index;
            }
        }
        return -1;
    }

    /**
     * Finds a boat, requests an expense, and reports the authorization result.
     */
    private static void requestExpense() {
        String boatName;
        int boatIndex;
        Boat selectedBoat;
        double requestedExpense;
        double remainingBudget;

        System.out.print("Which boat do you want to spend on? : ");
        boatName = keyboard.nextLine().trim();
        boatIndex = findBoat(boatName);

        if (boatIndex < 0) {
            System.out.println("Cannot find boat " + boatName);
            return;
        }

        selectedBoat = fleet.get(boatIndex);
        System.out.print("How much do you want to spend? : ");
        requestedExpense = Double.parseDouble(keyboard.nextLine().trim());

        if (requestedExpense < 0.0) {
            System.out.println("Expense must not be negative.");
        } else if (selectedBoat.authorizeExpense(requestedExpense)) {
            System.out.printf(Locale.US, "Expense authorized, $%.2f spent.%n",
                    selectedBoat.getMaintenanceExpenses());
        } else {
            remainingBudget = selectedBoat.getPurchasePrice()
                    - selectedBoat.getMaintenanceExpenses();
            System.out.printf(Locale.US,
                    "Expense not permitted, only $%.2f left to spend.%n", remainingBudget);
        }
    }
}
