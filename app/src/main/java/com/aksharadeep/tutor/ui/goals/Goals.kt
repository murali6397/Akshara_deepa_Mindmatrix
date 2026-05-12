package com.aksharadeep.tutor.ui.goals

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewModelScope
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.aksharadeep.tutor.databinding.FragmentGoalsBinding
import com.aksharadeep.tutor.data.repository.DailyGoalRepository
import com.aksharadeep.tutor.data.repository.PreferencesRepository
import com.aksharadeep.tutor.work.DailyReminderWorker
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import android.content.Context
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel class GoalsViewModel @Inject constructor(
    private val dailyGoalRepository: DailyGoalRepository,
    private val preferencesRepository: PreferencesRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    val uiState: StateFlow<GoalsUiState> = combine(
        dailyGoalRepository.getDailyGoal(),
        preferencesRepository.dailyGoal
    ) { daily, target ->
        GoalsUiState(
            dailyGoalProgress = daily?.completedChapters ?: 0,
            dailyGoalTarget = daily?.targetChapters ?: target,
            isGoalMet = daily?.isGoalMet ?: false,
            isLoading = false
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GoalsUiState())

    fun setDailyGoal(target: Int) {
        viewModelScope.launch {
            preferencesRepository.setDailyGoal(target)
            dailyGoalRepository.createDailyGoal(targetChapters = target)
            scheduleDailyReminder()
        }
    }

    private fun scheduleDailyReminder() {
        val now = Calendar.getInstance()
        val targetTime = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 18)   // 6 PM daily
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (before(now)) add(Calendar.DAY_OF_YEAR, 1)
        }
        val initialDelay = targetTime.timeInMillis - now.timeInMillis

        val request = PeriodicWorkRequestBuilder<DailyReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .addTag(DailyReminderWorker.WORK_TAG)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            DailyReminderWorker.WORK_TAG,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }
}

data class GoalsUiState(
    val dailyGoalProgress: Int = 0,
    val dailyGoalTarget: Int = 3,
    val isGoalMet: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null
)

@AndroidEntryPoint class GoalsFragment : Fragment() {
    private var _b: FragmentGoalsBinding? = null
    private val b get() = _b!!
    private val vm: GoalsViewModel by viewModels()

    private val notifPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) Toast.makeText(context, "Enable notifications in Settings to get daily reminders", Toast.LENGTH_LONG).show()
    }

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentGoalsBinding.inflate(i, c, false)
        return b.root
    }

    override fun onViewCreated(v: View, s: Bundle?) {
        super.onViewCreated(v, s)

        b.btnSaveGoal.setOnClickListener {
            val target = b.sliderGoal.value.toInt()
            vm.setDailyGoal(target)
            Toast.makeText(context, "Daily goal set: $target chapters. Reminder at 6 PM!", Toast.LENGTH_SHORT).show()
            requestNotificationPermission()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.uiState.collect { s ->
                    b.progressDailyGoal.max = s.dailyGoalTarget
                    b.progressDailyGoal.setProgress(s.dailyGoalProgress, true)
                    b.tvDailyGoalProgress.text = "${s.dailyGoalProgress} of ${s.dailyGoalTarget} chapters completed today"
                    b.tvGoalStatus.text = if (s.isGoalMet) "Goal Met! 🎉 Great work today!" else "Keep learning to reach your goal!"
                    if (!b.sliderGoal.hasFocus()) b.sliderGoal.value = s.dailyGoalTarget.toFloat()
                }
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
