package com.example.yozstudy.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.yozstudy.R
import com.example.yozstudy.domain.model.BlockStatus
import com.example.yozstudy.domain.model.Priority
import com.example.yozstudy.domain.model.StudyBlock
import com.example.yozstudy.domain.model.StudyPlace
import com.example.yozstudy.domain.model.Subject
import com.example.yozstudy.util.util
import com.example.yozstudy.viewmodel.ServiceLocator
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class StudyBlocksFormActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageButton
    private lateinit var tvFormTitle: TextView
    private lateinit var etSearchBlock: EditText
    private lateinit var btnSearch: Button
    private lateinit var etSubject: EditText
    private lateinit var etTopic: EditText
    private lateinit var etDate: EditText
    private lateinit var etTime: EditText
    private lateinit var etDuration: EditText
    private lateinit var rgPriority: RadioGroup
    private lateinit var rbLow: RadioButton
    private lateinit var rbMedium: RadioButton
    private lateinit var rbHigh: RadioButton
    private lateinit var etPlace: EditText
    private lateinit var btnCancel: Button
    private lateinit var btnDelete: Button
    private lateinit var btnSave: Button

    private var currentBlockId: Long? = null
    private val calendar: Calendar = Calendar.getInstance()
    private var selectedStartMillis: Long = System.currentTimeMillis()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_study_blocks_form)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        setupListeners()
        updateDateTimeFields()

        val editingBlockId = intent.getLongExtra("EXTRA_BLOCK_ID", -1L)
        if (editingBlockId != -1L) {
            currentBlockId = editingBlockId
            loadBlockDataIntoForm(editingBlockId)
        } else {
            btnDelete.visibility = View.GONE
            rbMedium.isChecked = true
        }
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        tvFormTitle = findViewById(R.id.tvFormTitle)
        etSearchBlock = findViewById(R.id.etSearchBlock)
        btnSearch = findViewById(R.id.btnSearch)
        etSubject = findViewById(R.id.etSubject)
        etTopic = findViewById(R.id.etTopic)
        etDate = findViewById(R.id.etDate)
        etTime = findViewById(R.id.etTime)
        etDuration = findViewById(R.id.etDuration)
        rgPriority = findViewById(R.id.rgPriority)
        rbLow = findViewById(R.id.rbLow)
        rbMedium = findViewById(R.id.rbMedium)
        rbHigh = findViewById(R.id.rbHigh)
        etPlace = findViewById(R.id.etPlace)
        btnCancel = findViewById(R.id.btnCancel)
        btnDelete = findViewById(R.id.btnDelete)
        btnSave = findViewById(R.id.btnSave)
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }
        btnCancel.setOnClickListener { finish() }

        etDate.setOnClickListener { showDatePicker() }
        etTime.setOnClickListener { showTimePicker() }

        btnSearch.setOnClickListener {
            val query = etSearchBlock.text.toString().trim()
            if (query.isNotEmpty()) {
                searchBlock(query)
            } else {
                Toast.makeText(this, "Ingrese un ID o tema para buscar", Toast.LENGTH_SHORT).show()
            }
        }

        btnSave.setOnClickListener {
            if (currentBlockId == null) {
                saveNewBlock()
            } else {
                util.showDialogCondition(
                    this,
                    "Actualizar bloque",
                    "¿Desea guardar los cambios en este bloque de estudio?"
                ) {
                    updateExistingBlock()
                }
            }
        }

        btnDelete.setOnClickListener {
            if (currentBlockId != null) {
                util.showDialogCondition(
                    this,
                    "Eliminar bloque",
                    "¿Está seguro de que desea eliminar este bloque de estudio?"
                ) {
                    deleteBlock()
                }
            }
        }
    }

    private fun showDatePicker() {
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                selectedStartMillis = calendar.timeInMillis
                updateDateTimeFields()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTimePicker() {
        TimePickerDialog(
            this,
            { _, hourOfDay, minute ->
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                calendar.set(Calendar.MINUTE, minute)
                selectedStartMillis = calendar.timeInMillis
                updateDateTimeFields()
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true
        ).show()
    }

    private fun updateDateTimeFields() {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        etDate.setText(dateFormat.format(calendar.time))
        etTime.setText(timeFormat.format(calendar.time))
    }

    private fun searchBlock(query: String) {
        val repository = ServiceLocator.repository
        val queryLong = query.toLongOrNull()

        val foundBlock = if (queryLong != null) {
            repository.getBlockSync(queryLong)
        } else {
            repository.getBlocksSync().find { block ->
                block.topic.contains(query, ignoreCase = true)
            }
        }

        if (foundBlock != null) {
            loadBlockDataIntoForm(foundBlock.id)
            Toast.makeText(this, "Bloque cargado (ID: ${foundBlock.id})", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "No se encontró ningún bloque con: $query", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadBlockDataIntoForm(id: Long) {
        val repository = ServiceLocator.repository
        val block = repository.getBlockSync(id) ?: return

        val subjectName = repository.getSubjectsSync()
            .find { it.id == block.subjectId }?.name ?: ""

        val placeName = block.placeId?.let { placeId ->
            repository.getPlaceSync(placeId)?.name
        } ?: ""

        currentBlockId = block.id
        etSubject.setText(subjectName)
        etTopic.setText(block.topic)
        etDuration.setText(block.durationMinutes.toString())
        etPlace.setText(placeName)

        selectedStartMillis = block.startAtMillis
        calendar.timeInMillis = selectedStartMillis
        updateDateTimeFields()

        when (block.priority) {
            Priority.LOW -> rbLow.isChecked = true
            Priority.MEDIUM -> rbMedium.isChecked = true
            Priority.HIGH -> rbHigh.isChecked = true
        }

        tvFormTitle.text = "Edit Block #${block.id}"
        btnSave.text = "Update"
        btnDelete.visibility = View.VISIBLE
    }

    private fun saveNewBlock() {
        val subjectText = etSubject.text.toString().trim()
        val topicText = etTopic.text.toString().trim()
        val durationStr = etDuration.text.toString().trim()
        val placeText = etPlace.text.toString().trim()

        if (subjectText.isEmpty() || topicText.isEmpty() || durationStr.isEmpty()) {
            Toast.makeText(this, "Complete materia, tema y duración", Toast.LENGTH_SHORT).show()
            return
        }

        val duration = durationStr.toIntOrNull()
        if (duration == null || duration <= 0) {
            Toast.makeText(this, "Ingrese una duración válida en minutos", Toast.LENGTH_SHORT).show()
            return
        }

        val repository = ServiceLocator.repository

        val existingSubject = repository.getSubjectsSync()
            .find { it.name.equals(subjectText, ignoreCase = true) }
        val subjectId = existingSubject?.id ?: repository.addSubjectSync(
            Subject(id = 0L, name = subjectText, colorArgb = android.graphics.Color.parseColor("#3F51B5"))
        )

        val selectedPlaceId = if (placeText.isNotEmpty()) {
            val existingPlace = repository.getPlacesSync()
                .find { it.name.equals(placeText, ignoreCase = true) }
            existingPlace?.id ?: repository.addPlaceSync(
                StudyPlace(id = 0L, name = placeText, address = "", latitude = 0.0, longitude = 0.0)
            )
        } else {
            null
        }

        val selectedPriority = when (rgPriority.checkedRadioButtonId) {
            R.id.rbLow -> Priority.LOW
            R.id.rbMedium -> Priority.MEDIUM
            else -> Priority.HIGH
        }

        val newBlock = StudyBlock(
            id = 0L,
            subjectId = subjectId,
            topic = topicText,
            startAtMillis = selectedStartMillis,
            durationMinutes = duration,
            priority = selectedPriority,
            status = BlockStatus.PENDING,
            placeId = selectedPlaceId
        )

        val generatedId = repository.addBlockSync(newBlock)
        Toast.makeText(this, "Bloque guardado con ID: $generatedId", Toast.LENGTH_LONG).show()
        finish()
    }

    private fun updateExistingBlock() {
        val id = currentBlockId ?: return
        val subjectText = etSubject.text.toString().trim()
        val topicText = etTopic.text.toString().trim()
        val durationStr = etDuration.text.toString().trim()
        val placeText = etPlace.text.toString().trim()

        if (subjectText.isEmpty() || topicText.isEmpty() || durationStr.isEmpty()) {
            Toast.makeText(this, "Complete materia, tema y duración", Toast.LENGTH_SHORT).show()
            return
        }

        val duration = durationStr.toIntOrNull()
        if (duration == null || duration <= 0) {
            Toast.makeText(this, "Ingrese una duración válida en minutos", Toast.LENGTH_SHORT).show()
            return
        }

        val repository = ServiceLocator.repository
        val existingBlock = repository.getBlockSync(id)

        val existingSubject = repository.getSubjectsSync()
            .find { it.name.equals(subjectText, ignoreCase = true) }
        val subjectId = existingSubject?.id ?: repository.addSubjectSync(
            Subject(id = 0L, name = subjectText, colorArgb = android.graphics.Color.parseColor("#3F51B5"))
        )

        val selectedPlaceId = if (placeText.isNotEmpty()) {
            val existingPlace = repository.getPlacesSync()
                .find { it.name.equals(placeText, ignoreCase = true) }
            existingPlace?.id ?: repository.addPlaceSync(
                StudyPlace(id = 0L, name = placeText, address = "", latitude = 0.0, longitude = 0.0)
            )
        } else {
            null
        }

        val selectedPriority = when (rgPriority.checkedRadioButtonId) {
            R.id.rbLow -> Priority.LOW
            R.id.rbMedium -> Priority.MEDIUM
            else -> Priority.HIGH
        }

        val updatedBlock = StudyBlock(
            id = id,
            subjectId = subjectId,
            topic = topicText,
            startAtMillis = selectedStartMillis,
            durationMinutes = duration,
            priority = selectedPriority,
            status = existingBlock?.status ?: BlockStatus.PENDING,
            placeId = selectedPlaceId,
            photoUri = existingBlock?.photoUri
        )

        repository.updateBlockSync(updatedBlock)
        Toast.makeText(this, "Bloque actualizado con éxito", Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun deleteBlock() {
        val id = currentBlockId ?: return
        ServiceLocator.repository.deleteBlockSync(blockId = id)
        Toast.makeText(this, "Bloque eliminado", Toast.LENGTH_SHORT).show()
        finish()
    }
}