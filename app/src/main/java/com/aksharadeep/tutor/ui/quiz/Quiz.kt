package com.aksharadeep.tutor.ui.quiz

import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.aksharadeep.tutor.R
import com.aksharadeep.tutor.data.repository.QuestionRepository
import com.aksharadeep.tutor.databinding.FragmentQuizBinding
import com.aksharadeep.tutor.domain.model.Question
import com.google.gson.Gson
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class QuizMode { TIMED, PRACTICE }

data class ReviewItem(
    val question: String,
    val optionA: String, val optionB: String, val optionC: String, val optionD: String,
    val yourAnswer: String,
    val correctAnswer: String,
    val isCorrect: Boolean,
    val explanation: String
)

@HiltViewModel class QuizViewModel @Inject constructor(
    private val questionRepository: QuestionRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    val chapterId: String  = savedStateHandle.get<String>("chapterId")  ?: ""
    val chapterName: String = savedStateHandle.get<String>("chapterName") ?: ""

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState
    private val _currentQuestion = androidx.lifecycle.MutableLiveData<Question?>()
    val currentQuestion: androidx.lifecycle.LiveData<Question?> = _currentQuestion

    private var questions: List<Question> = emptyList()
    private var currentIndex = 0
    private var score = 0
    private val answers = mutableMapOf<String, String>()
    private val reviewItems = mutableListOf<ReviewItem>()
    private var quizStartTimeMs: Long = 0

    init {
        // Show mode selector immediately; load questions in the background
        _uiState.value = _uiState.value.copy(showModeSelector = true, isLoading = true)
        viewModelScope.launch {
            questions = questionRepository.getQuestionsByChapterOnce(chapterId)
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                totalQuestions = questions.size,
                questionsReady = questions.isNotEmpty(),
                error = if (questions.isEmpty()) "No questions available for this chapter yet." else null
            )
        }
    }

    /** Called when user taps a mode card — highlights the selection */
    fun selectMode(mode: QuizMode) {
        _uiState.value = _uiState.value.copy(selectedMode = mode)
    }

    /** Called when user taps Start Quiz — transitions from selector to quiz */
    fun startQuiz() {
        val mode = _uiState.value.selectedMode ?: return
        if (questions.isEmpty()) { _uiState.value = _uiState.value.copy(error = "Questions still loading…"); return }
        quizStartTimeMs = System.currentTimeMillis()
        score = 0; currentIndex = 0; answers.clear(); reviewItems.clear()
        _uiState.value = _uiState.value.copy(showModeSelector = false, selectedMode = mode)
        showQuestion(0)
    }

    private fun showQuestion(idx: Int) {
        if (idx >= questions.size) return
        currentIndex = idx
        _currentQuestion.value = questions[idx]
        _uiState.value = _uiState.value.copy(
            currentQuestion = idx + 1,
            selectedAnswer = answers[questions[idx].id] ?: "",
            showFeedback = false,
            error = null
        )
    }

    fun selectAnswer(a: String) {
        val q = _currentQuestion.value ?: return
        answers[q.id] = a
        _uiState.value = _uiState.value.copy(selectedAnswer = a)
    }

    fun submit() {
        val q = _currentQuestion.value ?: return
        val a = _uiState.value.selectedAnswer
        if (a.isEmpty()) return
        val correct = a == q.correctAnswer
        if (correct) score++
        reviewItems.add(ReviewItem(q.question, q.optionA, q.optionB, q.optionC, q.optionD, a, q.correctAnswer, correct, q.explanation))
        _uiState.value = _uiState.value.copy(showFeedback = true, isCorrect = correct, explanation = q.explanation)
    }

    fun onTimeUp() {
        if (_uiState.value.showFeedback) return
        val q = _currentQuestion.value ?: return
        val selected = _uiState.value.selectedAnswer
        val correct = selected.isNotEmpty() && selected == q.correctAnswer
        if (correct) score++
        reviewItems.add(ReviewItem(q.question, q.optionA, q.optionB, q.optionC, q.optionD,
            selected.ifEmpty { "-" }, q.correctAnswer, correct,
            if (selected.isEmpty()) "⏰ Time's up! ${q.explanation}" else q.explanation))
        _uiState.value = _uiState.value.copy(
            showFeedback = true, isCorrect = correct,
            explanation = if (selected.isEmpty()) "⏰ Time's up! ${q.explanation}" else q.explanation
        )
    }

    fun next() {
        val next = currentIndex + 1
        if (next < questions.size) {
            showQuestion(next)
        } else {
            val timeTaken = ((System.currentTimeMillis() - quizStartTimeMs) / 1000).toInt()
            _uiState.value = _uiState.value.copy(isFinished = true, score = score, timeTakenSeconds = timeTaken)
        }
    }

    fun getReviewJson(): String = Gson().toJson(reviewItems)
}

data class QuizUiState(
    // Mode selection phase
    val showModeSelector: Boolean = true,
    val selectedMode: QuizMode? = null,
    val questionsReady: Boolean = false,
    // Quiz phase
    val isLoading: Boolean = true,
    val currentQuestion: Int = 0,
    val totalQuestions: Int = 0,
    val selectedAnswer: String = "",
    val showFeedback: Boolean = false,
    val isCorrect: Boolean = false,
    val explanation: String = "",
    val isFinished: Boolean = false,
    val score: Int = 0,
    val timeTakenSeconds: Int = 0,
    val error: String? = null
)

@AndroidEntryPoint class QuizFragment : Fragment() {
    private var _b: FragmentQuizBinding? = null
    private val b get() = _b!!
    private val vm: QuizViewModel by viewModels()
    private val args: QuizFragmentArgs by navArgs()

    private var countdownTimer: CountDownTimer? = null
    private var practiceTimerJob: Job? = null
    private var practiceElapsed = 0

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentQuizBinding.inflate(i, c, false); return b.root
    }

    override fun onViewCreated(v: View, s: Bundle?) {
        super.onViewCreated(v, s)
        setupBackHandler()
        setupModeSelector()
        setupQuizControls()
        observeData()
    }

    // ── Mode selector setup ───────────────────────────────────────

    private fun setupModeSelector() {
        b.tvModeChapterName.text = args.chapterName

        b.cardTimedMode.setOnClickListener {
            vm.selectMode(QuizMode.TIMED)
            applyModeCardSelection(QuizMode.TIMED)
        }
        b.cardPracticeMode.setOnClickListener {
            vm.selectMode(QuizMode.PRACTICE)
            applyModeCardSelection(QuizMode.PRACTICE)
        }
        b.btnStartQuiz.setOnClickListener {
            vm.startQuiz()
        }
    }

    private fun applyModeCardSelection(mode: QuizMode) {
        val purple = ContextCompat.getColor(requireContext(), R.color.purple_500)
        val green  = 0xFF2E7D32.toInt()
        val grey   = ContextCompat.getColor(requireContext(), R.color.outline_variant)
        val white  = Color.WHITE
        val purpleTint = ContextCompat.getColor(requireContext(), R.color.surface_variant)

        if (mode == QuizMode.TIMED) {
            b.cardTimedMode.strokeColor    = purple
            b.cardTimedMode.strokeWidth    = 3
            b.cardTimedMode.setCardBackgroundColor(purpleTint)
            b.tvTimedCheck.visibility      = View.VISIBLE
            b.tvTimedCheck.backgroundTintList = android.content.res.ColorStateList.valueOf(purple)

            b.cardPracticeMode.strokeColor = grey
            b.cardPracticeMode.strokeWidth = 1
            b.cardPracticeMode.setCardBackgroundColor(white)
            b.tvPracticeCheck.visibility   = View.GONE
        } else {
            b.cardPracticeMode.strokeColor = green
            b.cardPracticeMode.strokeWidth = 3
            b.cardPracticeMode.setCardBackgroundColor(0xFFE8F5E9.toInt())
            b.tvPracticeCheck.visibility   = View.VISIBLE
            b.tvPracticeCheck.backgroundTintList = android.content.res.ColorStateList.valueOf(green)

            b.cardTimedMode.strokeColor    = grey
            b.cardTimedMode.strokeWidth    = 1
            b.cardTimedMode.setCardBackgroundColor(white)
            b.tvTimedCheck.visibility      = View.GONE
        }

        // Enable start button
        b.btnStartQuiz.isEnabled = true
        b.btnStartQuiz.text = if (mode == QuizMode.TIMED) "Start Timed Quiz ⏱️" else "Start Practice Quiz 📝"
        b.btnStartQuiz.backgroundTintList = android.content.res.ColorStateList.valueOf(
            if (mode == QuizMode.TIMED) purple else green
        )
    }

    // ── Quiz controls ─────────────────────────────────────────────

    private fun setupQuizControls() {
        b.btnNext.setOnClickListener { if (vm.uiState.value.showFeedback) vm.next() else vm.submit() }
        b.rgOptions.setOnCheckedChangeListener { _, id ->
            val answer = when (id) {
                R.id.rbOptionA -> "A"; R.id.rbOptionB -> "B"
                R.id.rbOptionC -> "C"; R.id.rbOptionD -> "D"
                else -> ""
            }
            if (answer.isNotEmpty()) vm.selectAnswer(answer)
        }
    }

    private fun setupBackHandler() {
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { showExitDialog() }
        })
        b.btnExitQuiz.setOnClickListener { showExitDialog() }
    }

    private fun showExitDialog() {
        if (vm.uiState.value.showModeSelector) { findNavController().popBackStack(); return }
        AlertDialog.Builder(requireContext())
            .setTitle("Quit Quiz?")
            .setMessage("Your progress in this quiz will be lost.")
            .setPositiveButton("Quit") { _, _ -> findNavController().popBackStack() }
            .setNegativeButton("Continue Quiz", null)
            .show()
    }

    // ── Timer logic ───────────────────────────────────────────────

    private fun startTimedCountdown() {
        countdownTimer?.cancel()
        countdownTimer = object : CountDownTimer(30_000L, 1000L) {
            override fun onTick(ms: Long) {
                val sec = (ms / 1000).toInt()
                b.tvTimer.text = "${sec}s"
                b.tvTimer.setTextColor(ContextCompat.getColor(requireContext(),
                    if (sec <= 10) R.color.error else R.color.on_surface_variant))
            }
            override fun onFinish() { b.tvTimer.text = "0s"; vm.onTimeUp() }
        }.start()
    }

    private fun startPracticeCounter() {
        practiceElapsed = 0
        practiceTimerJob?.cancel()
        practiceTimerJob = viewLifecycleOwner.lifecycleScope.launch {
            while (true) {
                delay(1000)
                practiceElapsed++
                val mins = practiceElapsed / 60
                val secs = practiceElapsed % 60
                if (_b != null) {
                    b.tvTimer.text = if (mins > 0) "${mins}:${secs.toString().padStart(2, '0')}" else "${secs}s"
                }
            }
        }
    }

    // ── Observation ───────────────────────────────────────────────

    private fun observeData() {
        vm.currentQuestion.observe(viewLifecycleOwner) { q ->
            q?.let {
                b.tvQuestion.text = it.question
                b.rbOptionA.text = it.optionA; b.rbOptionB.text = it.optionB
                b.rbOptionC.text = it.optionC; b.rbOptionD.text = it.optionD
                b.rgOptions.clearCheck()
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            vm.uiState.collect { s ->

                // ── Mode selector phase ──
                if (s.showModeSelector) {
                    b.scrollModeSelector.visibility  = View.VISIBLE
                    b.scrollQuizContent.visibility   = View.GONE
                    b.btnNext.visibility             = View.GONE
                    b.tvTimer.visibility             = View.GONE
                    b.progressQuiz.visibility        = View.GONE
                    b.tvQuestionNumber.text          = args.chapterName
                    if (s.error != null) showErrorState(s.error)
                    return@collect
                }

                // ── Quiz active phase ──
                b.scrollModeSelector.visibility = View.GONE
                b.scrollQuizContent.visibility  = View.VISIBLE
                b.btnNext.visibility            = View.VISIBLE

                val isTimed = s.selectedMode == QuizMode.TIMED
                b.tvTimer.visibility    = View.VISIBLE
                b.progressQuiz.visibility = View.VISIBLE
                if (!isTimed) b.tvTimer.setTextColor(Color.GRAY)

                b.tvQuestionNumber.text = "Question ${s.currentQuestion} of ${s.totalQuestions}"
                b.progressQuiz.max      = s.totalQuestions
                b.progressQuiz.progress = s.currentQuestion

                b.btnNext.text = when {
                    s.showFeedback -> if (s.currentQuestion < s.totalQuestions) "Next" else "Finish"
                    else           -> "Submit"
                }
                b.btnNext.isEnabled = s.selectedAnswer.isNotEmpty() || s.showFeedback

                b.rbOptionA.isEnabled = !s.showFeedback; b.rbOptionB.isEnabled = !s.showFeedback
                b.rbOptionC.isEnabled = !s.showFeedback; b.rbOptionD.isEnabled = !s.showFeedback

                if (s.showFeedback) {
                    countdownTimer?.cancel()
                    if (!isTimed) practiceTimerJob?.cancel()
                    if (isTimed) b.tvTimer.text = ""
                }

                b.cardFeedback.visibility = if (s.showFeedback) View.VISIBLE else View.GONE
                if (s.showFeedback) {
                    b.tvFeedback.text = if (s.isCorrect) "✓ Correct!" else "✗ Incorrect"
                    b.cardFeedback.setCardBackgroundColor(ContextCompat.getColor(requireContext(),
                        if (s.isCorrect) R.color.purple_200 else R.color.error_200))
                    b.tvFeedback.setTextColor(ContextCompat.getColor(requireContext(),
                        if (s.isCorrect) R.color.primary else R.color.error))
                    b.tvExplanation.text = s.explanation
                }

                if (s.isFinished) {
                    countdownTimer?.cancel(); practiceTimerJob?.cancel()
                    findNavController().navigate(R.id.action_quiz_to_result, Bundle().apply {
                        putInt("score", s.score); putInt("total", s.totalQuestions)
                        putString("chapterId", args.chapterId); putString("chapterName", args.chapterName)
                        putInt("timeTaken", s.timeTakenSeconds)
                        putString("reviewJson", vm.getReviewJson())
                    })
                }

                if (s.error != null) showErrorState(s.error)
            }
        }

        // Start the appropriate timer when a NEW question appears
        viewLifecycleOwner.lifecycleScope.launch {
            vm.uiState
                .map { it.currentQuestion to it.selectedMode }
                .distinctUntilChanged()
                .collect { (q, mode) ->
                    if (q > 0 && mode != null) {
                        when (mode) {
                            QuizMode.TIMED    -> startTimedCountdown()
                            QuizMode.PRACTICE -> startPracticeCounter()
                        }
                    }
                }
        }
    }

    private fun showErrorState(msg: String) {
        b.scrollModeSelector.visibility = View.GONE
        b.scrollQuizContent.visibility  = View.VISIBLE
        b.btnNext.visibility            = View.VISIBLE
        b.tvQuestion.text = msg
        b.rgOptions.visibility = View.GONE
        b.cardFeedback.visibility = View.GONE
        b.btnNext.text = "Go Back"
        b.btnNext.isEnabled = true
        b.btnNext.setOnClickListener { findNavController().popBackStack() }
    }

    override fun onDestroyView() {
        countdownTimer?.cancel(); practiceTimerJob?.cancel()
        super.onDestroyView(); _b = null
    }
}
