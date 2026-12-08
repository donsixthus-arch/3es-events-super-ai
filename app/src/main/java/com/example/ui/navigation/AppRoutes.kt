package com.example.ui.navigation

object AppRoutes {
    // Top-level 5 hubs
    const val DASHBOARD = "dashboard"
    const val STUDIOS_HUB = "studios_hub"
    const val ACADEMY = "academy"
    const val BUSINESS_HUB = "business_hub"
    const val SUPER_AI = "super_ai"

    // Dedicated Module Screens (1 to 13)
    const val EVENT_PLANNER = "module_event_planner"
    const val CATERING = "module_catering"
    const val DECORATION = "module_decoration"
    const val BUDGET = "module_budget"
    const val USHERING = "module_ushering"
    const val ALAGA = "module_alaga"
    const val MIXOLOGY = "module_mixology"
    const val COURSE_DETAIL = "academy_course/{courseId}"
    const val BUSINESS_COACH = "module_business_coach"
    const val DOCUMENT_GENERATOR = "module_document_generator"
    const val SOCIAL_MEDIA = "module_social_media"
    const val CUSTOMER_CRM = "module_customer_crm"
    const val BACKUP_SETTINGS = "settings_backup"

    fun courseDetail(courseId: String) = "academy_course/$courseId"
}
