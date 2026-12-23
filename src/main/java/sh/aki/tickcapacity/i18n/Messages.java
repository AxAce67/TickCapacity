package sh.aki.tickcapacity.i18n;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Locale;
import java.util.Map;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import java.util.concurrent.ConcurrentHashMap;

/** MiniMessage templates from lang/messages_*.properties. Arguments are escaped, so values cannot inject tags. */
public final class Messages {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private final ResourceBundle bundle;
    private final ResourceBundle fallback;
    private final Locale locale;
    /** With "auto", players read their own game's language; null when one language is set for everyone. */
    private final Map<String, Messages> byLanguage;

    public Messages(String language) {
        this(isAuto(language) ? Locale.getDefault() : Locale.forLanguageTag(language.replace('_', '-')),
                isAuto(language) ? new ConcurrentHashMap<>() : null);
    }

    private Messages(Locale locale, Map<String, Messages> byLanguage) {
        this.locale = locale;
        this.byLanguage = byLanguage;
        this.bundle = ResourceBundle.getBundle("lang.messages", locale, Messages.class.getClassLoader(),
                ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES));
        this.fallback = ResourceBundle.getBundle("lang.messages", Locale.ROOT, Messages.class.getClassLoader(),
                ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES));
    }

    private static boolean isAuto(String language) {
        return language == null || language.isBlank() || language.equalsIgnoreCase("auto");
    }

    /** The messages for this reader: in the language of a player's game, else in the server's. */
    public Messages forReader(CommandSender reader) {
        return reader instanceof Player p ? forLocale(p.locale()) : this;
    }

    Messages forLocale(Locale reader) {
        return byLanguage == null ? this : byLanguage.computeIfAbsent(reader.getLanguage(),
                l -> new Messages(Locale.forLanguageTag(l), null));
    }

    public Locale locale() {
        return locale;
    }

    /** Falls back to the key itself, so a missing translation is visible but harmless. */
    public String raw(String key) {
        try {
            return bundle.getString(key);
        } catch (MissingResourceException e) {
            try {
                return fallback.getString(key);
            } catch (MissingResourceException e2) {
                return key;
            }
        }
    }

    public boolean has(String key) {
        return bundle.containsKey(key) || fallback.containsKey(key);
    }

    public Component get(String key, Object... args) {
        return MM.deserialize(substitute(raw(key), true, args));
    }

    public String plain(String key, Object... args) {
        return substitute(MM.stripTags(raw(key)), false, args);
    }

    private static String substitute(String template, boolean escape, Object... args) {
        for (int i = 0; i < args.length; i++) {
            String value;
            if (args[i] instanceof Component c) {
                value = escape ? MM.serialize(c) : PlainTextComponentSerializer.plainText().serialize(c);
            } else {
                value = String.valueOf(args[i]);
                if (escape) {
                    // A straight quote would end a quoted tag argument such as a hover text.
                    value = MM.escapeTags(value).replace('\'', '\u2019');
                }
            }
            template = template.replace("{" + i + "}", value);
        }
        return template;
    }
}
