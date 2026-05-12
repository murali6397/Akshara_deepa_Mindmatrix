package com.aksharadeep.tutor.ui.result

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.aksharadeep.tutor.R
import com.aksharadeep.tutor.data.repository.ChapterRepository
import com.aksharadeep.tutor.data.repository.DailyGoalRepository
import com.aksharadeep.tutor.data.repository.PreferencesRepository
import com.aksharadeep.tutor.data.repository.QuizResultRepository
import com.aksharadeep.tutor.databinding.FragmentQuizResultBinding
import com.aksharadeep.tutor.databinding.ItemReviewBinding
import com.aksharadeep.tutor.domain.model.QuizResult
import com.aksharadeep.tutor.ui.quiz.ReviewItem
import com.google.gson.Gson
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel class QuizResultViewModel @Inject constructor(
    private val quizResultRepository: QuizResultRepository,
    private val dailyGoalRepository: DailyGoalRepository,
    private val chapterRepository: ChapterRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    fun saveResult(chapterId: String, score: Int, total: Int, timeTaken: Int) {
        viewModelScope.launch {
            val result = QuizResult(UUID.randomUUID().toString(), chapterId, score, total, System.currentTimeMillis(), timeTaken)
            quizResultRepository.saveQuizResult(result)
            if (total > 0 && score >= (total * 0.7).toInt()) {
                dailyGoalRepository.incrementCompletedChapters()
                chapterRepository.markChapterCompleted(chapterId, true)
                preferencesRepository.updateStudyStreak()
            }
        }
    }
}

@AndroidEntryPoint class QuizResultFragment : Fragment() {
    private var _b: FragmentQuizResultBinding? = null
    private val b get() = _b!!
    private val vm: QuizResultViewModel by viewModels()
    private val args: QuizResultFragmentArgs by navArgs()

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentQuizResultBinding.inflate(i, c, false)
        return b.root
    }

    override fun onViewCreated(v: View, s: Bundle?) {
        super.onViewCreated(v, s)
        displayResults()
        vm.saveResult(args.chapterId, args.score, args.total, args.timeTaken)
    }

    private fun displayResults() {
        val pct = if (args.total > 0) (args.score * 100) / args.total else 0
        b.tvScore.text = "${args.score}/${args.total}"
        b.progressScore.progress = pct

        val message = when {
            pct >= 90 -> "Excellent! You've mastered this chapter!"
            pct >= 70 -> "Great job! Chapter marked as complete."
            pct >= 40 -> "Good effort — review the gaps and retry."
            else -> "Don't give up! Study the tips and try again."
        }
        b.tvFeedbackMessage.text = message

        val mins = args.timeTaken / 60
        val secs = args.timeTaken % 60
        b.tvTimeTaken.text = if (mins > 0) "Time: ${mins}m ${secs}s" else "Time: ${secs}s"

        setupReviewList()

        b.btnTryAgain.setOnClickListener {
            findNavController().navigate(R.id.quizFragment, Bundle().apply {
                putString("chapterId", args.chapterId)
                putString("chapterName", args.chapterName)
            })
        }
        b.btnGoHome.setOnClickListener { findNavController().navigate(R.id.dashboardFragment) }
    }

    private fun setupReviewList() {
        if (args.reviewJson.isBlank()) return
        val items = try {
            Gson().fromJson(args.reviewJson, Array<ReviewItem>::class.java).toList()
        } catch (e: Exception) { emptyList() }

        if (items.isEmpty()) return
        b.rvReview.layoutManager = LinearLayoutManager(requireContext())
        b.rvReview.adapter = ReviewAdapter(items)
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}

class ReviewAdapter(private val items: List<ReviewItem>) :
    androidx.recyclerview.widget.RecyclerView.Adapter<ReviewAdapter.VH>() {

    class VH(val b: ItemReviewBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemReviewBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(h: VH, pos: Int) {
        val item = items[pos]
        val ctx = h.b.root.context
        val qNum = pos + 1

        h.b.tvResultIcon.text = if (item.isCorrect) "✓" else "✗"
        h.b.tvResultIcon.setTextColor(ContextCompat.getColor(ctx,
            if (item.isCorrect) R.color.progress_complete else R.color.error))

        h.b.tvReviewQuestion.text = "Q$qNum. ${item.question}"

        val answerLabel = when (item.yourAnswer) {
            "A" -> "A. ${item.optionA}"; "B" -> "B. ${item.optionB}"
            "C" -> "C. ${item.optionC}"; "D" -> "D. ${item.optionD}"
            else -> "No answer"
        }
        h.b.tvYourAnswer.text = "Your answer: $answerLabel"
        h.b.tvYourAnswer.setTextColor(ContextCompat.getColor(ctx,
            if (item.isCorrect) R.color.progress_complete else R.color.error))

        if (!item.isCorrect) {
            val correctLabel = when (item.correctAnswer) {
                "A" -> "A. ${item.optionA}"; "B" -> "B. ${item.optionB}"
                "C" -> "C. ${item.optionC}"; "D" -> "D. ${item.optionD}"
                else -> item.correctAnswer
            }
            h.b.tvCorrectAnswer.text = "Correct: $correctLabel"
            h.b.tvCorrectAnswer.visibility = View.VISIBLE
        } else {
            h.b.tvCorrectAnswer.visibility = View.GONE
        }

        h.b.tvReviewExplanation.text = item.explanation
        h.b.root.strokeColor = ContextCompat.getColor(ctx,
            if (item.isCorrect) R.color.progress_complete else R.color.error_200)
    }
}
