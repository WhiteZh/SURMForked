package descriptor;

import util.BatchedReplacementManager;

import java.util.List;

public abstract class DescriptorViewBase<T extends DescriptorViewBase<T>> implements Descriptor<T> {
    protected final List<String> source;
    protected final int lineStart;
    protected final int lineEnd;

    public DescriptorViewBase(List<String> source, int lineStart, int lineEnd) {
        this.source = source;
        this.lineStart = lineStart;
        this.lineEnd = lineEnd;
    }

    @Override
    public String toString() {
        return String.format("%s(lineStart = %d, lineEnd = %d)", this.getClass().getSimpleName(), lineStart, lineEnd);
    }

    @Override
    public List<String> getLinesOfCode() {
        return source.subList(lineStart - 1, lineEnd - 1 + 1);
    }

    @Override
    public int getNumberOfLines() {
        return lineEnd - lineStart + 1;
    }

    @Override
    public void replaceWith(Descriptor<T> other) throws UnsupportedOperationException {
        if (other.getNumberOfLines() != this.getNumberOfLines()) {
            throw new UnsupportedOperationException("number of lines unmatch");
        }

        var lines = other.getLinesOfCode();
        for (int i = 0; i < lines.size(); ++i) {
            source.set(lineStart - 1 + i, lines.get(i));
        }
    }

    public void registerBatchReplacementWith(Descriptor<T> other, BatchedReplacementManager batchedReplacementManager) {
        batchedReplacementManager.register(lineStart - 1, lineEnd - lineStart + 1, other.getLinesOfCode());
    }
}
