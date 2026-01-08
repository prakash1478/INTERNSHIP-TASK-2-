import java.io.*;
import java.util.*;

public class StockTradingPlatform {

    // ---------- STOCK CLASS ----------
    static class Stock {
        String symbol;
        double price;

        Stock(String symbol, double price) {
            this.symbol = symbol;
            this.price = price;
        }
    }

    // ---------- TRANSACTION CLASS ----------
    static class Transaction {
        String type;
        String symbol;
        int quantity;
        double price;

        Transaction(String type, String symbol, int quantity, double price) {
            this.type = type;
            this.symbol = symbol;
            this.quantity = quantity;
            this.price = price;
        }

        public String toString() {
            return type + " | " + symbol +
                   " | Qty: " + quantity +
                   " | Price: ₹" + price;
        }
    }

    // ---------- USER CLASS ----------
    static class User {
        double balance;
        HashMap<String, Integer> portfolio = new HashMap<>();
        ArrayList<Transaction> history = new ArrayList<>();

        User(double balance) {
            this.balance = balance;
        }

        void buy(String symbol, int qty, double price) {
            balance -= qty * price;
            portfolio.put(symbol, portfolio.getOrDefault(symbol, 0) + qty);
            history.add(new Transaction("BUY", symbol, qty, price));
        }

        void sell(String symbol, int qty, double price) {
            balance += qty * price;
            portfolio.put(symbol, portfolio.get(symbol) - qty);
            history.add(new Transaction("SELL", symbol, qty, price));

            if (portfolio.get(symbol) == 0)
                portfolio.remove(symbol);
        }
    }

    // ---------- MAIN PROGRAM ----------
    static Scanner sc = new Scanner(System.in);
    static ArrayList<Stock> market = new ArrayList<>();
    static User user = new User(10000); // Initial balance

    public static void main(String[] args) {

        loadMarketData();
        int choice;

        do {
            System.out.println("\n===== STOCK TRADING PLATFORM =====");
            System.out.println("Balance: ₹" + user.balance);
            System.out.println("1. View Market Data");
            System.out.println("2. Buy Stock");
            System.out.println("3. Sell Stock");
            System.out.println("4. View Portfolio");
            System.out.println("5. View Transaction History");
            System.out.println("6. Save Portfolio to File");
            System.out.println("7. Exit");
            System.out.print("Enter choice: ");

            choice = sc.nextInt();

            switch (choice) {
                case 1 :viewMarket();
                case 2 :buyStock();
                case 3 :sellStock();
                case 4 :viewPortfolio();
                case 5 :viewHistory();
                case 6 :saveToFile();
                case 7 :System.out.println("Exiting... Thank you!");
                default: System.out.println("Invalid choice!");
            }

        } while (choice != 7);
    }

    // ---------- METHODS ----------
    static void loadMarketData() {
        market.add(new Stock("TCS", 3500));
        market.add(new Stock("INFY", 1450));
        market.add(new Stock("RELIANCE", 2500));
        market.add(new Stock("HDFC", 1650));
    }

    static void viewMarket() {
        System.out.println("\n--- MARKET DATA ---");
        for (Stock s : market) {
            System.out.println(s.symbol + " : ₹" + s.price);
        }
    }

    static Stock findStock(String symbol) {
        for (Stock s : market) {
            if (s.symbol.equalsIgnoreCase(symbol))
                return s;
        }
        return null;
    }

    static void buyStock() {
        System.out.print("Enter stock symbol: ");
        String symbol = sc.next();

        Stock s = findStock(symbol);
        if (s == null) {
            System.out.println("Stock not found!");
            return;
        }

        System.out.print("Enter quantity: ");
        int qty = sc.nextInt();

        double cost = qty * s.price;
        if (cost > user.balance) {
            System.out.println("Insufficient balance!");
            return;
        }

        user.buy(symbol, qty, s.price);
        System.out.println("Stock purchased successfully!");
    }

    static void sellStock() {
        System.out.print("Enter stock symbol: ");
        String symbol = sc.next();

        if (!user.portfolio.containsKey(symbol)) {
            System.out.println("You do not own this stock!");
            return;
        }

        System.out.print("Enter quantity: ");
        int qty = sc.nextInt();

        int owned = user.portfolio.get(symbol);
        if (qty > owned) {
            System.out.println("Not enough shares!");
            return;
        }

        Stock s = findStock(symbol);
        user.sell(symbol, qty, s.price);
        System.out.println("Stock sold successfully!");
    }

    static void viewPortfolio() {
        System.out.println("\n--- YOUR PORTFOLIO ---");

        if (user.portfolio.isEmpty()) {
            System.out.println("No stocks owned.");
            return;
        }

        for (var entry : user.portfolio.entrySet()) {
            System.out.println(entry.getKey() + " : " + entry.getValue() + " shares");
        }
    }

    static void viewHistory() {
        System.out.println("\n--- TRANSACTION HISTORY ---");
        if (user.history.isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }

        for (Transaction t : user.history) {
            System.out.println(t);
        }
    }

    static void saveToFile() {
        try {
            FileWriter fw = new FileWriter("portfolio.txt");
            fw.write("Balance: ₹" + user.balance + "\n");

            for (var e : user.portfolio.entrySet()) {
                fw.write(e.getKey() + " : " + e.getValue() + " shares\n");
            }

            fw.close();
            System.out.println("Portfolio saved to portfolio.txt");
        } catch (IOException e) {
            System.out.println("Error saving file!");
        }
    }
}

