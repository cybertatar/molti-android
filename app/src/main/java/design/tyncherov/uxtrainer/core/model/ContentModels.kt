package design.tyncherov.uxtrainer.core.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull

@Serializable
enum class ProfessionId(val code: String) {
    UX("ux"),
    QA("qa");

    companion object {
        fun fromCode(code: String?): ProfessionId =
            if (code == "qa") QA else UX
    }
}

@Serializable
data class ProfessionCatalogItem(
    val id: String,
    val titleRu: String,
    val titleEn: String,
    val subtitleRu: String,
    val subtitleEn: String,
    val emoji: String,
    val available: Boolean,
) {
    fun title(lang: String): String = if (lang == "en") titleEn else titleRu
    fun subtitle(lang: String): String = if (lang == "en") subtitleEn else subtitleRu

    companion object {
        val FALLBACK: List<ProfessionCatalogItem> = listOf(
            ProfessionCatalogItem("ux", "UX/UI-дизайнер", "UX/UI Designer", "25 тем · 174 урока", "25 topics · 174 lessons", "🎨", true),
            ProfessionCatalogItem("qa", "QA-инженер", "QA Engineer", "12 тем · 52 урока", "12 topics · 52 lessons", "🧪", true),
            ProfessionCatalogItem("frontend", "Frontend", "Frontend", "HTML, CSS, React", "HTML, CSS, React", "💻", false),
            ProfessionCatalogItem("backend", "Backend", "Backend", "API, БД, архитектура", "API, DB, architecture", "⚙️", false),
            ProfessionCatalogItem("mobile", "Mobile-разраб.", "Mobile Dev", "iOS и Android", "iOS & Android", "📱", false),
            ProfessionCatalogItem("analyst", "Аналитик данных", "Data Analyst", "SQL, метрики, A/B", "SQL, metrics, A/B", "📊", false),
            ProfessionCatalogItem("pm", "Продакт-менеджер", "Product Manager", "Discovery и рост", "Discovery & growth", "🧭", false),
            ProfessionCatalogItem("devops", "DevOps", "DevOps", "CI/CD, Docker, K8s", "CI/CD, Docker, K8s", "🚀", false),
        )
    }
}

@Serializable
data class ContentBundle(
    val version: Int = 1,
    val exportedAt: String = "",
    val professions: List<ProfessionCatalogItem> = emptyList(),
    val sections: List<Section> = emptyList(),
    val tracks: List<Track> = emptyList(),
    val roadmapStages: List<RoadmapStage> = emptyList(),
    val roadmapStagesByProfession: Map<String, List<RoadmapStage>> = emptyMap(),
    val diagnosticAxes: List<DiagnosticAxisDef> = emptyList(),
    val diagnosticAxesByProfession: Map<String, List<DiagnosticAxisDef>> = emptyMap(),
    val diagnosticBuckets: List<DiagnosticBucket> = emptyList(),
    val diagnosticBucketsByProfession: Map<String, List<DiagnosticBucket>> = emptyMap(),
    val lessons: List<Lesson> = emptyList(),
    val questions: List<Question> = emptyList(),
) {
    fun scopedTo(profession: ProfessionId): ContentBundle {
        val key = profession.code
        val scopedTracks = tracks.filter { it.profession == key }
        val trackIds = scopedTracks.map { it.id }.toSet()
        val scopedSections = sections.filter { it.profession == key }
        val scopedLessons = lessons.filter { it.track in trackIds }
        val scopedQuestions = questions.filter { it.track in trackIds }
        return copy(
            sections = scopedSections,
            tracks = scopedTracks,
            roadmapStages = roadmapStagesByProfession[key] ?: roadmapStages,
            diagnosticAxes = diagnosticAxesByProfession[key] ?: diagnosticAxes,
            diagnosticBuckets = diagnosticBucketsByProfession[key] ?: diagnosticBuckets,
            lessons = scopedLessons,
            questions = scopedQuestions,
        )
    }
}

@Serializable
data class Section(
    val id: String,
    val profession: String = "ux",
    val title: String,
    val tracks: List<String>,
)

@Serializable
data class Track(
    val id: String,
    val profession: String = "ux",
    val title: String,
    val description: String,
    val art: String,
    val emoji: String,
)

@Serializable
data class RoadmapStage(
    val id: String,
    val code: String,
    val title: String,
    val subtitle: String,
    val tracks: List<String>,
)

@Serializable
data class DiagnosticAxisDef(
    val id: String,
    val label: String,
    val shortLabel: String,
    val tracks: List<String>,
)

@Serializable
data class DiagnosticBucket(
    val tracks: List<String>,
    val count: Int,
)

@Serializable
data class ExternalLinkItem(
    val title: String,
    val url: String,
)

@Serializable
data class Lesson(
    val id: String,
    val track: String,
    val title: String,
    val description: String,
    val topics: List<String> = emptyList(),
    val blocks: List<LessonBlock> = emptyList(),
    val takeaways: List<String> = emptyList(),
    val practice: List<String> = emptyList(),
    val sources: List<ExternalLinkItem> = emptyList(),
)

@Serializable
data class LessonBlock(
    val type: String = "p",
    val text: String? = null,
    val term: String? = null,
    val question: String? = null,
    val answer: String? = null,
    val items: List<String>? = null,
    val image: String? = null,
    val bad: String? = null,
    val good: String? = null,
    val caption: String? = null,
)

@Serializable
data class Question(
    val id: String,
    val track: String,
    val topic: String,
    val kind: String = "choice",
    val text: String,
    val image: String? = null,
    val fix: String? = null,
    val options: List<String>? = null,
    val correct: JsonElement? = null,
    val images: Boolean? = null,
    val items: List<String>? = null,
    val pairs: List<List<String>>? = null,
    val zone: String? = null,
    val zones: List<String>? = null,
    val min: Double? = null,
    val max: Double? = null,
    val step: Double? = null,
    val target: Double? = null,
    val tolerance: Double? = null,
    val unit: String? = null,
    val summary: String = "",
    val explanation: String = "",
    val links: List<ExternalLinkItem> = emptyList(),
    val author: String? = null,
) {
    val correctIndex: Int?
        get() = (correct as? JsonPrimitive)?.intOrNull

    val correctIndices: List<Int>
        get() = (correct as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.intOrNull }.orEmpty()
}

@Serializable
data class IllustrationAsset(
    val w: Int = 320,
    val h: Int = 210,
    val alt: String = "",
    val body: String = "",
    val zones: Map<String, List<Double>> = emptyMap(),
)
