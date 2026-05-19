# StepGuideView

A lightweight Android library for creating step-by-step onboarding guides with animated spotlight effects.

[![](https://jitpack.io/v/hainguyenduy/StepGuideView.svg)](https://jitpack.io/#hainguyenduy/StepGuideView)
[![API](https://img.shields.io/badge/API-24%2B-brightgreen.svg)](https://android-arsenal.com/api?level=24)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

---

## Demo



<img src="demo/demo.gif" width="300"/>



---

## Features

- Animated spotlight that highlights any target view
- Pulsing inner circle to draw user attention
- Smooth collapse/expand transition between steps
- Supports both `String` and `@StringRes` for title and description
- RTL language support
- Fully customizable: overlay color, text color, text size, animation duration
- Callback for each step change and guide completion
- Simple one-line usage with `vararg` support

---

## Installation

**Step 1.** Add JitPack to your `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

**Step 2.** Add the dependency in your `build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.github.hainguyenduy:StepGuideView:v1.0.0")
}
```

---

## Usage

### 1. Add to layout

Place `GuideView` as the **last child** of a `FrameLayout` so it overlays all other views:

```xml
<FrameLayout
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <!-- Your screen content -->

    <com.hainguyenduy.stepguideview.GuideView
        android:id="@+id/guideView"
        android:layout_width="match_parent"
        android:layout_height="match_parent" />

</FrameLayout>
```

### 2. Start the guide

```kotlin
val guideView = findViewById<GuideView>(R.id.guideView)

guideView.show(
    GuideStep(
        targetView = btnProfile,
        titleRes = R.string.guide_profile_title,
        descriptionRes = R.string.guide_profile_desc
    ),
    GuideStep(
        targetView = btnSettings,
        title = "Settings",
        description = "Customize the app here.",
        onTargetClick = { openSettings() }
    )
)
```

### 3. Listen for events

```kotlin
guideView.setOnGuideFinishedListener {
    // All steps completed
}

guideView.setOnStepChangedListener { index, step ->
    // Called each time a new step is shown
}
```

### 4. Dismiss programmatically

```kotlin
guideView.dismiss()
```

---

## Customization

```kotlin
guideView.overlayColor = Color.parseColor("#CC000000")        // dim overlay color
guideView.titleTextColor = Color.WHITE                        // title text color
guideView.descriptionTextColor = Color.parseColor("#CCFFFFFF") // description text color
guideView.pulseDuration = 1000L                               // spotlight pulse speed (ms)
guideView.transitionDuration = 300L                           // step transition speed (ms)

guideView.setTitleTextSize(16f)        // in SP
guideView.setDescriptionTextSize(13f)  // in SP
```

---

## GuideStep

| Parameter | Type | Required | Description |
|---|---|---|---|
| `targetView` | `View` | Yes | The view to highlight |
| `title` | `String` | Yes* | Title text |
| `titleRes` | `@StringRes Int` | Yes* | Title from string resource |
| `description` | `String` | Yes* | Description text |
| `descriptionRes` | `@StringRes Int` | Yes* | Description from string resource |
| `onTargetClick` | `() -> Unit` | No | Callback when user taps the target view |

*Use either the `String` or `@StringRes` constructor.

---

## Requirements

- Android API 24+ (Android 7.0)
- Kotlin

---

## License

```
MIT License

Copyright (c) 2025 Hai Nguyen Duy

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```
