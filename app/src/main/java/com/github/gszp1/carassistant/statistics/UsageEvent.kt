package com.github.gszp1.carassistant.statistics

import kotlinx.coroutines.flow.Flow

enum class UsageEventType(val id: String) {
    NAVIGATION("navigation"),
}

interface UsageEventStore {

    fun observeCount(type: UsageEventType): Flow<Int>

    suspend fun record(type: UsageEventType)
}
