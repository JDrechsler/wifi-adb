package local.adbswitch;

import android.os.Handler;
import android.os.Looper;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public class DebugTile extends TileService {
    private static final long REDRAW_AFTER_MS = 1500;

    @Override
    public void onStartListening() {
        redraw();
    }

    @Override
    public void onClick() {
        WirelessDebugging.turn(this, !WirelessDebugging.isOn(this));
        redraw();
        new Handler(Looper.getMainLooper()).postDelayed(this::redraw, REDRAW_AFTER_MS);
    }

    private void redraw() {
        Tile tile = getQsTile();
        if (tile == null) {
            return;
        }
        boolean on = WirelessDebugging.isOn(this);
        tile.setState(on ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.setSubtitle(on ? "On" : "Off");
        tile.updateTile();
    }
}
