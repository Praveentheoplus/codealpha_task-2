import java.util.*;

class Stock {
    private String symbol;
    private String name;
    private double price;  // Current price per share

    public Stock(String symbol, String name, double price) {
        this.symbol = symbol.toUpperCase();
        this.name = name;
        this.price = price;
    }

    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public double getPrice() { return price; }

    // Simulate price change
    public void updatePrice() {
        // Randomly change price +- up to 5%
        double changePercent = (Math.random() * 10) - 5;  // -5% to +5%
        price = price * (1 + changePercent / 100);
        price = Math.round(price * 100.0) / 100.0; // round to 2 decimals
        if (price < 0.01) price = 0.01;
    }

    @Override
    public String toString() {
        return symbol + " (" + name + "): $" + price;
    }
}

class Portfolio {
    private Map<String, Integer> sharesOwned = new HashMap<>();

    // Add shares to portfolio
    public void buyStock(String symbol, int quantity) {
        sharesOwned.put(symbol, sharesOwned.getOrDefault(symbol, 0) + quantity);
    }

    // Remove shares from portfolio
    public boolean sellStock(String symbol, int quantity) {
        int owned = sharesOwned.getOrDefault(symbol, 0);
        if (quantity > owned) {
            return false; // Not enough shares
        }
        if (quantity == owned) {
            sharesOwned.remove(symbol);
        } else {
            sharesOwned.put(symbol, owned - quantity);
        }
        return true;
    }

    public int getShares(String symbol) {
        return sharesOwned.getOrDefault(symbol, 0);
    }

    public Map<String, Integer> getAllShares() {
        return Collections.unmodifiableMap(sharesOwned);
    }
}

class User {
    private String name;
    private double balance;
    private Portfolio portfolio;

    public User(String name, double balance) {
        this.name = name;
        this.balance = balance;
        this.portfolio = new Portfolio();
    }

    public String getName() { return name; }
    public double getBalance() { return balance; }
    public Portfolio getPortfolio() { return portfolio; }

    // Buy stocks, return success or failure
    public boolean buyStock(Stock stock, int quantity) {
        double cost = stock.getPrice() * quantity;
        if (cost > balance) return false;
        balance -= cost;
        portfolio.buyStock(stock.getSymbol(), quantity);
        return true;
    }

    // Sell stocks, return success or failure
    public boolean sellStock(Stock stock, int quantity) {
        if (!portfolio.sellStock(stock.getSymbol(), quantity)) return false;
        double earnings = stock.getPrice() * quantity;
        balance += earnings;
        return true;
    }
}

public class StockTradingApp {
    private static Scanner scanner = new Scanner(System.in);
    private static Map<String, Stock> marketStocks = new HashMap<>();

    public static void main(String[] args) {
        System.out.println("Welcome to the Stock Trading Platform!");

        // Initialize market stocks
        marketStocks.put("AAPL", new Stock("AAPL", "Apple Inc.", 150.00));
        marketStocks.put("GOOG", new Stock("GOOG", "Alphabet Inc.", 2800.00));
        marketStocks.put("TSLA", new Stock("TSLA", "Tesla Inc.", 700.00));
        marketStocks.put("AMZN", new Stock("AMZN", "Amazon.com Inc.", 3300.00));

        // Create user
        System.out.print("Enter your name: ");
        String userName = scanner.nextLine();
        User user = new User(userName, 10000.00);  // Starting with $10,000

        // Main loop
        boolean running = true;
        while (running) {
            System.out.println("\nYour balance: $" + String.format("%.2f", user.getBalance()));
            System.out.println("Your portfolio:");
            printPortfolio(user);

            System.out.println("\nMarket Stocks:");
            printMarketStocks();

            System.out.println("\nChoose an action:");
            System.out.println("1. Buy stocks");
            System.out.println("2. Sell stocks");
            System.out.println("3. Refresh market prices");
            System.out.println("4. Exit");
            System.out.print("Your choice: ");

            int choice = readInt();

            switch (choice) {
                case 1 -> buyStocks(user);
                case 2 -> sellStocks(user);
                case 3 -> refreshMarketPrices();
                case 4 -> {
                    System.out.println("Thank you for using the platform, goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid choice, try again.");
            }
        }
    }

    private static void printPortfolio(User user) {
        Map<String, Integer> shares = user.getPortfolio().getAllShares();
        if (shares.isEmpty()) {
            System.out.println("  (empty)");
        } else {
            shares.forEach((symbol, qty) -> {
                Stock stock = marketStocks.get(symbol);
                if (stock != null) {
                    double value = stock.getPrice() * qty;
                    System.out.println("  " + symbol + " - " + qty + " shares, Current value: $" + String.format("%.2f", value));
                }
            });
        }
    }

    private static void printMarketStocks() {
        marketStocks.values().forEach(System.out::println);
    }

    private static void buyStocks(User user) {
        System.out.print("Enter stock symbol to buy: ");
        String symbol = scanner.nextLine().toUpperCase();
        Stock stock = marketStocks.get(symbol);
        if (stock == null) {
            System.out.println("Stock not found.");
            return;
        }

        System.out.print("Enter quantity to buy: ");
        int qty = readInt();
        if (qty <= 0) {
            System.out.println("Quantity must be positive.");
            return;
        }

        if (user.buyStock(stock, qty)) {
            System.out.println("Bought " + qty + " shares of " + symbol + " at $" + stock.getPrice() + " each.");
        } else {
            System.out.println("Insufficient balance to complete purchase.");
        }
    }

    private static void sellStocks(User user) {
        System.out.print("Enter stock symbol to sell: ");
        String symbol = scanner.nextLine().toUpperCase();
        Stock stock = marketStocks.get(symbol);
        if (stock == null) {
            System.out.println("Stock not found.");
            return;
        }

        System.out.print("Enter quantity to sell: ");
        int qty = readInt();
        if (qty <= 0) {
            System.out.println("Quantity must be positive.");
            return;
        }

        if (user.sellStock(stock, qty)) {
            System.out.println("Sold " + qty + " shares of " + symbol + " at $" + stock.getPrice() + " each.");
        } else {
            System.out.println("You do not have enough shares to sell.");
        }
    }

    private static void refreshMarketPrices() {
        marketStocks.values().forEach(Stock::updatePrice);
        System.out.println("Market prices updated.");
    }

    private static int readInt() {
        while (true) {
            try {
                String line = scanner.nextLine();
                return Integer.parseInt(line.trim());
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid integer: ");
            }
        }
    }
}
