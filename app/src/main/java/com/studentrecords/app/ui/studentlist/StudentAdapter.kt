package com.studentrecords.app.ui.studentlist

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.studentrecords.app.R
import com.studentrecords.app.data.model.Student
import com.studentrecords.app.databinding.ItemStudentBinding

class StudentAdapter(
    private val onItemClick: (Student) -> Unit,
    private val onDeleteClick: (Student) -> Unit
) : ListAdapter<Student, StudentAdapter.StudentViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentViewHolder {
        val binding = ItemStudentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return StudentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StudentViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class StudentViewHolder(private val binding: ItemStudentBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(student: Student) {
            binding.tvStudentName.text = student.getFullName()
            binding.tvStudentId.text   = "ID: ${student.studentId}"
            binding.tvCourse.text      = student.course
            binding.tvGpa.text         = "GPA: ${String.format("%.2f", student.gpa)}"
            binding.tvStatus.text      = student.status

            val statusColor = when (student.status) {
                "Active"    -> R.color.status_active
                "Inactive"  -> R.color.status_inactive
                "Graduated" -> R.color.status_graduated
                else        -> R.color.status_active
            }
            binding.tvStatus.setTextColor(binding.root.context.getColor(statusColor))

            Glide.with(binding.root.context)
                .load(student.profileImageUrl.takeIf { it.isNotEmpty() })
                .placeholder(R.drawable.ic_student_placeholder)
                .error(R.drawable.ic_student_placeholder)
                .circleCrop()
                .into(binding.ivStudentPhoto)

            binding.root.setOnClickListener { onItemClick(student) }
            binding.btnDelete.setOnClickListener { onDeleteClick(student) }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Student>() {
            override fun areItemsTheSame(old: Student, new: Student) = old.id == new.id
            override fun areContentsTheSame(old: Student, new: Student) = old == new
        }
    }
}
