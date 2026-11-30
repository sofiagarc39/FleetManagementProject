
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

//=============================================================================
/**
 * Manages the Coconut Grove Sailing Club fleet.
 * Allows boats to be added, removed, printed, and maintained.
 * @author Sofia Garcia
 * @version 1.0
 * @see Boat
 */
public class FleetManagementSystem {

    //-----------------------------------------------------------------------------
    /**
     * Name of the serialized database file.
     */
    private static final String DATABASE_FILE = "FleetData.db";

    /**
     * Menu options displayed to the user.
     */
    private static final String MENU =
            "(P)rint, (A)dd, (R)emove, (E)xpense, e(X)it : ";

    /**
     * Heading displayed above the fleet inventory.
     */
    private static final String REPORT_TITLE = " Fleet report:";

    //-----------------------------------------------------------------------------
    /**
     * Start the Fleet Management System.
     * Loads the fleet from a CSV file or serialized database,
     * depending on the command-line arguments.
     * @param args Command-line arguments containing an optional CSV filename.
     */
    public static void main(String[] args) {

        Scanner keyboard = new Scanner(System.in);
        ArrayList<Boat> boats;
        String menuInput;
        char option;

        if (args.length > 0) {
            boats = loadCsv(args[0]);
        }
        else {
            boats = loadDatabase();
        }

        System.out.print(
                "Welcome to the Fleet Management System "
                        + "--------------------------------------  ");

        option = ' ';

        while (option != 'X') {
            System.out.print(MENU);
            menuInput = keyboard.nextLine().trim();

            if (menuInput.length() > 0) {
                option = Character.toUpperCase(menuInput.charAt(0));
            }
            else {
                option = ' ';
            }

            switch (option) {
                case 'P':
                    printInventory(boats);
                    break;

                case 'A':
                    addBoat(boats, keyboard);
                    break;

                case 'R':
                    removeBoat(boats, keyboard);
                    break;

                case 'E':
                    requestExpense(boats, keyboard);
                    break;

                case 'X':
                    saveDatabase(boats);
                    System.out.println(
                            "  Exiting the Fleet Management System");
                    break;

                default:
                    System.out.println(
                            "Invalid menu option, try again");
                    break;
            }
        }

        keyboard.close();
    }

    //-----------------------------------------------------------------------------
    /**
     * Print all boats and the total purchase prices and expenses.
     * @param boats The list of boats in the fleet.
     */
    private static void printInventory(ArrayList<Boat> boats) {

        int index;
        double totalPaid;
        double totalExpenses;
        Boat boat;

        totalPaid = 0.0;
        totalExpenses = 0.0;

        System.out.println(REPORT_TITLE);

        for (index = 0; index < boats.size(); index++) {
            boat = boats.get(index);

            System.out.println(boat);

            totalPaid += boat.getPurchasePrice();
            totalExpenses += boat.getExpenses();
        }

        System.out.printf(Locale.US,
                "    %-8s%-20s%4s %-12s%3s' : Paid $ %8.2f"
                        + " : Spent $ %8.2f%n",
                "Total", "", "", "", "",
                totalPaid, totalExpenses);
    }

    //-----------------------------------------------------------------------------
    /**
     * Add a boat using a CSV-formatted line entered by the user.
     * @param boats The list of boats in the fleet.
     * @param keyboard The keyboard scanner.
     */
    private static void addBoat(ArrayList<Boat> boats,
                                Scanner keyboard) {

        String boatData;
        Boat boat;

        System.out.print(
                "Please enter the new boat CSV data          : ");

        boatData = keyboard.nextLine();
        boat = parseBoat(boatData);

        boats.add(boat);
    }

    //-----------------------------------------------------------------------------
    /**
     * Remove a boat from the fleet using its name.
     * The search is not case-sensitive.
     * @param boats The list of boats in the fleet.
     * @param keyboard The keyboard scanner.
     */
    private static void removeBoat(ArrayList<Boat> boats,
                                   Scanner keyboard) {

        String boatName;
        Boat boat;

        System.out.print(
                "Which boat do you want to remove?           : ");

        boatName = keyboard.nextLine();
        boat = findBoat(boats, boatName);

        if (boat == null) {
            System.out.println("Cannot find boat " + boatName);
        }
        else {
            boats.remove(boat);
        }
    }

    //-----------------------------------------------------------------------------
    /**
     * Request permission to spend money on a boat.
     * The expense is authorized only if it does not exceed the remaining budget.
     * @param boats The list of boats in the fleet.
     * @param keyboard The keyboard scanner.
     */
    private static void requestExpense(ArrayList<Boat> boats,
                                       Scanner keyboard) {

        String boatName;
        double amount;
        Boat boat;

        System.out.print(
                "Which boat do you want to spend on?         : ");

        boatName = keyboard.nextLine();
        boat = findBoat(boats, boatName);

        if (boat == null) {
            System.out.println("Cannot find boat " + boatName);
        }
        else {
            System.out.print(
                    "How much do you want to spend?              : ");

            amount = Double.parseDouble(keyboard.nextLine());

            if (boat.addExpense(amount)) {
                System.out.printf(Locale.US,
                        "Expense authorized, $%.2f spent.%n",
                        boat.getExpenses());
            }
            else {
                System.out.printf(Locale.US,
                        "Expense not permitted, only $%.2f left to spend.%n",
                        boat.getRemainingBudget());
            }
        }
    }

    //-----------------------------------------------------------------------------
    /**
     * Search for a boat by name without regard to case.
     * @param boats The list of boats in the fleet.
     * @param boatName The name of the boat to search for.
     * @return The matching Boat object, or null if it is not found.
     */
    private static Boat findBoat(ArrayList<Boat> boats,
                                 String boatName) {

        int index;
        Boat boat;

        for (index = 0; index < boats.size(); index++) {
            boat = boats.get(index);

            if (boat.getName().equalsIgnoreCase(boatName)) {
                return boat;
            }
        }

        return null;
    }

    //-----------------------------------------------------------------------------
    /**
     * Convert a CSV-formatted line into a Boat object.
     * @param boatData The CSV-formatted boat information.
     * @return A new Boat object.
     */
    private static Boat parseBoat(String boatData) {

        String[] fields;
        Boat.BoatType type;
        String name;
        int year;
        String makeModel;
        int length;
        double purchasePrice;

        fields = boatData.split(",");

        type = Boat.BoatType.valueOf(
                fields[0].trim().toUpperCase());

        name = fields[1].trim();
        year = Integer.parseInt(fields[2].trim());
        makeModel = fields[3].trim();
        length = Integer.parseInt(fields[4].trim());
        purchasePrice = Double.parseDouble(fields[5].trim());

        return new Boat(type, name, year, makeModel,
                length, purchasePrice);
    }

    //-----------------------------------------------------------------------------
    /**
     * Load the initial fleet from a CSV text file.
     * @param fileName The name of the CSV file.
     * @return The list of boats read from the file.
     */
    private static ArrayList<Boat> loadCsv(String fileName) {

        ArrayList<Boat> boats;
        BufferedReader csvFile;
        String line;

        boats = new ArrayList<Boat>();

        try {
            csvFile = new BufferedReader(new FileReader(fileName));

            try {
                line = csvFile.readLine();

                while (line != null) {
                    boats.add(parseBoat(line));
                    line = csvFile.readLine();
                }
            }
            finally {
                csvFile.close();
            }
        }
        catch (IOException exception) {
            System.out.println("Error reading CSV file.");
        }

        return boats;
    }

    //-----------------------------------------------------------------------------
    /**
     * Load the fleet from the serialized database file.
     * @return The previously saved list of boats.
     */
    @SuppressWarnings("unchecked")
    private static ArrayList<Boat> loadDatabase() {

        ArrayList<Boat> boats;
        ObjectInputStream input;

        boats = new ArrayList<Boat>();

        try {
            input = new ObjectInputStream(
                    new FileInputStream(DATABASE_FILE));

            try {
                boats = (ArrayList<Boat>) input.readObject();
            }
            finally {
                input.close();
            }
        }
        catch (IOException exception) {
            System.out.println("Error loading database file.");
        }
        catch (ClassNotFoundException exception) {
            System.out.println("Cannot find Boat class.");
        }

        return boats;
    }

    //-----------------------------------------------------------------------------
    /**
     * Save the current fleet to the serialized database file.
     * @param boats The list of boats to save.
     */
    private static void saveDatabase(ArrayList<Boat> boats) {

        ObjectOutputStream output;

        try {
            output = new ObjectOutputStream(
                    new FileOutputStream(DATABASE_FILE));

            try {
                output.writeObject(boats);
            }
            finally {
                output.close();
            }
        }
        catch (IOException exception) {
            System.out.println("Error saving database file.");
        }
    }

    //-----------------------------------------------------------------------------
}
//=============================================================================
