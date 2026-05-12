package com.aksharadeep.tutor.ui.subject

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.aksharadeep.tutor.R
import com.aksharadeep.tutor.data.repository.ChapterRepository
import com.aksharadeep.tutor.data.repository.SubjectRepository
import com.aksharadeep.tutor.databinding.FragmentSubjectListBinding
import com.aksharadeep.tutor.databinding.ItemSubjectBinding
import com.aksharadeep.tutor.domain.model.Subject
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SubjectUIModel(
    val subject: Subject,
    val isSelected: Boolean,
    val chapterCount: Int = 0
)

@HiltViewModel class SubjectListViewModel @Inject constructor(
    private val subjectRepository: SubjectRepository,
    private val chapterRepository: ChapterRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<List<SubjectUIModel>>(emptyList())
    val uiState: StateFlow<List<SubjectUIModel>> = _uiState

    init {
        viewModelScope.launch {
            combine(
                subjectRepository.getAllSubjects(),
                chapterRepository.getAllChapters()
            ) { subjects, chapters ->
                subjects.map { s ->
                    SubjectUIModel(
                        subject = s,
                        isSelected = s.isSelected,          // ← use real DB value
                        chapterCount = chapters.count { it.subjectId == s.id }
                    )
                }
            }.collect { _uiState.value = it }
        }
    }

    fun toggleSelection(subjectId: String) {
        viewModelScope.launch {
            val item = _uiState.value.find { it.subject.id == subjectId } ?: return@launch
            // Use the DB-backed isSelected, not a hardcoded value
            subjectRepository.updateSubjectSelection(subjectId, !item.subject.isSelected)
        }
    }

    val selectedCount: Int get() = _uiState.value.count { it.isSelected }
}

@AndroidEntryPoint class SubjectListFragment : Fragment() {
    private var _b: FragmentSubjectListBinding? = null
    private val b get() = _b!!
    private val vm: SubjectListViewModel by viewModels()

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentSubjectListBinding.inflate(i, c, false)
        return b.root
    }

    override fun onViewCreated(v: View, s: Bundle?) {
        super.onViewCreated(v, s)
        b.rvSubjects.layoutManager = GridLayoutManager(context, 2)

        val adapter = SubjectAdapter(
            onToggle = { subject -> vm.toggleSelection(subject.id) },
            onNavigate = { subject ->
                findNavController().navigate(
                    R.id.action_subjectList_to_chapterList,
                    Bundle().apply {
                        putString("subjectId", subject.id)
                        putString("subjectName", subject.name)
                    }
                )
            }
        )
        b.rvSubjects.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            vm.uiState.collectLatest { list ->
                adapter.submitList(list)
                val count = list.count { it.isSelected }
                b.tvSelectedCount.text = "$count selected"
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}

class SubjectAdapter(
    val onToggle: (Subject) -> Unit,
    val onNavigate: (Subject) -> Unit
) : androidx.recyclerview.widget.ListAdapter<SubjectUIModel, SubjectAdapter.VH>(
    object : androidx.recyclerview.widget.DiffUtil.ItemCallback<SubjectUIModel>() {
        override fun areItemsTheSame(o: SubjectUIModel, n: SubjectUIModel) = o.subject.id == n.subject.id
        override fun areContentsTheSame(o: SubjectUIModel, n: SubjectUIModel) = o == n
    }
) {
    class VH(val b: ItemSubjectBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(p: ViewGroup, t: Int): VH =
        VH(ItemSubjectBinding.inflate(LayoutInflater.from(p.context), p, false))

    override fun onBindViewHolder(h: VH, pos: Int) {
        val item = getItem(pos)
        val s = item.subject
        val ctx = h.b.root.context

        h.b.tvSubjectName.text = s.name
        h.b.tvChapterCount.text = "${item.chapterCount} chapters"
        h.b.cbSelected.isChecked = item.isSelected

        if (item.isSelected) {
            h.b.cardSubject.strokeColor = ContextCompat.getColor(ctx, R.color.purple_500)
            h.b.cardSubject.strokeWidth = 3
            h.b.cardSubject.setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.surface_variant))
            h.b.btnViewChapters.visibility = View.VISIBLE
        } else {
            h.b.cardSubject.strokeColor = ContextCompat.getColor(ctx, R.color.outline_variant)
            h.b.cardSubject.strokeWidth = 1
            h.b.cardSubject.setCardBackgroundColor(ContextCompat.getColor(ctx, android.R.color.white))
            h.b.btnViewChapters.visibility = View.GONE
        }

        // Tap the card = toggle selection
        h.b.root.setOnClickListener { onToggle(s) }
        // "View Chapters →" only appears when selected
        h.b.btnViewChapters.setOnClickListener { onNavigate(s) }
    }
}
