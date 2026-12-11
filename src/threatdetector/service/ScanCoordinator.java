package threatdetector.service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import threatdetector.exception.InvalidInputException;
import threatdetector.model.ScanItem;
import threatdetector.model.ScanResult;

public class ScanCoordinator {

    private final ThreatAnalyze analyzer;

    private final ExecutorService executor;

    private final AtomicBoolean cancelled = new AtomicBoolean(false);

    private final AtomicInteger completed = new AtomicInteger(0);
    private final Map<Integer, AtomicBoolean> itemCancelled = new ConcurrentHashMap<>();

    public ScanCoordinator(ThreatAnalyze analyzer, int workerCount) {

        if (analyzer == null) {
            throw new IllegalArgumentException("Analyzer cannot be null");
        }

        if (workerCount <= 0) {
            throw new IllegalArgumentException("Worker count must be greater than zero");
        }

        this.analyzer = analyzer;

        this.executor = Executors.newFixedThreadPool(workerCount);
    }

    public void submitAll(List<ScanItem> items, ScanListener listener) {

        if (items == null || listener == null) {
            throw new IllegalArgumentException("Items and listener cannot be null");
        }

        cancelled.set(false);

        completed.set(0);

        int total = items.size();

        for (ScanItem item : items) {

            AtomicBoolean itemCancel =
                    new AtomicBoolean(false);

            itemCancelled.put(item.getId(), itemCancel);

            executor.submit(() -> {
            	

            	try {
            	    listener.onStarted(item);
            	} catch (RuntimeException e) {
            	    e.printStackTrace();
            	}
                
//                try {
//                    Thread.sleep(2000);
//                } catch (InterruptedException e) {
//                    Thread.currentThread().interrupt();
//                }

                ScanResult result;
                System.out.println(
                	    "Scanning item #" + item.getId()
                	    + " by " + Thread.currentThread().getName()
                	);

                try {

                	if (cancelled.get()|| itemCancel.get()|| Thread.currentThread().isInterrupted()) {

                	    result = ScanResult.notVerified(item, "Scan cancelled");
                	
                    } else {

                        InputValidator.validate(item);

                        result = analyzer.analyze(item);
                        
                        if (cancelled.get() || itemCancel.get()|| Thread.currentThread().isInterrupted()) {

                            result = ScanResult.notVerified(item, "Scan cancelled");
                        }                    }

                } catch (InvalidInputException e) {

                    result = ScanResult.notVerified(item, e.getMessage());

                } catch (Exception e) {

                    result = ScanResult.notVerified( item, "Unexpected error: " + e.getMessage());
                }

                try {
                    listener.onFinished(result);
                } catch (RuntimeException e) {
                    e.printStackTrace();
                }

                int done = completed.incrementAndGet();

                try {
                    listener.onProgress(done, total);
                } catch (RuntimeException e) {
                    e.printStackTrace();
                }finally {
                itemCancelled.remove(item.getId(), itemCancel);}
            });
        }
    }

    public void cancel() {

        cancelled.set(true);
    }
    public void cancelItem(int itemId) {

        AtomicBoolean flag = itemCancelled.get(itemId);

        if (flag != null) {
            flag.set(true);
        }
    }

    public void shutdown() {

        cancelled.set(true);

        executor.shutdown();
    }
}