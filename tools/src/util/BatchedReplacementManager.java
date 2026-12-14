package util;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

public final class BatchedReplacementManager {
    public static record Transaction(
            int startIndex,
            int length,
            List<String> replacement
    ) implements Comparable<Transaction> {
        @Override
        public int compareTo(Transaction o) {
            return this.startIndex - o.startIndex;
        }
    }

    public final TreeSet<Transaction> transactions = new TreeSet<>();
    public final List<String> source;

    public BatchedReplacementManager(List<String> source) {
        this.source = source;
    }

    public void register(Transaction transaction) {
        transactions.add(transaction);
    }

    public void register(int startIndex, int length, List<String> replacement) {
        register(new Transaction(startIndex, length, replacement));
    }

    public List<String> make() throws IllegalStateException {
        var res = new ArrayList<String>();

        for (int i = 0; i < source.size(); ++i) {
            var transaction = transactions.isEmpty() ? null : transactions.getFirst();

            if (transaction == null || i < transaction.startIndex) {
                res.add(source.get(i));
                continue;
            }

            if (i > transaction.startIndex) {
                throw new IllegalStateException("overlapping transactions detected");
            }

            res.addAll(transaction.replacement);

            i += transaction.length - 1;  // -1 because ++i
            transactions.removeFirst();
        }

        return res;
    }
}
