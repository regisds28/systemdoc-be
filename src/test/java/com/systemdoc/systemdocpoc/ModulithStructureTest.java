package com.systemdoc.systemdocpoc;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

@Tag("architecture")
class ModulithStructureTest {

    static final ApplicationModules modules = ApplicationModules.of(SystemDocPocApplication.class);

    @Test
    void deveRespeitar_DependenciasPermitidasEntreModulos() {
        modules.verify();
    }

    @Test
    void deveGerarDocumentacaoDosModulos() {
        new Documenter(modules)
                .writeModulesAsPlantUml()
                .writeIndividualModulesAsPlantUml();
    }
}
