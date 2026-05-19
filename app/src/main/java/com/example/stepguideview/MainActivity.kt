package com.example.stepguideview

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.hainguyenduy.stepguideview.GuideView
import com.hainguyenduy.stepguideview.model.GuideStep

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val guideView = findViewById<GuideView>(R.id.guideView)
        val btnProfile = findViewById<Button>(R.id.btnProfile)
        val btnNotification = findViewById<Button>(R.id.btnNotification)
        val cardFeature = findViewById<CardView>(R.id.cardFeature)
        val btnSearch = findViewById<Button>(R.id.btnSearch)
        val btnSettings = findViewById<Button>(R.id.btnSettings)
        val btnStartGuide = findViewById<Button>(R.id.btnStartGuide)

        guideView.setOnGuideFinishedListener {
            Toast.makeText(this, "Guide completed!", Toast.LENGTH_SHORT).show()
        }

        guideView.setOnStepChangedListener { index, step ->
            Toast.makeText(this, "Step ${index + 1}: ${step.title}", Toast.LENGTH_SHORT).show()
        }

        btnStartGuide.setOnClickListener {
            guideView.show(
                GuideStep(
                    targetView = btnProfile,
                    titleRes = R.string.guide_profile_title,
                    descriptionRes = R.string.guide_profile_desc,
                    onTargetClick = {
                        Toast.makeText(this, "Open profile", Toast.LENGTH_SHORT).show()
                    }
                ),
                GuideStep(
                    targetView = btnNotification,
                    titleRes = R.string.guide_notification_title,
                    descriptionRes = R.string.guide_notification_desc
                ),
                GuideStep(
                    targetView = cardFeature,
                    titleRes = R.string.guide_card_title,
                    descriptionRes = R.string.guide_card_desc
                ),
                GuideStep(
                    targetView = btnSearch,
                    titleRes = R.string.guide_search_title,
                    descriptionRes = R.string.guide_search_desc
                ),
                GuideStep(
                    targetView = btnSettings,
                    titleRes = R.string.guide_settings_title,
                    descriptionRes = R.string.guide_settings_desc,
                    onTargetClick = {
                        Toast.makeText(this, "Open settings", Toast.LENGTH_SHORT).show()
                    }
                )
            )
        }
    }
}
