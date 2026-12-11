package pe.informaticrepair.api.core.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.util.StringUtils;

/** Datos del negocio que aparecen en los mensajes del bot y en los prompts de IA. */
@ConfigurationProperties(prefix = "app.business")
public record BusinessProperties(
        @DefaultValue("InformaticRepair") String name,
        @DefaultValue("") String services,
        @DefaultValue("") String faq) {

    private static final String DEFAULT_SERVICES =
            "Realizamos mantenimiento, diagnóstico y reparación de computadoras, laptops, impresoras y otros equipos tecnológicos.";

    public BusinessProperties {
        name = StringUtils.hasText(name) ? name.strip() : "InformaticRepair";
        services = StringUtils.hasText(services) ? services.strip() : DEFAULT_SERVICES;
        faq = faq == null ? "" : faq.strip();
    }

    /** Datos operativos que puede usar el asistente para responder. */
    public String facts() {
        return faq.isEmpty()
                ? services + "\nHorarios y precios referenciales: consulta disponibilidad con el equipo de atención."
                : services + "\n" + faq;
    }
}
