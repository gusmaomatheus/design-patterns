package patterns.factorymethod.fabrica;

import patterns.factorymethod.exportador.Exportador;
import patterns.factorymethod.exportador.ExportadorXML;

public final class XMLExportadorService extends ExportadorService {
    @Override
    protected Exportador criarExportador() {
        return new ExportadorXML();
    }
}
