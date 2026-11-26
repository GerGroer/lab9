package lab9.task2;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;

public class ShoeWarehouse {

    public static final List<String> SHOE_TYPES =
            List.of("Nike", "Adidas", "Puma", "Reebok");

    private final Queue<Order> orders = new ArrayDeque<>();
    private final int capacity;

    public ShoeWarehouse(int capacity) {
        this.capacity = capacity;
    }

    public synchronized void receiveOrder(Order order)
            throws InterruptedException {

        while (orders.size() >= capacity) {
            wait();
        }

        orders.add(order);

        System.out.println("Получен заказ: " + order);

        notifyAll();
    }

    public synchronized Order fulfillOrder()
            throws InterruptedException {

        while (orders.isEmpty()) {
            wait();
        }

        Order order = orders.poll();

        System.out.println(
                "Обработан заказ: " + order
                        + " | Поток: " + Thread.currentThread().getName()
        );

        notifyAll();

        return order;
    }
}