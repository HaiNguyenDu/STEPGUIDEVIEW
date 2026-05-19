package com.hainguyenduy.stepguideview.model

import android.view.View
import androidx.annotation.StringRes

data class GuideStep(
    val targetView: View,
    val title: String,
    val description: String,
    val onTargetClick: () -> Unit = {}
) {
    constructor(
        targetView: View,
        @StringRes titleRes: Int,
        @StringRes descriptionRes: Int,
        onTargetClick: () -> Unit = {}
    ) : this(
        targetView = targetView,
        title = targetView.context.getString(titleRes),
        description = targetView.context.getString(descriptionRes),
        onTargetClick = onTargetClick
    )
}
