package ss17;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.Scanner;

public class ss17_gioi2 {
    public static class ConnectionDB {
        private static final String url = "jdbc:postgresql://localhost:5432/ss17_gioi1";
        private static final String username = "postgres";
        private static final String password = "kimquan1";

        public static Connection openConnection() {
            try {
                return DriverManager.getConnection(url, username, password);
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        public static void closeConnection(Connection conn, CallableStatement callSt) {
            try {
                if (callSt != null) callSt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    public static class Product {
        private int id;
        private String name;
        private double price;
        public Product(String name, double price) {
            this.name = name;
            this.price = price;
        }
    }
    public static class Customer {
        private int id;
        private String name;
        private String email;
        public Customer(String name, String email) {
            this.name = name;
            this.email = email;
        }
    }
    public static class Order {
        private int id;
        private int customerId;
        private Date orderDate;
        private double totalAmount;
        public Order(int id, int customerId, Date orderDate, double totalAmount) {
            this.id = id;
            this.customerId = customerId;
            this.orderDate = orderDate;
            this.totalAmount = totalAmount;
        }
    }
    public static class OrderManager{
        public static void addProduct(Product p) {
            try (Connection conn = ConnectionDB.openConnection();
                 CallableStatement callSt = conn.prepareCall("{call add_product(?, ?::numeric)}")) {
                callSt.setString(1, p.name);
                callSt.setBigDecimal(2, BigDecimal.valueOf(p.price));
                callSt.execute();
                System.out.println("Thành công: Đã thêm sản phẩm.");
            } catch (SQLException e) {
                System.err.println("Lỗi SQL: " + e.getMessage());
            }
        }

        public static void updateCustomer(int id, Customer c) {
            try (Connection conn = ConnectionDB.openConnection();
                 CallableStatement callSt = conn.prepareCall("{call update_customer(?, ?, ?)}")) {
                callSt.setInt(1, id);
                callSt.setString(2, c.name);
                callSt.setString(3, c.email);
                callSt.execute();
                System.out.println("Thành công: Đã cập nhật khách hàng.");
            } catch (SQLException e) {
                System.err.println("Lỗi: " + e.getMessage());
            }
        }
        public static void addOrder(int customerId, double amount) {
            Connection conn = ConnectionDB.openConnection();
            CallableStatement callSt = null;
            try {
                callSt = conn.prepareCall("{call create_order(?, ?::date, ?::numeric)}");
                callSt.setInt(1, customerId);
                callSt.setDate(2, java.sql.Date.valueOf(java.time.LocalDate.now()));
                callSt.setBigDecimal(3, java.math.BigDecimal.valueOf(amount));
                callSt.execute();
                System.out.println("Thành công: Đã thêm đơn hàng mới cho khách hàng ID " + customerId);

            } catch (SQLException e) {
                System.err.println("Lỗi nghiệp vụ: " + e.getMessage());
            } finally {
                ConnectionDB.closeConnection(conn, callSt);
            }
        }
        public static void listAllOrders() {
            Connection conn = ConnectionDB.openConnection();
            try {
                conn.setAutoCommit(false);
                CallableStatement callSt = conn.prepareCall("{call list_all_orders(?)}");
                callSt.setObject(1, "order_res", Types.OTHER);
                callSt.execute();
                CallableStatement fetchSt = conn.prepareCall("FETCH ALL IN \"order_res\"");
                ResultSet rs = fetchSt.executeQuery();

                System.out.println("\n--- DANH SÁCH ĐƠN HÀNG ---");
                while (rs.next()) {
                    System.out.printf("ID: %d | Khách hàng: %s | Ngày: %s | Tổng tiền: %.2f\n",
                            rs.getInt(1), rs.getString(2), rs.getDate(3), rs.getDouble(4));
                }
                conn.commit();
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                try { conn.close(); } catch (Exception e) {}
            }
        }
        public static void getOrdersByCustomer(int customerId) {
            Connection conn = ConnectionDB.openConnection();
            try {
                conn.setAutoCommit(false);
                CallableStatement callSt = conn.prepareCall("{call get_orders_by_customer(?, ?)}");
                callSt.setObject(1, "cust_ord_cursor", Types.OTHER);
                callSt.setInt(2, customerId);
                callSt.execute();

                CallableStatement fetchSt = conn.prepareCall("FETCH ALL IN \"cust_ord_cursor\"");
                ResultSet rs = fetchSt.executeQuery();

                System.out.println("\n--- ĐƠN HÀNG CỦA KHÁCH HÀNG ID " + customerId + " ---");
                while (rs.next()) {
                    System.out.printf("Đơn hàng ID: %d | Ngày: %s | Tổng tiền: %.2f\n",
                            rs.getInt(1), rs.getDate(3), rs.getDouble(4));
                }
                conn.commit();
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                try { conn.close(); } catch (Exception e) {}
            }
        }
    }
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        while (true) {
            try {
                System.out.println("\n1. Thêm SP | 2. Sửa KH | 3. Tạo đơn | 4. Xem đơn | 0. Thoát");
                int choice = Integer.parseInt(sc.nextLine());
                switch (choice) {
                    case 1:
                        System.out.print("Tên SP: "); String name = sc.nextLine();
                        System.out.print("Giá: "); double price = Double.parseDouble(sc.nextLine());
                        OrderManager.addProduct(new Product(name, price));
                        break;
                    case 2:
                        System.out.print("ID KH cần sửa: "); int idC = Integer.parseInt(sc.nextLine());
                        System.out.print("Tên mới: "); String nC = sc.nextLine();
                        System.out.print("Email mới: "); String eC = sc.nextLine();
                        OrderManager.updateCustomer(idC, new Customer(nC, eC));
                        break;
                    case 3:
                        System.out.print("ID KH: "); int cid = Integer.parseInt(sc.nextLine());
                        System.out.print("Tổng tiền: "); double total = Double.parseDouble(sc.nextLine());
                        OrderManager.addOrder(cid, total);
                        break;
                    case 4:
                        OrderManager.listAllOrders();
                        break;
                    case 0: return;
                }
            } catch (Exception e) {
                System.err.println("Lỗi nhập liệu: Vui lòng kiểm tra lại kiểu dữ liệu!");
            }
        }
    }
}
