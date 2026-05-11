package com.example.complaintapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.complaintapp.databinding.ActivityDetailBinding
import java.text.SimpleDateFormat
import java.util.*

class DetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val complaint = intent.getSerializableExtra("complaint") as? Complaint

        complaint?.let {
            binding.tvDetailTitle.text = it.complaintTitle
            binding.tvDetailStudentName.text = "Student: ${it.studentName}"
            binding.tvDetailRollNumber.text = "Roll No: ${it.rollNumber}"
            binding.tvDetailCategory.text = "Category: ${it.category}"
            binding.tvDetailPriority.text = "Priority: ${it.priority}"
            binding.tvDetailStatus.text = "Status: ${it.status}"
            
            val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            binding.tvDetailDate.text = "Date: ${sdf.format(Date(it.date))}"
            
            binding.tvDetailDescription.text = it.description
        }

        binding.btnBack.setOnClickListener {
            finish()
        }
    }
}