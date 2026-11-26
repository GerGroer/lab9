package lab9.task3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class ShoeWarehouse {

    public static final List<String> SHOE_TYPES =
            List.of("Nike", "Adidas", "Puma", "Reebok");

    private final Queue<Order> orders = new ArrayDeque<>();
    private final int capacity;

    private final ExecutorService processingExecutor;

    public ShoeWarehouse(int capacity, int consumerCount) {
        this.capacity = capacity;
        this.processingExecutor =
                Executors.newFixedThreadPool(consumerCount);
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
                        + " | Поток: "
                        + Thread.currentThread().getName()
        );

        notifyAll();

        return order;
    }

    public List<Future<?>> startConsumers(
            int consumerCount,
            int ordersPerConsumer) {

        List<Future<?>> tasks = new ArrayList<>();

        for (int i = 0; i < consumerCount; i++) {

            Future<?> task = processingExecutor.submit(() -> {

                try {
                    for (int j = 0; j < ordersPerConsumer; j++) {
                        fulfillOrder();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(e);
                }
            });

            tasks.add(task);
        }

        return tasks;
    }

    public void shutdown() throws InterruptedException {

        processingExecutor.shutdown();

        if (!processingExecutor.awaitTermination(
                1, TimeUnit.MINUTES)) {

            processingExecutor.shutdownNow();
        }
    }
}