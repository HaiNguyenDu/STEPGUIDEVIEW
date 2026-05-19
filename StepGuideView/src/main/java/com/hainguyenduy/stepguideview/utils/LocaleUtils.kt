package com.hainguyenduy.stepguideview.utils

import android.content.Context
import android.view.View
import androidx.core.text.layoutDirection
import java.util.Locale

internal object LocaleUtils {
    fun isRTL(): Boolean {
        return Locale.getDefault().layoutDirection == View.LAYOUT_DIRECTION_RTL
    }

    fun isRTL(context: Context): Boolean {
        return context.resources.configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL
    }
}
