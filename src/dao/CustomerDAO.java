package dao;

import model.Customer;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    public boolean addCustomer(Customer customer) {
        String sql = "INSERT INTO customers (name, email, phone, balance) VALUES (?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setString(1, customer.getName());
            preparedStatement.setString(2, customer.getEmail());
            preparedStatement.setString(3, customer.getPhone());
            preparedStatement.setDouble(4, customer.getBalance());

            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error adding customer: " + e.getMessage());
            return false;
        }
    }

    public Customer getCustomerById(int customerId) {
        String sql = "SELECT customer_id, name, email, phone, balance FROM customers WHERE customer_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, customerId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRowToCustomer(resultSet);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching customer: " + e.getMessage());
        }

        return null;
    }

    public List<Customer> getAllCustomers() {
        String sql = "SELECT customer_id, name, email, phone, balance FROM customers";
        List<Customer> customers = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                customers.add(mapRowToCustomer(resultSet));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching customers: " + e.getMessage());
        }

        return customers;
    }

    public boolean updateCustomer(Customer customer) {
        String sql = "UPDATE customers SET name = ?, email = ?, phone = ? WHERE customer_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setString(1, customer.getName());
            preparedStatement.setString(2, customer.getEmail());
            preparedStatement.setString(3, customer.getPhone());
            preparedStatement.setInt(4, customer.getCustomerId());

            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating customer: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteCustomer(int customerId) {
        String sql = "DELETE FROM customers WHERE customer_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, customerId);
            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting customer: " + e.getMessage());
            return false;
        }
    }

    public boolean depositMoney(int customerId, double amount) {
        if (amount <= 0) {
            return false;
        }

        String updateBalanceSql = "UPDATE customers SET balance = balance + ? WHERE customer_id = ?";
        String insertTransactionSql = "INSERT INTO transactions (sender_id, receiver_id, transaction_type, amount) VALUES (?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);

            try (PreparedStatement updateStatement = connection.prepareStatement(updateBalanceSql);
                 PreparedStatement transactionStatement = connection.prepareStatement(insertTransactionSql)) {

                updateStatement.setDouble(1, amount);
                updateStatement.setInt(2, customerId);

                int updatedRows = updateStatement.executeUpdate();
                if (updatedRows == 0) {
                    connection.rollback();
                    return false;
                }

                transactionStatement.setNull(1, java.sql.Types.INTEGER);
                transactionStatement.setInt(2, customerId);
                transactionStatement.setString(3, "DEPOSIT");
                transactionStatement.setDouble(4, amount);
                transactionStatement.executeUpdate();

                connection.commit();
                return true;
            } catch (SQLException e) {
                connection.rollback();
                System.err.println("Error during deposit transaction: " + e.getMessage());
                return false;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("Error depositing money: " + e.getMessage());
            return false;
        }
    }

    public boolean withdrawMoney(int customerId, double amount) {
        if (amount <= 0) {
            return false;
        }

        String withdrawSql = "UPDATE customers SET balance = balance - ? WHERE customer_id = ? AND balance >= ?";
        String insertTransactionSql = "INSERT INTO transactions (sender_id, receiver_id, transaction_type, amount) VALUES (?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);

            try (PreparedStatement withdrawStatement = connection.prepareStatement(withdrawSql);
                 PreparedStatement transactionStatement = connection.prepareStatement(insertTransactionSql)) {

                withdrawStatement.setDouble(1, amount);
                withdrawStatement.setInt(2, customerId);
                withdrawStatement.setDouble(3, amount);

                int updatedRows = withdrawStatement.executeUpdate();
                if (updatedRows == 0) {
                    connection.rollback();
                    return false;
                }

                transactionStatement.setInt(1, customerId);
                transactionStatement.setNull(2, java.sql.Types.INTEGER);
                transactionStatement.setString(3, "WITHDRAW");
                transactionStatement.setDouble(4, amount);
                transactionStatement.executeUpdate();

                connection.commit();
                return true;
            } catch (SQLException e) {
                connection.rollback();
                System.err.println("Error during withdraw transaction: " + e.getMessage());
                return false;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("Error withdrawing money: " + e.getMessage());
            return false;
        }
    }

    public Double getBalance(int customerId) {
        String sql = "SELECT balance FROM customers WHERE customer_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, customerId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getDouble("balance");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching balance: " + e.getMessage());
        }

        return null;
    }

    public boolean transferMoney(int senderId, int receiverId, double amount) {
        if (senderId == receiverId || amount <= 0) {
            return false;
        }

        String withdrawSql = "UPDATE customers SET balance = balance - ? WHERE customer_id = ? AND balance >= ?";
        String depositSql = "UPDATE customers SET balance = balance + ? WHERE customer_id = ?";
        String transactionSql = "INSERT INTO transactions (sender_id, receiver_id, transaction_type, amount) VALUES (?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);

            try (PreparedStatement withdrawStatement = connection.prepareStatement(withdrawSql);
                 PreparedStatement depositStatement = connection.prepareStatement(depositSql);
                 PreparedStatement transactionStatement = connection.prepareStatement(transactionSql)) {

                withdrawStatement.setDouble(1, amount);
                withdrawStatement.setInt(2, senderId);
                withdrawStatement.setDouble(3, amount);
                int senderUpdated = withdrawStatement.executeUpdate();

                if (senderUpdated == 0) {
                    connection.rollback();
                    return false;
                }

                depositStatement.setDouble(1, amount);
                depositStatement.setInt(2, receiverId);
                int receiverUpdated = depositStatement.executeUpdate();

                if (receiverUpdated == 0) {
                    connection.rollback();
                    return false;
                }

                transactionStatement.setInt(1, senderId);
                transactionStatement.setInt(2, receiverId);
                transactionStatement.setString(3, "TRANSFER");
                transactionStatement.setDouble(4, amount);
                transactionStatement.executeUpdate();

                connection.commit();
                return true;
            } catch (SQLException e) {
                connection.rollback();
                System.err.println("Transfer failed, transaction rolled back: " + e.getMessage());
                return false;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("Error transferring money: " + e.getMessage());
            return false;
        }
    }

    private Customer mapRowToCustomer(ResultSet resultSet) throws SQLException {
        return new Customer(
                resultSet.getInt("customer_id"),
                resultSet.getString("name"),
                resultSet.getString("email"),
                resultSet.getString("phone"),
                resultSet.getDouble("balance")
        );
    }
}
