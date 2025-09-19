package com.sura.reportes.listener;

import com.sura.events.ClienteAprobadoEvent;
import com.sura.events.ClienteRegistradoEvent;
import com.sura.events.ValidacionSuraFallidaEvent;
import com.sura.reportes.entity.VistaReporteCliente;
import com.sura.reportes.repository.ReporteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReporteEventListener {

    private final ReporteRepository reporteRepository;

    @RabbitListener(queues = "reportes_registrado_queue")
    public void handleClienteRegistrado(ClienteRegistradoEvent event) {
        log.info("Procesando evento ClienteRegistrado para clienteId: {}", event.clienteId());

        try {
            VistaReporteCliente vistaReporte = new VistaReporteCliente(
                    event.clienteId(),
                    event.nombre(),
                    event.documento(),
                    event.email(),
                    "INGRESADO",
                    event.fechaCreacion()
            );

            reporteRepository.save(vistaReporte);
            log.info("Vista de reporte creada exitosamente para cliente: {}", event.clienteId());

        } catch (Exception e) {
            log.error("Error procesando evento ClienteRegistrado para clienteId: {}", event.clienteId(), e);
        }
    }

    @RabbitListener(queues = "reportes_aprobado_queue")
    public void handleClienteAprobado(ClienteAprobadoEvent event) {
        log.info("Procesando evento ClienteAprobado para clienteId: {}", event.clienteId());

        try {
            Optional<VistaReporteCliente> optionalVista = reporteRepository.findById(event.clienteId());

            if (optionalVista.isPresent()) {
                VistaReporteCliente vista = optionalVista.get();
                vista.setEstado("APROBADO");
                reporteRepository.save(vista);
                log.info("Estado actualizado a APROBADO para cliente: {}", event.clienteId());
            } else {
                log.warn("No se encontró registro para clienteId: {} en evento ClienteAprobado", event.clienteId());
            }

        } catch (Exception e) {
            log.error("Error procesando evento ClienteAprobado para clienteId: {}", event.clienteId(), e);
        }
    }

    @RabbitListener(queues = "reportes_fallido_queue")
    public void handleValidacionFallida(ValidacionSuraFallidaEvent event) {
        log.info("Procesando evento ValidacionSuraFallida para clienteId: {}", event.clienteId());

        try {
            Optional<VistaReporteCliente> optionalVista = reporteRepository.findById(event.clienteId());

            if (optionalVista.isPresent()) {
                VistaReporteCliente vista = optionalVista.get();
                vista.setEstado("PENDIENTE_VALIDACION");
                reporteRepository.save(vista);
                log.info("Estado actualizado a PENDIENTE_VALIDACION para cliente: {}", event.clienteId());
            } else {
                log.warn("No se encontró registro para clienteId: {} en evento ValidacionSuraFallida", event.clienteId());
            }

        } catch (Exception e) {
            log.error("Error procesando evento ValidacionSuraFallida para clienteId: {}", event.clienteId(), e);
        }
    }
}
