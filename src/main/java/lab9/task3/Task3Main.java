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

        // Запускаем потребителей
        List<Future<?>> consumerTasks =
                warehouse.startConsumers(
                        consumerCount,
                        ordersPerConsumer
                );

        // Пул для отправки заказов
        ExecutorService producerExecutor =
                Executors.newFixedThreadPool(4);

        List<Future<?>> producerTasks = new ArrayList<>();

        // Создаём и отправляем заказы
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

        // Завершаем отправку заказов
        producerExecutor.shutdown();

        // Ждём отправки всех заказов
        for (Future<?> task : producerTasks) {
            task.get();
        }

        // Ждём обработки всех заказов
        for (Future<?> task : consumerTasks) {
            task.get();
        }

        // Завершаем пул обработки
        warehouse.shutdown();

        System.out.println("Все заказы обработаны!");
    }
}