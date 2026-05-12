package com.aksharadeep.tutor.ui.strengthmap

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.aksharadeep.tutor.data.repository.ChapterRepository
import com.aksharadeep.tutor.data.repository.QuizResultRepository
import com.aksharadeep.tutor.data.repository.SubjectRepository
import com.aksharadeep.tutor.databinding.FragmentStrengthMapBinding
import com.aksharadeep.tutor.domain.model.Chapter
import com.aksharadeep.tutor.ui.chapter.ChapterAdapter
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel class StrengthMapViewModel @Inject constructor(
    private val subjectRepository: SubjectRepository,
    private val chapterRepository: ChapterRepository,
    private val quizResultRepository: QuizResultRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StrengthMapUiState())
    val uiState = _uiState

    init {
        viewModelScope.launch {
            // Fully reactive — updates immediately after every quiz
            combine(
                subjectRepository.getAllSubjects(),
                chapterRepository.getAllChapters(),
                quizResultRepository.getAllQuizResults()
            ) { subjects, chapters, results ->

                val chapterScores = mutableMapOf<String, MutableList<Int>>()
                results.forEach { r ->
                    if (r.totalQuestions > 0) {
                        chapterScores.getOrPut(r.chapterId) { mutableListOf() }
                            .add(r.score * 100 / r.totalQuestions)
                    }
                }

                val chartLabels = mutableListOf<String>()
                val chartValues = mutableListOf<Float>()
                subjects.forEach { subject ->
                    val subChapters = chapters.filter { it.subjectId == subject.id }
                    val scores = subChapters.mapNotNull { ch ->
                        chapterScores[ch.id]?.average()?.toFloat()
                    }
                    val avg = if (scores.isEmpty()) 0f else scores.average().toFloat()
                    chartLabels.add(subject.name.take(6))
                    chartValues.add(avg / 100f)
                }

                val strong = chapters.filter { (chapterScores[it.id]?.average()?.toInt() ?: -1) >= 70 }.take(5)
                val weak = chapters.filter {
                    val avg = chapterScores[it.id]?.average()?.toInt() ?: -1
                    avg in 0 until 70
                }.take(5)

                StrengthMapUiState(chartLabels, chartValues, strong, weak, isLoading = false)
            }.collect { _uiState.value = it }
        }
    }
}

data class StrengthMapUiState(
    val chartLabels: List<String> = emptyList(),
    val chartValues: List<Float> = emptyList(),
    val strongAreas: List<Chapter> = emptyList(),
    val weakAreas: List<Chapter> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@AndroidEntryPoint class StrengthMapFragment : Fragment() {
    private var _b: FragmentStrengthMapBinding? = null
    private val b get() = _b!!
    private val vm: StrengthMapViewModel by viewModels()

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentStrengthMapBinding.inflate(i, c, false)
        return b.root
    }

    override fun onViewCreated(v: View, s: Bundle?) {
        super.onViewCreated(v, s)
        b.rvStrongAreas.layoutManager = LinearLayoutManager(context)
        b.rvWeakAreas.layoutManager = LinearLayoutManager(context)

        viewLifecycleOwner.lifecycleScope.launch {
            vm.uiState.collectLatest { state ->
                b.radarChart.setData(state.chartLabels, state.chartValues)

                if (b.rvStrongAreas.adapter == null) b.rvStrongAreas.adapter = ChapterAdapter({}, {})
                (b.rvStrongAreas.adapter as ChapterAdapter).submitList(state.strongAreas)

                if (b.rvWeakAreas.adapter == null) b.rvWeakAreas.adapter = ChapterAdapter({}, {})
                (b.rvWeakAreas.adapter as ChapterAdapter).submitList(state.weakAreas)

                b.tvNoStrongAreas.visibility = if (state.strongAreas.isEmpty()) View.VISIBLE else View.GONE
                b.tvNoWeakAreas.visibility = if (state.weakAreas.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
