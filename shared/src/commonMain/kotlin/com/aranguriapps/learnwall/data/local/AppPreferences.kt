package com.aranguriapps.learnwall.data.local

import com.russhwolf.settings.Settings

/** Small local preferences that do not need to sync. */
class AppPreferences(
    private val settings: Settings,
) {
    var lastSubjectId: String?
        get() = settings.getStringOrNull(KEY_LAST_SUBJECT)
        set(value) {
            if (value == null) settings.remove(KEY_LAST_SUBJECT) else settings.putString(KEY_LAST_SUBJECT, value)
        }

    private companion object {
        const val KEY_LAST_SUBJECT = "last_subject_id"
    }
}
