package pe.informaticrepair.api.automation;

import java.util.Locale;
import java.util.stream.Stream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import pe.informaticrepair.api.automation.TelegramController.Message;
import pe.informaticrepair.api.incident.api.CreateIncidentRequest;
import pe.informaticrepair.api.incident.application.IncidentService;
import pe.informaticrepair.api.incident.domain.DeviceType;

@Service
public class TelegramAssistant {
    private static final String MENU = """
            Hola, soy el asistente de InformaticRepair.

            /registrar — Solicitar una reparación
            /estado CÓDIGO — Consultar tu solicitud
            /servicios — Consultar servicios, horarios o precios referenciales

            También puedes escribir una pregunta sobre nuestros servicios.
            """.strip();

    private static final String TEMPLATE = """
            Copia esta plantilla y completa los datos en el mismo mensaje:
            /registrar
            Nombre completo
            Teléfono de contacto
            Tipo de equipo (COMPUTADORA, LAPTOP, IMPRESORA u OTRO)
            Marca y modelo (escribe - si no los conoces)
            Descripción de la falla

            En la línea de marca y modelo, sepáralos con una barra: Lenovo / ThinkPad.
            """.strip();

    private final IncidentService incidents;
    private final GeminiClient gemini;
    private final String facts;

    public TelegramAssistant(IncidentService incidents, GeminiClient gemini,
                             @Value("${app.business.faq}") String configuredFacts) {
        this.incidents = incidents;
        this.gemini = gemini;
        String services = "Realizamos mantenimiento, diagnóstico y reparación de computadoras, laptops, impresoras y otros equipos tecnológicos.";
        this.facts = configuredFacts.isBlank()
                ? services + "\nHorarios y precios referenciales: consulta disponibilidad con el equipo de atención."
                : services + "\n" + configuredFacts.strip();
    }

    public String reply(Message message) {
        String text = message.text().strip();
        if (text.isEmpty()) {
            return MENU;
        }
        String[] parts = text.split("\\s+", 2);
        String command = parts[0].toLowerCase(Locale.ROOT).replaceFirst("@[a-z0-9_]+$", "");
        String argument = parts.length == 2 ? parts[1].strip() : "";

        return switch (command) {
            case "/start", "/menu", "/ayuda" -> MENU;
            case "/registrar" -> register(message, argument);
            case "/estado" -> status(message.chatId(), argument);
            case "/servicios" -> facts;
            default -> command.startsWith("/") ? MENU : gemini.answer(facts, text);
        };
    }

    private String register(Message message, String argument) {
        if (argument.isBlank()) {
            return TEMPLATE;
        }
        String[] fields = argument.split("\\R", 5);
        if (fields.length != 5 || Stream.of(fields).anyMatch(String::isBlank)) {
            return "Completa cada campo en una línea.\n\n" + TEMPLATE;
        }

        String name = fields[0].strip();
        String phone = fields[1].strip();
        String[] equipment = fields[3].split("/", 2);
        String brand = optionalField(equipment[0]);
        String model = equipment.length == 2 ? optionalField(equipment[1]) : null;
        String description = fields[4].strip();
        DeviceType type;
        try {
            type = DeviceType.valueOf(fields[2].strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            return "Elige COMPUTADORA, LAPTOP, IMPRESORA u OTRO.\n\n" + TEMPLATE;
        }
        if (name.length() > 200 || phone.length() > 32 || !phone.matches("[+0-9(). -]+")
                || phone.replaceAll("\\D", "").length() < 6
                || tooLong(brand) || tooLong(model) || description.length() > 4000) {
            return "Revisa el nombre, teléfono y la longitud de los datos.\n\n" + TEMPLATE;
        }

        var created = incidents.create(new CreateIncidentRequest(message.chatId(), name, phone, type,
                brand, model, description), message.updateId());
        return "Solicitud registrada. Tu código es " + created.trackingCode()
                + ".\n\nConsulta el estado con /estado " + created.trackingCode();
    }

    private String status(long chatId, String code) {
        if (!code.toUpperCase(Locale.ROOT).matches("IR-[A-F0-9]{28}")) {
            return "Escribe /estado seguido del código enviado al registrar tu solicitud.";
        }
        return incidents.statusForChat(code, chatId)
                .map(item -> "Solicitud " + item.trackingCode() + "\nEstado: " + item.status().label())
                .orElse("No encontré una solicitud con ese código en este chat.");
    }

    private static String optionalField(String value) {
        String cleaned = value.strip();
        return cleaned.isEmpty() || cleaned.equals("-") ? null : cleaned;
    }

    private static boolean tooLong(String value) {
        return value != null && value.length() > 120;
    }
}
