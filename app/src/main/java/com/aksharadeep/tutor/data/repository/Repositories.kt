package com.aksharadeep.tutor.data.repository

import com.aksharadeep.tutor.data.local.dao.*
import com.aksharadeep.tutor.data.local.entity.*
import com.aksharadeep.tutor.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SubjectRepository @Inject constructor(private val subjectDao: SubjectDao) {
    fun getAllSubjects(): Flow<List<Subject>> = subjectDao.getAllSubjects().map { it.map { e -> Subject(e.id, e.name, e.iconName, e.isSelected) } }
    fun getSelectedSubjects(): Flow<List<Subject>> = subjectDao.getSelectedSubjects().map { it.map { e -> Subject(e.id, e.name, e.iconName, e.isSelected) } }
    suspend fun updateSubjectSelection(id: String, selected: Boolean) = subjectDao.updateSelection(id, selected)
    suspend fun addSubject(name: String) = subjectDao.insert(SubjectEntity(UUID.randomUUID().toString(), name, "custom_icon", isSelected = true))

    suspend fun initializeDefaultSubjects() {
        if (subjectDao.getAllSubjects().first().isEmpty()) {
            subjectDao.insertAll(listOf(
                SubjectEntity("1", "Mathematics",      "math_icon",    isSelected = true),
                SubjectEntity("2", "Science",          "science_icon", isSelected = true),
                SubjectEntity("3", "English",          "english_icon", isSelected = true),
                SubjectEntity("4", "History",          "history_icon", isSelected = true),
                SubjectEntity("5", "Geography",        "geo_icon",     isSelected = true),
                SubjectEntity("6", "Social Studies",   "social_icon",  isSelected = true),
                SubjectEntity("7", "Computer Science", "cs_icon",      isSelected = true),
                SubjectEntity("8", "General Knowledge","gk_icon",      isSelected = true)
            ))
        }
    }
}

@Singleton
class ChapterRepository @Inject constructor(private val chapterDao: ChapterDao) {
    fun getChaptersBySubject(subjectId: String): Flow<List<Chapter>> =
        chapterDao.getChaptersBySubject(subjectId).map { it.map { e -> Chapter(e.id, e.subjectId, e.name, e.contentUrl, e.summary, e.isCompleted) } }
    fun getAllChapters(): Flow<List<Chapter>> =
        chapterDao.getAllChapters().map { it.map { e -> Chapter(e.id, e.subjectId, e.name, e.contentUrl, e.summary, e.isCompleted) } }
    fun getCompletedChaptersCount(): Flow<Int> = chapterDao.getCompletedChaptersCountOfSelected()
    fun getTotalChaptersCount(): Flow<Int> = chapterDao.getTotalChaptersCountOfSelected()
    suspend fun markChapterCompleted(chapterId: String, completed: Boolean) = chapterDao.markChapterCompleted(chapterId, completed)

    suspend fun initializeDefaultChapters() {
        if (chapterDao.getAllChapters().first().isEmpty()) {
            chapterDao.insertAll(listOf(
                // Mathematics
                ChapterEntity("c1",  "1", "Number Systems"),
                ChapterEntity("c2",  "1", "Algebraic Expressions"),
                ChapterEntity("c3",  "1", "Geometry Foundations"),
                ChapterEntity("c10", "1", "Data Handling"),
                // Science
                ChapterEntity("c4",  "2", "Laws of Motion"),
                ChapterEntity("c5",  "2", "Plant and Animal Cells"),
                ChapterEntity("c6",  "2", "Chemical Reactions"),
                ChapterEntity("c11", "2", "Environmental Science"),
                // English
                ChapterEntity("c7",  "3", "Grammar and Punctuation"),
                ChapterEntity("c12", "3", "Creative Writing"),
                // History
                ChapterEntity("c8",  "4", "Ancient Civilizations"),
                ChapterEntity("c13", "4", "Industrial Revolution"),
                // Geography
                ChapterEntity("c9",  "5", "Earth's Atmosphere"),
                ChapterEntity("c14", "5", "Resources and Development"),
                // Social Studies
                ChapterEntity("c15", "6", "Democracy and Government"),
                ChapterEntity("c16", "6", "Indian Constitution"),
                ChapterEntity("c17", "6", "Poverty and Development"),
                // Computer Science
                ChapterEntity("c18", "7", "Introduction to Computers"),
                ChapterEntity("c19", "7", "Programming Basics"),
                ChapterEntity("c20", "7", "Internet and Networks"),
                // General Knowledge
                ChapterEntity("c21", "8", "Indian History"),
                ChapterEntity("c22", "8", "Geography of India"),
                ChapterEntity("c23", "8", "Science and Technology")
            ))
        }
    }
}

@Singleton
class QuestionRepository @Inject constructor(private val questionDao: QuestionDao) {

    suspend fun getQuestionsByChapterOnce(chapterId: String): List<Question> =
        questionDao.getQuestionsByChapterOnce(chapterId)
            .shuffled().take(5)
            .map { Question(it.id, it.chapterId, it.question, it.optionA, it.optionB, it.optionC, it.optionD, it.correctAnswer, it.explanation) }

    // Uses IGNORE — safe to call on every launch; adds new questions without overwriting existing
    suspend fun initializeDefaultQuestions() {
        questionDao.insertAllIgnore(buildQuestions())
    }

    @Suppress("LongMethod")
    private fun buildQuestions(): List<QuestionEntity> = listOf(

        // ── c1 : Number Systems ─────────────────────────────────────────
        q("c1_1","c1","Which of the following is a prime number?","15","21","17","25","C","17 is divisible only by 1 and itself."),
        q("c1_2","c1","Value of π (Pi) is approximately?","2.14","3.14","3.41","3.12","B","π ≈ 3.14159…"),
        q("c1_3","c1","HCF of 12 and 18 is?","6","4","9","12","A","6 is the largest factor dividing both 12 and 18."),
        q("c1_4","c1","LCM of 4 and 6 is?","12","24","8","6","A","LCM(4,6) = 12."),
        q("c1_5","c1","√2 is classified as?","Natural number","Irrational number","Integer","Rational number","B","√2 is non-terminating and non-repeating — irrational."),
        q("c1_6","c1","Which is NOT a whole number?","0","1","-3","100","C","-3 is a negative integer, not a whole number."),
        q("c1_7","c1","Euclid's Division Lemma: a = bq + ?","r","0","ab","a/b","A","The remainder r satisfies 0 ≤ r < b."),
        q("c1_8","c1","Decimal expansion of 1/3 is?","0.3","0.33","0.333…(recurring)","0.1","C","1/3 = 0.333… (non-terminating repeating) — rational."),
        q("c1_9","c1","LCM × HCF of two numbers equals?","Sum of numbers","Difference","Product of numbers","Quotient","C","LCM × HCF = a × b for any two numbers a and b."),

        // ── c2 : Algebraic Expressions ───────────────────────────────────
        q("c2_1","c2","Solve: 2x + 4 = 10","x=2","x=3","x=4","x=5","B","2x=6 → x=3."),
        q("c2_2","c2","Degree of 3x² + 2x + 1 is?","0","1","2","3","C","Highest power of x is 2."),
        q("c2_3","c2","(x + 2)(x − 2) = ?","x²−4","x²+4","x²−2x","x−4","A","Difference of squares: a²−b²."),
        q("c2_4","c2","Factorised form of x² + 5x + 6?","(x+2)(x+3)","(x−2)(x−3)","(x+1)(x+6)","(x+6)(x−1)","A","2+3=5 and 2×3=6."),
        q("c2_5","c2","Value of p(x) = x²−4 at x=2?","0","4","−4","8","A","p(2) = 4−4 = 0."),
        q("c2_6","c2","Zeroes of x² − x − 6 are?","3 and −2","2 and −3","6 and −1","−6 and 1","A","(x−3)(x+2)=0."),
        q("c2_7","c2","The polynomial ax² + bx + c has at most ___ zeroes.","1","2","3","4","B","A quadratic polynomial has at most 2 zeroes."),
        q("c2_8","c2","If sum of zeroes = 3 and product = 2, the polynomial is?","x²−3x+2","x²+3x+2","x²−2x+3","x²+2x−3","A","x²−(sum)x+(product)."),

        // ── c3 : Geometry ─────────────────────────────────────────────────
        q("c3_1","c3","Sum of angles of a triangle is?","90°","180°","270°","360°","B","Angle sum property."),
        q("c3_2","c3","Pythagoras theorem: a² + b² = ?","c²","2c²","c+b","2ab","A","For a right triangle with hypotenuse c."),
        q("c3_3","c3","Each angle of an equilateral triangle is?","30°","45°","60°","90°","C","180° ÷ 3 = 60°."),
        q("c3_4","c3","Exterior angle of a triangle equals the sum of?","All interior angles","Two non-adjacent interior angles","Adjacent interior angle","None","B","Exterior angle theorem."),
        q("c3_5","c3","Area of a circle with radius r is?","πr","2πr","πr²","πr³","C","A = πr²."),
        q("c3_6","c3","Two triangles are similar if their ___ are equal.","Areas","Perimeters","Angles","Altitudes","C","AA similarity criterion."),
        q("c3_7","c3","A quadrilateral has how many sides?","3","4","5","6","B","Quadrilateral = 4 sides."),
        q("c3_8","c3","Circumference of a circle is?","πr²","2πr","πd/2","πr","B","C = 2πr."),

        // ── c4 : Laws of Motion ───────────────────────────────────────────
        q("c4_1","c4","Newton's 1st Law is also called the Law of?","Force","Inertia","Action","Gravity","B","Inertia resists change in state of motion."),
        q("c4_2","c4","F = ma is Newton's ___ Law.","1st","2nd","3rd","0th","B","Force = mass × acceleration."),
        q("c4_3","c4","'Every action has an equal and opposite reaction' is Newton's ___ Law.","1st","2nd","3rd","Universal","C","Newton's Third Law."),
        q("c4_4","c4","SI unit of force is?","Joule","Newton","Pascal","Watt","B","Force in Newtons (N)."),
        q("c4_5","c4","Momentum = ?","mass × velocity","force × time","mass × acceleration","weight","A","p = mv."),
        q("c4_6","c4","Inertia of a body depends on its?","Speed","Volume","Mass","Shape","C","Greater mass → greater inertia."),
        q("c4_7","c4","If net force on an object is zero, it is in?","Motion","Acceleration","Equilibrium","Free fall","C","Zero net force → equilibrium (Newton's 1st Law)."),
        q("c4_8","c4","Unit of momentum is?","kg·m","kg·m/s","N·s²","N/m","B","p = mv → kg·m/s."),

        // ── c5 : Cells ────────────────────────────────────────────────────
        q("c5_1","c5","Lysosomes are called 'suicidal bags' because?","They produce energy","They contain digestive enzymes","They make protein","They control division","B","Lysosomes can destroy the cell."),
        q("c5_2","c5","Powerhouse of the cell is?","Nucleus","Mitochondria","Ribosome","Vacuole","B","Mitochondria produce ATP."),
        q("c5_3","c5","Cell wall is present in?","Animal cells only","Plant cells only","Both","Neither","B","Plants and fungi have cell walls; animal cells do not."),
        q("c5_4","c5","Photosynthesis occurs in?","Mitochondria","Nucleus","Chloroplast","Ribosome","C","Chloroplasts contain chlorophyll."),
        q("c5_5","c5","Protein synthesis occurs in?","Nucleus","Mitochondria","Golgi body","Ribosome","D","Ribosomes are the site of protein synthesis."),
        q("c5_6","c5","Control centre of the cell is?","Nucleus","Mitochondria","Ribosome","Vacuole","A","Nucleus contains DNA and controls cell activities."),
        q("c5_7","c5","Which organelle packages and dispatches proteins?","Ribosome","Mitochondria","Golgi body","Nucleus","C","Golgi body modifies and ships proteins."),
        q("c5_8","c5","Prokaryotic cells lack a?","Cell wall","Cell membrane","Membrane-bound nucleus","Cytoplasm","C","Prokaryotes have no nuclear membrane."),

        // ── c6 : Chemical Reactions ───────────────────────────────────────
        q("c6_1","c6","CaO + H₂O → ?","Ca(OH)₂","CaCO₃","CaO₂","CaH","A","Calcium oxide + water → calcium hydroxide."),
        q("c6_2","c6","Rusting of iron is?","Decomposition","Combination","Oxidation","Displacement","C","Iron reacts with O₂ and moisture — oxidation."),
        q("c6_3","c6","Baking soda + vinegar produces?","O₂","CO₂","H₂","N₂","B","NaHCO₃ + CH₃COOH → CO₂ + H₂O + salt."),
        q("c6_4","c6","In 2H₂ + O₂ → 2H₂O, coefficient of O₂ is?","1","2","3","4","A","One molecule of O₂ is needed."),
        q("c6_5","c6","Photosynthesis: 6CO₂ + 6H₂O → C₆H₁₂O₆ + ?","6O₂","6CO","6H₂","6N₂","A","Oxygen released as by-product."),
        q("c6_6","c6","An exothermic reaction?","Absorbs heat","Releases heat","Stores heat","Converts heat to light","B","Combustion releases heat."),
        q("c6_7","c6","Type of reaction when AgNO₃ + NaCl → AgCl + NaNO₃?","Combination","Decomposition","Displacement","Double displacement","D","Two compounds exchange ions."),
        q("c6_8","c6","Which reaction uses electricity to decompose a compound?","Photolysis","Electrolysis","Hydrolysis","Thermolysis","B","Electrolysis uses electric current."),

        // ── c7 : Grammar ──────────────────────────────────────────────────
        q("c7_1","c7","Plural of 'child' is?","Childs","Children","Childes","Child","B","Irregular plural: child → children."),
        q("c7_2","c7","'The sun ___ in the east.' Correct verb?","rise","rises","rose","rising","B","3rd person singular → rises."),
        q("c7_3","c7","Antonym of 'ancient' is?","Old","Modern","Huge","Tiny","B","Ancient means old; modern is the opposite."),
        q("c7_4","c7","'Happiness' is a/an?","Verb","Adjective","Abstract noun","Adverb","C","Happiness names an emotion."),
        q("c7_5","c7","Which sentence is correct?","She don't go","She doesn't go","She not go","She isn't go","B","3rd person singular → doesn't."),
        q("c7_6","c7","'Quickly' is a/an?","Noun","Verb","Adverb","Adjective","C","Quickly modifies a verb — adverb."),
        q("c7_7","c7","'The book is on the table.' — 'on' is a?","Noun","Preposition","Conjunction","Adjective","B","'On' shows position — preposition."),

        // ── c8 : Ancient Civilizations ────────────────────────────────────
        q("c8_1","c8","Indus Valley Civilization was on the banks of?","Ganges","Indus","Brahmaputra","Godavari","B","Harappa and Mohenjo-daro on the Indus River."),
        q("c8_2","c8","Pyramids of Giza are in?","India","Greece","Egypt","Rome","C","Built as royal tombs in ancient Egypt."),
        q("c8_3","c8","Great Wall of China was built against?","Romans","Mongols","Arabs","Persians","B","Defence against northern nomadic invasions."),
        q("c8_4","c8","Mesopotamian civilization was in modern-day?","India","Iraq","Egypt","China","B","Between Tigris and Euphrates rivers."),
        q("c8_5","c8","Mayan civilization flourished in?","Africa","Europe","Americas","Asia","C","In Mesoamerica — Mexico and Central America."),
        q("c8_6","c8","The earliest known writing system is?","Sanskrit","Cuneiform","Latin","Chinese","B","Sumerian cuneiform — Mesopotamia, ~3200 BC."),
        q("c8_7","c8","Mohenjo-daro's Great Bath shows ancient knowledge of?","Mathematics","Urban drainage/sanitation","Astronomy","Weaponry","B","Sophisticated drainage system found at the site."),

        // ── c9 : Earth's Atmosphere ───────────────────────────────────────
        q("c9_1","c9","Most abundant gas in Earth's atmosphere?","Oxygen","Nitrogen","Carbon dioxide","Argon","B","~78% Nitrogen."),
        q("c9_2","c9","Ozone layer is found in?","Troposphere","Stratosphere","Mesosphere","Thermosphere","B","O₃ is concentrated in the stratosphere."),
        q("c9_3","c9","Primary cause of global warming?","Oxygen","Nitrogen","Carbon dioxide","Argon","C","CO₂ traps heat — greenhouse effect."),
        q("c9_4","c9","Acid rain is caused by?","CO₂ and O₃","SO₂ and NOₓ","CFCs","CH₄ and CO","B","SO₂ and nitrogen oxides dissolve in rain."),
        q("c9_5","c9","Wind blows from ___ to ___ pressure.","Low to high","High to low","Equal to equal","South to north","B","Air always moves from high to low pressure."),
        q("c9_6","c9","Weather phenomena occur in which layer?","Stratosphere","Troposphere","Mesosphere","Thermosphere","B","Troposphere is where weather happens."),
        q("c9_7","c9","Which gas causes ozone layer depletion?","CO₂","SO₂","CFCs","CO","C","Chlorofluorocarbons destroy O₃ molecules."),

        // ── c10 : Data Handling ───────────────────────────────────────────
        q("c10_1","c10","Mean of 2, 4, 6, 8, 10?","5","6","7","4","B","Sum=30; 30÷5=6."),
        q("c10_2","c10","Mode of 3, 5, 3, 7, 3, 8?","5","7","3","8","C","3 appears 3 times — highest frequency."),
        q("c10_3","c10","Median of 1, 3, 5, 7, 9?","3","5","7","9","B","Middle value of 5 ordered numbers = 5."),
        q("c10_4","c10","Range of 10, 20, 30, 40, 50?","30","40","50","60","B","Max−Min = 50−10 = 40."),
        q("c10_5","c10","Which chart best shows parts of a whole?","Bar chart","Pie chart","Line graph","Histogram","B","Pie charts show proportions."),
        q("c10_6","c10","If mean of 5, 10, x, 15, 20 is 12, find x.","10","12","6","15","A","Mean=12, sum=60. 5+10+15+20=50; so x=10."),
        q("c10_7","c10","A histogram is used for?","Categorical data","Continuous frequency data","Pie data","Scatter data","B","Histograms show frequency distribution of continuous data."),

        // ── c11 : Environmental Science ───────────────────────────────────
        q("c11_1","c11","Ozone depletion is mainly caused by?","CO₂","SO₂","CFCs","CO","C","CFCs destroy ozone molecules."),
        q("c11_2","c11","The 3Rs of conservation stand for?","Reduce Reuse Recycle","Run Rest Repair","Read Review Research","Raise Replace Rebuild","A","Reduce, Reuse, Recycle."),
        q("c11_3","c11","Which is a NON-renewable energy source?","Solar","Wind","Coal","Tidal","C","Coal is a fossil fuel."),
        q("c11_4","c11","Acid rain damages?","Only soil","Only buildings","Plants, buildings and aquatic life","Only water bodies","C","Widespread ecological damage."),
        q("c11_5","c11","Deforestation directly leads to?","More rainfall","Soil erosion","More oxygen","Less CO₂","B","Tree roots hold soil; without them erosion increases."),
        q("c11_6","c11","Biogas is produced from?","Petroleum","Organic/animal waste","Coal","Nuclear material","B","Fermentation of organic matter produces methane (biogas)."),
        q("c11_7","c11","Full form of WWF?","World Wildlife Fund","World War Foundation","Wild Welfare Fund","World Water Forum","A","WWF — now called World Wide Fund for Nature."),

        // ── c12 : Creative Writing ────────────────────────────────────────
        q("c12_1","c12","A story structure has beginning, middle, and?","Plot","Theme","Resolution","Conflict","C","The resolution concludes the story."),
        q("c12_2","c12","First-person narrative uses?","He/She","They","I/We","You","C","First person = narrator as character."),
        q("c12_3","c12","'The classroom was a zoo.' This is a?","Simile","Metaphor","Alliteration","Personification","B","Direct comparison without 'like/as'."),
        q("c12_4","c12","A Haiku has how many lines?","2","3","5","7","B","Haiku: 3 lines, 5-7-5 syllables."),
        q("c12_5","c12","A plot twist is?","A sudden unexpected change in story direction","The story's setting","The protagonist","The opening line","A","Twist = unexpected turn in the narrative."),
        q("c12_6","c12","An essay's introduction should include a?","Conclusion","Thesis/Hook statement","Body argument","Reference","B","Introduction = hook + thesis."),
        q("c12_7","c12","A simile compares using?","Direct comparison","Like or As","Exaggeration","Sound patterns","B","'Fast as lightning' uses 'as' — simile."),

        // ── c13 : Industrial Revolution ───────────────────────────────────
        q("c13_1","c13","Industrial Revolution began in?","France","USA","England","Germany","C","Started in Britain ~1760s."),
        q("c13_2","c13","Who improved the steam engine?","Isaac Newton","James Watt","Thomas Edison","Nikola Tesla","B","Watt's improved engine (1769) made it practical."),
        q("c13_3","c13","Industrial Revolution replaced?","Factory system","Cottage/domestic industry","Trade system","Agricultural system","B","Home production replaced by factories."),
        q("c13_4","c13","Child labour increased during?","French Revolution","Industrial Revolution","World War II","Renaissance","B","Children employed cheaply in factories and mines."),
        q("c13_5","c13","Spinning Jenny was invented by?","James Watt","James Hargreaves","Robert Stephenson","Richard Arkwright","B","Hargreaves invented it in 1764."),
        q("c13_6","c13","Industrial Revolution led to growth of?","Villages","Cities/Urbanisation","Forests","Coastal trade only","B","Factory towns grew into major cities."),
        q("c13_7","c13","First country to have a railway system?","USA","France","England","Germany","C","Stockton–Darlington Railway, England, 1825."),

        // ── c14 : Resources and Development ──────────────────────────────
        q("c14_1","c14","Which is a RENEWABLE energy source?","Coal","Petroleum","Solar energy","Natural gas","C","Solar is inexhaustible and renewable."),
        q("c14_2","c14","Overgrazing causes?","Afforestation","Soil erosion","More rainfall","Groundwater recharge","B","Bare soil erodes easily without vegetation."),
        q("c14_3","c14","Coal, petroleum, and natural gas are called?","Fossil fuels","Nuclear fuels","Solar fuels","Bio fuels","A","Formed from ancient organic matter."),
        q("c14_4","c14","Rainwater harvesting primarily helps in?","Air pollution","Water conservation","Noise reduction","Deforestation","B","Stores rainwater for future use."),
        q("c14_5","c14","Which farming uses minimum synthetic chemicals?","Organic farming","Conventional farming","Industrial farming","Intensive farming","A","Organic farming uses natural inputs only."),
        q("c14_6","c14","Soil conservation method on slopes is?","Deep ploughing","Contour ploughing/Terracing","Overgrazing","Monoculture","B","Terracing reduces runoff on slopes."),
        q("c14_7","c14","Biotic resources are?","Non-living","Living organisms","Minerals","Water","B","Biotic = derived from living things."),

        // ── c15 : Democracy and Government ──────────────────────────────
        q("c15_1","c15","India is a?","Monarchy","Dictatorship","Democratic Republic","Confederacy","C","India is a sovereign socialist secular democratic republic."),
        q("c15_2","c15","Who is the constitutional head of India?","Prime Minister","President","Chief Justice","Speaker","B","President is the formal head of state."),
        q("c15_3","c15","Lok Sabha members are elected for?","4 years","5 years","6 years","7 years","B","Lok Sabha term = 5 years."),
        q("c15_4","c15","Minimum voting age in India?","18","21","25","16","A","18th amendment (1988) lowered it to 18."),
        q("c15_5","c15","Right to Equality is under Article?","12","14","19","21","B","Article 14 guarantees equality before law."),
        q("c15_6","c15","The Rajya Sabha is the?","Lower House","Upper House","Cabinet","Judiciary","B","Rajya Sabha = Council of States (Upper House)."),
        q("c15_7","c15","Universal Adult Franchise means?","Only educated vote","Only men vote","Every adult citizen can vote","Only property owners vote","C","All adult citizens have the right to vote equally."),

        // ── c16 : Indian Constitution ─────────────────────────────────────
        q("c16_1","c16","India's Constitution was adopted on?","26 Jan 1950","15 Aug 1947","26 Nov 1949","2 Oct 1948","C","Adopted on 26 November 1949; enacted 26 Jan 1950."),
        q("c16_2","c16","Who is called the 'Father of the Indian Constitution'?","Nehru","Gandhi","Ambedkar","Rajendra Prasad","C","Dr. B.R. Ambedkar chaired the Drafting Committee."),
        q("c16_3","c16","Fundamental Rights are in?","Part I","Part II","Part III","Part IV","C","Fundamental Rights — Part III, Articles 12–35."),
        q("c16_4","c16","The Preamble describes India as?","Socialist Secular Democratic Republic","Only Democratic","Only Republic","Federal State","A","Sovereign Socialist Secular Democratic Republic."),
        q("c16_5","c16","Right to Education (Article 21A) covers children aged?","6–14","5–15","4–16","6–18","A","Free and compulsory education for ages 6–14."),
        q("c16_6","c16","How many Fundamental Duties are in the Constitution?","10","11","12","9","B","11 Fundamental Duties (42nd and 86th Amendments)."),
        q("c16_7","c16","The Supreme Court of India is located in?","Mumbai","Kolkata","Chennai","New Delhi","D","Supreme Court is in New Delhi."),

        // ── c17 : Poverty and Development ────────────────────────────────
        q("c17_1","c17","MNREGA provides employment for at least?","50 days","100 days","150 days","200 days","B","Mahatma Gandhi NREGA guarantees 100 days per household."),
        q("c17_2","c17","HDI measures?","Income only","Health, Education and Income","Population size","Land area","B","Human Development Index — health, education, income."),
        q("c17_3","c17","SHG stands for?","Social Help Group","Self Help Group","State Housing Group","Small Health Group","B","SHGs empower rural communities, especially women."),
        q("c17_4","c17","Green Revolution in India was associated with?","Cotton","Wheat and Rice","Pulses","Oilseeds","B","Norman Borlaug and M.S. Swaminathan led it."),
        q("c17_5","c17","Poverty line is determined by?","Age","Religion","Consumption expenditure","Location","C","Based on minimum consumption needed to survive."),
        q("c17_6","c17","Which index measures gender inequality?","HDI","GDI (Gender Development Index)","BPL index","GDP","B","GDI compares HDI across genders."),
        q("c17_7","c17","'Disguised unemployment' means?","Open unemployment","More workers than needed for a job","No work available","Workers on strike","B","Marginal productivity is zero — common in agriculture."),

        // ── c18 : Introduction to Computers ──────────────────────────────
        q("c18_1","c18","Full form of CPU?","Central Processing Unit","Computer Processing Unit","Core Processing Unit","Central Program Unit","A","CPU = Central Processing Unit — the brain of a computer."),
        q("c18_2","c18","Which is NOT an input device?","Keyboard","Mouse","Monitor","Scanner","C","Monitor is an output device."),
        q("c18_3","c18","RAM stands for?","Read Access Memory","Random Access Memory","Remote Access Memory","Rapid Access Memory","B","RAM = Random Access Memory — temporary storage."),
        q("c18_4","c18","1 KB equals?","100 bytes","512 bytes","1000 bytes","1024 bytes","D","1 KB = 1024 bytes (binary system)."),
        q("c18_5","c18","Which generation of computers used transistors?","1st","2nd","3rd","4th","B","2nd generation (1956–1963) used transistors."),
        q("c18_6","c18","Full form of ROM?","Read Only Memory","Random Only Memory","Readable Optical Memory","Remote Object Memory","A","ROM = Read Only Memory — stores firmware."),
        q("c18_7","c18","Hard disk is a ___ memory device.","Primary","Secondary","Cache","Register","B","Hard disk = secondary (permanent) storage."),

        // ── c19 : Programming Basics ──────────────────────────────────────
        q("c19_1","c19","Which is a programming language?","HTML","Excel","Java","Photoshop","C","Java is a general-purpose programming language."),
        q("c19_2","c19","A variable in programming stores?","Images","Data values","Other programs","Files only","B","Variables are named containers for data values."),
        q("c19_3","c19","An infinite loop runs until?","Once","Twice","Manually stopped/interrupted","Never","C","Infinite loop has no exit condition."),
        q("c19_4","c19","Comment symbol in Python?","//","#","/*","--","B","# starts a comment in Python."),
        q("c19_5","c19","What does an 'if' statement do?","Loop","Decision making","Print data","Define variable","B","if-else = conditional (decision) logic."),
        q("c19_6","c19","Binary number system uses digits?","0–9","0 and 1","A–F","A–Z","B","Binary = base-2 system using only 0 and 1."),
        q("c19_7","c19","Which symbol is the assignment operator in most languages?","==","=","!=","=>","B","= assigns a value; == checks equality."),

        // ── c20 : Internet and Networks ───────────────────────────────────
        q("c20_1","c20","WWW stands for?","World Wide Web","World Wide Wire","Wireless World Web","Wide World Web","A","WWW = World Wide Web."),
        q("c20_2","c20","IP stands for?","Internet Protocol","Internal Protocol","Internet Provider","Internet Process","A","IP = Internet Protocol — identifies devices on a network."),
        q("c20_3","c20","First page of a website is called?","Index","Homepage","Main page","Start page","B","Homepage is the default/first page."),
        q("c20_4","c20","HTTP stands for?","HyperText Transfer Protocol","High Text Transport Protocol","HyperText Transport Protocol","High Transfer Text Protocol","A","HTTP = HyperText Transfer Protocol."),
        q("c20_5","c20","Wi-Fi is?","Wired network","Wireless network","Satellite connection","Only Bluetooth","B","Wi-Fi transmits data via radio waves — wireless."),
        q("c20_6","c20","A browser is used to?","Store files","Access internet","Edit images","Create programs","B","Chrome, Firefox, Safari are browsers."),
        q("c20_7","c20","Full form of URL?","Uniform Resource Locator","Universal Resource Link","United Resource Location","Unique Resource Label","A","URL = Uniform Resource Locator — web address."),

        // ── c21 : Indian History ──────────────────────────────────────────
        q("c21_1","c21","India got independence on?","15 Aug 1946","15 Aug 1947","26 Jan 1950","15 Aug 1948","B","India became independent on 15 August 1947."),
        q("c21_2","c21","First Prime Minister of India?","Nehru","Gandhi","Patel","Ambedkar","A","Jawaharlal Nehru, 1947–1964."),
        q("c21_3","c21","The Sepoy Mutiny occurred in?","1757","1857","1947","1927","B","First War of Independence — 1857."),
        q("c21_4","c21","INC was founded in?","1885","1890","1905","1920","A","Indian National Congress founded in 1885."),
        q("c21_5","c21","'Quit India' movement was started by?","Gandhi","Nehru","Bose","Tilak","A","Gandhi launched Quit India in August 1942."),
        q("c21_6","c21","Battle of Plassey was fought in?","1756","1757","1760","1764","B","1757 — Clive defeated Siraj ud-Daulah."),
        q("c21_7","c21","The British East India Company came to India in?","1500","1600","1700","1800","B","Founded 1600; arrived in India ~1608."),

        // ── c22 : Geography of India ──────────────────────────────────────
        q("c22_1","c22","India's largest state by area?","Uttar Pradesh","Madhya Pradesh","Rajasthan","Maharashtra","C","Rajasthan ≈ 342,239 km²."),
        q("c22_2","c22","The Himalayas are in which direction of India?","South","East","North","West","C","Himalayas form India's northern boundary."),
        q("c22_3","c22","India's longest river?","Brahmaputra","Ganga","Yamuna","Godavari","B","Ganga ≈ 2,525 km — longest in India."),
        q("c22_4","c22","India's smallest state by area?","Sikkim","Goa","Tripura","Manipur","B","Goa ≈ 3,702 km²."),
        q("c22_5","c22","The Thar Desert is in?","Gujarat","Rajasthan","Maharashtra","Punjab","B","Great Indian Desert, mostly in Rajasthan."),
        q("c22_6","c22","Tropic of Cancer passes through how many Indian states?","6","7","8","9","C","8 states: Gujarat, Rajasthan, MP, CG, JH, WB, Tripura, Mizoram."),
        q("c22_7","c22","India's southernmost point is?","Kanyakumari","Indira Point","Rameswaram","Lakshadweep","B","Indira Point in Andaman & Nicobar Islands."),

        // ── c23 : Science and Technology ─────────────────────────────────
        q("c23_1","c23","Who invented the telephone?","Edison","Alexander Graham Bell","Tesla","Marconi","B","Bell patented the telephone in 1876."),
        q("c23_2","c23","Speed of light in vacuum is approximately?","3×10⁶ m/s","3×10⁸ m/s","3×10⁵ m/s","3×10⁷ m/s","B","c ≈ 3×10⁸ m/s."),
        q("c23_3","c23","DNA stands for?","Deoxyribonucleic Acid","Diaminonucleic Acid","Double Nucleic Acid","Deoxyribose Acid","A","DNA = Deoxyribonucleic Acid — carries genetic info."),
        q("c23_4","c23","First Indian in space?","Kalpana Chawla","Rakesh Sharma","Sunita Williams","Vikram Sarabhai","B","Rakesh Sharma, 1984, aboard Soyuz T-11."),
        q("c23_5","c23","ISRO stands for?","Indian Space Research Organisation","International Space Research Org","Indian Satellite Research Org","Indian Space Resource Org","A","ISRO — India's national space agency."),
        q("c23_6","c23","'Red Planet' is?","Venus","Mars","Jupiter","Saturn","B","Mars appears red due to iron oxide on its surface."),
        q("c23_7","c23","Which planet is largest in our solar system?","Saturn","Neptune","Jupiter","Uranus","C","Jupiter — diameter ≈ 142,984 km.")
    )

    private fun q(id: String, chId: String, question: String,
                  a: String, b: String, c: String, d: String,
                  correct: String, explanation: String) =
        QuestionEntity(id, chId, question, a, b, c, d, correct, explanation)
}

@Singleton
class QuizResultRepository @Inject constructor(private val quizResultDao: QuizResultDao) {
    fun getAllQuizResults(): Flow<List<QuizResult>> = quizResultDao.getAllQuizResults().map { list ->
        list.map { QuizResult(it.id, it.chapterId, it.score, it.totalQuestions, it.timestamp, it.timeTakenSeconds) }
    }
    fun getRecentQuizResults(limit: Int): Flow<List<QuizResult>> = quizResultDao.getRecentQuizResults(limit).map { list ->
        list.map { QuizResult(it.id, it.chapterId, it.score, it.totalQuestions, it.timestamp, it.timeTakenSeconds) }
    }
    suspend fun saveQuizResult(result: QuizResult) {
        quizResultDao.insert(QuizResultEntity(result.id, result.chapterId, result.score, result.totalQuestions, result.timestamp, result.timeTakenSeconds))
    }
}

@Singleton
class DailyGoalRepository @Inject constructor(private val dailyGoalDao: DailyGoalDao) {
    private val today: String get() = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    fun getDailyGoal(): Flow<DailyGoal?> = dailyGoalDao.getDailyGoal(today).map {
        it?.let { DailyGoal(it.date, it.targetChapters, it.completedChapters, it.isGoalMet) }
    }

    suspend fun createDailyGoal(targetChapters: Int) {
        val existing = dailyGoalDao.getDailyGoalOnce(today)
        if (existing == null) {
            dailyGoalDao.insert(DailyGoalEntity(today, targetChapters, 0, false))
        } else {
            dailyGoalDao.updateTarget(today, targetChapters)
        }
    }

    suspend fun incrementCompletedChapters() {
        val existing = dailyGoalDao.getDailyGoalOnce(today) ?: return
        val newCount = existing.completedChapters + 1
        dailyGoalDao.updateProgress(today, newCount, newCount >= existing.targetChapters)
    }
}
