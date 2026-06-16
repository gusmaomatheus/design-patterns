package patterns.factorymethod.fabrica;

import patterns.factorymethod.exportador.Exportador;

import java.util.List;

public abstract sealed class ExportadorService permits JSONExportadorService, XMLExportadorService {
    protected abstract Exportador criarExportador();

    public String listarDados(List<String> dados) {
        return criarExportador().exportar(dados);
    }
}
