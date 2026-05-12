package com.aksharadeep.tutor.ui.chapter

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.aksharadeep.tutor.R
import com.aksharadeep.tutor.databinding.FragmentSummaryBinding
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel class SummaryViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(SummaryUiState())
    val uiState: StateFlow<SummaryUiState> = _uiState

    fun generate(chapterId: String, chapterName: String) {
        _uiState.value = _uiState.value.copy(isLoading = true)
        val tips = CHAPTER_TIPS[chapterId] ?: buildGenericTips(chapterName)
        _uiState.value = SummaryUiState(summary = tips, isLoading = false)
    }

    private fun buildGenericTips(name: String) = """
📘 Chapter: $name

🔑 Key Concepts to Master:
• Understand the fundamental definitions and formulas
• Practice solving problems step by step
• Connect concepts to real-world examples

⚠️ Common Mistakes to Avoid:
• Skipping steps in derivations or proofs
• Memorising without understanding the logic
• Not reviewing mistakes after a quiz

📝 Study Strategy:
• Read the chapter once for overview
• Note down all important formulas and keywords
• Attempt the quiz, then review wrong answers

🎯 Exam Focus:
• 2–3 mark definition/concept questions
• 5 mark application-based problems
• Review SSLC previous year papers for this topic
    """.trimIndent()

    companion object {
        private val CHAPTER_TIPS = mapOf(
            "c1" to """
📘 Number Systems

🔑 Key Concepts:
• Natural numbers ⊂ Whole numbers ⊂ Integers ⊂ Rational ⊂ Real
• Rational numbers: can be written as p/q where q ≠ 0
• Irrational numbers: non-terminating, non-repeating decimals (√2, π)
• Euclid's Division Lemma: a = bq + r, where 0 ≤ r < b
• HCF using Euclid's algorithm; LCM × HCF = Product of two numbers

⚠️ Common Mistakes:
• Confusing rational and irrational numbers
• Forgetting that 0 is a whole number but NOT a natural number
• Errors in HCF/LCM when numbers are large

📝 Study Tips:
• Practice the Euclid's algorithm on 3–4 pairs of numbers daily
• Remember: √(prime) is always irrational
• Memorise: π ≈ 3.14159 and √2 ≈ 1.414

🎯 Exam Focus:
• Prove irrationality of numbers like √2, √3
• HCF and LCM word problems
• Euclid's Division Lemma application
            """.trimIndent(),

            "c2" to """
📘 Algebraic Expressions & Polynomials

🔑 Key Concepts:
• Degree of polynomial: highest power of variable
• Types: linear (degree 1), quadratic (degree 2), cubic (degree 3)
• Zeroes of polynomial: values of x where p(x) = 0
• For ax² + bx + c: Sum of zeroes = -b/a, Product = c/a
• Factorisation identities: (a+b)² = a²+2ab+b², (a+b)(a-b) = a²-b²

⚠️ Common Mistakes:
• Sign errors when expanding (a−b)²
• Confusing degree with number of terms
• Forgetting to verify zeroes by substituting back

📝 Study Tips:
• Write all identities on one sheet and revise daily
• Practice factorisation of at least 10 quadratics per day
• Use the splitting-the-middle-term method systematically

🎯 Exam Focus:
• Find zeroes of quadratic polynomial
• Verify relationship between zeroes and coefficients
• Division algorithm for polynomials
            """.trimIndent(),

            "c3" to """
📘 Geometry Foundations

🔑 Key Concepts:
• Angle sum of triangle = 180°; exterior angle = sum of two non-adjacent interior angles
• Pythagoras Theorem: a² + b² = c² (right triangle)
• Similar triangles: AA, SSS, SAS criteria
• Congruent triangles: SSS, SAS, ASA, RHS criteria
• Circle theorems: angle in semicircle = 90°

⚠️ Common Mistakes:
• Applying Pythagoras without confirming the right angle
• Confusing similarity with congruence
• Missing steps in formal geometric proof

📝 Study Tips:
• Draw and label diagrams for every problem
• Learn all 4 congruence rules with examples
• Practice construction problems (compass & ruler)

🎯 Exam Focus:
• Proofs using similar triangles
• Pythagoras theorem and its converse
• Circle theorems (tangent perpendicular to radius)
            """.trimIndent(),

            "c4" to """
📘 Laws of Motion (Physics)

🔑 Key Concepts:
• Newton's 1st Law (Inertia): body continues in rest/uniform motion unless acted on by external force
• Newton's 2nd Law: F = ma (Force = mass × acceleration)
• Newton's 3rd Law: Every action has equal and opposite reaction
• Momentum: p = mv; Law of conservation of momentum
• Inertia depends on mass, not speed

⚠️ Common Mistakes:
• Confusing mass (kg) with weight (N)
• Thinking action-reaction forces act on same object (they act on different objects)
• Forgetting units: Force in Newtons, momentum in kg·m/s

📝 Study Tips:
• Remember the three laws in order with one real-life example each
• Practice numericals: F=ma problems with unit conversion
• Draw free-body diagrams for every force problem

🎯 Exam Focus:
• Numerical: find force, mass, or acceleration using F=ma
• Explain inertia with real-life examples
• Conservation of momentum problems
            """.trimIndent(),

            "c5" to """
📘 Plant & Animal Cells (Biology)

🔑 Key Concepts:
• Cell = basic unit of life
• Organelles: Nucleus (control centre), Mitochondria (energy/powerhouse), Ribosome (protein synthesis), Chloroplast (photosynthesis – plants only)
• Cell wall: present in plants, fungi, bacteria — NOT in animal cells
• Lysosomes: contain digestive enzymes; called "suicidal bags"
• Vacuoles: large in plant cells, small in animal cells

⚠️ Common Mistakes:
• Confusing cell membrane (all cells) with cell wall (plant/bacteria only)
• Saying mitochondria perform photosynthesis (chloroplast does)
• Forgetting prokaryotes have NO membrane-bound nucleus

📝 Study Tips:
• Draw and label a plant cell and animal cell from memory
• Create a comparison table: plant vs animal cell differences
• Use mnemonics: "My Rival Likes Gym" = Mitochondria, Ribosome, Lysosome, Golgi

🎯 Exam Focus:
• Diagram: label plant or animal cell
• Differences between plant and animal cells
• Functions of each organelle
            """.trimIndent(),

            "c6" to """
📘 Chemical Reactions & Equations

🔑 Key Concepts:
• Types: Combination, Decomposition, Displacement, Double Displacement, Oxidation-Reduction
• Balancing equations: atoms of each element must be equal on both sides
• Exothermic: releases heat (e.g., burning, respiration)
• Endothermic: absorbs heat (e.g., photosynthesis, cooking)
• Oxidation: gain of oxygen/loss of hydrogen; Reduction: opposite

⚠️ Common Mistakes:
• Changing subscripts instead of adding coefficients when balancing
• Confusing oxidation with reduction
• Forgetting to write state symbols (s), (l), (g), (aq)

📝 Study Tips:
• Practise balancing 5 equations daily
• Learn common reactions: CaO + H₂O → Ca(OH)₂, 2H₂ + O₂ → 2H₂O
• Remember OIL RIG: Oxidation Is Loss, Reduction Is Gain (of electrons)

🎯 Exam Focus:
• Balance a given chemical equation
• Identify type of reaction with justification
• Write word equations for given reactions
            """.trimIndent(),

            "c7" to """
📘 Grammar & Punctuation (English)

🔑 Key Concepts:
• Parts of speech: Noun, Pronoun, Verb, Adjective, Adverb, Preposition, Conjunction, Interjection
• Tenses: Present, Past, Future (Simple/Continuous/Perfect)
• Subject-Verb agreement: singular subject → singular verb ("She goes")
• Active vs Passive voice transformation
• Direct vs Indirect speech conversion

⚠️ Common Mistakes:
• Subject-verb disagreement (e.g., "She go" instead of "She goes")
• Wrong tense in indirect speech
• Confusing adjective and adverb

📝 Study Tips:
• Read one English paragraph aloud daily to improve sentence sense
• Make a chart of irregular verbs (go→went→gone)
• Practise 5 active-to-passive conversions daily

🎯 Exam Focus:
• Correct the sentences (grammar errors)
• Change voice (active ↔ passive)
• Change narration (direct ↔ indirect speech)
            """.trimIndent(),

            "c8" to """
📘 Ancient Civilizations (History)

🔑 Key Concepts:
• Indus Valley Civilization (Harappa, Mohenjo-daro): advanced urban planning, drainage system
• Mesopotamia (modern Iraq): between Tigris & Euphrates; earliest writing system (Cuneiform)
• Egyptian Civilization: pyramids, Nile River, hieroglyphics, pharaohs
• Chinese Civilization: Great Wall, silk, paper, gunpowder inventions
• Mayan Civilization (Americas): advanced calendar, mathematics

⚠️ Common Mistakes:
• Confusing civilizations' geographical locations
• Mixing up inventions/contributions of different civilizations
• Getting dates of civilizations wrong

📝 Study Tips:
• Create a comparison table: Civilization | Location | Special Features
• Use a map to locate each civilization
• Remember key terms for each (e.g., Harappa for Indus)

🎯 Exam Focus:
• Features of Indus Valley Civilization
• Contributions of ancient civilizations to modern world
• Compare two civilizations
            """.trimIndent(),

            "c9" to """
📘 Earth's Atmosphere (Geography)

🔑 Key Concepts:
• Layers: Troposphere (weather), Stratosphere (ozone layer), Mesosphere, Thermosphere, Exosphere
• Composition: 78% Nitrogen, 21% Oxygen, 1% other gases
• Ozone layer: absorbs harmful UV rays; depleted by CFCs
• Greenhouse effect: CO₂, CH₄, N₂O trap heat → global warming
• Wind blows from high pressure to low pressure

⚠️ Common Mistakes:
• Confusing weather (short-term) with climate (long-term)
• Thinking ozone layer is in troposphere (it's in stratosphere)
• Confusing greenhouse effect (natural) with global warming (man-made increase)

📝 Study Tips:
• Draw and label the 5 atmospheric layers
• Remember composition with: "Nitrogen tops, Oxygen supports"
• List 3 causes and 3 effects of global warming

🎯 Exam Focus:
• Label diagram of atmospheric layers
• Causes and effects of ozone depletion
• Greenhouse effect and global warming
            """.trimIndent(),

            "c10" to """
📘 Data Handling & Statistics

🔑 Key Concepts:
• Mean = Sum of all values ÷ Number of values
• Median = Middle value of ordered data (odd n) or average of two middle values (even n)
• Mode = Value that appears most frequently
• Range = Maximum value − Minimum value
• Types of graphs: Bar graph, Pie chart (parts of whole), Line graph (trend over time), Histogram

⚠️ Common Mistakes:
• Not arranging data in ascending order before finding median
• Confusing mean with median
• Forgetting to close the class interval in a frequency table

📝 Study Tips:
• Practice mean, median, mode on 5 different data sets daily
• Memorise: Mean is affected by extreme values; Median is not
• Draw at least one bar chart and pie chart per week

🎯 Exam Focus:
• Find mean, median, mode for grouped/ungrouped data
• Interpret a given graph or pie chart
• Draw a histogram for given frequency distribution
            """.trimIndent(),

            "c11" to """
📘 Environmental Science

🔑 Key Concepts:
• 3Rs: Reduce, Reuse, Recycle
• Renewable: Solar, Wind, Hydro, Tidal — Inexhaustible
• Non-renewable: Coal, Petroleum, Natural gas — Fossil fuels, exhaustible
• Biodiversity: variety of life forms; loss due to deforestation, pollution, habitat destruction
• Ozone depletion: CFCs from refrigerants/aerosols
• Acid rain: SO₂ + NOₓ + water vapour

⚠️ Common Mistakes:
• Calling nuclear energy "renewable" (it's non-renewable but low emission)
• Confusing food chain with food web
• Thinking recycling alone solves environmental problems

📝 Study Tips:
• Make a table: Environmental Problem | Cause | Effect | Solution
• Learn the food chain of your local ecosystem
• Know at least 2 government initiatives for the environment

🎯 Exam Focus:
• Differentiate renewable vs non-renewable energy
• Causes and effects of environmental pollution
• Role of individuals in environmental conservation
            """.trimIndent(),

            "c12" to """
📘 Creative Writing (English)

🔑 Key Concepts:
• Story structure: Introduction → Rising action → Climax → Falling action → Resolution
• Narrative voice: First person (I/We), Third person (He/She/They)
• Literary devices: Simile (like/as), Metaphor (direct comparison), Alliteration, Personification
• Essay types: Descriptive, Narrative, Argumentative, Expository
• Paragraph structure: Topic sentence → Supporting details → Concluding sentence

⚠️ Common Mistakes:
• Changing narrative voice (I → he) mid-story
• Writing without a clear structure or conclusion
• Overusing simple sentences — vary sentence length

📝 Study Tips:
• Read one short story per week and identify its structure
• Practice writing a 150-word paragraph on any topic daily
• Maintain a vocabulary notebook with 5 new words per day

🎯 Exam Focus:
• Write a story from a given opening line
• Descriptive essay (a festival, a place, a person)
• Letter writing (formal/informal)
            """.trimIndent(),

            "c13" to """
📘 The Industrial Revolution (History)

🔑 Key Concepts:
• Began in Britain (England) in the late 18th century (~1760s)
• Key inventions: Steam engine (James Watt), Spinning Jenny (James Hargreaves), Power loom
• Shift: Cottage/domestic system → Factory system
• Effects: Urbanisation, child labour, pollution, rise of capitalism
• Led to: Railways, mass production, colonialism for raw materials

⚠️ Common Mistakes:
• Saying Industrial Revolution started in France (it started in England)
• Confusing James Watt (steam engine) with other inventors
• Not linking Industrial Revolution to current-day environmental issues

📝 Study Tips:
• Create a timeline: 1760 to 1850 with key events
• Remember inventors with their inventions as pairs
• Connect to Geography: why Britain? (coal, rivers, colonies)

🎯 Exam Focus:
• Causes and effects of Industrial Revolution
• Role of steam engine in industrialisation
• Impact on society, workers, and environment
            """.trimIndent(),

            "c14" to """
📘 Resources & Development (Geography)

🔑 Key Concepts:
• Resources: Natural (biotic/abiotic), Human-made, Human
• Renewable vs Non-renewable resources
• Resource development: Sustainable use for future generations
• Land use: Agriculture, Forests, Wasteland, Urban areas
• Soil conservation: Terracing, Contour ploughing, Afforestation, Crop rotation
• Rainwater harvesting: Traditional & modern methods

⚠️ Common Mistakes:
• Confusing biotic (living) and abiotic (non-living) resources
• Thinking all natural resources are renewable
• Forgetting that overuse of soil leads to soil degradation

📝 Study Tips:
• Draw a mind map: Resources → Types → Examples → Conservation method
• Learn land-use categories and their percentages in India
• Memorise soil types: Alluvial, Black, Red, Laterite

🎯 Exam Focus:
• Classify resources with examples
• Soil types in India and their distribution
• Methods of soil and water conservation
            """.trimIndent()
        )
    }
}

data class SummaryUiState(val summary: String = "", val isLoading: Boolean = false)

@AndroidEntryPoint class SummaryFragment : Fragment() {
    private var _b: FragmentSummaryBinding? = null
    private val b get() = _b!!
    private val vm: SummaryViewModel by viewModels()
    private val args: SummaryFragmentArgs by navArgs()

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentSummaryBinding.inflate(i, c, false)
        return b.root
    }

    override fun onViewCreated(v: View, s: Bundle?) {
        super.onViewCreated(v, s)
        b.tvChapterName.text = args.chapterName
        b.btnGenerateSummary.setOnClickListener { vm.generate(args.chapterId, args.chapterName) }
        b.btnStartQuiz.setOnClickListener {
            findNavController().navigate(R.id.quizFragment, Bundle().apply {
                putString("chapterId", args.chapterId)
                putString("chapterName", args.chapterName)
            })
        }

        viewLifecycleOwner.lifecycleScope.launch {
            vm.uiState.collectLatest { s ->
                b.progressLoading.visibility = if (s.isLoading) View.VISIBLE else View.GONE
                b.btnGenerateSummary.isEnabled = !s.isLoading
                if (s.summary.isNotEmpty()) {
                    b.tvSummary.text = s.summary
                    b.tvSummary.visibility = View.VISIBLE
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
