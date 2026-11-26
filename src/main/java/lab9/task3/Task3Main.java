package lab9.task3;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Task3Main {

    public static void main(String[] args) throws Exception {

        int orderCount = 20;
        int consumerCount = 4;
        int ordersPerConsumer = 5;

        ShoeWarehouse warehouse =
                new ShoeWarehouse(5, consumerCount);

        List<Future<?>> consumerTasks =
                warehouse.startConsumers(
                        consumerCount,
                        ordersPerConsumer
                );

        ExecutorService producerExecutor =
                Executors.newFixedThreadPool(4);

        List<Future<?>> producerTasks = new ArrayList<>();

        for (int i = 1; i <= orderCount; i++) {

            String shoeType = ShoeWarehouse.SHOE_TYPES.get(
                    (i - 1) % ShoeWarehouse.SHOE_TYPES.size()
            );

            Order order = new Order(i, shoeType, 10);

            Future<?> task = producerExecutor.submit(() -> {
                try {
                    warehouse.receiveOrder(order);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(e);
                }
            });

            producerTasks.add(task);
        }

        producerExecutor.shutdown();

        for (Future<?> task : producerTasks) {
            task.get();
        }

        for (Future<?> task : consumerTasks) {
            task.get();
        }

        warehouse.shutdown();

        System.out.println("Все заказы обработаны!");
    }
}