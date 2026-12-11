package com.hereliesaz.morphont

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.hereliesaz.aznavrail.updates.AzUpdateChecker
import com.hereliesaz.aznavrail.updates.AzUpdateChannel
import com.hereliesaz.aznavrail.updates.AzUpdateResult
import com.hereliesaz.aznavrail.updates.play.AzPlayUpdates
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Android delegates discovery to AzNavRail, retaining the editor's existing update UI. */
class AndroidUpdates(context: Context) {
    private val context = context.applicationContext
    private val pkg = this.context.packageName

    private fun view(url: String) =
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))

    val checker = UpdateChecker(
        check = {
            suspendCancellableCoroutine { continuation ->
                AzUpdateChecker.query(this.context, GITHUB_REPOSITORY, playSource = AzPlayUpdates) { result ->
                    if (!continuation.isActive) return@query
                    when (result) {
                        is AzUpdateResult.Available -> continuation.resume(when (result.channel) {
                            AzUpdateChannel.PLAY -> AvailableUpdate("", UpdateSource.PLAY, "market://details?id=$pkg")
                            AzUpdateChannel.GITHUB -> AvailableUpdate(result.offer.version, UpdateSource.GITHUB, result.url)
                            AzUpdateChannel.OTHER -> null
                        })
                        is AzUpdateResult.UpToDate -> continuation.resume(null)
                        is AzUpdateResult.Failed -> continuation.resumeWithException(IllegalStateException(result.reason))
                        is AzUpdateResult.Skipped -> continuation.resumeWithException(
                            IllegalStateException("Updates are unavailable for this build or managed by its store"),
                        )
                    }
                }
            }
        },
        open = { update ->
            try {
                view(update.url)
            } catch (_: ActivityNotFoundException) {
                // No Play Store app to take market:// links: its web page does the same job.
                if (update.source == UpdateSource.PLAY) runCatching { view("https://play.google.com/store/apps/details?id=$pkg") }
            }
        },
    )

}
