package patterns.factorymethod;

import patterns.factorymethod.fabrica.ExportadorService;
import patterns.factorymethod.fabrica.JSONExportadorService;
import patterns.factorymethod.fabrica.XMLExportadorService;

import java.util.List;

public class SandBox {
    public static void main(String[] args) {
        List<String> dados = List.of("Alice", "Bruno", "Carla");
        ExportadorService json = new JSONExportadorService();
        System.out.println(json.listarDados(dados));

        ExportadorService xml = new XMLExportadorService();
        System.out.println(xml.listarDados(dados));
    }
}
