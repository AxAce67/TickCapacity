package sh.aki.tickcapacity.i18n;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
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
    private final MiniMessage mm;
    private final ResourceBundle bundle;
    private final ResourceBundle fallback;
    private final Locale locale;
    /** With "auto", players read their own game's language; null when one language is set for everyone. */
    private final Map<String, Messages> byLanguage;
    /** The same messages for players: with marks and buttons, which the console cannot show. Null when this is that one. */
    private final Messages forPlayers;

    public Messages(String language) {
        this(isAuto(language) ? Locale.getDefault() : Locale.forLanguageTag(language.replace('_', '-')),
                isAuto(language) ? new ConcurrentHashMap<>() : null, false);
    }

    private Messages(Locale locale, Map<String, Messages> byLanguage, boolean player) {
        this.locale = locale;
        this.byLanguage = byLanguage;
        this.bundle = ResourceBundle.getBundle("lang.messages", locale, Messages.class.getClassLoader(),
                ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES));
        this.fallback = ResourceBundle.getBundle("lang.messages", Locale.ROOT, Messages.class.getClassLoader(),
                ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES));
        this.mm = MiniMessage.builder().tags(TagResolver.resolver(TagResolver.standard(), look(player))).build();
        this.forPlayers = player ? null : new Messages(locale, null, true);
    }

    private static boolean isAuto(String language) {
        return language == null || language.isBlank() || language.equalsIgnoreCase("auto");
    }

    /** The messages for this reader: in the language of a player's game, else in the server's. */
    public Messages forReader(CommandSender reader) {
        return reader instanceof Player p ? forLocale(p.locale()) : this;
    }

    Messages forLocale(Locale reader) {
        return byLanguage == null ? forPlayers() : byLanguage.computeIfAbsent(reader.getLanguage(),
                l -> new Messages(Locale.forLanguageTag(l), null, true));
    }

    /** As players see them, in this language. */
    public Messages forPlayers() {
        return forPlayers == null ? this : forPlayers;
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
        return mm.deserialize(substitute(raw(key), true, args));
    }

    public String plain(String key, Object... args) {
        return substitute(mm.stripTags(raw(key)), false, args);
    }

    /**
     * Besides MiniMessage's own tags, messages use these, so that all of them look the same:
     * <ul>
     * <li>{@code <ok>}, {@code <warn>}, {@code <no>} and {@code <info>} start a message with a mark: done, look out,
     * not possible, for your information. {@code <row>} indents a line under a heading.
     * <li>{@code <cmd:'/tc perf'>} is a command that runs when clicked; {@code <suggest:'/tc bench start 3'>} goes into
     * the chat box. A second argument is what is shown, a third is for when the pointer rests on it.
     * <li>{@code <button:'/tc':'Back'>} and {@code <fill:'/tc bench compare ':'Compare'>} do the same as buttons.
     * <li>{@code <link:'https://...':'Label'>} is a button that opens a page; the address is shown on it.
     * </ul>
     * The console cannot click and may lack the marks, so it gets coloured text and the commands themselves.
     */
    private TagResolver look(boolean player) {
        return TagResolver.resolver(
                mark(player, "ok", "✔ ", NamedTextColor.GREEN),
                mark(player, "warn", "⚠ ", NamedTextColor.YELLOW),
                mark(player, "no", "✖ ", NamedTextColor.RED),
                mark(player, "info", "● ", NamedTextColor.GRAY),
                TagResolver.resolver("row", Tag.selfClosingInserting(Component.text("  "))),
                command(player, "cmd", true, false, "chat.run"),
                command(player, "suggest", false, false, "chat.fill"),
                command(player, "button", true, true, "chat.run"),
                command(player, "fill", false, true, "chat.fill"),
                link(player));
    }

    private static TagResolver mark(boolean player, String name, String mark, TextColor color) {
        return TagResolver.resolver(name, player
                ? Tag.inserting(Component.text().color(NamedTextColor.WHITE).append(Component.text(mark, color)).build())
                : Tag.styling(color));
    }

    private static TagResolver link(boolean player) {
        return TagResolver.resolver("link", (given, ctx) -> {
            String url = given.popOr("link needs an address").value();
            String label = given.hasNext() ? given.pop().value() : url;
            return Tag.selfClosingInserting(player
                    ? Component.text("[" + label + "]", NamedTextColor.AQUA).clickEvent(ClickEvent.openUrl(url))
                            .hoverEvent(HoverEvent.showText(Component.text(url, NamedTextColor.GRAY)))
                    : Component.text(url, NamedTextColor.YELLOW));
        });
    }

    private TagResolver command(boolean player, String name, boolean run, boolean button, String hint) {
        return TagResolver.resolver(name, (given, ctx) -> {
            String command = given.popOr(name + " needs a command").value();
            String label = given.hasNext() ? given.pop().value() : command.strip();
            String hover = given.hasNext() ? given.pop().value() : raw(hint);
            if (!player) {
                return Tag.selfClosingInserting(Component.text(button ? "(" + command.strip() + ")" : label,
                        NamedTextColor.YELLOW));
            }
            return Tag.selfClosingInserting(Component.text(button ? "[" + label + "]" : label,
                            button ? NamedTextColor.AQUA : NamedTextColor.YELLOW)
                    .clickEvent(run ? ClickEvent.runCommand(command) : ClickEvent.suggestCommand(command))
                    .hoverEvent(HoverEvent.showText(Component.text(hover, NamedTextColor.GRAY))));
        });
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
