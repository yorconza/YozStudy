package com.example.yozstudy.ui

import android.os.Bundle
import android.view.ViewGroup
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.yozstudy.R
import com.example.yozstudy.databinding.ActivityStudyPlacesBinding
import com.example.yozstudy.domain.model.PlaceStats
import com.example.yozstudy.util.util
import com.example.yozstudy.viewmodel.PlacesViewModel
import com.example.yozstudy.viewmodel.ServiceLocator
import com.example.yozstudy.viewmodel.StudyViewModelFactory

class StudyPlacesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStudyPlacesBinding

    private val viewModel: PlacesViewModel by viewModels {
        StudyViewModelFactory(ServiceLocator.repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityStudyPlacesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.tvStudyPlacesTitle) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.bottomNavigationPlaces) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val params = v.layoutParams as ViewGroup.MarginLayoutParams
            params.bottomMargin = systemBars.bottom
            v.layoutParams = params
            insets
        }

        setupListeners()
        refreshUi()
    }

    override fun onResume() {
        super.onResume()
        refreshUi()
    }

    private fun setupListeners() {
        binding.btnNavRoutineFromPlaces.setOnClickListener {
            finish()
        }

        binding.btnNavProfileFromPlaces.setOnClickListener {
            util.openActivity(this, ProfileActivity::class.java)
            finish()
        }
    }

    private fun refreshUi() {
        val statsList = viewModel.getPlaceStats()
        val selectedStats = viewModel.getSelectedPlace() ?: statsList.firstOrNull()
        updatePlacesUi(statsList, selectedStats)
    }

    private fun updatePlacesUi(statsList: List<PlaceStats>, selectedStats: PlaceStats?) {
        binding.tvPlacesCount.text = runCatching {
            resources.getQuantityString(
                R.plurals.place_reviews_count,
                statsList.size,
                statsList.size
            )
        }.getOrDefault("${statsList.size} lugares guardados")

        if (selectedStats != null) {
            val place = selectedStats.place
            binding.tvPlaceNameCard.text = place.name


            binding.pbSilence.progress = (selectedStats.averageSilence * 20).toInt()
            binding.pbWifi.progress = (selectedStats.averageWifi * 20).toInt()
            binding.pbComfort.progress = (selectedStats.averageComfort * 20).toInt()
        } else {
            binding.tvPlaceNameCard.text = "Sin lugares registrados"
            binding.pbSilence.progress = 0
            binding.pbWifi.progress = 0
            binding.pbComfort.progress = 0
        }
    }
}