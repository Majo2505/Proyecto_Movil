package ucb.edu.bo.scheduler

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.CancellationException
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import ucb.edu.bo.core.domain.SyncAllUseCase

class SyncWorker(
    appContext: Context,
    workerParameters: WorkerParameters
) : CoroutineWorker(appContext, workerParameters), KoinComponent {

    private val syncAll: SyncAllUseCase by inject()

    override suspend fun doWork(): Result {
        Log.d("SyncWorker", "Iniciando sincronizacion")

        return try {
            syncAll()
            Log.d("SyncWorker", "Caso de uso ejecutado")
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("SyncWorker", "Fallo la ejecucion de sincronizacion")
            Result.retry()
        }
    }
}
