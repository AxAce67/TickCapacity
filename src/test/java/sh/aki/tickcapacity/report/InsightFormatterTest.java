package sh.aki.tickcapacity.report;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.Test;
import sh.aki.tickcapacity.core.analysis.HourlyProfile;
import sh.aki.tickcapacity.i18n.Messages;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InsightFormatterTest {

    @Test
    void theHoursChartAlwaysHas24Bars() {
        List<HourlyProfile.Hour> hours = new ArrayList<>();
        for (int h = 0; h < 24; h++) {
            hours.add(h == 15 ? new HourlyProfile.Hour(h, 60, 4, 6, 10, 20)
                    : new HourlyProfile.Hour(h, 0, Double.NaN, 0, Double.NaN, Double.NaN));
        }
        Component line = new Messages("en").get("ui.cap.hours",
                InsightFormatter.sparkline(new HourlyProfile(hours, 60), true), 15, 15);
        assertEquals("  Hours  " + "▁".repeat(15) + "▇" + "▁".repeat(8), PlainTextComponentSerializer.plainText().serialize(line));
        assertTrue(line.toString().contains("dark_gray"));
    }
}
