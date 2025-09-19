package com.sura.reportes.controller;

import com.sura.reportes.entity.VistaReporteCliente;
import com.sura.reportes.repository.ReporteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
@Slf4j
public class ReporteController {

    private final ReporteRepository reporteRepository;

    @GetMapping("/clientes")
    public ResponseEntity<List<VistaReporteCliente>> obtenerReporteClientes() {
        log.info("Consultando reporte de clientes");

        try {
            List<VistaReporteCliente> reportes = reporteRepository.findAll();
            log.info("Se encontraron {} registros en el reporte", reportes.size());
            return ResponseEntity.ok(reportes);

        } catch (Exception e) {
            log.error("Error al consultar reporte de clientes", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
