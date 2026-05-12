package com.aksharadeep.tutor.ui.chapter

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.aksharadeep.tutor.R
import com.aksharadeep.tutor.data.repository.ChapterRepository
import com.aksharadeep.tutor.data.repository.QuizResultRepository
import com.aksharadeep.tutor.databinding.FragmentChapterListBinding
import com.aksharadeep.tutor.domain.model.Chapter
import com.aksharadeep.tutor.ui.charts.SubjectBarChartView
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel class ChapterListViewModel @Inject constructor(
    private val chapterRepository: ChapterRepository,
    private val quizResultRepository: QuizResultRepository,
    s: SavedStateHandle
) : ViewModel() {
    val subjectId: String = s.get<String>("subjectId") ?: ""
    val subjectName: String = s.get<String>("subjectName") ?: ""

    private val _uiState = MutableStateFlow(ChapterListUiState())
    val uiState: StateFlow<ChapterListUiState> = _uiState
    private val _chapters = androidx.lifecycle.MutableLiveData<List<Chapter>>()
    val chapters: androidx.lifecycle.LiveData<List<Chapter>> = _chapters

    init {
        viewModelScope.launch {
            combine(
                chapterRepository.getChaptersBySubject(subjectId),
                quizResultRepository.getAllQuizResults()
            ) { chapters, results ->
                val scoreMap = results.groupBy { it.chapterId }
                    .mapValues { (_, list) -> list.map { it.percentage }.average().toInt() }

                val bars = chapters.map { ch ->
                    val avg = scoreMap[ch.id]
                    SubjectBarChartView.ChapterBar(
                        name = ch.name,
                        score = avg ?: 0,
                        attempted = avg != null
                    )
                }
                val completed = chapters.count { it.isCompleted }
                Pair(chapters to bars, ChapterListUiState(
                    isLoading = false,
                    completedCount = completed,
                    totalCount = chapters.size,
                    chartBars = bars
                ))
            }.collect { (chaptersAndBars, state) ->
                _chapters.value = chaptersAndBars.first
                _uiState.value = state
            }
        }
    }
}

data class ChapterListUiState(
    val isLoading: Boolean = true,
    val completedCount: Int = 0,
    val totalCount: Int = 0,
    val chartBars: List<SubjectBarChartView.ChapterBar> = emptyList(),
    val error: String? = null
)

@AndroidEntryPoint class ChapterListFragment : Fragment() {
    private var _b: FragmentChapterListBinding? = null
    private val b get() = _b!!
    private val vm: ChapterListViewModel by viewModels()
    private val args: ChapterListFragmentArgs by navArgs()

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentChapterListBinding.inflate(i, c, false); return b.root
    }

    override fun onViewCreated(v: View, s: Bundle?) {
        super.onViewCreated(v, s)
        b.tvSubjectName.text = args.subjectName
        b.rvChapters.layoutManager = LinearLayoutManager(context)
        b.rvChapters.adapter = ChapterAdapter(
            onQuiz = { ch ->
                findNavController().navigate(R.id.action_chapterList_to_quiz, Bundle().apply {
                    putString("chapterId", ch.id); putString("chapterName", ch.name)
                })
            },
            onSummary = { ch ->
                findNavController().navigate(R.id.action_chapterList_to_summary, Bundle().apply {
                    putString("chapterId", ch.id); putString("chapterName", ch.name)
                })
            }
        )

        vm.chapters.observe(viewLifecycleOwner) {
            (b.rvChapters.adapter as ChapterAdapter).submitList(it)
            b.tvChapterCount.text = "${it.size} chapters"
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.uiState.collect { state ->
                    b.progressSubject.max = state.totalCount
                    b.progressSubject.setProgress(state.completedCount, true)
                    b.tvCompletionCount.text = "${state.completedCount}/${state.totalCount} done"
                    b.barChartSubject.setData(state.chartBars)
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}

class ChapterAdapter(val onQuiz: (Chapter) -> Unit, val onSummary: (Chapter) -> Unit) :
    androidx.recyclerview.widget.ListAdapter<Chapter, ChapterAdapter.VH>(
        object : androidx.recyclerview.widget.DiffUtil.ItemCallback<Chapter>() {
            override fun areItemsTheSame(o: Chapter, n: Chapter) = o.id == n.id
            override fun areContentsTheSame(o: Chapter, n: Chapter) = o == n
        }
    ) {
    class VH(val b: com.aksharadeep.tutor.databinding.ItemChapterBinding) :
        androidx.recyclerview.widget.RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(p: ViewGroup, t: Int): VH =
        VH(com.aksharadeep.tutor.databinding.ItemChapterBinding.inflate(LayoutInflater.from(p.context), p, false))

    override fun onBindViewHolder(h: VH, pos: Int) {
        val ch = getItem(pos)
        val ctx = h.b.root.context
        h.b.tvChapterName.text = ch.name
        if (ch.isCompleted) {
            h.b.tvCompletionIcon.visibility = View.VISIBLE
            h.b.tvStatus.text = "Done"
            h.b.tvStatus.setTextColor(ContextCompat.getColor(ctx, R.color.progress_complete))
            h.b.cardChapter.strokeWidth = 2
            h.b.cardChapter.strokeColor = ContextCompat.getColor(ctx, R.color.progress_complete)
            h.b.btnAction.text = "Retry"
        } else {
            h.b.tvCompletionIcon.visibility = View.GONE
            h.b.tvStatus.text = "Pending"
            h.b.tvStatus.setTextColor(ContextCompat.getColor(ctx, R.color.on_surface_variant))
            h.b.cardChapter.strokeWidth = 0
            h.b.btnAction.text = "Start Quiz"
        }
        h.b.btnAction.setOnClickListener { onQuiz(ch) }
        h.b.root.setOnClickListener { onSummary(ch) }
    }
}
