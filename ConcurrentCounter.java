package pack;

//Filename: ConcurrentCounter.java

public class ConcurrentCounter {

 // Shared object used for synchronization
 private final Object lock = new Object();
 private boolean countUpComplete = false;

 public static void main(String[] args) {
     ConcurrentCounter counter = new ConcurrentCounter();
     counter.executeCounters();
 }

 public void executeCounters() {
     // Thread 1: Counts up to 20
     Thread countUpThread = new Thread(() -> {
         synchronized (lock) {
             for (int i = 1; i <= 20; i++) {
                 System.out.println("Counting up: " + i);
                 try {
                     Thread.sleep(200); // simulate processing delay
                 } catch (InterruptedException e) {
                     Thread.currentThread().interrupt();
                     System.out.println("Count-up thread interrupted.");
                 }
             }
             countUpComplete = true;
             lock.notify(); // notify second thread that counting up is done
         }
     });

     // Thread 2: Counts down from 20 to 0
     Thread countDownThread = new Thread(() -> {
         synchronized (lock) {
             while (!countUpComplete) {
                 try {
                     lock.wait(); // wait until countUp is complete
                 } catch (InterruptedException e) {
                     Thread.currentThread().interrupt();
                     System.out.println("Count-down thread interrupted.");
                 }
             }
             for (int i = 20; i >= 0; i--) {
                 System.out.println("Counting down: " + i);
                 try {
                     Thread.sleep(200);
                 } catch (InterruptedException e) {
                     Thread.currentThread().interrupt();
                     System.out.println("Count-down thread interrupted.");
                 }
             }
         }
     });

     // Start both threads
     countUpThread.start();
     countDownThread.start();

     // Wait for both threads to finish
     try {
         countUpThread.join();
         countDownThread.join();
     } catch (InterruptedException e) {
         Thread.currentThread().interrupt();
     }

     System.out.println("Counting process completed successfully.");
 }
}
