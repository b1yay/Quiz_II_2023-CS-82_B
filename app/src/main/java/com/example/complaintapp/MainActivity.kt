package com.example.complaintapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.complaintapp.databinding.ActivityMainBinding
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val database = FirebaseDatabase.getInstance()
    private val complaintsRef = database.getReference("complaints")
    private lateinit var adapter: ComplaintAdapter
    private val complaintList = mutableListOf<Complaint>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSpinners()
        setupRecyclerView()
        fetchComplaints()

        binding.btnSubmit.setOnClickListener {
            submitComplaint()
        }
    }

    private fun setupSpinners() {
        val categories = arrayOf("IT", "Library", "Transport", "Hostel", "Accounts", "Examination", "Cafeteria", "Administration")
        val priorities = arrayOf("Low", "Medium", "High", "Urgent")

        val catAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = catAdapter

        val prioAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, priorities)
        prioAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerPriority.adapter = prioAdapter
    }

    private fun setupRecyclerView() {
        adapter = ComplaintAdapter(complaintList) { complaint ->
            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("complaint", complaint)
            startActivity(intent)
        }
        binding.rvComplaints.layoutManager = LinearLayoutManager(this)
        binding.rvComplaints.adapter = adapter
    }

    private fun submitComplaint() {
        val name = binding.etStudentName.text.toString().trim()
        val roll = binding.etRollNumber.text.toString().trim()
        val title = binding.etComplaintTitle.text.toString().trim()
        val category = binding.spinnerCategory.selectedItem?.toString() ?: ""
        val priority = binding.spinnerPriority.selectedItem?.toString() ?: ""
        val description = binding.etDescription.text.toString().trim()

        if (name.isEmpty() || roll.isEmpty() || title.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val id = complaintsRef.push().key ?: return
        val complaint = Complaint(
            id = id,
            studentName = name,
            rollNumber = roll,
            complaintTitle = title,
            category = category,
            priority = priority,
            description = description,
            status = "Pending",
            date = System.currentTimeMillis()
        )

        complaintsRef.child(id).setValue(complaint)
            .addOnSuccessListener {
                Toast.makeText(this, "Complaint submitted successfully", Toast.LENGTH_SHORT).show()
                clearFields()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun fetchComplaints() {
        // Realtime Database doesn't have native "orderBy descending" for multiple items easily in the client without a custom key,
        // but we can sort the list manually once we get the data.
        complaintsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                complaintList.clear()
                for (postSnapshot in snapshot.children) {
                    val complaint = postSnapshot.getValue(Complaint::class.java)
                    if (complaint != null) {
                        complaintList.add(complaint)
                    }
                }
                
                // Sort by date descending
                complaintList.sortByDescending { it.date }
                
                adapter.updateList(complaintList)

                if (complaintList.isEmpty()) {
                    binding.tvEmpty.visibility = View.VISIBLE
                } else {
                    binding.tvEmpty.visibility = View.GONE
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Database error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun clearFields() {
        binding.etStudentName.text.clear()
        binding.etRollNumber.text.clear()
        binding.etComplaintTitle.text.clear()
        binding.etDescription.text.clear()
        binding.spinnerCategory.setSelection(0)
        binding.spinnerPriority.setSelection(0)
    }
}