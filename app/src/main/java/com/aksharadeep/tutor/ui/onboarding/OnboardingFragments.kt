package com.aksharadeep.tutor.ui.onboarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.widget.ViewPager2
import com.aksharadeep.tutor.R
import com.aksharadeep.tutor.databinding.FragmentOnboardingBinding
import com.aksharadeep.tutor.data.repository.PreferencesRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingPage(val icon: Int, val title: String, val desc: String)

@AndroidEntryPoint class OnboardingFragment : Fragment() {
    private var _b: FragmentOnboardingBinding? = null
    private val b get() = _b!!
    @Inject lateinit var preferencesRepository: PreferencesRepository

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View { _b = FragmentOnboardingBinding.inflate(i, c, false); return b.root }
    override fun onViewCreated(v: View, s: Bundle?) { super.onViewCreated(v, s); setupViewPager() }

    private fun setupViewPager() {
        val pages = listOf(
            OnboardingPage(R.drawable.ic_book, getString(R.string.onboarding_1_title), getString(R.string.onboarding_1_desc)), 
            OnboardingPage(R.drawable.ic_book, getString(R.string.onboarding_2_title), getString(R.string.onboarding_2_desc)), 
            OnboardingPage(R.drawable.ic_book, getString(R.string.onboarding_3_title), getString(R.string.onboarding_3_desc))
        )
        b.viewPager.adapter = OnboardingAdapter(pages)
        b.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(p: Int) { updateDots(p); b.btnNext.text = if (p == pages.size - 1) getString(R.string.get_started) else getString(R.string.next) }
        })
        for (i in pages.indices) { 
            val dot = ImageView(requireContext())
            dot.setImageDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.ic_book))
            dot.alpha = 0.5f
            b.dotsIndicator.addView(dot) 
        }
        b.btnNext.setOnClickListener { if (b.viewPager.currentItem < pages.size - 1) b.viewPager.currentItem++ else completeOnboarding() }
        b.btnSkip.setOnClickListener { completeOnboarding() }
    }

    private fun updateDots(pos: Int) { for (i in 0 until b.dotsIndicator.childCount) b.dotsIndicator.getChildAt(i).alpha = if (i == pos) 1f else 0.5f }
    private fun completeOnboarding() { lifecycleScope.launch { preferencesRepository.setOnboardingDone(true); findNavController().navigate(R.id.action_onboarding_to_dashboard) } }
    override fun onDestroyView() { super.onDestroyView(); _b = null }
}

class OnboardingAdapter(val pages: List<OnboardingPage>) : androidx.recyclerview.widget.RecyclerView.Adapter<OnboardingAdapter.VH>() {
    class VH(val b: com.aksharadeep.tutor.databinding.PageOnboardingBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(b.root)
    override fun onCreateViewHolder(p: ViewGroup, t: Int): VH = VH(com.aksharadeep.tutor.databinding.PageOnboardingBinding.inflate(LayoutInflater.from(p.context), p, false))
    override fun onBindViewHolder(h: VH, pos: Int) { h.b.ivIcon.setImageResource(pages[pos].icon); h.b.tvTitle.text = pages[pos].title; h.b.tvDescription.text = pages[pos].desc }
    override fun getItemCount() = pages.size
}