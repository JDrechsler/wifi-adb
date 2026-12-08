package local.adbswitch;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Toast;

public class TurnOnActivity extends Activity {
    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        if (WirelessDebugging.isOn(this)) {
            Toast.makeText(getApplicationContext(), "Wireless debugging is already on", Toast.LENGTH_SHORT).show();
        } else {
            WirelessDebugging.turn(this, true);
        }
        finish();
    }
}
