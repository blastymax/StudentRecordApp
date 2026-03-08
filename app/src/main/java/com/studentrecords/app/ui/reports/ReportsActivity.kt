package com.studentrecords.app.ui.reports

import android.graphics.Color
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.utils.ColorTemplate
import com.studentrecords.app.databinding.ActivityReportsBinding
import com.studentrecords.app.utils.toast

class ReportsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReportsBinding
    private val viewModel: ReportsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReportsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Reports & Statistics"

        observeViewModel()
        viewModel.loadStudents()

        binding.btnExportCsv.setOnClickListener { exportToCsv() }
    }

    private fun observeViewModel() {
        viewModel.loading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.students.observe(this) {
            updateStats()
            setupPieChart()
            setupGpaChart()
        }
    }

    private fun updateStats() {
        binding.tvTotalStudents.text = viewModel.totalCount.toString()
        binding.tvActiveStudents.text = viewModel.activeCount.toString()
        binding.tvInactiveStudents.text = viewModel.inactiveCount.toString()
        binding.tvGraduatedStudents.text = viewModel.graduatedCount.toString()
        binding.tvAverageGpa.text = String.format("%.2f", viewModel.averageGpa)
    }

    private fun setupPieChart() {
        val entries = listOf(
            PieEntry(viewModel.activeCount.toFloat(), "Active"),
            PieEntry(viewModel.inactiveCount.toFloat(), "Inactive"),
            PieEntry(viewModel.graduatedCount.toFloat(), "Graduated")
        ).filter { it.value > 0 }

        if (entries.isEmpty()) return

        val dataSet = PieDataSet(entries, "Student Status").apply {
            colors = listOf(
                Color.parseColor("#4CAF50"),
                Color.parseColor("#F44336"),
                Color.parseColor("#2196F3")
            )
            valueTextColor = Color.WHITE
            valueTextSize = 14f
        }

        binding.pieChart.apply {
            data = PieData(dataSet)
            description.isEnabled = false
            isDrawHoleEnabled = true
            holeRadius = 40f
            setHoleColor(Color.TRANSPARENT)
            legend.isEnabled = true
            animateY(800)
            invalidate()
        }
    }

    private fun setupGpaChart() {
        val dist = viewModel.getGpaDistribution()
        val entries = dist.map { (label, count) -> PieEntry(count.toFloat(), label) }
            .filter { it.value > 0 }
        if (entries.isEmpty()) return

        val dataSet = PieDataSet(entries, "GPA Distribution").apply {
            colors = ColorTemplate.MATERIAL_COLORS.toList()
            valueTextColor = Color.WHITE
            valueTextSize = 12f
        }
        binding.gpaChart.apply {
            data = PieData(dataSet)
            description.isEnabled = false
            isDrawHoleEnabled = true
            holeRadius = 40f
            setHoleColor(Color.TRANSPARENT)
            animateY(800)
            invalidate()
        }
    }

    private fun exportToCsv() {
        val students = viewModel.students.value ?: emptyList()
        if (students.isEmpty()) { toast("No students to export"); return }

        val sb = StringBuilder()
        sb.appendLine("ID,First Name,Last Name,Email,Phone,DOB,Gender,Course,Department,Year,GPA,Status,Enrollment Date")
        students.forEach { s ->
            sb.appendLine("${s.studentId},${s.firstName},${s.lastName},${s.email},${s.phone},${s.dateOfBirth},${s.gender},${s.course},${s.department},${s.year},${s.gpa},${s.status},${s.enrollmentDate}")
        }

        try {
            val fileName = "students_${System.currentTimeMillis()}.csv"
            val file = java.io.File(getExternalFilesDir(null), fileName)
            file.writeText(sb.toString())

            val uri = androidx.core.content.FileProvider.getUriForFile(
                this, "${packageName}.provider", file
            )
            val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(android.content.Intent.EXTRA_STREAM, uri)
                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(android.content.Intent.createChooser(intent, "Export CSV"))
        } catch (e: Exception) {
            toast("Export failed: ${e.message}")
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> { onBackPressedDispatcher.onBackPressed(); true }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
