package patterns.factorymethod.exportador;

import java.util.List;

public final class ExportadorJSON implements Exportador{
    @Override
    public String exportar(List<String> dados) {
        return "{\"dados\": [" + dados.stream()
                .map(d -> "\"" + d + "\"")
                .collect(java.util.stream.Collectors.joining(", ")) + "]}";
    }
}
