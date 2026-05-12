package com.aksharadeep.tutor.ui

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.aksharadeep.tutor.R
import com.aksharadeep.tutor.databinding.ActivityMainBinding
import com.aksharadeep.tutor.data.repository.*
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    @Inject lateinit var preferencesRepository: PreferencesRepository
    @Inject lateinit var subjectRepository: SubjectRepository
    @Inject lateinit var chapterRepository: ChapterRepository
    @Inject lateinit var questionRepository: QuestionRepository
    @Inject lateinit var dailyGoalRepository: DailyGoalRepository
    @Inject lateinit var firestoreSync: FirestoreSync
    @Inject lateinit var authRepository: AuthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupNavigation()
    }

    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        lifecycleScope.launch {
            // Route first — login screen appears immediately without waiting for seeding
            val isLoggedIn = authRepository.isLoggedIn || preferencesRepository.isGuestMode.first()
            val onboardingDone = preferencesRepository.onboardingDone.first()
            val currentDest = navController.currentDestination?.id

            if (!isLoggedIn) {
                if (currentDest != R.id.loginFragment) navController.navigate(R.id.loginFragment)
            } else if (!onboardingDone) {
                if (currentDest == R.id.loginFragment || currentDest == R.id.onboardingFragment)
                    navController.navigate(R.id.onboardingFragment)
            } else {
                if (currentDest == R.id.loginFragment || currentDest == R.id.onboardingFragment)
                    navController.navigate(R.id.dashboardFragment)
            }

            // Seed and sync run in background after routing — never block the UI
            launch {
                subjectRepository.initializeDefaultSubjects()
                chapterRepository.initializeDefaultChapters()
                questionRepository.initializeDefaultQuestions()
                dailyGoalRepository.createDailyGoal(preferencesRepository.dailyGoal.first())
                firestoreSync.syncIfNeeded()
            }
        }

        binding.bottomNavigation.setupWithNavController(navController)
        navController.addOnDestinationChangedListener { _, dest, _ ->
            val hideOnScreens = setOf(
                R.id.loginFragment, R.id.onboardingFragment,
                R.id.quizFragment, R.id.quizResultFragment, R.id.summaryFragment
            )
            binding.bottomNavigation.visibility =
                if (dest.id in hideOnScreens) View.GONE else View.VISIBLE
        }
    }

    override fun onSupportNavigateUp(): Boolean = navController.navigateUp() || super.onSupportNavigateUp()
}
