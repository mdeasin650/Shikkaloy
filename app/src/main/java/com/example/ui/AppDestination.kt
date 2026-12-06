package com.example.ui

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Settings
import com.example.core.AppCopy
import com.example.core.AppLanguage

enum class AppDestination(
    val route: String,
    val titleBn: String,
    val titleEn: String,
    val icon: ImageVector,
    val showInPrimaryNav: Boolean = true,
) {
    DASHBOARD("dashboard", "ড্যাশবোর্ড", "Dashboard", Icons.Filled.Dashboard, true),
    AI_GENERATOR("ai_generator", "AI প্রশ্ন", "AI Maker", Icons.Filled.AutoAwesome, true),
    PAPER_BUILDER("paper_builder", "প্রশ্নপত্র", "Paper", Icons.Filled.Description, true),
    QUESTION_BANK("question_bank", "প্রশ্ন ব্যাংক", "Bank", Icons.Filled.Quiz, true),
    TEXTBOOKS("textbooks", "পাঠ্যবই", "Books", Icons.AutoMirrored.Filled.MenuBook, true),
    SAVED_PAPERS("saved_papers", "সংরক্ষিত প্রশ্নপত্র", "Saved Papers", Icons.Filled.FolderCopy, false),
    SETTINGS("settings", "সেটিংস ও প্রোফাইল", "Settings", Icons.Filled.Settings, false),
    PAPER_PREVIEW("paper_preview", "প্রিন্ট প্রিভিউ", "Print Preview", Icons.Filled.Description, false);

    fun title(lang: AppLanguage): String = AppCopy.pick(lang, titleBn, titleEn)
}
