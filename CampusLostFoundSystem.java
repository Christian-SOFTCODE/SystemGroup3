package ProjectSystem3;

import javax.swing.JOptionPane;
import java.util.ArrayList;

// ---------------------------------------------------------
// CLASS 1: Item - stores one lost or found item
// ---------------------------------------------------------
class Item {
    String id, name, category, description, location, date;
    String type;        // "Lost" or "Found"
    String status;      // Lost, Found, Claimed, Returned
    String reportedBy;

    Item(String id, String name, String category, String description,
         String location, String date, String type, String reportedBy) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description;
        this.location = location;
        this.date = date;
        this.type = type;
        this.reportedBy = reportedBy;
        this.status = type;   // starts as "Lost" or "Found"
    }

    // Returns the item information as text
    String toText() {
        String place = "Found at";
        if (type.equals("Lost")) {
            place = "Last seen at";
        }
        return id + " | " + name + " | " + category + " | Status: " + status + "\n"
             + "    Description: " + description + "\n"
             + "    " + place + ": " + location + " | Date: " + date + "\n";
    }
}

// ---------------------------------------------------------
// CLASS 2: Claim - stores one claim on a found item
// ---------------------------------------------------------
class Claim {
    String claimId, itemId, claimantName, details;
    String status;   // Pending, Approved, Rejected, Completed

    Claim(String claimId, String itemId, String claimantName, String details) {
        this.claimId = claimId;
        this.itemId = itemId;
        this.claimantName = claimantName;
        this.details = details;
        this.status = "Pending";
    }
}

// ---------------------------------------------------------
// CLASS 3: LostAndFoundSystem - main program
// ---------------------------------------------------------
public class CampusLostFoundSystem {

    // Lists that keep all records while the program is running
    static ArrayList<Item> items = new ArrayList<>();
    static ArrayList<Claim> claims = new ArrayList<>();
    static ArrayList<String> history = new ArrayList<>();

    static int itemCount = 1;    // used to make Item IDs
    static int claimCount = 1;   // used to make Claim IDs
    static String userName;

    static final int ADMIN_CODE = 200723;   // secret code for the admin area

    // ---------------- MAIN ----------------
    public static void main(String[] args) {
        addSampleData();

        JOptionPane.showMessageDialog(null,
                "=====================================\n"
              + "   CAMPUS LOST AND FOUND SYSTEM\n"
              + "=====================================\n"
              + "Welcome! Click OK to continue.", "Welcome", JOptionPane.INFORMATION_MESSAGE);

        userName = askInput("Please enter your name:");
        if (userName == null) {
            return;   // user pressed Cancel
        }

        int choice = 0;
        while (choice != 8) {
            String input = JOptionPane.showInputDialog(null, dashboardText(), "Dashboard",
                    JOptionPane.PLAIN_MESSAGE);
            if (input == null) {
                break;   // Cancel or X closes the program
            }

            try {
                choice = Integer.parseInt(input.trim());
            } catch (NumberFormatException e) {
                choice = 0;   // not a number
            }

            if (choice == 1) {
                reportItem("Lost");
            } else if (choice == 2) {
                reportItem("Found");
            } else if (choice == 3) {
                viewAllItems();
            } else if (choice == 4) {
                searchItem();
            } else if (choice == 5) {
                submitClaim();
            } else if (choice == 6) {
                confirmReceived();
            } else if (choice == 7) {
                showHistory();
            } else if (choice == 8) {
                int yes = JOptionPane.showConfirmDialog(null, "Are you sure you want to exit?",
                        "Exit", JOptionPane.YES_NO_OPTION);
                if (yes != JOptionPane.YES_OPTION) {
                    choice = 0;   // stay in the program
                }
            } else if (choice == ADMIN_CODE) {
                adminArea();   // secret option: works with any name
            } else {
                JOptionPane.showMessageDialog(null, "Invalid choice! Enter a number from 1 to 8.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        JOptionPane.showMessageDialog(null, "Thank you for using the system, " + userName + "!");
    }

    // ---------------- SAMPLE DATA ----------------
    static void addSampleData() {
        addItem("Blue Water Bottle", "Others", "Blue tumbler with cat sticker", "Library", "11/20/2026", "Lost", "Sample Student");
        addItem("Scientific Calculator", "Electronics", "Black Casio calculator", "Room 204", "11/22/2026", "Lost", "Sample Student");
        addItem("Black Umbrella", "Others", "Folding umbrella, red handle", "Canteen", "11/25/2026", "Found", "Demo Finder");
        addItem("Student ID Holder", "IDs", "Green lanyard with ID holder", "Gymnasium", "11/26/2026", "Found", "Demo Finder");
        addItem("Brown Wallet", "Wallets", "Leather wallet with keychain", "Admin Building", "11/28/2026", "Found", "Demo Finder");
    }

    // Creates an item with an automatic ID, saves it, and records history
    static Item addItem(String name, String category, String description,
                        String location, String date, String type, String reporter) {
        String id = "ITM-" + itemCount;
        itemCount++;
        Item item = new Item(id, name, category, description, location, date, type, reporter);
        items.add(item);
        addHistory("Reported " + type + " item", id, name + " reported by " + reporter);
        return item;
    }

    // ---------------- DASHBOARD ----------------
    static String dashboardText() {
        return "=====================================\n"
             + "        DASHBOARD  (User: " + userName + ")\n"
             + "=====================================\n"
             + " Total Reported Items : " + items.size() + "\n"
             + " Lost Items           : " + countStatus("Lost") + "\n"
             + " Found Items          : " + countStatus("Found") + "\n"
             + " Pending Claims       : " + countPendingClaims() + "\n"
             + " Claimed Items        : " + countStatus("Claimed") + "\n"
             + " Returned Items       : " + countStatus("Returned") + "\n"
             + "-------------------------------------\n"
             + " 1. Report Lost Item\n"
             + " 2. Report Found Item\n"
             + " 3. View All Items\n"
             + " 4. Search for an Item\n"
             + " 5. Submit a Claim\n"
             + " 6. Manage Claims\n"
             + " 7. Transaction History\n"
             + " 8. Exit System\n"
             + "=====================================\n"
             + "Enter your choice (1-8):";
    }

    static int countStatus(String status) {
        int count = 0;
        for (Item item : items) {
            if (item.status.equals(status)) {
                count++;
            }
        }
        return count;
    }

    static int countPendingClaims() {
        int count = 0;
        for (Claim claim : claims) {
            if (claim.status.equals("Pending")) {
                count++;
            }
        }
        return count;
    }

    // ---------------- 1 & 2. REPORT LOST / FOUND ITEM ----------------
    static void reportItem(String type) {
        String where = "Where was the item found?";
        if (type.equals("Lost")) {
            where = "Where was the item last seen?";
        }

        String name = askInput("Enter the item name:");
        if (name == null) return;
        String category = askInput("Enter the category:\n(Example: Electronics, Bag, Clothing, IDs)");
        if (category == null) return;
        String description = askInput("Enter a description of the item:");
        if (description == null) return;
        String location = askInput(where);
        if (location == null) return;
        String date = askInput("Enter the date (Example: 12/02/2026):");
        if (date == null) return;

        int yes = JOptionPane.showConfirmDialog(null,
                "Save this " + type + " item report?\n\n"
              + "Name: " + name + "\nCategory: " + category + "\nDescription: " + description
              + "\nLocation: " + location + "\nDate: " + date,
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (yes != JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(null, "Report cancelled.");
            return;
        }

        Item item = addItem(name, category, description, location, date, type, userName);

        JOptionPane.showMessageDialog(null,
                "===== " + type.toUpperCase() + " ITEM RECEIPT =====\n"
              + item.toText()
              + "Reported by: " + userName + "\n"
              + "Your report was saved. Keep your Item ID!",
                "Receipt", JOptionPane.INFORMATION_MESSAGE);
    }

    // ---------------- 3. VIEW ALL ITEMS ----------------
    static void viewAllItems() {
        if (items.size() == 0) {
            JOptionPane.showMessageDialog(null, "No items have been reported yet.");
            return;
        }
        String text = "======= ALL REPORTED ITEMS =======\n";
        for (Item item : items) {
            text = text + item.toText() + "\n";
        }
        JOptionPane.showMessageDialog(null, text, "All Items", JOptionPane.INFORMATION_MESSAGE);
    }

    // ---------------- 4. SEARCH FOR AN ITEM ----------------
    static void searchItem() {
        String keyword = askInput("Enter the Item ID or item name to search:\n(Example: ITM-3 or umbrella)");
        if (keyword == null) return;
        keyword = keyword.toLowerCase();

        String text = "======= SEARCH RESULTS =======\n";
        int found = 0;
        for (Item item : items) {
            if (item.id.toLowerCase().equals(keyword) || item.name.toLowerCase().contains(keyword)) {
                text = text + item.toText() + "\n";
                found++;
            }
        }

        if (found == 0) {
            JOptionPane.showMessageDialog(null, "No matching item was found.");
        } else {
            JOptionPane.showMessageDialog(null, text, "Search Results", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // ---------------- 5. SUBMIT A CLAIM ----------------
    static void submitClaim() {
        String list = "===== FOUND ITEMS YOU CAN CLAIM =====\n";
        int available = 0;
        for (Item item : items) {
            if (item.status.equals("Found")) {
                list = list + item.toText() + "\n";
                available++;
            }
        }
        if (available == 0) {
            JOptionPane.showMessageDialog(null, "There are no found items to claim right now.");
            return;
        }

        String id = askInput(list + "Enter the Item ID you want to claim:");
        if (id == null) return;

        Item item = findItem(id);
        if (item == null || !item.status.equals("Found")) {
            JOptionPane.showMessageDialog(null, "That Item ID is not available for claiming.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String claimant = askInput("Enter your name:");
        if (claimant == null) return;
        String details = askInput("Describe the item to prove it is yours:\n(Color, brand, marks, what is inside, etc.)");
        if (details == null) return;

        int yes = JOptionPane.showConfirmDialog(null,
                "Submit a claim for " + item.name + " (" + item.id + ")?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (yes != JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(null, "Claim cancelled.");
            return;
        }

        String claimId = "CLM-" + claimCount;
        claimCount++;
        claims.add(new Claim(claimId, item.id, claimant, details));
        addHistory("Submitted claim", item.id, claimId + " submitted by " + claimant);

        JOptionPane.showMessageDialog(null,
                "===== CLAIM RECEIPT =====\n"
              + "Claim ID : " + claimId + "\n"
              + "Item     : " + item.id + " - " + item.name + "\n"
              + "Claimant : " + claimant + "\n"
              + "Details  : " + details + "\n"
              + "Status   : Pending",
                "Claim Receipt", JOptionPane.INFORMATION_MESSAGE);
    }

    // ---------------- SECRET ADMIN AREA ----------------
    // How to enter: type 200723 in the dashboard (works with any name).
    static void adminArea() {
        String[] options = {"Review Pending Claims", "Back"};
        int pick = 0;

        while (pick == 0) {
            pick = JOptionPane.showOptionDialog(null,
                    "===== ADMIN AREA =====\n"
                  + "Pending claims waiting for review: " + countPendingClaims() + "\n\n"
                  + "Choose an action:",
                    "Admin Area", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                    null, options, options[0]);

            if (pick == 0) {
                reviewClaims();
            }
        }
    }

    // The admin approves or rejects each pending claim, one at a time
    static void reviewClaims() {
        boolean foundAny = false;

        for (Claim claim : claims) {
            Item item = findItem(claim.itemId);

            if (claim.status.equals("Pending") && item.status.equals("Found")) {
                foundAny = true;

                String[] options = {"Approve", "Reject", "Skip"};
                int pick = JOptionPane.showOptionDialog(null,
                        "Claim ID  : " + claim.claimId + "\n"
                      + "Item      : " + item.name + "\n"
                      + "Item description: " + item.description + "\n\n"
                      + "Claimant  : " + claim.claimantName + "\n"
                      + "Claimant's details: " + claim.details + "\n\n"
                      + "Do the details match? Choose an action.",
                        "Review Claim", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                        null, options, options[2]);

                if (pick == 0) {
                    claim.status = "Approved";
                    item.status = "Claimed";
                    addHistory("Approved claim", item.id, claim.claimId + " approved for " + claim.claimantName);
                    JOptionPane.showMessageDialog(null, "Claim approved. The item is now \"Claimed\".");
                } else if (pick == 1) {
                    claim.status = "Rejected";
                    addHistory("Rejected claim", item.id, claim.claimId + " rejected for " + claim.claimantName);
                    JOptionPane.showMessageDialog(null, "Claim rejected.");
                }
            }
        }

        if (!foundAny) {
            JOptionPane.showMessageDialog(null, "There are no pending claims to review.");
        }
    }

    // ---------------- 6. MANAGE CLAIMS (claimant confirms the item was received) ----------------
    static void confirmReceived() {
        boolean foundAny = false;

        for (Claim claim : claims) {
            if (claim.status.equals("Approved") && claim.claimantName.equalsIgnoreCase(userName)) {
                foundAny = true;
                Item item = findItem(claim.itemId);

                int yes = JOptionPane.showConfirmDialog(null,
                        "Did you receive this item?\n" + item.id + " - " + item.name,
                        "Confirm Received Item", JOptionPane.YES_NO_OPTION);

                if (yes == JOptionPane.YES_OPTION) {
                    item.status = "Returned";
                    claim.status = "Completed";
                    addHistory("Returned item", item.id, item.name + " received by " + claim.claimantName);
                    JOptionPane.showMessageDialog(null, "Thank you! The item is now marked as Returned.");
                }
            }
        }

        if (!foundAny) {
            JOptionPane.showMessageDialog(null,
                    "You have no approved claims.\n(Use the same name you used when you submitted the claim.)");
        }
    }

    // ---------------- 7. TRANSACTION HISTORY ----------------
    static void showHistory() {
        if (history.size() == 0) {
            JOptionPane.showMessageDialog(null, "No transactions yet.");
            return;
        }
        String text = "===== TRANSACTION HISTORY =====\n"
                    + "(Activity | Item ID | Details)\n\n";
        for (int i = 0; i < history.size(); i++) {
            text = text + (i + 1) + ". " + history.get(i) + "\n";
        }
        JOptionPane.showMessageDialog(null, text, "Transaction History", JOptionPane.INFORMATION_MESSAGE);
    }

    // ---------------- HELPER METHODS ----------------

    // Saves one activity in the history list
    static void addHistory(String activity, String itemId, String details) {
        history.add(activity + " | " + itemId + " | " + details);
    }

    // Finds an item using its ID (returns null if not found)
    static Item findItem(String id) {
        for (Item item : items) {
            if (item.id.equalsIgnoreCase(id.trim())) {
                return item;
            }
        }
        return null;
    }

    // Asks for input and does not accept empty answers. Returns null if Cancel is pressed.
    static String askInput(String message) {
        while (true) {
            String text = JOptionPane.showInputDialog(message);
            if (text == null) {
                return null;
            }
            text = text.trim();
            if (!text.equals("")) {
                return text;
            }
            JOptionPane.showMessageDialog(null, "Please do not leave this blank.",
                    "Empty Input", JOptionPane.WARNING_MESSAGE);
        }
    }
}