package lab9.task2;

public class Task2Main {

    public static void main(String[] args)
            throws InterruptedException {

        int orderCount = 20;
        int consumerCount = 4;
        int warehouseCapacity = 5;

        ShoeWarehouse warehouse =
                new ShoeWarehouse(warehouseCapacity);

        Thread producer = new Thread(
                new Producer(warehouse, orderCount),
                "Producer"
        );

        Thread[] consumers = new Thread[consumerCount];

        for (int i = 0; i < consumerCount; i++) {
            consumers[i] = new Thread(
                    new Consumer(warehouse, 5),
                    "Consumer-" + (i + 1)
            );
        }

        producer.start();

        for (Thread consumer : consumers) {
            consumer.start();
        }

        producer.join();

        for (Thread consumer : consumers) {
            consumer.join();
        }

        System.out.println("Все заказы обработаны!");

    }
}