package com.classproject.academic_companion.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.classproject.academic_companion.R

/**
 * Teacher landing screen for quick class controls and daily summary.
 */
class TeacherDashboardFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_teacher_dashboard, container, false)
}

