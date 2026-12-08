package local.adbswitch;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;

public class SettingWatcher extends JobService {
    private static final int WATCH_JOB = 1;

    static void watch(Context context) {
        JobInfo job = new JobInfo.Builder(WATCH_JOB, new ComponentName(context, SettingWatcher.class))
                .addTriggerContentUri(new JobInfo.TriggerContentUri(WirelessDebugging.settingUri(), 0))
                .setTriggerContentUpdateDelay(100)
                .setTriggerContentMaxDelay(500)
                .build();
        context.getSystemService(JobScheduler.class).schedule(job);
    }

    static void stop(Context context) {
        context.getSystemService(JobScheduler.class).cancel(WATCH_JOB);
    }

    @Override
    public boolean onStartJob(JobParameters params) {
        SwitchWidget.redrawAll(this);
        watch(this);
        return false;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        return false;
    }
}
