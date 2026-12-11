package pe.informaticrepair.api.core.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Activa las tareas programadas (diagnóstico con IA y envío de notificaciones). */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
