package com.simats.residuesafe.utils

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {
    fun calculateAge(dob: String): String {
        return try {
            val formats = listOf("dd/MM/yyyy", "yyyy-MM-dd", "dd-MM-yyyy")
            var birthDate: Date? = null
            
            for (format in formats) {
                try {
                    val sdf = SimpleDateFormat(format, Locale.getDefault())
                    birthDate = sdf.parse(dob)
                    if (birthDate != null) break
                } catch (e: Exception) {}
            }
            
            if (birthDate == null) return dob
            
            val today = Calendar.getInstance()
            val birth = Calendar.getInstance()
            birth.time = birthDate
            
            var age = today.get(Calendar.YEAR) - birth.get(Calendar.YEAR)
            if (today.get(Calendar.DAY_OF_YEAR) < birth.get(Calendar.DAY_OF_YEAR)) {
                age--
            }
            
            if (age < 0) return "0 years"
            "$age years"
        } catch (e: Exception) {
            dob
        }
    }
}
