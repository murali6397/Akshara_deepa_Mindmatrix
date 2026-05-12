package com.aksharadeep.tutor.ui.auth

import android.app.Activity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.fragment.findNavController
import com.aksharadeep.tutor.R
import com.aksharadeep.tutor.data.repository.AuthRepository
import com.aksharadeep.tutor.data.repository.ChapterRepository
import com.aksharadeep.tutor.data.repository.DailyGoalRepository
import com.aksharadeep.tutor.data.repository.PreferencesRepository
import com.aksharadeep.tutor.data.repository.QuizResultRepository
import com.aksharadeep.tutor.databinding.FragmentProfileBinding
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val userName: String = "Student",
    val userEmail: String = "",
    val isAnonymous: Boolean = true,
    val streakDays: Int = 0,
    val chaptersCompleted: Int = 0,
    val totalChapters: Int = 0,
    val avgScore: Int = 0,
    val dailyGoalTarget: Int = 3
)

@HiltViewModel class ProfileViewModel @Inject constructor(
    val authRepository: AuthRepository,
    private val preferencesRepository: PreferencesRepository,
    private val chapterRepository: ChapterRepository,
    private val quizResultRepository: QuizResultRepository,
    private val dailyGoalRepository: DailyGoalRepository
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = combine(
        preferencesRepository.streakCount,
        chapterRepository.getCompletedChaptersCount(),
        chapterRepository.getTotalChaptersCount(),
        quizResultRepository.getAllQuizResults(),
        dailyGoalRepository.getDailyGoal()
    ) { streak, completed, total, results, goal ->
        val avg = if (results.isNotEmpty()) results.map { it.percentage }.average().toInt() else 0
        ProfileUiState(
            userName = authRepository.userName,
            userEmail = authRepository.userEmail,
            isAnonymous = authRepository.isAnonymous,
            streakDays = streak,
            chaptersCompleted = completed,
            totalChapters = total,
            avgScore = avg,
            dailyGoalTarget = goal?.targetChapters ?: 3
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProfileUiState())

    fun saveGoal(target: Int) {
        viewModelScope.launch {
            preferencesRepository.setDailyGoal(target)
            dailyGoalRepository.createDailyGoal(target)
        }
    }

    fun signOut() {
        viewModelScope.launch {
            preferencesRepository.setGuestMode(false)
            authRepository.signOut()
        }
    }

    suspend fun linkGoogle(idToken: String): Result<*> =
        authRepository.signInWithGoogle(idToken)
}

@AndroidEntryPoint class ProfileFragment : Fragment() {
    private var _b: FragmentProfileBinding? = null
    private val b get() = _b!!
    private val vm: ProfileViewModel by viewModels()

    private val googleLinkLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            try {
                val account = GoogleSignIn.getSignedInAccountFromIntent(result.data).getResult(ApiException::class.java)
                account.idToken?.let { token ->
                    viewLifecycleOwner.lifecycleScope.launch {
                        vm.linkGoogle(token)
                            .onSuccess { Toast.makeText(requireContext(), "Google account linked!", Toast.LENGTH_SHORT).show() }
                            .onFailure { Toast.makeText(requireContext(), it.message, Toast.LENGTH_LONG).show() }
                    }
                }
            } catch (e: ApiException) { Toast.makeText(requireContext(), "Error: ${e.statusCode}", Toast.LENGTH_SHORT).show() }
        }
    }

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentProfileBinding.inflate(i, c, false); return b.root
    }

    override fun onViewCreated(v: View, s: Bundle?) {
        super.onViewCreated(v, s)

        b.btnSaveGoal.setOnClickListener {
            vm.saveGoal(b.sliderGoal.value.toInt())
            Toast.makeText(requireContext(), "Goal saved!", Toast.LENGTH_SHORT).show()
        }

        b.btnUpgradeToGoogle.setOnClickListener {
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail().requestProfile().build()
            googleLinkLauncher.launch(GoogleSignIn.getClient(requireActivity(), gso).signInIntent)
        }

        b.btnSignOut.setOnClickListener {
            vm.signOut()
            findNavController().navigate(
                R.id.loginFragment,
                null,
                androidx.navigation.NavOptions.Builder()
                    .setPopUpTo(R.id.dashboardFragment, true)
                    .build()
            )
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.uiState.collect { state ->
                    val initial = state.userName.firstOrNull()?.uppercase() ?: "S"
                    b.tvAvatar.text = initial
                    b.tvUserName.text = state.userName
                    b.tvUserEmail.text = state.userEmail.ifEmpty { "No email (Guest)" }
                    b.chipAuthType.text = if (state.isAnonymous) "Guest Mode" else "Google Account"
                    b.btnUpgradeToGoogle.visibility = if (state.isAnonymous) View.VISIBLE else View.GONE
                    b.tvStatStreak.text = "${state.streakDays}"
                    b.tvStatChapters.text = "${state.chaptersCompleted}/${state.totalChapters}"
                    b.tvStatAvgScore.text = "${state.avgScore}%"
                    if (!b.sliderGoal.hasFocus()) b.sliderGoal.value = state.dailyGoalTarget.toFloat()
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
