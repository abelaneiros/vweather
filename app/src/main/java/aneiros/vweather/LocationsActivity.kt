package aneiros.vweather

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import aneiros.vweather.ui.state.AppTab

/**
 * Compatibility entry-point Activity that forwards directly to the Locations tab in MainActivity.
 */
class LocationsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val forward = Intent(this, MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_INITIAL_TAB, AppTab.LOCATIONS.routeKey)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(forward)
        @Suppress("DEPRECATION")
        overridePendingTransition(0, 0)
        finish()
    }
}
