package pe.informaticrepair.api.core.util;

import java.util.Locale;
import org.springframework.util.StringUtils;

/** Utilidades de texto compartidas por las features. */
public final class TextUtils {
    private TextUtils() {
    }

    /** Devuelve el texto sin espacios laterales, o {@code null} si está vacío. */
    public static String clean(String value) {
        return StringUtils.hasText(value) ? value.strip() : null;
    }

    /** Normaliza un código de seguimiento para compararlo. */
    public static String normalizeCode(String code) {
        return code.strip().toUpperCase(Locale.ROOT);
    }
}
