package com.aksharadeep.tutor.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.aksharadeep.tutor.R
import com.aksharadeep.tutor.data.repository.ChapterRepository
import com.aksharadeep.tutor.data.repository.DailyGoalRepository
import com.aksharadeep.tutor.data.repository.PreferencesRepository
import com.aksharadeep.tutor.data.repository.QuizResultRepository
import com.aksharadeep.tutor.domain.model.QuizResult
import com.aksharadeep.tutor.databinding.FragmentDashboardBinding
import com.aksharadeep.tutor.databinding.ItemChapterBinding
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class RecentQuizDisplay(val result: QuizResult, val chapterName: String)

@HiltViewModel class DashboardViewModel @Inject constructor(
    private val chapterRepository: ChapterRepository,
    private val dailyGoalRepository: DailyGoalRepository,
    private val quizResultRepository: QuizResultRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        chapterRepository.getCompletedChaptersCount(),
        chapterRepository.getTotalChaptersCount(),
        chapterRepository.getAllChapters(),
        dailyGoalRepository.getDailyGoal(),
        quizResultRepository.getAllQuizResults()
    ) { completed, total, chapters, dailyGoal, results ->

        val progress = if (total > 0) (completed * 100) / total else 0

        val avgScore = if (results.isNotEmpty())
            results.map { it.percentage }.average().toInt() else 0

        // Exam readiness: 40% chapter completion + 60% quiz performance
        val readiness = ((progress * 0.4) + (avgScore * 0.6)).toInt().coerceIn(0, 100)

        val readinessLabel = when {
            readiness >= 85 -> "Exam Ready!"
            readiness >= 70 -> "Almost There"
            readiness >= 50 -> "Good Progress"
            readiness >= 30 -> "Keep Going"
            else            -> "Just Starting"
        }

        val readinessHint = when {
            readiness >= 85 -> "Great prep! Focus on revision."
            readiness >= 70 -> "Complete ${total - completed} more chapters to be fully ready."
            readiness >= 50 -> "Finish ${(total - completed)} chapters + aim for 75%+ in quizzes."
            else            -> "Start with your easiest subject to build momentum."
        }

        // Build chapter score map
        val chapterScores = mutableMapOf<String, Double>()
        results.groupBy { it.chapterId }.forEach { (id, list) ->
            chapterScores[id] = list.map { it.percentage }.average()
        }

        // Smart suggestion: weakest incomplete chapter (scored low OR never attempted)
        val attempted = chapters.filter { chapterScores.containsKey(it.id) && !it.isCompleted }
            .minByOrNull { chapterScores[it.id] ?: 100.0 }
        val notAttempted = chapters.filter { !it.isCompleted && !chapterScores.containsKey(it.id) }
            .firstOrNull()
        val suggested = attempted ?: notAttempted

        val suggestionReason = when {
            attempted != null -> {
                val score = chapterScores[attempted.id]?.toInt() ?: 0
                "Avg score: $score% — needs improvement"
            }
            notAttempted != null -> "Not attempted yet — start here!"
            else -> ""
        }

        DashboardUiState(
            progressPercentage   = progress,
            completedChapters    = completed,
            totalChapters        = total,
            dailyGoalProgress    = dailyGoal?.completedChapters ?: 0,
            dailyGoalTarget      = dailyGoal?.targetChapters ?: 3,
            isGoalMet            = dailyGoal?.isGoalMet ?: false,
            avgQuizScore         = avgScore,
            readinessScore       = readiness,
            readinessLabel       = readinessLabel,
            readinessHint        = readinessHint,
            suggestedChapterId   = suggested?.id ?: "",
            suggestedChapterName = suggested?.name ?: "",
            suggestionReason     = suggestionReason,
            recentScores         = results.sortedBy { it.timestamp }.map { it.percentage },
            examDaysLeft         = calcExamDaysLeft(),
            isLoading            = false
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardUiState())

    val streakDays: StateFlow<Int> = preferencesRepository.streakCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val recentQuizzes: StateFlow<List<RecentQuizDisplay>> = combine(
        quizResultRepository.getRecentQuizResults(5),
        chapterRepository.getAllChapters()
    ) { results, chapters ->
        val map = chapters.associateBy { it.id }
        results.map { r -> RecentQuizDisplay(r, map[r.chapterId]?.name ?: "Chapter") }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private fun calcExamDaysLeft(): Int {
        val exam = Calendar.getInstance().apply {
            set(2026, Calendar.MARCH, 28, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diff = exam.timeInMillis - System.currentTimeMillis()
        return maxOf(0, (diff / (1000L * 60 * 60 * 24)).toInt())
    }
}

data class DashboardUiState(
    val progressPercentage: Int    = 0,
    val completedChapters: Int     = 0,
    val totalChapters: Int         = 0,
    val dailyGoalProgress: Int     = 0,
    val dailyGoalTarget: Int       = 3,
    val isGoalMet: Boolean         = false,
    val avgQuizScore: Int          = 0,
    val readinessScore: Int        = 0,
    val readinessLabel: String     = "",
    val readinessHint: String      = "",
    val suggestedChapterId: String   = "",
    val suggestedChapterName: String = "",
    val suggestionReason: String     = "",
    val recentScores: List<Int>      = emptyList(),
    val examDaysLeft: Int            = 0,
    val isLoading: Boolean           = true
)

@AndroidEntryPoint class DashboardFragment : Fragment() {
    private var _b: FragmentDashboardBinding? = null
    private val b get() = _b!!
    private val vm: DashboardViewModel by viewModels()
    private val adapter = RecentQuizzesAdapter()

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentDashboardBinding.inflate(i, c, false)
        return b.root
    }

    override fun onViewCreated(v: View, s: Bundle?) {
        super.onViewCreated(v, s)
        b.rvRecentQuizzes.layoutManager = LinearLayoutManager(context)
        b.rvRecentQuizzes.adapter = adapter
        setGreeting()
        observeData()
    }

    private fun setGreeting() {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        b.tvGreeting.text = when {
            hour < 12 -> "Good morning! ☀️"
            hour < 17 -> "Good afternoon! 📖"
            else      -> "Good evening! 🌙"
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                launch {
                    vm.streakDays.collect { streak ->
                        b.chipStreak.text = if (streak > 0) "🔥 $streak day streak" else "🔥 Start your streak!"
                    }
                }

                launch {
                    vm.uiState.collect { s ->
                        // Exam readiness hero card
                        b.tvReadinessScore.text = "${s.readinessScore}%"
                        b.tvReadinessLabel.text = s.readinessLabel
                        b.progressReadiness.progress = s.readinessScore
                        b.tvReadinessHint.text = s.readinessHint
                        b.tvExamDays.text = "${s.examDaysLeft}"

                        // Stats row
                        b.tvChaptersCompleted.text = "${s.completedChapters}/${s.totalChapters}"
                        b.tvProgressPercentage.text = "${s.progressPercentage}% done"
                        b.tvAvgScore.text = if (s.avgQuizScore > 0) "${s.avgQuizScore}%" else "—%"
                        b.tvAvgScoreLabel.text = when {
                            s.avgQuizScore >= 75 -> "Excellent pace!"
                            s.avgQuizScore >= 50 -> "Keep improving"
                            s.avgQuizScore > 0   -> "Room to grow"
                            else                 -> "across all quizzes"
                        }

                        // Smart suggestion
                        if (s.suggestedChapterId.isNotEmpty()) {
                            b.cardSuggestion.visibility = View.VISIBLE
                            b.tvSuggestionChapter.text = s.suggestedChapterName
                            b.tvSuggestionReason.text = s.suggestionReason
                            b.btnStudyNow.setOnClickListener {
                                findNavController().navigate(
                                    R.id.action_dashboard_to_quiz,
                                    Bundle().apply {
                                        putString("chapterId", s.suggestedChapterId)
                                        putString("chapterName", s.suggestedChapterName)
                                    }
                                )
                            }
                        } else {
                            b.cardSuggestion.visibility = View.GONE
                        }

                        // Daily goal
                        b.progressDailyGoal.max = s.dailyGoalTarget
                        b.progressDailyGoal.setProgress(s.dailyGoalProgress, true)
                        b.tvDailyGoalProgress.text = "${s.dailyGoalProgress} of ${s.dailyGoalTarget} chapters completed"
                        b.tvGoalStatus.text = if (s.isGoalMet) "🎉 Goal Met!" else "${s.dailyGoalTarget - s.dailyGoalProgress} more to go"

                        // Performance chart
                        b.chartPerformance.setScores(s.recentScores)
                    }
                }

                launch {
                    vm.recentQuizzes.collect {
                        adapter.submitList(it)
                        b.tvNoQuizzes.visibility = if (it.isEmpty()) View.VISIBLE else View.GONE
                    }
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}

class RecentQuizzesAdapter : androidx.recyclerview.widget.ListAdapter<RecentQuizDisplay, RecentQuizzesAdapter.VH>(
    object : androidx.recyclerview.widget.DiffUtil.ItemCallback<RecentQuizDisplay>() {
        override fun areItemsTheSame(o: RecentQuizDisplay, n: RecentQuizDisplay) = o.result.id == n.result.id
        override fun areContentsTheSame(o: RecentQuizDisplay, n: RecentQuizDisplay) = o == n
    }
) {
    class VH(val b: ItemChapterBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(p: ViewGroup, t: Int): VH =
        VH(ItemChapterBinding.inflate(LayoutInflater.from(p.context), p, false))

    override fun onBindViewHolder(h: VH, pos: Int) {
        val item = getItem(pos)
        val pct = item.result.percentage
        val date = SimpleDateFormat("dd MMM, h:mm a", Locale.getDefault())
            .format(Date(item.result.timestamp))

        h.b.tvChapterName.text = item.chapterName
        h.b.tvStatus.text = "$pct%  ·  $date"
        h.b.tvStatus.setTextColor(if (pct >= 70) 0xFF4CAF50.toInt() else 0xFFB3261E.toInt())
        h.b.tvCompletionIcon.visibility = if (pct >= 70) View.VISIBLE else View.GONE
        h.b.btnAction.visibility = View.GONE
        h.b.cardChapter.strokeWidth = 0
    }
}
