package com.newtube.ui.common

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File

fun Context.findActivity() : Activity? {
    var context : Context? = this
    // базовый класс для всех контекстов который оборачивает разные контексты и
    while (context is ContextWrapper ) {
        if (context is Activity) return context
        context = context.baseContext
    }
    return null
}

//

fun shareVideoFile(
    context: Context,
    filePath: String,
    title: String
) {
    //
    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        File(filePath)
        )

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "video/mp4"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TITLE, title)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    context.startActivity(
        Intent.createChooser(intent, "Share Video")
    )

}


