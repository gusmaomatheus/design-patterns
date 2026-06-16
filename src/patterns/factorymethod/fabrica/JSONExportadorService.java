package patterns.factorymethod.fabrica;

import patterns.factorymethod.exportador.Exportador;
import patterns.factorymethod.exportador.ExportadorJSON;

public final class JSONExportadorService extends ExportadorService {
    @Override
    protected Exportador criarExportador() {
        return new ExportadorJSON();
    }
}
