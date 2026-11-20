package model;

import java.util.ArrayList;

public class OrderDirectory {

    private ArrayList<Order> orderList;

    public OrderDirectory() {
        orderList = new ArrayList<Order>();
    }

    public ArrayList<Order> getOrderList() {
        return orderList;
    }

    public Order addOrder() {
        Order order = new Order();
        orderList.add(order);
        return order;
    }

    public void deleteOrder(Order order) {
        orderList.remove(order);
    }

    public Order searchOrderById(int orderId) {
        for (Order order : orderList) {
            if (order.getOrderId() == orderId) {
                return order;
            }
        }
        return null;
    }

    public ArrayList<Order> getOrdersForCustomer(Customer customer) {
        ArrayList<Order> customerOrders = new ArrayList<Order>();
        for (Order order : orderList) {
            if (order.getCustomer() == customer) {
                customerOrders.add(order);
            }
        }
        return customerOrders;
    }
}
