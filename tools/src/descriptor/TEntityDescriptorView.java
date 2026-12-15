package descriptor;

import java.util.List;
import java.util.Optional;

public final class TEntityDescriptorView extends DescriptorViewBase<TEntityDescriptorView> {
    private final String unitName;
    private final Optional<TScannerConfigurationDescriptorView> tScannerConfigurationDescriptorView;
    private final Optional<TVisibilityModuleDescriptorView> tVisibilityModuleDescriptorView;
    private final Optional<TAirplaneModuleDescriptorView> tAirplaneModuleDescriptorView;

    public TEntityDescriptorView(List<String> source, int lineStart, int lineEnd, String unitName) {
        super(source, lineStart, lineEnd);
        this.unitName = unitName;

        Optional<TScannerConfigurationDescriptorView> scanner = Optional.empty();
        Optional<TVisibilityModuleDescriptorView> visibility = Optional.empty();
        Optional<TAirplaneModuleDescriptorView> airplane = Optional.empty();
        Optional<Integer> scannerLineStart = Optional.empty();
        Optional<Integer> visibilityLineStart = Optional.empty();
        Optional<Integer> airplaneLineStart = Optional.empty();
        for (int i = lineStart - 1; i < lineEnd - 1 + 1; ++i) {
            var lineNumber = i + 1;
            var line = source.get(i);

            if (line.startsWith("        )")) {
                if (scannerLineStart.isPresent()) {
                    scanner = Optional.of(new TScannerConfigurationDescriptorView(source, scannerLineStart.get(), lineNumber));
                    scannerLineStart = Optional.empty();
                } else if (visibilityLineStart.isPresent()) {
                    visibility = Optional.of(new TVisibilityModuleDescriptorView(source, visibilityLineStart.get(), lineNumber));
                    visibilityLineStart = Optional.empty();
                } else if (airplaneLineStart.isPresent()) {
                    airplane = Optional.of(new TAirplaneModuleDescriptorView(source, airplaneLineStart.get(), lineNumber));
                    airplaneLineStart = Optional.empty();
                }
            } else if (line.startsWith("        TScannerConfigurationDescriptor")) {
                scannerLineStart = Optional.of(lineNumber);
            } else if (line.startsWith("        TVisibilityModuleDescriptor")) {
                visibilityLineStart = Optional.of(lineNumber);
            } else if (line.startsWith("        TAirplaneModuleDescriptor")) {
                airplaneLineStart = Optional.of(lineNumber);
            }
        }

        tScannerConfigurationDescriptorView = scanner;
        tVisibilityModuleDescriptorView = visibility;
        tAirplaneModuleDescriptorView = airplane;
    }

    @Override
    public String toString() {
        return String.format(
                "TEntityDescriptorView(unitName = %s, lineStart = %d, lineEnd = %d)",
                unitName, lineStart, lineEnd
        );
    }

    @Override
    public <E extends Descriptor<E>> Optional<E> getSubDescriptor(Class<E> type) {
        if (type == TScannerConfigurationDescriptorView.class) {
            return (Optional<E>) tScannerConfigurationDescriptorView;
        } else if (type == TVisibilityModuleDescriptorView.class) {
            return (Optional<E>) tVisibilityModuleDescriptorView;
        } else if (type == TAirplaneModuleDescriptorView.class) {
            return (Optional<E>) tAirplaneModuleDescriptorView;
        } else {
            return Optional.empty();
        }
    }
}
