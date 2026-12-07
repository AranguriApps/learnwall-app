package com.aranguriapps.learnwall.domain.repository

import com.aranguriapps.learnwall.domain.model.NewSubject
import com.aranguriapps.learnwall.domain.model.Subject

interface SubjectRepository {
    /** Active (not archived) subjects of the signed in user, oldest first. */
    suspend fun getMySubjects(): Result<List<Subject>>

    /** Active subjects of any user, oldest first (subjects are public, entries may not be). */
    suspend fun getSubjectsOf(userId: String): Result<List<Subject>>

    suspend fun create(subjects: List<NewSubject>): Result<List<Subject>>
}
