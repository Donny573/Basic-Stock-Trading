/*
 * Author: Donny Wang
 * Email:  hwang2586@wisc.edu
 * Course: CS200, Fall 2025
 * Assignment: Project 2
 * Citations:
 *     - Stock data from Kaggle dataset "Stock Market Dataset"
 *       by Oleh Onyshchak (historical daily prices of Nasdaq-traded
 *       stocks and ETFs), downloaded 2025-12-4.
 *
 */

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Simulates a simple trading strategy on historical stock data.
 * <p>The program reads daily stock prices from a CSV file, then iterates
 * through each trading day and applies a naive strategy: if the previous
 * day's close is higher than its open, it buys a fixed number of shares at
 * the next day's open price; otherwise, it sells the same number of shares
 * at the next day's open price. At the end, it prints the final portfolio
 * state.
 * <p>Bugs: None known at this time.
 *
 * @author Donny Wang
 */
public class Project2 {

    /**
     * Represents the stock price data for a single trading day, including
     * OHLC (open, high, low, close) prices, adjusted close, and volume.
     * <p>Bugs: None known.
     */
    public static class Stock {
        String date = new String();
        double open = 0;
        double high = 0;
        double low = 0;
        double close = 0;
        double adjClose = 0;
        int volume = 0;

        /**
         * Constructs a Stock object containing all price and volume data
         * for a single trading day.
         * <p>Algorithm:
         * Initializes each field directly from the constructor parameters
         * so the object is an immutable record of that day's prices and
         * volume (although fields themselves are not declared final).
         *
         * @param date     the trading date, as a String (for example, "2024-01-01")
         * @param open     the opening price on this trading day
         * @param high     the highest price reached on this trading day
         * @param low      the lowest price reached on this trading day
         * @param close    the closing price on this trading day
         * @param adjClose the adjusted closing price on this trading day
         * @param volume   the number of shares traded on this trading day
         */
        public Stock(String date, double open, double high, double low,
            double close, double adjClose, int volume) {
            this.date = date;
            this.open = open;
            this.high = high;
            this.low = low;
            this.close = close;
            this.adjClose = adjClose;
            this.volume = volume;
        }

        /**
         * Returns a multiline String description of this Stock, including
         * date, OHLC prices, adjusted close, and volume.
         * <p>Algorithm:
         * Builds the result by concatenating field labels and values with
         * line breaks so that each attribute appears on its own line.
         *
         * @return a human-readable description of this Stock instance
         */
        @Override
        public String toString() {
            return "Date: " + this.date + "\n"
                + "Open: " + this.open + "\n"
                + "High: " + this.high + "\n"
                + "Low: " + this.low + "\n"
                + "Close: " + this.close + "\n"
                + "Adj Close: " + this.adjClose + "\n"
                + "Volume: " + this.volume + "\n";
        }
    }

    /**
     * Represents a trading portfolio with cash, shares, average cost
     * basis, and tracking for maximum historical value.
     * <p>The portfolio starts with an initial cash balance and zero shares.
     * It can buy and sell shares at a given price, update its cash and
     * share holdings, and compute current and maximum portfolio value
     * over time.
     * <p>Bugs: Hard-codes the owner name as "Donny" in the output and
     * uses doubles to store number of shares, which can introduce
     * rounding error.
     */
    public static class Portfolio {
        double initialCash;
        double cash;
        double shares;
        double avgCost;
        double maxValue;
        double value;

        /**
         * Constructs a Portfolio with a given initial cash balance and
         * zero shares.
         * <p>Algorithm:
         * Stores the provided initial cash in both {@code initialCash}
         * and {@code cash}, sets {@code shares}, {@code avgCost}, and
         * {@code maxValue} to zero, and initializes {@code value} to
         * the initial cash amount.
         *
         * @param initialCash starting amount of cash in the portfolio
         */
        public Portfolio(double initialCash) {
            this.initialCash = initialCash;
            this.cash = initialCash;
            this.shares = 0.0;
            this.avgCost = 0.0;
            this.maxValue = 0.0;
            this.value = initialCash;
        }

        /**
         * Attempts to buy the specified quantity of shares at the
         * given price on the given date.
         * <p>Algorithm:
         * <ol>
         *   <li>Compute the total cost as {@code price * quantity}.</li>
         *   <li>If cash is sufficient and quantity is positive, subtract
         *       the cost from cash.</li>
         *   <li>Update the number of shares and recompute the average
         *       cost basis using a weighted average of existing shares
         *       and the new purchase.</li>
         *   <li>Print a success message followed by the updated portfolio
         *       summary; otherwise print a failure message.</li>
         * </ol>
         *
         * @param price    the price per share to buy at
         * @param quantity the number of shares to buy (must be positive)
         * @param date     the trading date of the transaction
         */
        public void buy(double price, int quantity, String date) {
            double cost = price * quantity;

            if (cash >= cost && quantity > 0) {
                this.cash -= cost;

                double totalCost = this.shares * this.avgCost
                                   + quantity * price;
                this.shares += quantity;
                this.avgCost = totalCost / this.shares;
                System.out.println("Successly bought!"
                    + "\nPrice: " + price
                    + "\nDate: " + date
                    + "\n\nCurrent Portfolio: ");

                seePortfolio(price);
            } else {
                System.out.println(
                    "Buy failed; not enough cash or invalid quantity input!");
            }
        }

        /**
         * Attempts to sell the specified quantity of shares at the given
         * price on the given date.
         * <p>Algorithm:
         * <ol>
         *   <li>Check that the portfolio has at least {@code quantity}
         *       shares and that {@code quantity} is positive.</li>
         *   <li>If valid, compute revenue as {@code price * quantity},
         *       add it to cash, and reduce the share count.</li>
         *   <li>Print a success message and the updated portfolio summary.</li>
         *   <li>If the share count becomes zero, reset the average cost
         *       to zero.</li>
         *   <li>If the sell is not valid, print an error message instead.</li>
         * </ol>
         *
         * @param price    the price per share to sell at
         * @param quantity the number of shares to sell (must be positive and
         *                 not exceed the number of held shares)
         * @param date     the trading date of the transaction
         */
        public void sell(double price, int quantity, String date) {
            if (quantity <= shares && quantity > 0) {
                double revenue = price * quantity;

                this.cash += revenue;
                this.shares -= quantity;

                System.out.println("Successly Sold!"
                    + "\nPrice: " + price
                    + "\nDate: " + date
                    + "\n\nCurrent Portfolio: ");

                seePortfolio(price);
            } else {
                System.out.println(
                    "Sell failed: not enough shares or invalid quantity input!");
            }

            if (shares == 0.0) {
                avgCost = 0.0;
            }
        }

        /**
         * Computes the total current value of the portfolio given the
         * current stock price, and updates the maximum historical value
         * if this total exceeds it.
         * <p>Algorithm:
         * <ol>
         *   <li>Compute the current value as cash plus {@code shares *
         *       currentPrice}.</li>
         *   <li>If this value is greater than {@code maxValue}, update
         *       {@code maxValue}.</li>
         *   <li>Return the computed current value.</li>
         * </ol>
         *
         * @param currentPrice the current market price of the stock
         * @return the total value of cash plus holdings at currentPrice
         */
        public double getTotalValue(double currentPrice) {
            double currentValue = this.cash + this.shares * currentPrice;
            if (currentValue > this.maxValue) {
                this.maxValue = currentValue;
            }

            return currentValue;
        }

        /**
         * Prints a summary of the current portfolio state, including
         * owner name (hard-coded as "Donny"), cash, shares, average cost,
         * current total value, and maximum historical value.
         * <p>Algorithm:
         * <ol>
         *   <li>Call {@link #getTotalValue(double)} to compute the current
         *       total value at the provided price.</li>
         *   <li>Build a multiline String that includes all relevant
         *       fields.</li>
         *   <li>Print this String to standard output.</li>
         * </ol>
         *
         * @param currentPrice the current market price used to value
         *                     the share holdings
         */
        public void seePortfolio(double currentPrice) {
            String output = "Name: " + "Donny " + "\n"
                + "Cash:" + this.cash + "$\n"
                + "Holding Share: " + this.shares + "\n"
                + "avgCost: " + this.avgCost + "\n"
                + "Current Value: " + getTotalValue(currentPrice) + "\n"
                + "MaxValue: " + this.maxValue + "\n";
            System.out.println(output);
        }

    }

    /**
     * Reads stock data from a CSV file and returns a list of Stock
     * objects, one for each valid data row.
     * <p>The CSV file is expected to have a header line followed by
     * data lines in the format:
     * <pre>
     * date,open,high,low,close,adjClose,volume
     * </pre>
     * <p>Algorithm:
     * <ol>
     *   <li>Open the file with a BufferedReader.</li>
     *   <li>Skip the first line, which is assumed to be a header.</li>
     *   <li>For each remaining line, split by commas, trim each token,
     *       and parse numeric values.</li>
     *   <li>Create a Stock object for each successfully parsed row and
     *       add it to the list.</li>
     *   <li>If a row cannot be parsed due to a NumberFormatException,
     *       print a warning and skip that row.</li>
     *   <li>If an IOException occurs while reading, print the stack trace.</li>
     * </ol>
     *
     * @param filePath absolute or relative path to the CSV file containing
     *                 daily stock data
     * @return an ArrayList of Stock objects parsed from the file; may be
     *         empty if the file cannot be read or contains no valid rows
     */
    public static ArrayList<Stock> fileReader(String filePath) {
        ArrayList<Stock> diffDayStock = new ArrayList<Stock>();
        String line;

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            boolean isFirstLine = true;

            while ((line = br.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }

                String[] oneDayStock = line.split(",");

                try {
                    Stock row = new Stock(
                        oneDayStock[0].trim(),                     // date
                        Double.parseDouble(oneDayStock[1].trim()), // open
                        Double.parseDouble(oneDayStock[2].trim()), // high
                        Double.parseDouble(oneDayStock[3].trim()), // low
                        Double.parseDouble(oneDayStock[4].trim()), // close
                        Double.parseDouble(oneDayStock[5].trim()), // adjClose
                        Integer.parseInt(oneDayStock[6].trim())    // volume
                    );

                    diffDayStock.add(row);
                } catch (NumberFormatException e) {
                    System.out.println(
                        "This row is invalid and will be skipped: " + line);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return diffDayStock;
    }

    /**
     * Entry point of the program. Loads historical stock prices from a CSV
     * file, applies a naive trading strategy, and prints the final
     * portfolio summary.
     * <p>Algorithm:
     * <ol>
     *   <li>Build the path to a CSV file for a hard-coded company
     *       symbol ("AAPL").</li>
     *   <li>Call {@link #fileReader(String)} to load all Stock rows into
     *       a list.</li>
     *   <li>Create a Portfolio with an initial cash balance of 10000.</li>
     *   <li>For each trading day after the first, compare the previous
     *       day's close and open:
     *       <ul>
     *         <li>If previous close &gt; previous open, buy 10 shares at
     *             the current day's open.</li>
     *         <li>Otherwise, sell 10 shares at the current day's open.</li>
     *       </ul>
     *   </li>
     *   <li>After processing all days, print the final portfolio state
     *       using the last day's closing price.</li>
     * </ol>
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        String companyName = "AAPL";

        String absPath = System.getProperty("user.dir")
                          + "/" + companyName + ".csv";

        ArrayList<Stock> AAPL = fileReader(absPath);

        Portfolio donny = new Portfolio(10000);

        for (int i = 1; i < AAPL.size(); ++i) {
            Stock lastDayAAPL = AAPL.get(i - 1);
            Stock dayAAPL = AAPL.get(i);

            if (lastDayAAPL.close - lastDayAAPL.open > 0) {
                donny.buy(dayAAPL.open, 10, dayAAPL.date);
            } else {
                donny.sell(dayAAPL.open, 10, dayAAPL.date);
            }
        }

        Stock dayAAPL = AAPL.get(AAPL.size() - 1);

        System.out.println("=======FINAL PORTFOLIO=======");
        donny.seePortfolio(dayAAPL.close);
    }
}