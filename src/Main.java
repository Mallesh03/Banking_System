import service.BankingService;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            BankingService bankingService = new BankingService(scanner);
            boolean running = true;

            while (running) {
                printMenu();
                System.out.print("Enter your choice: ");

                int choice = readIntInput(scanner);

                switch (choice) {
                    case 1:
                        bankingService.addCustomer();
                        break;
                    case 2:
                        bankingService.viewCustomerById();
                        break;
                    case 3:
                        bankingService.viewAllCustomers();
                        break;
                    case 4:
                        bankingService.updateCustomer();
                        break;
                    case 5:
                        bankingService.deleteCustomer();
                        break;
                    case 6:
                        bankingService.depositMoney();
                        break;
                    case 7:
                        bankingService.withdrawMoney();
                        break;
                    case 8:
                        bankingService.checkBalance();
                        break;
                    case 9:
                        bankingService.transferMoney();
                        break;
                    case 10:
                        running = false;
                        System.out.println("Exiting JDBC Banking System. Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid choice. Please select a valid option.");
                }

                System.out.println();
            }
        }
    }

    private static void printMenu() {
        System.out.println("===== JDBC BANKING SYSTEM =====");
        System.out.println("1. Add Customer");
        System.out.println("2. View Customer");
        System.out.println("3. View All Customers");
        System.out.println("4. Update Customer");
        System.out.println("5. Delete Customer");
        System.out.println("6. Deposit Money");
        System.out.println("7. Withdraw Money");
        System.out.println("8. Check Balance");
        System.out.println("9. Transfer Money");
        System.out.println("10. Exit");
    }

    private static int readIntInput(Scanner scanner) {
        while (true) {
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Enter a valid integer: ");
            }
        }
    }
}
