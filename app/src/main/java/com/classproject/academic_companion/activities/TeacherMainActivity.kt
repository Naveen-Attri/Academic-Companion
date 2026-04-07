package com.classproject.academic_companion.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.classproject.academic_companion.R
import com.classproject.academic_companion.fragments.AnalyticsFragment
import com.classproject.academic_companion.fragments.StudentsFragment
import com.classproject.academic_companion.fragments.TeacherDashboardFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

/**
 * Main container for teacher-specific bottom navigation and fragments.
 */
class TeacherMainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_teacher_main)

        if (savedInstanceState == null) {
            openFragment(TeacherDashboardFragment())
        }

        findViewById<BottomNavigationView>(R.id.bottomNavTeacher)
            .setOnItemSelectedListener { item ->
                when (item.itemId) {
                    R.id.menuTeacherDashboard -> openFragment(TeacherDashboardFragment())
                    R.id.menuTeacherAnalytics -> openFragment(AnalyticsFragment())
                    R.id.menuTeacherStudents -> openFragment(StudentsFragment())
                    else -> false
                }
            }
    }

    private fun openFragment(fragment: Fragment): Boolean {
        supportFragmentManager
            .beginTransaction()
            .replace(R.id.teacherFragmentContainer, fragment)
            .commit()
        return true
    }
}

