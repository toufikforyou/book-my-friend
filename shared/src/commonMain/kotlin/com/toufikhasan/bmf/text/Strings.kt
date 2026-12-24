package com.toufikhasan.bmf.text

import com.toufikhasan.bmf.model.AppLanguage
import com.toufikhasan.bmf.model.Category
import com.toufikhasan.bmf.model.HighlightColor
import com.toufikhasan.bmf.model.ReaderTheme
import com.toufikhasan.bmf.model.ThemeMode
import com.toufikhasan.bmf.store.DayPart

class Strings private constructor(private val language: AppLanguage) {
    val appName = pick("Books My Friend", "বই আমার বন্ধু")

    val navHome = pick("Home", "হোম")
    val navExplore = pick("Explore", "খুঁজুন")
    val navLibrary = pick("Library", "লাইব্রেরি")
    val navYou = pick("You", "আপনি")

    val welcomeTitle = pick("Books are good company", "বই সবচেয়ে ভালো বন্ধু")
    val welcomeBody = pick(
        "Classic stories in English and Bangla, ready to read offline. What should we call you?",
        "ইংরেজি আর বাংলা ক্লাসিক গল্প, ইন্টারনেট ছাড়াই পড়ুন। আপনাকে কী নামে ডাকব?",
    )
    val yourName = pick("Your name", "আপনার নাম")
    val startReading = pick("Start reading", "পড়া শুরু করুন")
    val skipForNow = pick("Skip for now", "এখন নয়")
    val privacyNote = pick("Everything stays on this phone.", "সবকিছু এই ফোনেই থাকে।")

    val keepReading = pick("Keep reading", "পড়া চালিয়ে যান")
    val readAgain = pick("Read again", "আবার পড়ুন")
    val yourShelf = pick("Your shelf", "আপনার তাক")

    val searchHint = pick("Search titles or authors", "বই বা লেখকের নাম খুঁজুন")
    val clearSearch = pick("Clear search", "খোঁজা মুছুন")
    val allCategories = pick("All", "সব")
    val noResultsTitle = pick("No books found", "কোনো বই পাওয়া যায়নি")
    val noResultsBody = pick("Try a different word or another category.", "অন্য কোনো শব্দ বা বিভাগ দিয়ে চেষ্টা করুন।")

    val reading = pick("Reading", "পড়ছি")
    val saved = pick("Saved", "সংরক্ষিত")
    val finished = pick("Finished", "শেষ")
    val highlights = pick("Highlights", "হাইলাইট")
    val emptyReading = pick("Open any book and your place is kept here.", "যেকোনো বই খুলুন, আপনার পড়ার জায়গা এখানে থাকবে।")
    val emptySaved = pick("Tap the bookmark on a book to save it for later.", "পরে পড়তে বইয়ের বুকমার্কে ট্যাপ করুন।")
    val emptyFinished = pick("Books you finish will stand here.", "পড়া শেষ হলে বইগুলো এখানে থাকবে।")
    val emptyHighlights = pick(
        "Hold down on a passage while reading to highlight it.",
        "পড়ার সময় কোনো অংশ চেপে ধরে হাইলাইট করুন।",
    )
    val browseBooks = pick("Browse books", "বই দেখুন")

    val aboutBook = pick("About this book", "বইটি সম্পর্কে")
    val sampleNote = pick("Opening chapter", "প্রথম অংশ")
    val saveBook = pick("Save to library", "লাইব্রেরিতে রাখুন")
    val removeBook = pick("Remove from library", "লাইব্রেরি থেকে সরান")

    val back = pick("Back", "ফিরে যান")
    val close = pick("Close", "বন্ধ করুন")
    val cancel = pick("Cancel", "বাতিল")
    val remove = pick("Remove", "সরান")
    val highlight = pick("Highlight", "হাইলাইট")
    val readingSettings = pick("Reading settings", "পড়ার সেটিংস")
    val textSize = pick("Text size", "লেখার আকার")
    val smallerText = pick("Smaller text", "ছোট লেখা")
    val largerText = pick("Larger text", "বড় লেখা")
    val pageColor = pick("Page color", "পাতার রং")
    val endOfSample = pick("You reached the end of this chapter.", "এই অংশের শেষে পৌঁছে গেছেন।")
    val finishBook = pick("Done", "শেষ")

    val thisWeek = pick("This week", "এই সপ্তাহ")
    val today = pick("Today", "আজ")
    val dailyGoal = pick("Daily goal", "দৈনিক লক্ষ্য")
    val shorterGoal = pick("Shorter goal", "লক্ষ্য কমান")
    val longerGoal = pick("Longer goal", "লক্ষ্য বাড়ান")
    val streak = pick("Streak", "টানা পড়া")
    val settings = pick("Settings", "সেটিংস")
    val languageLabel = pick("Language", "ভাষা")
    val appearance = pick("Appearance", "চেহারা")
    val clearData = pick("Clear my data", "আমার তথ্য মুছুন")
    val clearDataTitle = pick("Clear your data?", "তথ্য মুছে ফেলবেন?")
    val clearDataBody = pick(
        "Your name, saved books, highlights and reading progress on this phone will be erased.",
        "এই ফোনে আপনার নাম, সংরক্ষিত বই, হাইলাইট আর পড়ার অগ্রগতি মুছে যাবে।",
    )

    fun greeting(part: DayPart, name: String): String {
        val greeting = when (part) {
            DayPart.MORNING -> pick("Good morning", "শুভ সকাল")
            DayPart.AFTERNOON -> pick("Good afternoon", "শুভ অপরাহ্ন")
            DayPart.EVENING -> pick("Good evening", "শুভ সন্ধ্যা")
            DayPart.NIGHT -> pick("Reading late", "রাত জেগে পড়া")
        }
        return if (name.isBlank()) greeting else "$greeting, $name"
    }

    fun category(category: Category): String = when (category) {
        Category.CLASSICS -> pick("Classics", "ক্লাসিক")
        Category.ADVENTURE -> pick("Adventure", "অ্যাডভেঞ্চার")
        Category.MYSTERY -> pick("Mystery", "রহস্য")
        Category.CHILDREN -> pick("Children", "শিশুতোষ")
        Category.BANGLA -> pick("Bangla", "বাংলা")
    }

    fun themeMode(mode: ThemeMode): String = when (mode) {
        ThemeMode.SYSTEM -> pick("System", "সিস্টেম")
        ThemeMode.LIGHT -> pick("Light", "লাইট")
        ThemeMode.DARK -> pick("Dark", "ডার্ক")
    }

    fun readerTheme(theme: ReaderTheme): String = when (theme) {
        ReaderTheme.PAPER -> pick("Paper", "কাগজ")
        ReaderTheme.SEPIA -> pick("Sepia", "সেপিয়া")
        ReaderTheme.NIGHT -> pick("Night", "রাত")
    }

    fun highlightColor(color: HighlightColor): String = when (color) {
        HighlightColor.YELLOW -> pick("Yellow", "হলুদ")
        HighlightColor.PINK -> pick("Pink", "গোলাপি")
        HighlightColor.BLUE -> pick("Blue", "নীল")
    }

    fun languageName(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> "English"
        AppLanguage.BANGLA -> "বাংলা"
    }

    fun percent(progress: Double): String = digits("${(progress * 100).toInt()}%")

    fun minutes(count: Int): String = digits(pick("$count min", "$count মিনিট"))

    fun minutesLeft(count: Int): String = digits(pick("$count min left", "$count মিনিট বাকি"))

    fun days(count: Int): String = digits(
        when (language) {
            AppLanguage.ENGLISH -> if (count == 1) "1 day" else "$count days"
            AppLanguage.BANGLA -> "$count দিন"
        },
    )

    fun number(value: Int): String = digits(value.toString())

    fun version(name: String): String = digits(pick("Version $name", "সংস্করণ $name"))

    fun weekday(index: Int): String = when (language) {
        AppLanguage.ENGLISH -> listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")[index]
        AppLanguage.BANGLA -> listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহ", "শুক্র", "শনি")[index]
    }

    fun coverLabel(title: String, author: String): String =
        pick("$title by $author", "$title, লেখক $author")

    private fun pick(english: String, bangla: String): String = when (language) {
        AppLanguage.ENGLISH -> english
        AppLanguage.BANGLA -> bangla
    }

    private fun digits(text: String): String = when (language) {
        AppLanguage.ENGLISH -> text
        AppLanguage.BANGLA -> text.map { if (it in '0'..'9') '০' + (it - '0') else it }.joinToString("")
    }

    companion object {
        private val english = Strings(AppLanguage.ENGLISH)
        private val bangla = Strings(AppLanguage.BANGLA)

        fun of(language: AppLanguage): Strings = when (language) {
            AppLanguage.ENGLISH -> english
            AppLanguage.BANGLA -> bangla
        }
    }
}
