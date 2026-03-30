package com.dinesh.sync.worker

import kotlin.jvm.java

/**
 * Custom WorkerFactory enabling @HiltWorker injection.
 * Registered in [FinTrackApplication] as the global WorkManager configuration.
 */
class WorkerFactory @Inject constructor(
    syncTransactions: SyncTransactionsUseCase,
    authRepository:   AuthRepository,
) : DelegatingWorkerFactory() {
    init {
        addFactory(
            HiltWorkerFactory(syncTransactions, authRepository)
        )
    }
}

private class HiltWorkerFactory(
    private val syncTransactions: SyncTransactionsUseCase,
    private val authRepository:   AuthRepository,
) : androidx.work.WorkerFactory() {
    override fun createWorker(
        appContext:    android.content.Context,
        workerClassName: String,
        workerParams:  androidx.work.WorkerParameters,
    ): androidx.work.ListenableWorker? =
        when (workerClassName) {
            SyncWorker::class.java.name ->
                SyncWorker(appContext, workerParams, syncTransactions, authRepository)
            else -> null
        }
}
