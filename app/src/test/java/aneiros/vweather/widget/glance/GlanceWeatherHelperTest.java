package aneiros.vweather.widget.glance;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Calendar;
import java.util.Locale;

public class GlanceWeatherHelperTest {

    private static long todayAt(int hour, int minute) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(2026, Calendar.DECEMBER, 12, hour, minute, 30);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    @Test
    public void lastUpdateHourTextUses24HourFormat() {
        assertEquals("15:47", GlanceWeatherHelper.getLastUpdateHourText(todayAt(15, 47), Locale.UK));
    }

    @Test
    public void lastUpdateHourTextKeepsLeadingZeros() {
        assertEquals("07:05", GlanceWeatherHelper.getLastUpdateHourText(todayAt(7, 5), Locale.US));
    }

    @Test
    public void lastUpdateHourTextAtMidnight() {
        assertEquals("00:00", GlanceWeatherHelper.getLastUpdateHourText(todayAt(0, 0), new Locale("es", "ES")));
    }

    @Test
    public void lastUpdateHourTextWithNullLocaleFallsBackToDefault() {
        assertEquals("23:59", GlanceWeatherHelper.getLastUpdateHourText(todayAt(23, 59), null));
    }

    @Test
    public void lastUpdateHourTextWithoutDataShowsPlaceholder() {
        assertEquals("--:--", GlanceWeatherHelper.getLastUpdateHourText(0L, Locale.UK));
        assertEquals("--:--", GlanceWeatherHelper.getLastUpdateHourText(-1L, Locale.UK));
    }
}
