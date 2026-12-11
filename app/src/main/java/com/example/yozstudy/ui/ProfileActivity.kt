package com.example.yozstudy.ui

import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.yozstudy.R
import com.example.yozstudy.util.util
import com.example.yozstudy.viewmodel.ServiceLocator.repository

class ProfileActivity : AppCompatActivity() {

    private lateinit var tvProfileName: TextView
    private lateinit var tvProfileBlocks: TextView
    private lateinit var tvProfilePlace: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.tvProfileHeaderTitle)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val bottomNav = findViewById<LinearLayout>(R.id.bottomNavigationProfile)
        ViewCompat.setOnApplyWindowInsetsListener(bottomNav) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val params = v.layoutParams as android.view.ViewGroup.MarginLayoutParams
            params.bottomMargin = systemBars.bottom
            v.layoutParams = params
            insets
        }

        tvProfileName = findViewById(R.id.tvProfileName)
        tvProfileBlocks = findViewById(R.id.tvProfileBlocks)
        tvProfilePlace = findViewById(R.id.tvProfilePlace)

        findViewById<TextView>(R.id.btnNavRoutineFromProfile).setOnClickListener {
            finish()
        }

        findViewById<TextView>(R.id.btnNavPlacesFromProfile).setOnClickListener {
            util.openActivity(this, StudyPlacesActivity::class.java)
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        val blocks = repository.getBlocksSync()
        val places = repository.getPlacesSync()

        val placeName = blocks
            .mapNotNull { it.placeId }
            .firstOrNull()
            ?.let { id -> places.firstOrNull { it.id == id }?.name }
            ?: places.firstOrNull()?.name
            ?: "Sin lugar"

        tvProfileName.text = ""
        tvProfileBlocks.text = "Bloques: ${blocks.size}"
        tvProfilePlace.text = "Lugar: $placeName"
    }
}