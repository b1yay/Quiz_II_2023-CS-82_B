package com.example.complaintapp

import java.io.Serializable

data class Complaint(
    val id: String = "",
    val studentName: String = "",
    val rollNumber: String = "",
    val complaintTitle: String = "",
    val category: String = "",
    val priority: String = "",
    val description: String = "",
    val status: String = "Pending",
    val date: Long = System.currentTimeMillis()
) : Serializable