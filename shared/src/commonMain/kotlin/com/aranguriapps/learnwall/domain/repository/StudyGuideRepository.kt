package com.aranguriapps.learnwall.domain.repository

import com.aranguriapps.learnwall.domain.model.StudyGuide

interface StudyGuideRepository {
    /** Latest cached guide for the subject, or null if none was generated yet. */
    suspend fun getLatest(subjectId: String): Result<StudyGuide?>

    /** Asks the server to build a new guide from every entry of the subject. */
    suspend fun generate(subjectId: String): Result<StudyGuide>
}
