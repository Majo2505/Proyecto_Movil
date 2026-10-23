package ucb.edu.bo.push

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import ucb.edu.bo.push.domain.usecase.RefreshPushTokenUseCase

class AppFirebaseMessagingService : FirebaseMessagingService(), KoinComponent {

    private val refreshPushToken: RefreshPushTokenUseCase by inject()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        scope.launch { refreshPushToken(token) }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val titulo = message.data["titulo"] ?: message.notification?.title ?: return
        val contenido = message.data["contenido"] ?: message.notification?.body.orEmpty()
        val icono = message.data["icono"]
        NotificationHelper.mostrar(this, titulo, contenido, icono)
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
