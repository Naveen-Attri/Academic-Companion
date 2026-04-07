package com.classproject.academic_companion.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.classproject.academic_companion.R
import com.classproject.academic_companion.fragments.AttendanceFragment
import com.classproject.academic_companion.fragments.NoticesFragment
import com.classproject.academic_companion.fragments.ProfileFragment
import com.classproject.academic_companion.fragments.StudentHomeFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

/**
 * Main container for student-specific bottom navigation and fragments.
 */
class StudentMainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_main)

        if (savedInstanceState == null) {
            openFragment(StudentHomeFragment())
        }

        findViewById<BottomNavigationView>(R.id.bottomNavStudent)
            .setOnItemSelectedListener { item ->
                when (item.itemId) {
                    R.id.menuStudentHome -> openFragment(StudentHomeFragment())
                    R.id.menuStudentAttendance -> openFragment(AttendanceFragment())
                    R.id.menuStudentNotices -> openFragment(NoticesFragment())
                    R.id.menuStudentProfile -> openFragment(ProfileFragment())
                    else -> false
                }
            }
    }

    private fun openFragment(fragment: Fragment): Boolean {
        supportFragmentManager
            .beginTransaction()
            .replace(R.id.studentFragmentContainer, fragment)
            .commit()
        return true
    }
}

