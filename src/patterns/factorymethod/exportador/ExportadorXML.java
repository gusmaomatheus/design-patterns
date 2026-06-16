package patterns.factorymethod.exportador;

import java.util.List;

public final class ExportadorXML implements Exportador {

    @Override
    public String exportar(List<String> dados) {
        StringBuilder sb = new StringBuilder("<dados>");
        for (String d : dados) sb.append("<item>").append(d).append("</item>");
        return sb.append("</dados>").toString();
    }
}
