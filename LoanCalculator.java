import java.util.Scanner;

public class LoanCalculator {
    // Main method to get user input
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("=== Loan Calculator ===");
        System.out.println();
        
        System.out.print("Enter loan amount: $");
        double loanAmount = scanner.nextDouble();
        
        System.out.print("Enter annual interest rate (as decimal, e.g., 0.05 for 5%): ");
        double annualRate = scanner.nextDouble();
        
        System.out.print("Enter loan term in years: ");
        int years = scanner.nextInt();
        
        System.out.print("Enter extra payment amount: $");
        double extraPayment = scanner.nextDouble();
        
        System.out.println();
        
        calculateLoan(annualRate, years, loanAmount, extraPayment);
        
        scanner.close();
    }
    
    // Main calculator wrapper
    public static void calculateLoan(double annualRate, int years, double loanAmount, double extraPayment) {
        double monthlyRate = annualRate / 12.0;
        int totalMonths = years * 12;
        
        // Calculate monthly payment using the loan payment formula
        double monthlyPayment = (loanAmount * monthlyRate) / (1 - Math.pow(1 + monthlyRate, -totalMonths));
        
        // Print out loan amount, interest rate, and monthly payment information
        System.out.println("=== Loan Information ===");
        System.out.println("Loan Amount: $" + loanAmount);
        System.out.println("Annual Interest Rate: " + (annualRate * 100) + "%");
        System.out.println("Loan Term: " + years + " years");
        System.out.println("Monthly Payment: $" + String.format("%.2f", monthlyPayment));
        System.out.println();
        
        // Scenario 1: NO EXTRA PAYMENT
        double[] noExtraResult = computeTotalInterest(loanAmount, monthlyRate, monthlyPayment, extraPayment, false, false);
        double originalInterest = noExtraResult[0];
        System.out.println("--- No Extra Payment ---");
        System.out.println("Total Interest: $" + String.format("%.2f", noExtraResult[0]));
        System.out.println("Total Months: " + (int) noExtraResult[1]);
        System.out.println();
        
        // Scenario 2: EXTRA PAYMENT FIRST MONTH ONLY
        double[] firstMonthResult = extraPayFirstMonth(loanAmount, monthlyRate, monthlyPayment, extraPayment);
        System.out.println("--- Extra Payment First Month Only ---");
        System.out.println("Total Interest: $" + String.format("%.2f", firstMonthResult[0]));
        System.out.println("Interest Saved: $" + String.format("%.2f", (originalInterest - firstMonthResult[0])));
        System.out.println("Total Months: " + (int) firstMonthResult[1]);
        System.out.println();
        
        // Scenario 3: EXTRA PAYMENT EVERY MONTH
        double[] everyMonthResult = extraPayEveryMonth(loanAmount, monthlyRate, monthlyPayment, extraPayment);
        System.out.println("--- Extra Payment Every Month ---");
        System.out.println("Total Interest: $" + String.format("%.2f", everyMonthResult[0]));
        System.out.println("Interest Saved: $" + String.format("%.2f", (originalInterest - everyMonthResult[0])));
        System.out.println("Total Months: " + (int) everyMonthResult[1]);
        System.out.println();
    }
    
    public static double[] extraPayFirstMonth(double loanAmount, double monthlyRate, double monthlyPayment, double extraPay) {
        // Call computeTotalInterest with extra payment on first month only
        return computeTotalInterest(loanAmount, monthlyRate, monthlyPayment, extraPay, true, true);
    }
    
    public static double[] extraPayEveryMonth(double loanAmount, double monthlyRate, double monthlyPayment, double extraPay) {
        // Call computeTotalInterest with extra payment every month
        return computeTotalInterest(loanAmount, monthlyRate, monthlyPayment, extraPay, false, true);
    }
    
    public static double[] computeTotalInterest(double loanAmount, double monthlyRate, double normalPayment, double extraPayment, boolean extraFirstMonthOnly, boolean allowExtra) {
        double balance = loanAmount;
        double totalInterest = 0;
        int month = 0;
        
        // Begin code as long as you have a balance to pay
        while (balance > 0) {
            month++;
            
            // Calculate interest for this month and add to total
            double interest = balance * monthlyRate;
            totalInterest += interest;
            double payment = normalPayment;
            
            // Utilized by methods called for extra payments
            if (allowExtra) {
                if (extraFirstMonthOnly && month == 1) {
                    payment += extraPayment;
                } 
                else if (!extraFirstMonthOnly) {
                    payment += extraPayment;
                }
            }
            
            // Corrects payment amount if at the final payment and not an exact match
            if (payment > balance + interest) {
                payment = balance + interest;
            }
            
            // Update balance after payment and interest
            balance = balance + interest - payment;
        }
        
        // Return total interest and month in an array
        return new double[] {totalInterest, month};
    }
}