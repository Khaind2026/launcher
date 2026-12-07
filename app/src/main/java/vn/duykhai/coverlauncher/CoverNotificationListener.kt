package vn.duykhai.coverlauncher

import android.app.Notification
import android.app.PendingIntent
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

data class CoverNotification(
    val key: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val postedAt: Long,
    val contentIntent: PendingIntent?
)

class CoverNotificationListener : NotificationListenerService() {
    override fun onListenerConnected() {
        super.onListenerConnected()
        publishActive()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        publishActive()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        publishActive()
    }

    private fun publishActive() {
        val pm = packageManager
        val entries = activeNotifications.orEmpty()
            .filterNot { it.packageName == packageName }
            .map { sbn ->
                val extras = sbn.notification.extras
                val appName = runCatching {
                    pm.getApplicationLabel(pm.getApplicationInfo(sbn.packageName, 0)).toString()
                }.getOrDefault(sbn.packageName)
                CoverNotification(
                    key = sbn.key,
                    packageName = sbn.packageName,
                    appName = appName,
                    title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty(),
                    text = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
                        ?: extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty(),
                    postedAt = sbn.postTime,
                    contentIntent = sbn.notification.contentIntent
                )
            }
            .sortedByDescending { it.postedAt }
        snapshot = entries
    }

    companion object {
        @Volatile
        var snapshot: List<CoverNotification> = emptyList()
            private set
    }
}
