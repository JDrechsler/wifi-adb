package local.adbswitch;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

public class SwitchWidget extends AppWidgetProvider {
    private static final String TOGGLE = "local.adbswitch.TOGGLE";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (TOGGLE.equals(intent.getAction())) {
            WirelessDebugging.turn(context, !WirelessDebugging.isOn(context));
            return;
        }
        super.onReceive(context, intent);
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] widgetIds) {
        redrawAll(context);
        SettingWatcher.watch(context);
    }

    @Override
    public void onDisabled(Context context) {
        SettingWatcher.stop(context);
    }

    static void redrawAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] widgetIds = manager.getAppWidgetIds(new ComponentName(context, SwitchWidget.class));
        if (widgetIds.length == 0) {
            return;
        }
        boolean on = WirelessDebugging.isOn(context);
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget);
        views.setImageViewResource(R.id.icon, on ? R.drawable.ic_on : R.drawable.ic_off);
        views.setContentDescription(R.id.icon, on ? "Wireless debugging is on" : "Wireless debugging is off");
        Intent toggle = new Intent(context, SwitchWidget.class).setAction(TOGGLE);
        views.setOnClickPendingIntent(R.id.icon,
                PendingIntent.getBroadcast(context, 0, toggle, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
        manager.updateAppWidget(widgetIds, views);
    }
}
