package service;

import dao.CustomerDAO;
import model.Customer;

import java.util.List;
import java.util.Scanner;

public class BankingService {
    private final CustomerDAO customerDAO;
    private final Scanner scanner;

    public BankingService(Scanner scanner) {
        this.customerDAO = new CustomerDAO();
        this.scanner = scanner;
    }

    public void addCustomer() {
        System.out.print("Enter name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Enter email: ");
        String email = scanner.nextLine().trim();

        System.out.print("Enter phone: ");
        String phone = scanner.nextLine().trim();

        System.out.print("Enter opening balance: ");
        double balance = readDoubleInput();

        Customer customer = new Customer(name, email, phone, balance);
        boolean isAdded = customerDAO.addCustomer(customer);

        if (isAdded) {
            System.out.println("Customer added successfully.");
        } else {
            System.out.println("Failed to add customer.");
        }
    }

    public void viewCustomerById() {
        List<Customer> customers = customerDAO.getAllCustomers();

        if (customers.isEmpty()) {
            System.out.println("No customers found.");
            return;
        }

        showCustomerIdReference(customers);

        System.out.print("Enter customer ID from the list above: ");
        int customerId = readIntInput();

        Customer customer = customerDAO.getCustomerById(customerId);

        if (customer != null) {
            printCustomerDetails(customer);
        } else {
            System.out.println("Customer not found.");
        }
    }

    private void showCustomerIdReference(List<Customer> customers) {
        System.out.println("\n=== Existing Customers ===");
        System.out.println("Available Customer IDs: " + getCustomerIdList(customers));
        System.out.printf("%-12s %-20s %-25s%n", "Customer ID", "Name", "Email");
        System.out.println("---------------------------------------------------------------");

        for (Customer customer : customers) {
            System.out.printf("%-12d %-20s %-25s%n",
                    customer.getCustomerId(),
                    customer.getName(),
                    customer.getEmail() == null ? "-" : customer.getEmail());
        }

        System.out.println();
        System.out.flush();
    }

    private String getCustomerIdList(List<Customer> customers) {
        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < customers.size(); i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append(customers.get(i).getCustomerId());
        }

        return builder.toString();
    }

    private List<Customer> getCustomersOrNull() {
        List<Customer> customers = customerDAO.getAllCustomers();

        if (customers.isEmpty()) {
            System.out.println("No customers found.");
            return null;
        }

        return customers;
    }

    public void viewAllCustomers() {
        List<Customer> customers = customerDAO.getAllCustomers();

        if (customers.isEmpty()) {
            System.out.println("No customers found.");
            return;
        }

        System.out.println("\n--- Customer List ---");
        for (Customer customer : customers) {
            printCustomerDetails(customer);
        }
    }

    public void updateCustomer() {
        List<Customer> customers = getCustomersOrNull();
        if (customers == null) {
            return;
        }

        showCustomerIdReference(customers);

        System.out.print("Enter customer ID to update from the list above: ");
        int customerId = readIntInput();

        Customer existingCustomer = customerDAO.getCustomerById(customerId);
        if (existingCustomer == null) {
            System.out.println("Customer not found.");
            return;
        }

        System.out.print("Enter new name (current: " + existingCustomer.getName() + "): ");
        String name = scanner.nextLine().trim();

        System.out.print("Enter new email (current: " + existingCustomer.getEmail() + "): ");
        String email = scanner.nextLine().trim();

        System.out.print("Enter new phone (current: " + existingCustomer.getPhone() + "): ");
        String phone = scanner.nextLine().trim();

        if (!name.isEmpty()) {
            existingCustomer.setName(name);
        }
        if (!email.isEmpty()) {
            existingCustomer.setEmail(email);
        }
        if (!phone.isEmpty()) {
            existingCustomer.setPhone(phone);
        }

        boolean isUpdated = customerDAO.updateCustomer(existingCustomer);
        if (isUpdated) {
            System.out.println("Customer updated successfully.");
        } else {
            System.out.println("Failed to update customer.");
        }
    }

    public void deleteCustomer() {
        List<Customer> customers = getCustomersOrNull();
        if (customers == null) {
            return;
        }

        showCustomerIdReference(customers);

        System.out.print("Enter customer ID to delete from the list above: ");
        int customerId = readIntInput();

        boolean isDeleted = customerDAO.deleteCustomer(customerId);
        if (isDeleted) {
            System.out.println("Customer deleted successfully.");
        } else {
            System.out.println("Failed to delete customer or customer does not exist.");
        }
    }

    public void depositMoney() {
        List<Customer> customers = getCustomersOrNull();
        if (customers == null) {
            return;
        }

        showCustomerIdReference(customers);

        System.out.print("Enter customer ID to deposit into from the list above: ");
        int customerId = readIntInput();

        System.out.print("Enter amount to deposit: ");
        double amount = readDoubleInput();

        boolean isDeposited = customerDAO.depositMoney(customerId, amount);
        if (isDeposited) {
            System.out.println("Amount deposited successfully.");
        } else {
            System.out.println("Deposit failed. Check customer ID and amount.");
        }
    }

    public void withdrawMoney() {
        List<Customer> customers = getCustomersOrNull();
        if (customers == null) {
            return;
        }

        showCustomerIdReference(customers);

        System.out.print("Enter customer ID to withdraw from the list above: ");
        int customerId = readIntInput();

        System.out.print("Enter amount to withdraw: ");
        double amount = readDoubleInput();

        boolean isWithdrawn = customerDAO.withdrawMoney(customerId, amount);
        if (isWithdrawn) {
            System.out.println("Amount withdrawn successfully.");
        } else {
            System.out.println("Withdrawal failed. Insufficient balance, invalid amount, or customer not found.");
        }
    }

    public void checkBalance() {
        List<Customer> customers = getCustomersOrNull();
        if (customers == null) {
            return;
        }

        showCustomerIdReference(customers);

        System.out.print("Enter customer ID to check balance from the list above: ");
        int customerId = readIntInput();

        Double balance = customerDAO.getBalance(customerId);
        if (balance != null) {
            System.out.println("Current balance: " + balance);
        } else {
            System.out.println("Customer not found.");
        }
    }

    public void transferMoney() {
        List<Customer> customers = getCustomersOrNull();
        if (customers == null) {
            return;
        }

        showCustomerIdReference(customers);

        System.out.print("Enter sender customer ID from the list above: ");
        int senderId = readIntInput();

        System.out.print("Enter receiver customer ID from the list above: ");
        int receiverId = readIntInput();

        System.out.print("Enter amount to transfer: ");
        double amount = readDoubleInput();

        boolean isTransferred = customerDAO.transferMoney(senderId, receiverId, amount);
        if (isTransferred) {
            System.out.println("Transfer successful.");
        } else {
            System.out.println("Transfer failed. Check IDs, amount, and sender balance.");
        }
    }

    private void printCustomerDetails(Customer customer) {
        System.out.println("-------------------------------");
        System.out.println("Customer ID : " + customer.getCustomerId());
        System.out.println("Name        : " + customer.getName());
        System.out.println("Email       : " + customer.getEmail());
        System.out.println("Phone       : " + customer.getPhone());
        System.out.println("Balance     : " + customer.getBalance());
    }

    private int readIntInput() {
        while (true) {
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Enter a valid integer: ");
            }
        }
    }

    private double readDoubleInput() {
        while (true) {
            String input = scanner.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Enter a valid number: ");
            }
        }
    }
}
