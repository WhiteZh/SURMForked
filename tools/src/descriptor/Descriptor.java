package descriptor;

import java.util.List;
import java.util.Optional;

public interface Descriptor<T extends Descriptor<T>> {
    List<String> getLinesOfCode();

    default int getNumberOfLines() {
        return getLinesOfCode().size();
    }

    void replaceWith(Descriptor<T> other) throws UnsupportedOperationException;

    default <E extends Descriptor<E>> Optional<E> getSubDescriptor(Class<E> type) {
        return Optional.empty();
    }
}
