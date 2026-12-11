package com.example.yozstudy.ui

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.toColorInt
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.yozstudy.R
import com.example.yozstudy.domain.model.BlockStatus
import com.example.yozstudy.domain.model.StudyBlockWithDetails
import com.example.yozstudy.ui.adapter.StudyBlockAdapter
import com.example.yozstudy.util.util
import com.example.yozstudy.viewmodel.ServiceLocator.repository
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private enum class StatusFilter { ALL, PENDING, DONE }

    private lateinit var blockAdapter: StudyBlockAdapter
    private var allDetailsList: List<StudyBlockWithDetails> = emptyList()
    private var currentFilter: StatusFilter = StatusFilter.ALL

    private lateinit var tvDateSubtitle: TextView
    private lateinit var btnFilterAll: TextView
    private lateinit var btnFilterPending: TextView
    private lateinit var btnFilterDone: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Standard margin adjustments
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.tvMainTitle)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val bottomNav = findViewById<LinearLayout>(R.id.bottomNavigation)
        ViewCompat.setOnApplyWindowInsetsListener(bottomNav) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val params = v.layoutParams as android.view.ViewGroup.MarginLayoutParams
            params.bottomMargin = systemBars.bottom
            v.layoutParams = params
            insets
        }

        tvDateSubtitle = findViewById(R.id.tvDateSubtitle)

        // 1. Floating button (+) to open the block form
        val btnOpenForm = findViewById<FloatingActionButton>(R.id.btnOpenForm)
        btnOpenForm.setOnClickListener {
            util.openActivity(this, StudyBlocksFormActivity::class.java)
        }

        // 2. "Map" option in the bottom navigation bar
        val btnOpenPlaces = findViewById<TextView>(R.id.btnOpenPlaces)
        btnOpenPlaces.setOnClickListener {
            util.openActivity(this, StudyPlacesActivity::class.java)
        }

        // 3. "Profile" option in the bottom navigation bar
        val btnOpenProfile = findViewById<TextView>(R.id.btnOpenProfile)
        btnOpenProfile.setOnClickListener {
            util.openActivity(this, ProfileActivity::class.java)
        }

        // 4. Status filter buttons (TaskManager style)
        setupStatusFilters()

        // 5. Initialize RecyclerView
        setupMainActivityRecyclerView()
    }

    override fun onResume() {
        super.onResume()
        loadRoutineBlocks()
    }

    private fun setupStatusFilters() {
        btnFilterAll = findViewById(R.id.btnFilterAll)
        btnFilterPending = findViewById(R.id.btnFilterPending)
        btnFilterDone = findViewById(R.id.btnFilterDone)

        btnFilterAll.setOnClickListener {
            currentFilter = StatusFilter.ALL
            applyFilters()
        }

        btnFilterPending.setOnClickListener {
            currentFilter = StatusFilter.PENDING
            applyFilters()
        }

        btnFilterDone.setOnClickListener {
            currentFilter = StatusFilter.DONE
            applyFilters()
        }
    }

    private fun setupMainActivityRecyclerView() {
        blockAdapter = StudyBlockAdapter(emptyList()) { selectedItem ->
            val intent = Intent(this, StudyBlockDetailActivity::class.java).apply {
                putExtra("EXTRA_BLOCK_ID", selectedItem.block.id)
            }
            startActivity(intent)
        }

        val rvStudyBlocks = findViewById<RecyclerView>(R.id.rvStudyBlocks)
        rvStudyBlocks.layoutManager = LinearLayoutManager(this)
        rvStudyBlocks.adapter = blockAdapter
    }

    private fun loadRoutineBlocks() {
        val blocks = repository.getBlocksSync()
        val subjects = repository.getSubjectsSync()
        val places = repository.getPlacesSync()

        allDetailsList = blocks.map { block ->
            StudyBlockWithDetails(
                block = block,
                subject = subjects.firstOrNull { it.id == block.subjectId },
                place = block.placeId?.let { placeId -> places.firstOrNull { it.id == placeId } }
            )
        }

        applyFilters()
    }

    private fun applyFilters() {
        val totalCount = allDetailsList.size
        val pendingCount = allDetailsList.count { it.block.status == BlockStatus.PENDING }
        val doneCount = allDetailsList.count { it.block.status == BlockStatus.DONE }

        val blockLabel = if (totalCount == 1) "block" else "blocks"
        tvDateSubtitle.text = "$totalCount $blockLabel · $pendingCount pending · $doneCount done"

        btnFilterAll.text = "All ($totalCount)"
        btnFilterPending.text = "Pending ($pendingCount)"
        btnFilterDone.text = "Done ($doneCount)"

        updateFilterStyles()

        val filteredList = when (currentFilter) {
            StatusFilter.ALL -> allDetailsList
            StatusFilter.PENDING -> allDetailsList.filter { it.block.status == BlockStatus.PENDING }
            StatusFilter.DONE -> allDetailsList.filter { it.block.status == BlockStatus.DONE }
        }

        blockAdapter.updateData(filteredList)
    }

    private fun updateFilterStyles() {
        val activeColor = "#3F51B5".toColorInt()
        val inactiveColor = "#E8EAF6".toColorInt()

        val buttons = listOf(
            btnFilterAll to (currentFilter == StatusFilter.ALL),
            btnFilterPending to (currentFilter == StatusFilter.PENDING),
            btnFilterDone to (currentFilter == StatusFilter.DONE)
        )

        buttons.forEach { (view, isSelected) ->
            view.backgroundTintList = ColorStateList.valueOf(
                if (isSelected) activeColor else inactiveColor
            )
            view.setTextColor(if (isSelected) Color.WHITE else activeColor)
        }
    }
}